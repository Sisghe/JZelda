import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.concurrent.atomic.AtomicInteger;
import javax.imageio.ImageIO;
import javax.sound.sampled.AudioInputStream;
import javax.sound.sampled.AudioSystem;
import jzelda.audio.AudioManager;
import jzelda.controller.commands.*;
import jzelda.entities.*;
import jzelda.items.*;
import jzelda.levels.*;
import jzelda.model.GameModel;
import jzelda.model.GameServices;
import jzelda.model.ModelObserver;
import jzelda.persistence.*;
import jzelda.resources.ResourceManager;
import jzelda.shop.RoomShop;
import jzelda.view.GamePanel;

/** Verifiche dei contratti del gioco con file temporanei, senza framework esterni. */
public final class GameRegressionTest {
    private static int checks;
    private static Path directory;

    public static void main(String[] args) throws Exception {
        directory = Files.createTempDirectory("jzelda-regression-");
        GameModel model = newModel();
        menusAndObserver(model);
        dungeon(model);
        itemsAndShop(model);
        combatAndContinue();
        attacksPickupsAndDoors();
        saves();
        existingSavesCompatibility();
        victoryAndLeaderboard();
        resourcesAndRendering(args.length == 0 ? "final" : args[0]);
        System.out.println("PASS: " + checks + " verifiche. Dati isolati: " + directory);
    }

    private static GameModel newModel() {
        Path folder = directory.resolve("scenario-" + System.nanoTime());
        ProfileManager profiles = new ProfileManager(new FileProfileRepository(folder.resolve("profiles.csv")));
        return new GameModel(new GameServices(ResourceManager.getInstance(), AudioManager.getInstance(), profiles,
                new Leaderboard(new FileLeaderboardRepository(folder.resolve("scores.csv"))),
                new FileRunSaveRepository(folder.resolve("saves"))));
    }

    private static void check(boolean condition, String reason) {
        checks++;
        if (!condition) {
            throw new AssertionError(reason);
        }
    }

    private static void menusAndObserver(GameModel model) {
        check("MENU".equals(model.getStateName()), "Stato iniziale");
        check(model.getMenuOptions().size() == 4, "Quattro voci menu");
        AtomicInteger notifications = new AtomicInteger();
        ModelObserver observer = event -> notifications.incrementAndGet();
        model.addObserver(observer);
        model.addObserver(observer);
        model.update(16);
        check(notifications.get() == 1, "Observer senza duplicati");
        model.removeObserver(observer);
        model.update(16);
        check(notifications.get() == 1, "Observer rimovibile");
        model.handleCommand(new ConfirmCommand());
        check("PROFILE".equals(model.getStateName()), "Menu -> profili");
        model.createProfile("  Esame  ");
        check("Esame".equals(model.getServices().profiles().getCurrentProfile().getNickname()), "Nickname ripulito");
        model.handleCommand(new ConfirmCommand());
        check("AVATAR".equals(model.getStateName()), "Profili -> avatar");
        model.selectAvatar(2);
        check("PLAYING".equals(model.getStateName()) && "mage".equals(model.getRunAvatar()), "Scelta avatar");
        model.handleCommand(new ToggleMinimapCommand());
        check(model.isMinimapVisible(), "Minimappa");
        model.pause();
        long elapsed = model.getRunElapsedMs();
        model.update(100);
        check(model.getRunElapsedMs() == elapsed, "Pausa ferma il cronometro");
        model.handleCommand(new BackCommand());
        check("PLAYING".equals(model.getStateName()), "Ripresa pausa");
    }

    private static void dungeon(GameModel model) {
        LevelManager levels = model.getLevelManager();
        check(levels.getDeclaredRooms().size() == 9, "Otto stanze più shop");
        check(levels.countDungeonEnemies() == 8, "Otto nemici iniziali");
        check("level1_r2_c2".equals(levels.getCurrentRoomId()), "Stanza iniziale");
        Set<Class<?>> kinds = new HashSet<>();
        int rupees = 0;
        int exits = 0;
        for (Level room : levels.getDungeonRooms()) {
            for (Enemy enemy : room.getEnemies()) { kinds.add(enemy.getClass()); }
            rupees += room.getRupees().size();
            exits += room.getExits().size();
        }
        check(kinds.equals(new HashSet<>(Arrays.asList(ReaperEnemy.class, MageEnemy.class))), "Due nemici differenti");
        check(rupees == 16 && exits == 18, "Rupie e collegamenti");
        Level level = levels.getCurrentLevel();
        check(level.isBlocked(new java.awt.geom.Rectangle2D.Double(-1, -1, 24, 24)), "Limiti stanza");
        double initialX = model.getPlayer().getX();
        model.movePlayer(Direction.RIGHT);
        check(model.getPlayer().getX() != initialX, "Movimento su pavimento");
        for (LevelExit exit : level.getExits()) {
            if (!exit.isInitiallyLocked()) { continue; }
            String targetId = exit.getTargetLevelId();
            if (targetId == null) { targetId = levels.resolveAdjacentRoom(exit.getDirection()).orElseThrow(); }
            Level target = levels.getLevelById(targetId);
            LevelExit reciprocal = target.getExits().stream()
                    .filter(e -> e.getDirection() == exit.getDirection().opposite()).findFirst().orElseThrow();
            levels.synchronizeRoomConnection(levels.getCurrentRoomId(), level, exit, targetId, target, reciprocal);
            check(levels.getDungeonProgress().isDoorOpen(exit.getDoorStateId()), "Porta aperta condivisa");
            check(model.getCurrentRoomSpriteName().contains("_open"), "Variante grafica porta");
        }
    }

    private static void itemsAndShop(GameModel model) {
        Player player = model.getPlayer();
        player.damage(3);
        int health = player.getHealth();
        new HealingItem().apply(model);
        check(player.getHealth() > health, "Cura");
        new KeyItem().apply(model);
        check(player.getInventory().getOrDefault("key", 0) > 0, "Chiave");
        new ShieldItem().apply(model);
        check(player.hasShield(), "Scudo");
        player.setDirection(Direction.UP);
        check(player.parryHit(Direction.UP) && !player.parryHit(Direction.DOWN), "Parata frontale");
        int max = player.getMaxHealth();
        new LifeUpItem().apply(model);
        check(player.getMaxHealth() > max, "Frammento vitale");
        new SpeedBoostItem().apply(model);
        check(player.getSpeed() == 6, "Velocità potenziata");
        new SwordItem().apply(model);
        check(player.hasSwordEquipped() && player.getAttackDamage() == 2, "Spada");
        RoomShop shop = model.getRoomShop();
        shop.restoreOffers(Arrays.asList("healing", "key", "sword"), Arrays.asList(1, 2, 3), Arrays.asList(false, false, false));
        check(shop.purchase(model, -1) == RoomShop.PurchaseResult.INVALID_SLOT, "Slot non valido");
        check(shop.purchase(model, 1) == RoomShop.PurchaseResult.INSUFFICIENT_FUNDS, "Saldo insufficiente");
        player.addRupees(10);
        check(shop.purchase(model, 1) == RoomShop.PurchaseResult.PURCHASED && player.getRupees() == 8, "Acquisto");
        check(shop.purchase(model, 1) == RoomShop.PurchaseResult.ALREADY_PURCHASED, "Acquisto unico");
    }

    private static void combatAndContinue() {
        GameModel model = newModel();
        model.startNewGame(null);
        Player player = model.getPlayer();
        model.damagePlayer(99, "test");
        check("GAME_OVER".equals(model.getStateName()) && player.getLives() == 2, "Perdita vita");
        model.continueRun();
        check("PLAYING".equals(model.getStateName()) && player.getHealth() == player.getMaxHealth(), "Continua dopo morte");
        player.updateTimers(3000);
        model.damagePlayer(99, "test");
        model.continueRun();
        player.updateTimers(3000);
        model.damagePlayer(99, "test");
        check(player.getLives() == 0 && model.getServices().profiles().getCurrentProfile().getGamesLost() == 1, "Sconfitta definitiva");
        model.continueRun();
        check("GAME_OVER".equals(model.getStateName()), "Non riprende senza vite");
        model.finishRun(false);
        check(model.getServices().profiles().getCurrentProfile().getGamesPlayed() == 1, "Risultato non duplicato");
        FireballProjectile fireball = new FireballProjectile(100, 100, 120, 100);
        fireball.update(3001);
        check(fireball.isImpacting(), "Impatto palla di fuoco");
        check(fireball.consumeIgnitionRequest() && !fireball.consumeIgnitionRequest(), "Richiesta incendio unica");
        FireHazard fire = new FireHazard(3, 3);
        fire.update(6001);
        check(!fire.isAlive(), "Scadenza incendio");
    }

    private static void saves() throws Exception {
        GameModel model = newModel();
        model.startNewGame(null);
        model.addScore(123);
        model.getPlayer().addRupees(7);
        model.getPlayer().equipSword();
        model.toggleMinimap();
        model.pause();
        model.saveGame();
        RunSave saved = model.getServices().runSaves().loadActive("Link").orElseThrow();
        check(saved.getScore() == 123 && saved.getPlayer().getRupees() == 7 && saved.getRooms().size() == 9, "Snapshot completo");
        model.startNewGame(null);
        model.continueSavedGame();
        check(model.getScore() == 123 && model.getPlayer().hasSwordEquipped() && model.isMinimapVisible(), "Round-trip partita");
        model.changeState("RUN_SELECT");
        check(model.getSavedGames().size() == 1, "Elenco Continua");
        model.continueSelectedSavedGame();
        check("PLAYING".equals(model.getStateName()), "Continua selezionata");
        Profile profile = new Profile("Pippo|Pluto", "merchant");
        profile.recordResult(true, 42);
        Profile restored = Profile.fromStorageRow(profile.toStorageRow());
        check(restored.getNickname().equals(profile.getNickname()) && restored.getGamesWon() == 1, "Round-trip profilo");
        FileRunSaveRepository repository = new FileRunSaveRepository(directory.resolve("bad-saves"));
        Files.createDirectories(directory.resolve("bad-saves"));
        Files.writeString(directory.resolve("bad-saves/profilo-626164.properties"), "profile.id=bad\nscore=invalid\n");
        boolean rejected = false;
        try { repository.loadActive("bad"); } catch (RunSaveException ex) { rejected = true; }
        check(rejected, "Salvataggio corrotto segnalato");
        model.getServices().runSaves().delete("Link");
        check(model.getServices().runSaves().loadActive("Link").isEmpty(), "Rimozione salvataggio");
        FileProfileRepository profiles = new FileProfileRepository(directory.resolve("roundtrip-profiles.csv"));
        profiles.saveProfiles(Arrays.asList(profile));
        check(profiles.loadProfiles().get(0).getGamesWon() == 1, "Profili su disco");
    }

    private static void attacksPickupsAndDoors() {
        GameModel model = newModel();
        model.startNewGame(null);
        Player player = model.getPlayer();
        Enemy enemy = model.getCurrentLevel().getEnemies().get(0);
        player.setDirection(Direction.UP);
        java.awt.geom.Rectangle2D attack = player.getAttackBounds();
        enemy.setPosition(attack.getX(), attack.getY());
        int before = enemy.getHealth();
        model.attack();
        check(enemy.getHealth() == before - 1, "Attacco disarmato applica un danno");
        model.attack();
        check(enemy.getHealth() == before - 1, "Cooldown impedisce il secondo colpo");

        model = newModel();
        model.startNewGame(null);
        player = model.getPlayer();
        RupeePickup rupee = model.getCurrentLevel().getRupees().get(0);
        player.setPosition(rupee.getBounds().getX() - 4, rupee.getBounds().getY() - 20);
        model.updateGameplay(0);
        check(rupee.isCollected() && player.getRupees() == 1 && model.getScore() >= 10, "Raccolta rupia per intersezione");
        model.updateGameplay(0);
        check(player.getRupees() == 1, "Rupia raccolta una sola volta");

        model = newModel();
        model.startNewGame(null);
        player = model.getPlayer();
        LevelExit locked = model.getCurrentLevel().getExits().stream().filter(LevelExit::isInitiallyLocked).findFirst().orElseThrow();
        player.setPosition(locked.getBounds().getCenterX() - 12, locked.getBounds().getMaxY() - 20);
        player.setDirection(Direction.UP);
        player.addInventory("key", 1);
        model.interact();
        check("DOOR_PROMPT".equals(model.getStateName()), "Interazione porta chiede conferma");
        model.confirmDoorPrompt();
        check("DOOR_OPENING".equals(model.getStateName()) && !player.getInventory().containsKey("key"), "Conferma consuma una chiave");
        model.updateDoorOpening(420);
        check("PLAYING".equals(model.getStateName()) && model.getLevelManager().getDungeonProgress().isDoorOpen(locked.getDoorStateId()), "Animazione apre la porta");

        model = newModel();
        model.startNewGame(null);
        player = model.getPlayer();
        LevelExit right = model.getCurrentLevel().getExits().stream().filter(e -> e.getDirection() == Direction.RIGHT).findFirst().orElseThrow();
        player.setHealth(3);
        player.grantInvulnerability(1000);
        player.setPosition(right.getBounds().getX() - 4, right.getBounds().getY() - 20);
        model.updateGameplay(0);
        check("level1_r2_c3".equals(model.getLevelManager().getCurrentRoomId()) && player.getHealth() == 3, "Passaggio stanza conserva la salute");
    }

    private static void victoryAndLeaderboard() {
        GameModel model = newModel();
        model.startNewGame(null);
        for (Level room : model.getLevelManager().getDungeonRooms()) {
            for (Enemy enemy : room.getEnemies()) { enemy.setHealth(0); }
        }
        model.update(16);
        check("VICTORY".equals(model.getStateName()) && model.getScore() > 500, "Vittoria globale e bonus");
        check(model.getServices().profiles().getCurrentProfile().getGamesWon() == 1, "Statistiche vittoria");
        Leaderboard board = model.getServices().leaderboard();
        board.addEntry("Altro", 10, 1, false, "mage");
        check(board.topScores(1).get(0).getScore() == model.getScore(), "Stream ordina classifica");
        check(board.getEntries().size() == 2 && board.getEntries().get(1).getAvatar().equals("mage"), "Avatar nei risultati");
    }

    private static void existingSavesCompatibility() throws Exception {
        Path existing = Paths.get("resources", "saves");
        if (!Files.isDirectory(existing)) {
            System.out.println("COMPATIBILITA: nessun salvataggio originale presente.");
            return;
        }
        List<Path> files = new ArrayList<>();
        try (java.util.stream.Stream<Path> paths = Files.list(existing)) {
            paths.filter(p -> p.toString().endsWith(".properties")).sorted().forEach(files::add);
        }
        for (Path file : files) {
            java.util.Properties properties = new java.util.Properties();
            try (java.io.Reader reader = Files.newBufferedReader(file)) {
                properties.load(reader);
            }
            String profileId = properties.getProperty("profile.id");
            RunSave saved = new FileRunSaveRepository(existing).loadActive(profileId).orElseThrow();
            GameModel model = newModel();
            model.getServices().profiles().createProfile(profileId, "link");
            model.startNewGame(null);
            model.addScore(987);
            model.getServices().runSaves().save(saved);
            model.continueSavedGame();
            boolean restored = model.getScore() == saved.getScore()
                    && model.getLevelManager().getCurrentRoomId().equals(saved.getCurrentRoomId());
            check(restored || model.getScore() == 987, "Un vecchio salvataggio non sostituisce parzialmente la sessione");
            System.out.println("COMPATIBILITA: " + file.getFileName() + ": "
                    + (restored ? "RIPRISTINATO" : "INCOMPATIBILE con le mappe attuali, sessione conservata"));
        }
    }

    private static void resourcesAndRendering(String label) throws Exception {
        List<Path> assets = new ArrayList<>();
        try (java.util.stream.Stream<Path> paths = Files.walk(Paths.get("resources"))) {
            paths.filter(Files::isRegularFile).filter(p -> p.toString().endsWith(".png") || p.toString().endsWith(".wav")).forEach(assets::add);
        }
        for (Path asset : assets) {
            if (asset.toString().endsWith(".png")) {
                check(ImageIO.read(asset.toFile()) != null, "PNG decodificabile: " + asset);
            } else {
                try (AudioInputStream audio = AudioSystem.getAudioInputStream(asset.toFile())) {
                    check(audio.getFrameLength() > 0, "WAV decodificabile: " + asset);
                }
            }
        }
        GameModel model = newModel();
        model.startNewGame(null);
        model.getRoomShop().restoreOffers(Arrays.asList("healing", "key", "sword"), Arrays.asList(1, 2, 3), Arrays.asList(false, false, false));
        GamePanel panel = new GamePanel(model);
        panel.setSize(640, 544);
        Path captures = Paths.get("build", "captures", label);
        Files.createDirectories(captures);
        for (String state : Arrays.asList("MENU", "PROFILE", "AVATAR", "RUN_SELECT", "PLAYING", "PAUSED", "GAME_OVER", "LEADERBOARD", "VICTORY")) {
            model.changeState(state);
            BufferedImage image = new BufferedImage(640, 544, BufferedImage.TYPE_INT_ARGB);
            Graphics2D graphics = image.createGraphics();
            panel.paint(graphics);
            graphics.dispose();
            ImageIO.write(image, "png", captures.resolve(state + ".png").toFile());
            check(image.getRGB(0, 0) != 0, "Rendering " + state);
        }
    }
}

