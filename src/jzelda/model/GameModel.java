package jzelda.model;

import java.awt.geom.Rectangle2D;
import java.util.*;
import java.util.stream.Collectors;
import jzelda.controller.commands.InputCommand;
import jzelda.entities.Direction;
import jzelda.entities.Enemy;
import jzelda.entities.Entity;
import jzelda.entities.FireballProjectile;
import jzelda.entities.Player;
import jzelda.entities.Projectile;
import jzelda.items.Item;
import jzelda.levels.DoorVisualState;
import jzelda.levels.ExitType;
import jzelda.levels.FireHazard;
import jzelda.levels.ItemDrop;
import jzelda.levels.Level;
import jzelda.levels.LevelExit;
import jzelda.levels.LevelFactory;
import jzelda.levels.LevelManager;
import jzelda.levels.RupeePickup;
import jzelda.levels.RoomObject;
import jzelda.persistence.Profile;
import jzelda.persistence.RunSave;
import jzelda.persistence.RunSaveException;
import jzelda.shop.RoomShop;
import jzelda.shop.RoomShopOffer;
import jzelda.states.DoorOpeningState;
import jzelda.states.DoorPromptState;
import jzelda.states.GameOverState;
import jzelda.states.AvatarSelectState;
import jzelda.states.GameState;
import jzelda.states.LeaderboardState;
import jzelda.states.MenuState;
import jzelda.states.PausedState;
import jzelda.states.PlayingState;
import jzelda.states.ProfileSelectState;
import jzelda.states.RunSelectState;
import jzelda.states.VictoryState;

/** Modello del gioco: conserva personaggi, stanze, inventario, punteggio e stato della partita. */
public class GameModel extends AbstractObservableModel {
    private final GameServices services;
    private final Map<String, GameState> states = new HashMap<>();
    private LevelManager levelManager;
    private RoomShop roomShop = new RoomShop();
    private final List<VisualEffect> effects = new ArrayList<>();
    private GameState currentState;
    private Player player;
    private int score;
    private long runElapsedMs;
    private int finalTimeBonus;
    private int menuIndex;
    private List<String> menuOptions = new ArrayList<>();
    private final List<RunSave> savedGames = new ArrayList<>();
    private String runAvatar = "link";
    private String message = "";
    private String bottomMessage = "";
    private long bottomMessageMs;
    private boolean exitRequested;
    private boolean minimapVisible;
    private boolean runFinished;
    private boolean exitTransitionLocked;
    private long titleClockMs;
    private long attackFlashMs;
    private long attackAnimationDurationMs;
    private Direction attackDirection = Direction.DOWN;
    private static final long UNARMED_ATTACK_VISUAL_DURATION_MS = 300L;
    private Rectangle2D.Double lastAttackBounds;
    private String pendingDoorRoomId;
    private String pendingDoorExitId;
    private String pendingDoorStateId;
    private String openingDoorRoomId;
    private String openingDoorExitId;
    private String activeShopContact;
    private long doorOpeningElapsedMs;
    private static final long DOOR_OPENING_DURATION_MS = 420L;
    private static final int MAX_TIME_BONUS = 3000;
    private static final int TIME_BONUS_LOSS_PER_SECOND = 5;

    /**
     * Crea il modello e carica il dungeon usando i servizi della services.
     *
     * @param services servizi condivisi già costruiti dal punto di avvio
     */
    public GameModel(GameServices services) {
        this.services = services;
        LevelFactory levelFactory = new LevelFactory(services.resources());
        this.levelManager = new LevelManager(levelFactory);
        this.player = new Player(levelManager.getCurrentLevel().getStartX(), levelManager.getCurrentLevel().getStartY());
        registerStates();
        changeState("MENU");
    }

    private void registerStates() {
        states.put("MENU", new MenuState());
        states.put("PROFILE", new ProfileSelectState());
        states.put("AVATAR", new AvatarSelectState());
        states.put("RUN_SELECT", new RunSelectState());
        states.put("PLAYING", new PlayingState());
        states.put("PAUSED", new PausedState());
        states.put("GAME_OVER", new GameOverState());
        states.put("LEADERBOARD", new LeaderboardState());
        states.put("VICTORY", new VictoryState());
        states.put("DOOR_PROMPT", new DoorPromptState());
        states.put("DOOR_OPENING", new DoorOpeningState());
    }

    /**
     * Aggiorna lo stato attivo e notifica la vista.
     *
     * @param deltaMs tempo trascorso in millisecondi
     */
    public void update(long deltaMs) {
        long safeDeltaMs = Math.max(0, deltaMs);
        titleClockMs += safeDeltaMs;
        if (isRunTimerActive()) {
            runElapsedMs += safeDeltaMs;
        }
        if (currentState != null) {
            currentState.update(this, safeDeltaMs);
        }
        effects.forEach(effect -> effect.update(safeDeltaMs));
        effects.removeIf(effect -> !effect.isAlive());
        attackFlashMs = Math.max(0, attackFlashMs - safeDeltaMs);
        bottomMessageMs = Math.max(0, bottomMessageMs - safeDeltaMs);
        if (bottomMessageMs == 0) {
            bottomMessage = "";
        }
        notifyObservers("TICK", message);
    }

    private boolean isRunTimerActive() {
        if (runFinished) {
            return false;
        }
        String state = getStateName();
        return "PLAYING".equals(state) || "DOOR_PROMPT".equals(state) || "DOOR_OPENING".equals(state);
    }

    /**
     * Delega il comando allo stato attivo.
     *
     * @param command comando da interpretare nello stato corrente
     */
    public void handleCommand(InputCommand command) {
        if (command != null && currentState != null) {
            currentState.handleCommand(this, command);
            notifyObservers("COMMAND", command.getName());
        }
    }

    /**
     * Inverte la visibilità della minimappa completa e notifica l’evento MINIMAP; non mette in pausa la partita.
     */
    public void toggleMinimap() {
        minimapVisible = !minimapVisible;
        notifyObservers("MINIMAP", minimapVisible ? "OPEN" : "CLOSED");
    }

    /**
     * Restituisce true per minimappa completa, false per quella compatta. Non modifica lo stato.
     * @return valore di minimap visible; il tipo e il chiamante ne precisano l’uso. Non modifica lo stato
     */
    public boolean isMinimapVisible() {
        return minimapVisible;
    }

    /**
     * Attiva lo stato richiesto e ne esegue la preparazione.
     *
     * @param key chiave logica del dato richiesto
     * @throws IllegalArgumentException se i dati non rispettano il contratto o l’operazione delegata non riesce
     */
    public void changeState(String key) {
        GameState next = states.get(key);
        if (next == null) {
            throw new IllegalArgumentException("Stato non registrato: " + key);
        }
        currentState = next;
        menuIndex = 0;
        next.enter(this);
        notifyObservers("STATE_CHANGED", next.getName());
    }

    /**
     * Inizia una nuova partita con il profilo selezionato.
     *
     * @param profile profilo cui associare la partita
     */
    public void startNewGame(Profile profile) {
        if (profile != null) {
            services.profiles().selectByNickname(profile.getNickname());
        }
        runAvatar = services.profiles().getCurrentProfile().getAvatar();
        score = 0;
        runElapsedMs = 0L;
        finalTimeBonus = 0;
        runFinished = false;
        minimapVisible = false;
        exitTransitionLocked = false;
        clearPendingDoor();
        openingDoorRoomId = null;
        openingDoorExitId = null;
        activeShopContact = null;
        doorOpeningElapsedMs = 0L;
        bottomMessage = "";
        bottomMessageMs = 0L;
        roomShop.reset();
        effects.clear();
        levelManager.reloadCampaign();
        player = new Player(levelManager.getCurrentLevel().getStartX(), levelManager.getCurrentLevel().getStartY());
        message = "Partita iniziata con " + services.profiles().getCurrentProfile().getNickname();
        changeState("PLAYING");
    }

    /**
     * Crea e seleziona un profilo, poi aggiorna il menu.
     *
     * @param nickname nome del profilo
     */
    public void createProfile(String nickname) {
        services.profiles().createProfile(nickname, "foglia");
        changeState("PROFILE");
    }

    /**
     * Aggiorna nemici, proiettili, oggetti, porte e condizione di vittoria.
     *
     * @param deltaMs tempo trascorso in millisecondi
     */
    public void updateGameplay(long deltaMs) {
        if (!canContinueGameplayUpdate()) {
            return;
        }
        player.updateTimers(deltaMs);
        Level level = levelManager.getCurrentLevel();
        List<Enemy> activeEnemies = level.activeEnemies().collect(Collectors.toList());
        for (Enemy enemy : activeEnemies) {
            enemy.update(this, deltaMs);
            if (!canContinueGameplayUpdate()) {
                return;
            }
        }
        updateProjectiles(level, deltaMs);
        if (!canContinueGameplayUpdate()) {
            return;
        }
        updateFireHazards(level, deltaMs);
        if (!canContinueGameplayUpdate()) {
            return;
        }
        if (checkDungeonVictory()) {
            return;
        }
        collectPickups(level);
        checkRoomShopPurchase(level);
        checkExit(level);
    }

    private boolean canContinueGameplayUpdate() {
        return !runFinished && player != null && player.isAlive() && "PLAYING".equals(getStateName());
    }

    private void updateProjectiles(Level level, long deltaMs) {
        for (Projectile projectile : level.getProjectiles()) {
            projectile.update(deltaMs);

            if (projectile instanceof FireballProjectile) {
                FireballProjectile fireball = (FireballProjectile) projectile;
                if (!fireball.isImpacting() && level.isBlocked(fireball.getBounds())) {
                    fireball.setPosition(fireball.getPreviousX(), fireball.getPreviousY());
                    fireball.startImpact();
                }
                if (!fireball.isImpacting() && fireball.getBounds().intersects(player.getCollisionBounds())) {
                    damagePlayer(fireball.getDamage(), "Palla di fuoco", directionFromProjectileToPlayer(fireball));
                    fireball.startImpact();
                }
                if (fireball.consumeIgnitionRequest()) {
                    igniteFireballTile(level, fireball);
                }
                continue;
            }

            if (level.isBlocked(projectile.getBounds())) {
                projectile.setAlive(false);
            }
            if (projectile.isAlive() && projectile.getBounds().intersects(player.getCollisionBounds())) {
                projectile.setAlive(false);
                damagePlayer(projectile.getDamage(), "Proiettile nemico", directionFromProjectileToPlayer(projectile));
            }
        }
        level.removeInactiveProjectiles();
    }

    private void igniteFireballTile(Level level, FireballProjectile fireball) {
        int column = GameConfig.toTileColumn(fireball.getBounds().getCenterX());
        int row = GameConfig.toTileRow(fireball.getBounds().getCenterY());
        if (row < 0 || row >= GameConfig.MAP_ROWS || column < 0 || column >= GameConfig.MAP_COLUMNS) {
            return;
        }
        Rectangle2D.Double tileBounds = new Rectangle2D.Double(GameConfig.toPlayX(column), GameConfig.toPlayY(row),
                GameConfig.TILE_SIZE, GameConfig.TILE_SIZE);
        if (!level.isBlocked(tileBounds)) {
            level.igniteTile(row, column);
        }
    }

    private void updateFireHazards(Level level, long deltaMs) {
        for (FireHazard hazard : level.getFireHazards()) {
            hazard.update(deltaMs);
            if (hazard.isAlive() && hazard.getBounds().intersects(player.getCollisionBounds())) {
                damagePlayer(1, "Fiamme magiche");
            }
        }
        level.removeInactiveFireHazards();
    }

    private void collectPickups(Level level) {
        Rectangle2D.Double playerBody = player.getCollisionBounds();
        List<RupeePickup> rupees = level.activeRupees().filter(rupee -> rupee.getBounds().intersects(playerBody))
                .collect(Collectors.toList());
        for (RupeePickup rupee : rupees) {
            rupee.collect();
            player.addRupees(rupee.getValue());
            addScore(rupee.getValue() * 10);
            addEffect("+" + rupee.getValue() + " moneta", rupee.getX(), rupee.getY());
            services.audio().playEffect("rupee.wav");
        }
        List<ItemDrop> drops = level.activeItemDrops().filter(drop -> drop.getBounds().intersects(playerBody))
                .collect(Collectors.toList());
        for (ItemDrop drop : drops) {
            drop.collect();
            Item item = drop.getItem();
            item.apply(this);
            addScore(50);
            addEffect(item.getName(), drop.getX(), drop.getY());
        }
    }

    /** Prova un solo acquisto quando il giocatore entra in contatto con l'offerta. */
    private void checkRoomShopPurchase(Level level) {
        List<RoomObject> shopSlots = level.getRoomObjects(RoomObject.Type.SHOP_PRICE_SLOT);
        List<RoomShopOffer> offers = roomShop.getOffers();
        Rectangle2D.Double playerBounds = player.getCollisionBounds();
        String roomId = levelManager.getCurrentRoomId();
        int offerCount = Math.min(shopSlots.size(), offers.size());

        for (int index = 0; index < offerCount; index++) {
            RoomShopOffer offer = offers.get(index);
            if (offer.isPurchased() || !playerBounds.intersects(shopSlots.get(index).getShopItemBounds())) {
                continue;
            }
            String contact = (roomId == null ? "room" : roomId) + "#" + index;
            if (contact.equals(activeShopContact)) {
                return;
            }
            activeShopContact = contact;
            RoomShop.PurchaseResult result = roomShop.purchase(this, index);
            if (result == RoomShop.PurchaseResult.PURCHASED) {
                message = "Acquistato: " + offer.getItem().getName() + ".";
                services.audio().playEffect("purchase.wav");
            } else if (result == RoomShop.PurchaseResult.INSUFFICIENT_FUNDS) {
                showBottomMessage("Monete non sufficienti", 2_000L);
                services.audio().playEffect("menu.wav");
            }
            return;
        }
        activeShopContact = null;
    }

    private void checkExit(Level level) {
        Rectangle2D.Double playerBounds = player.getCollisionBounds();

        if (exitTransitionLocked) {
            if (!isPlayerOverAnyExit(level, playerBounds)) {
                exitTransitionLocked = false;
                message = "";
            }
            return;
        }

        level.getExits().stream().filter(this::isExitOpen).filter(exit -> playerBounds.intersects(exit.getBounds())).filter(this::canUseExit).findFirst()
                .ifPresent(this::transitionThroughExit);
    }

    private boolean isExitOpen(LevelExit exit) {
        return !exit.isInitiallyLocked() || levelManager.getDungeonProgress().isDoorOpen(exit.getDoorStateId());
    }

    private boolean isPlayerOverAnyExit(Level level, Rectangle2D.Double playerBounds) {
        for (LevelExit exit : level.getExits()) {
            if (playerBounds.intersects(exit.getBounds())) {
                return true;
            }
        }
        return false;
    }

    private boolean canUseExit(LevelExit exit) {
        Level level = levelManager.getCurrentLevel();
        if (exit.isRequiresEnemiesDefeated() && level.activeEnemies().anyMatch(Enemy::isAlive)) {
            message = "Sconfiggi prima tutti i nemici: " + level.countActiveEnemies() + " rimasti.";
            return false;
        }
        if (exit.isRequiresKey() && !exit.isInitiallyLocked()
            && player.getInventory().getOrDefault("key", 0) <= 0) {
            message = "Serve una chiave antica per aprire l'uscita.";
            return false;
        }
        return true;
    }

    private void transitionThroughExit(LevelExit exit) {
        Level level = levelManager.getCurrentLevel();
        if (exit.isRequiresKey() && !exit.isInitiallyLocked() && !player.consumeInventory("key", 1)) {
            message = "Serve una chiave antica per aprire l'uscita.";
            return;
        }

        String targetRoomId = resolveTargetRoomId(exit);
        if (targetRoomId == null) {
            return;
        }
        Level targetLevel = levelManager.getLevelById(targetRoomId);
        if (targetLevel == null) {
            throw new IllegalStateException(
                    "Exit '" + exit.getId() + "' non ha targetRoom valido: " + targetRoomId);
        }

        LevelExit targetExit = resolveTargetExit(exit, targetLevel);
        if (targetExit == null) {
            return;
        }

        if (!applyRoomTransitionIfAny(exit, targetRoomId)) {
            return;
        }
        levelManager.synchronizeRoomConnection(levelManager.getCurrentRoomId(), level, exit,
            targetRoomId, targetLevel, targetExit);
        if (!levelManager.setCurrentRoom(targetRoomId)) {
            message = "Transizione bloccata: impossibile attivare la stanza target '" + targetRoomId + "'.";
            return;
        }

        placePlayerFromTargetExit(targetLevel, targetExit);
        changeState("PLAYING");
        exitTransitionLocked = true;
    }

    private String resolveTargetRoomId(LevelExit exit) {
        if (exit.getTargetLevelId() != null) {
            return exit.getTargetLevelId();
        }

        if (levelManager.getCurrentDungeonLayout() == null) {
            message = "Transizione verso stanza implicita non disponibile: dungeon layout assente.";
            return null;
        }

        Optional<String> adjacent = levelManager.resolveAdjacentRoom(exit.getDirection());
        if (adjacent.isEmpty()) {
            message = "Nessuna stanza raggiungibile in direzione " + exit.getDirection() + ".";
            return null;
        }
        return adjacent.get();
    }

    private LevelExit resolveTargetExit(LevelExit sourceExit, Level targetLevel) {
        if (sourceExit.getTargetExitId() != null) {
            return targetLevel.findExitById(sourceExit.getTargetExitId())
                    .orElseThrow(() -> new IllegalStateException(
                            "Exit di destinazione '" + sourceExit.getTargetExitId() + "' non trovata in " + targetLevel.getLevelId()));
        }

        if (sourceExit.getType() != ExitType.ROOM) {
            message = "Transizione non valida: targetExit mancante.";
            return null;
        }

        Direction expectedDirection = sourceExit.getDirection().opposite();
        List<LevelExit> candidates = targetLevel.getExits().stream().filter(exit -> exit.getDirection() == expectedDirection)
                .collect(Collectors.toList());
        if (candidates.isEmpty()) {
            message = "Transizione bloccata: nessuna exit target con direzione " + expectedDirection + " in "
                    + targetLevel.getLevelId();
            return null;
        }
        if (candidates.size() > 1) {
            message = "Transizione ambigua: più exit di destinazione con direzione " + expectedDirection + " in "
                    + targetLevel.getLevelId();
            return null;
        }
        return candidates.get(0);
    }

    private boolean applyRoomTransitionIfAny(LevelExit sourceExit, String targetRoomId) {
        if (sourceExit.getType() != ExitType.ROOM) {
            return true;
        }
        if (sourceExit.getTargetLevelId() != null) {
            return true;
        }
        if (levelManager.getCurrentDungeonLayout() == null) {
            return true;
        }

        Optional<String> adjacent = levelManager.resolveAdjacentRoom(sourceExit.getDirection());
        if (adjacent.isEmpty() || !targetRoomId.equals(adjacent.get())) {
            message = "Transizione geometrica incoerente con la topologia del dungeon.";
            return false;
        }
        return true;
    }

    private void placePlayerFromTargetExit(Level targetLevel, LevelExit targetExit) {
        double spawnX = targetExit.getBounds().x;
        double spawnY = targetExit.getBounds().y;
        switch (targetExit.getDirection()) {
        case UP:
            spawnX = targetExit.getBounds().x + (targetExit.getBounds().width - player.getWidth()) / 2.0;
            spawnY = targetExit.getBounds().getMaxY();
            break;
        case DOWN:
            spawnX = targetExit.getBounds().x + (targetExit.getBounds().width - player.getWidth()) / 2.0;
            spawnY = targetExit.getBounds().y - player.getHeight();
            break;
        case LEFT:
            spawnX = targetExit.getBounds().getMaxX();
            spawnY = targetExit.getBounds().y + (GameConfig.TILE_SIZE - player.getHeight()) / 2.0;
            break;
        case RIGHT:
            spawnX = targetExit.getBounds().x - player.getWidth();
            spawnY = targetExit.getBounds().y + (GameConfig.TILE_SIZE - player.getHeight()) / 2.0;
            break;
        default:
            break;
        }
        player.setPosition(spawnX, spawnY);
    }

    /**
     * Muove il giocatore rispettando le collisioni della stanza.
     *
     * @param direction direzione cardinale dell’operazione
     */
    public void movePlayer(Direction direction) {
        if (direction == null || direction == Direction.NONE || !"PLAYING".equals(getStateName())) {
            return;
        }
        player.setDirection(direction);
        double dx = direction.dx() * player.getSpeed();
        double dy = direction.dy() * player.getSpeed();
        moveEntityWithCollision(player, dx, dy);
    }

    /**
     * Prova a muovere il nemico e restituisce true se almeno uno spostamento riesce.
     *
     * @param enemy nemico da aggiornare o controllare
     * @param dx spostamento orizzontale
     * @param dy spostamento verticale
     * @return prova a muovere il nemico e restituisce true se almeno uno spostamento riesce
     */
    public boolean moveEnemyWithCollision(Enemy enemy, double dx, double dy) {
        return moveEntityWithCollision(enemy, dx, dy);
    }

    private boolean moveEntityWithCollision(Entity entity, double dx, double dy) {
        Level level = levelManager.getCurrentLevel();
        boolean moved = false;

        // Prova lo spostamento orizzontale.
        Rectangle2D.Double horizontal = entity.getCollisionBounds(entity.getX() + dx, entity.getY());
        boolean horizontalBlocked = level.isBlocked(horizontal);
        // Evita la sovrapposizione fra il giocatore e i nemici vivi.
        if (!horizontalBlocked) {
            if (entity instanceof jzelda.entities.Player) {
                for (Enemy e : level.activeEnemies().filter(Enemy::blocksMovement).collect(Collectors.toList())) {
                    if (horizontal.intersects(e.getCollisionBounds())) {
                        horizontalBlocked = true;
                        break;
                    }
                }
            } else if (entity instanceof Enemy) {
                Player p = player;
                if (p != null && p.isAlive() && horizontal.intersects(p.getCollisionBounds())) {
                    horizontalBlocked = true;
                }
            }
        }
        if (!horizontalBlocked) {
            entity.translate(dx, 0);
            moved = Math.abs(dx) > 0.001;
        }

        // Prova lo spostamento verticale.
        Rectangle2D.Double vertical = entity.getCollisionBounds(entity.getX(), entity.getY() + dy);
        boolean verticalBlocked = level.isBlocked(vertical);
        if (!verticalBlocked) {
            if (entity instanceof jzelda.entities.Player) {
                for (Enemy e : level.activeEnemies().filter(Enemy::blocksMovement).collect(Collectors.toList())) {
                    if (vertical.intersects(e.getCollisionBounds())) {
                        verticalBlocked = true;
                        break;
                    }
                }
            } else if (entity instanceof Enemy) {
                Player p = player;
                if (p != null && p.isAlive() && vertical.intersects(p.getCollisionBounds())) {
                    verticalBlocked = true;
                }
            }
        }
        if (!verticalBlocked) {
            entity.translate(0, dy);
            moved = moved || Math.abs(dy) > 0.001;
        }

        return moved;
    }

    /**
     * Aggiunge un proiettile alla stanza corrente.
     *
     * @param projectile proiettile da creare o esaminare
     */
    public void spawnProjectile(Projectile projectile) {
        levelManager.getCurrentLevel().addProjectile(projectile);
    }

    /**
     * Esegue un colpo disarmato o un attacco con spada, in base all'equipaggiamento.
     */
    public void attack() {
        if (!canContinueGameplayUpdate() || !player.canAttack() || isAttackFlashVisible()) {
            return;
        }
        player.resetAttackCooldown();
        attackDirection = player.getDirection();
        lastAttackBounds = player.getAttackBounds();
        attackAnimationDurationMs = player.hasSwordEquipped() ? 260L : UNARMED_ATTACK_VISUAL_DURATION_MS;
        attackFlashMs = attackAnimationDurationMs;
        services.audio().playEffect("attack.wav");

        int attackDamage = player.getAttackDamage();
        List<Enemy> hitEnemies = levelManager.getCurrentLevel().activeEnemies().filter(Enemy::isTargetable)
                .filter(enemy -> enemy.getBounds().intersects(lastAttackBounds)).collect(Collectors.toList());
        boolean hitAny = hitEnemies.stream().anyMatch(Enemy::isAlive);
        for (Enemy enemy : hitEnemies) {
            enemy.damage(attackDamage);
            addEffect(player.hasSwordEquipped() ? "slash" : "hit", enemy.getX(), enemy.getY());
            if (!enemy.isAlive()) {
                addScore(100);
                player.addRupees(1);
                addEffect("+1 moneta", enemy.getX(), enemy.getY() - 12);
            }
        }
        if (hitAny) {
            services.audio().playEffect("hit.wav");
        }
        checkDungeonVictory();
    }

    /** Assegna la vittoria soltanto quando sono sconfitti tutti i nemici, anche nelle stanze mai visitate. */
    private boolean checkDungeonVictory() {
        if (!canContinueGameplayUpdate() || !levelManager.areAllDungeonEnemiesDefeated()) {
            return false;
        }
        levelManager.markDungeonCompleted();
        finalTimeBonus = calculateTimeBonus();
        addScore(500 + finalTimeBonus);
        addEffect("WIN", player.getX(), player.getY() - 20);
        finishRun(true);
        changeState("VICTORY");
        return true;
    }

    private int calculateTimeBonus() {
        long elapsedSeconds = (runElapsedMs + 999L) / 1000L;
        long bonus = MAX_TIME_BONUS - elapsedSeconds * TIME_BONUS_LOSS_PER_SECOND;
        return (int) Math.max(0L, bonus);
    }

    /**
     * Applica danno e gestisce la perdita di una vita quando la salute arriva a zero.
     *
     * @param amount quantità da applicare
     * @param reason messaggio che descrive la causa del danno
     */
    public void damagePlayer(int amount, String reason) {
        damagePlayer(amount, reason, null);
    }

    /**
     * Applica il danno oppure consuma una parata frontale dello scudo.
     *
     * @param amount quantità da applicare
     * @param reason messaggio che descrive la causa del danno
     * @param sourceDirection lato da cui arriva il danno; null per danno senza direzione
     */
    public void damagePlayer(int amount, String reason, Direction sourceDirection) {
        if (player.isInvulnerable() || runFinished) {
            return;
        }
        if (player.parryHit(sourceDirection)) {
            player.grantInvulnerability(900);
            addEffect("parata", player.getX(), player.getY());
            message = "Colpo parato.";
            return;
        }
        int realDamage = amount;
        player.damage(realDamage);
        player.grantInvulnerability(900);
        addEffect("-" + realDamage, player.getX(), player.getY());
        services.audio().playEffect("hit.wav");
        message = reason;
        if (player.getHealth() <= 0) {
            handlePlayerDeath();
        }
    }

    /**
     * Restituisce la direzione del nemico rispetto al giocatore.
     *
     * @param source entità o immagine sorgente del calcolo
     * @return la direzione del nemico rispetto al giocatore
     */
    public Direction directionFromPlayerTo(Entity source) {
        double dx = source.getBounds().getCenterX() - player.getBounds().getCenterX();
        double dy = source.getBounds().getCenterY() - player.getBounds().getCenterY();
        return Math.abs(dx) > Math.abs(dy) ? (dx < 0 ? Direction.LEFT : Direction.RIGHT)
                : (dy < 0 ? Direction.UP : Direction.DOWN);
    }

    private Direction directionFromProjectileToPlayer(Projectile projectile) {
        double dx = projectile.getVelocityX();
        double dy = projectile.getVelocityY();
        Direction travel = Math.abs(dx) > Math.abs(dy) ? (dx < 0 ? Direction.LEFT : Direction.RIGHT)
                : (dy < 0 ? Direction.UP : Direction.DOWN);
        return travel.opposite();
    }

    private void handlePlayerDeath() {
        services.audio().playEffect("gameover.wav");
        player.loseLife();
        if (player.getLives() == 0) {
            finishRun(false);
        }
        changeState("GAME_OVER");
    }

    /**
     * Riprende dalla stanza corrente senza ripristinare i nemici già sconfitti.
     */
    public void continueRun() {
        if (!"GAME_OVER".equals(getStateName()) || runFinished || player.getLives() <= 0) {
            return;
        }
        levelManager.getCurrentLevel().clearTransientCombatObjects();
        placePlayerAtLevelStart();
        player.grantInvulnerability(2000);
        attackFlashMs = 0;
        activeShopContact = null;
        changeState("PLAYING");
        message = "Vite rimaste: " + player.getLives() + ". Riprendi dalla stanza corrente.";
    }

    /**
     * Sceglie l'avatar alla creazione della partita, senza passare dal caricamento.
     *
     * @param index posizione dell’elemento nell’elenco
     */
    public void selectAvatar(int index) {
        Profile profile = services.profiles().getCurrentProfile();
        String[] avatars = {"link", "merchant", "mage"};
        if (index < 0 || index >= avatars.length || profile == null) {
            return;
        }
        profile.setAvatar(avatars[index]);
        try {
            services.profiles().save();
            startNewGame(profile);
        } catch (IllegalStateException ex) {
            message = "Impossibile salvare l'avatar: " + ex.getMessage();
        }
    }

    /**
     * Apre la pausa senza scrivere su disco.
     */
    public void pause() {
        if ("PAUSED".equals(getStateName())) {
            resumePausedGame();
            return;
        }
        if (!("PLAYING".equals(getStateName()) || "DOOR_PROMPT".equals(getStateName())
                || "DOOR_OPENING".equals(getStateName()))) {
            return;
        }
        if ("DOOR_PROMPT".equals(getStateName())) {
            clearPendingDoor();
        } else if ("DOOR_OPENING".equals(getStateName())) {
            finishDoorOpening();
        }
        changeState("PAUSED");
    }

    /**
     * Il salvataggio è un'azione esplicita del menu di pausa.
     */
    public void saveGame() {
        if (!"PAUSED".equals(getStateName()) || runFinished || !player.isAlive()) {
            return;
        }
        try {
            services.runSaves().save(createRunSave());
            for (Level room : levelManager.getDungeonRooms()) {
                room.clearTransientCombatObjects();
            }
            message = "Partita salvata.";
        } catch (RunSaveException ex) {
            message = ex.getMessage();
        }
    }

    /**
     * Riprende la stessa sessione conservata in memoria.
     */
    public void resumePausedGame() {
        if ("PAUSED".equals(getStateName())) {
            changeState("PLAYING");
        }
    }

    /**
     * Legge i salvataggi una sola volta quando si apre Continua, non durante il disegno.
     */
    public void refreshSavedGames() {
        savedGames.clear();
        message = "Seleziona la partita da continuare.";
        for (Profile profile : services.profiles().getProfiles()) {
            try {
                services.runSaves().loadActive(profile.getNickname()).ifPresent(savedGames::add);
            } catch (RunSaveException ex) {
                message = "Alcuni salvataggi non sono leggibili.";
            }
        }
        setMenuOptions(savedGames.stream().map(RunSave::getProfileId).collect(Collectors.toList()));
    }

    /**
     * Restituisce snapshot leggibili mostrati nel menu Continua. Non modifica lo stato.
     * @return valore di saved games; il tipo e il chiamante ne precisano l’uso. Non modifica lo stato
     */
    public List<RunSave> getSavedGames() {
        return Collections.unmodifiableList(savedGames);
    }

    /**
     * I vecchi salvataggi senza avatar usano quello già associato al profilo.
     *
     * @param save snapshot stabile della partita
     * @return i vecchi salvataggi senza avatar usano quello già associato al profilo
     */
    public String getSavedGameAvatar(RunSave save) {
        return save.getAvatar().isBlank()
                ? services.profiles().findByNickname(save.getProfileId()).map(Profile::getAvatar).orElse("link")
                : save.getAvatar();
    }

    /**
     * Restituisce avatar fissato per la partita, indipendente da modifiche future del profilo. Non modifica lo stato.
     * @return valore di run avatar; il tipo e il chiamante ne precisano l’uso. Non modifica lo stato
     */
    public String getRunAvatar() {
        return runAvatar;
    }

    /**
     * Seleziona il profilo associato alla riga di Continua e tenta il caricamento. Se il caricamento fallisce, ripristina il profilo precedentemente selezionato.
     */
    public void continueSelectedSavedGame() {
        if (menuIndex < 0 || menuIndex >= savedGames.size()) {
            return;
        }
        Profile previous = services.profiles().getCurrentProfile();
        services.profiles().selectByNickname(savedGames.get(menuIndex).getProfileId());
        continueSavedGame();
        if (!"PLAYING".equals(getStateName()) && previous != null) {
            services.profiles().selectByNickname(previous.getNickname());
        }
    }

    /**
     * Valida il salvataggio prima di sostituire la sessione corrente.
     */
    public void continueSavedGame() {
        Profile profile = services.profiles().getCurrentProfile();
        if (profile == null) {
            message = "Seleziona prima un profilo.";
            return;
        }
        try {
            Optional<RunSave> loaded = services.runSaves().loadActive(profile.getNickname());
            if (loaded.isEmpty()) {
                message = "Nessun salvataggio attivo per " + profile.getNickname() + ".";
                return;
            }
            restoreRunAfterValidation(loaded.get(), profile);
        } catch (RunSaveException | IllegalArgumentException ex) {
            message = "Salvataggio non valido: la sessione corrente non è stata sostituita.";
            showBottomMessage(ex.getMessage(), 8_000L);
            System.err.println(ex.getMessage());
        }
    }

    private RunSave createRunSave() {
        Profile profile = services.profiles().getCurrentProfile();
        if (profile == null || levelManager.getCurrentRoomId() == null) {
            throw new RunSaveException("Profilo o stanza corrente non disponibili");
        }
        RunSave.PlayerData playerData = new RunSave.PlayerData(player.getX(), player.getY(), player.getHealth(),
                player.getMaxHealth(), player.getLives(), player.getRupees(), player.getDirection().name(),
                player.hasSwordEquipped(), player.getShieldBlocksRemaining(), player.getSpeedBoostMs(),
                player.getInvulnerableMs(), player.getAttackCooldownMs(), player.getFrameClockMs(),
                player.getInventory());

        Map<String, RunSave.RoomData> rooms = new LinkedHashMap<>();
        List<String> roomIds = new ArrayList<>(levelManager.getDeclaredRooms());
        Collections.sort(roomIds);
        for (String roomId : roomIds) {
            Level room = levelManager.getLevelById(roomId);
            List<RunSave.EnemyData> enemies = new ArrayList<>();
            for (Enemy enemy : room.getEnemies()) {
                enemies.add(new RunSave.EnemyData(enemy.getClass().getSimpleName(), enemy.getX(), enemy.getY(),
                        enemy.getHealth(), enemy.getDirection().name()));
            }
            List<Boolean> items = room.getItemDrops().stream().map(ItemDrop::isCollected)
                    .collect(Collectors.toList());
            List<Boolean> rupees = room.getRupees().stream().map(RupeePickup::isCollected)
                    .collect(Collectors.toList());
            rooms.put(roomId, new RunSave.RoomData(room.isCompleted(), enemies, items, rupees));
        }

        List<RunSave.OfferData> offers = new ArrayList<>();
        for (RoomShopOffer offer : roomShop.getOffers()) {
            offers.add(new RunSave.OfferData(offer.getItem().getId(), offer.getPrice(), offer.isPurchased()));
        }
        return new RunSave(profile.getNickname(), levelManager.getCurrentRoomId(), score, runElapsedMs, minimapVisible, playerData, rooms,
                levelManager.getDungeonProgress().getOpenedDoorIds(), getVisitedRooms(),
                offers, runAvatar);
    }

    private void restoreRunAfterValidation(RunSave save, Profile profile) {
        if (!profile.getNickname().equalsIgnoreCase(save.getProfileId())) {
            throw new IllegalArgumentException("Salvataggio concluso o associato a un altro profilo");
        }
        LevelManager restoredManager = new LevelManager(new LevelFactory(services.resources()));
        if (!restoredManager.getDeclaredRooms().equals(save.getRooms().keySet())) {
            throw new IllegalArgumentException("Elenco stanze del salvataggio non coerente con il dungeon");
        }
        restoredManager.restoreDungeonProgress(save.getOpenedDoorIds(), save.getVisitedRooms(),
                save.getCurrentRoomId());
        for (Map.Entry<String, RunSave.RoomData> entry : save.getRooms().entrySet()) {
            restoreRoom(restoredManager.getLevelById(entry.getKey()), entry.getKey(), entry.getValue());
        }

        RunSave.PlayerData savedPlayer = save.getPlayer();
        Direction restoredDirection;
        try {
            restoredDirection = Direction.valueOf(savedPlayer.getDirection());
        } catch (IllegalArgumentException ex) {
            throw new IllegalArgumentException("Direzione player non valida", ex);
        }
        Player restoredPlayer = new Player(savedPlayer.getX(), savedPlayer.getY());
        restoredPlayer.restorePersistentState(savedPlayer.getHealth(), savedPlayer.getMaxHealth(),
                savedPlayer.getLives(), savedPlayer.getRupees(), restoredDirection, savedPlayer.isSwordEquipped(),
                savedPlayer.getShieldBlocksRemaining(), savedPlayer.getSpeedBoostMs(), savedPlayer.getInvulnerableMs(),
                savedPlayer.getAttackCooldownMs(), savedPlayer.getFrameClockMs(), savedPlayer.getInventory());
        if (!restoredPlayer.isAlive() || restoredPlayer.getLives() <= 0
                || !GameConfig.isInsideRoom(restoredPlayer.getCollisionBounds())
                || restoredManager.getCurrentLevel().isBlocked(restoredPlayer.getCollisionBounds())) {
            throw new IllegalArgumentException("Posizione o stato vitale del player non valido");
        }

        RoomShop restoredRoomShop = new RoomShop();
        List<String> offerIds = new ArrayList<>();
        List<Integer> offerPrices = new ArrayList<>();
        List<Boolean> offerPurchases = new ArrayList<>();
        for (RunSave.OfferData offer : save.getRoomShopOffers()) {
            offerIds.add(offer.getItemId());
            offerPrices.add(offer.getPrice());
            offerPurchases.add(offer.isPurchased());
        }
        restoredRoomShop.restoreOffers(offerIds, offerPrices, offerPurchases);

        levelManager = restoredManager;
        runAvatar = getSavedGameAvatar(save);
        player = restoredPlayer;
        roomShop = restoredRoomShop;
        score = save.getScore();
        runElapsedMs = save.getElapsedMs();
        finalTimeBonus = 0;
        minimapVisible = save.isMinimapVisible();
        runFinished = false;
        exitTransitionLocked = false;
        clearPendingDoor();
        openingDoorRoomId = null;
        openingDoorExitId = null;
        doorOpeningElapsedMs = 0L;
        activeShopContact = null;
        effects.clear();
        bottomMessage = "";
        bottomMessageMs = 0L;
        changeState("PLAYING");
        message = "Partita ripristinata per " + profile.getNickname() + ".";
    }

    private void restoreRoom(Level room, String roomId, RunSave.RoomData savedRoom) {
        if (room == null || savedRoom == null || room.getEnemies().size() != savedRoom.getEnemies().size()
                || room.getItemDrops().size() != savedRoom.getCollectedItems().size()
                || room.getRupees().size() != savedRoom.getCollectedRupees().size()) {
            throw new IllegalArgumentException("Struttura room non coerente: " + roomId);
        }
        for (int index = 0; index < room.getEnemies().size(); index++) {
            Enemy enemy = room.getEnemies().get(index);
            RunSave.EnemyData savedEnemy = savedRoom.getEnemies().get(index);
            if (!enemy.getClass().getSimpleName().equals(savedEnemy.getType())) {
                throw new IllegalArgumentException("Tipo nemico non coerente in " + roomId + "#" + index);
            }
            Direction direction;
            try {
                direction = Direction.valueOf(savedEnemy.getDirection());
            } catch (IllegalArgumentException ex) {
                throw new IllegalArgumentException("Direzione nemico non valida in " + roomId, ex);
            }
            enemy.restorePersistentState(savedEnemy.getX(), savedEnemy.getY(), savedEnemy.getHealth(), direction);
            if (!GameConfig.isInsideRoom(enemy.getCollisionBounds())) {
                throw new IllegalArgumentException("Nemico fuori stanza in " + roomId + "#" + index);
            }
        }
        for (int index = 0; index < room.getItemDrops().size(); index++) {
            if (savedRoom.getCollectedItems().get(index)) {
                room.getItemDrops().get(index).collect();
            }
        }
        for (int index = 0; index < room.getRupees().size(); index++) {
            if (savedRoom.getCollectedRupees().get(index)) {
                room.getRupees().get(index).collect();
            }
        }
        room.restoreCompleted(savedRoom.isCompleted());
        room.clearTransientCombatObjects();
    }

    /**
     * Interagisce con una porta chiusa davanti al giocatore.
     */
    public void interact() {
        if ("PLAYING".equals(getStateName())) {
            Rectangle2D.Double interactionBounds = player.getInteractionBounds();
            Level level = levelManager.getCurrentLevel();
            for (LevelExit exit : level.getExits()) {
                if (exit.isInitiallyLocked() && !isExitOpen(exit)
                        && exit.getDirection() == player.getDirection()
                        && interactionBounds.intersects(exit.getBounds())) {
                    if (player.getInventory().getOrDefault("key", 0) <= 0) {
                        message = "La porta è chiusa. Torna con una chiave.";
                    } else {
                        pendingDoorRoomId = levelManager.getCurrentRoomId();
                        pendingDoorExitId = exit.getId();
                        pendingDoorStateId = exit.getDoorStateId();
                        changeState("DOOR_PROMPT");
                    }
                    return;
                }
            }
        }
    }

    /**
     * Conferma l'uso della chiave per la porta selezionata.
     */
    public void confirmDoorPrompt() {
        if (!"DOOR_PROMPT".equals(getStateName()) || menuIndex != 0) {
            clearPendingDoor();
            changeState("PLAYING");
            return;
        }
        Level level = levelManager.getCurrentLevel();
        LevelExit exit = level.findExitById(pendingDoorExitId).orElse(null);
        if (exit == null || !exit.isInitiallyLocked() || isExitOpen(exit)
                || !pendingDoorStateId.equals(exit.getDoorStateId())
                || player.getInventory().getOrDefault("key", 0) <= 0) {
            clearPendingDoor();
            changeState("PLAYING");
            return;
        }
        player.consumeInventory("key", 1);
        openingDoorRoomId = pendingDoorRoomId;
        openingDoorExitId = pendingDoorExitId;
        doorOpeningElapsedMs = 0L;
        clearPendingDoor();
        changeState("DOOR_OPENING");
    }

    /**
     * Aggiorna l'animazione di apertura della porta.
     *
     * @param deltaMs tempo trascorso in millisecondi
     */
    public void updateDoorOpening(long deltaMs) {
        doorOpeningElapsedMs += Math.max(0L, deltaMs);
        if (doorOpeningElapsedMs >= DOOR_OPENING_DURATION_MS) {
            finishDoorOpening();
        }
    }

    /** Completa l'apertura già pagata prima di entrare in pausa. */
    private void finishDoorOpening() {
        Level currentLevel = levelManager.getCurrentLevel();
        LevelExit openingExit = currentLevel.findExitById(openingDoorExitId).orElse(null);
        String targetRoomId = openingExit == null ? null : resolveTargetRoomId(openingExit);
        if (openingExit == null || targetRoomId == null) {
            throw new IllegalStateException("Porta in apertura non più risolvibile");
        }
        Level targetLevel = levelManager.getLevelById(targetRoomId);
        LevelExit targetExit = targetLevel == null ? null : resolveTargetExit(openingExit, targetLevel);
        if (targetLevel == null || targetExit == null) {
            throw new IllegalStateException("Destinazione della porta in apertura non valida");
        }
        levelManager.synchronizeRoomConnection(openingDoorRoomId, currentLevel, openingExit,
                targetRoomId, targetLevel, targetExit);
        currentLevel.applyDungeonProgress(levelManager.getDungeonProgress());
        openingDoorRoomId = null;
        openingDoorExitId = null;
        doorOpeningElapsedMs = 0L;
        changeState("PLAYING");
    }


    /**
     * Restituisce nome dello sprite della stanza corrente.
     * @return nome dello sprite della stanza corrente
     */
    public String getCurrentRoomSpriteName() {
        return getRoomSpriteName(levelManager.getCurrentRoomId());
    }

    /**
     * Restituisce nome dello sprite runtime della stanza indicata.
     *
     * @param roomId identificativo della stanza
     * @return nome dello sprite runtime della stanza indicata
     */
    public String getRoomSpriteName(String roomId) {
        return levelManager.getDungeonProgress().getRoomSpriteState(roomId);
    }

    /**
     * Restituisce copia non modificabile delle stanze visitate.
     * @return copia non modificabile delle stanze visitate
     */
    public Set<String> getVisitedRooms() {
        return levelManager.getDungeonProgress().getVisitedRooms();
    }

    /**
     * Restituisce stanze visitate e vicine collegate da uscite ROOM.
     * @return stanze visitate e vicine collegate da uscite ROOM
     */
    public Set<String> getRevealedRooms() {
        return levelManager.getRevealedRooms();
    }

    private void clearPendingDoor() {
        pendingDoorRoomId = null;
        pendingDoorExitId = null;
        pendingDoorStateId = null;
    }

    /**
     * Registra una sola volta il risultato finale, poi aggiorna profilo e classifica.
     *
     * @param victory true per vittoria, false per sconfitta
     */
    public void finishRun(boolean victory) {
        if (runFinished) {
            return;
        }
        Profile profile = services.profiles().getCurrentProfile();
        try {
            services.runSaves().delete(profile.getNickname());
        } catch (RuntimeException ex) {
            runFinished = true;
            showBottomMessage("Risultato non registrato: impossibile invalidare il salvataggio della run", 8_000L);
            System.err.println(ex.getMessage());
            services.audio().playEffect(victory ? "victory.wav" : "gameover.wav");
            return;
        }
        runFinished = true;
        profile.recordResult(victory, score);
        List<String> persistenceErrors = new ArrayList<>();
        try {
            services.profiles().save();
        } catch (IllegalStateException ex) {
            persistenceErrors.add("profilo");
            System.err.println(ex.getMessage());
        }
        try {
            services.leaderboard().addEntry(profile.getNickname(), score, levelManager.getVisitedRoomsCount(), victory,
                    runAvatar);
        } catch (IllegalStateException ex) {
            persistenceErrors.add("classifica");
            System.err.println(ex.getMessage());
        }
        if (!persistenceErrors.isEmpty()) {
            showBottomMessage("Salvataggio non riuscito: " + String.join(" e ", persistenceErrors), 8_000L);
        }
        services.audio().playEffect(victory ? "victory.wav" : "gameover.wav");
    }

    /**
     * Aggiunge punti al punteggio.
     *
     * @param amount quantità da applicare
     */
    public void addScore(int amount) {
        score += Math.max(0, amount);
    }

    /**
     * Imposta le opzioni del menu corrente.
     *
     * @param options voci del menu corrente
     */
    public void setMenuOptions(List<String> options) {
        menuOptions = new ArrayList<>(options == null ? Collections.emptyList() : options);
        if (menuIndex >= menuOptions.size()) {
            menuIndex = 0;
        }
    }

    /**
     * Sposta la selezione del menu.
     *
     * @param delta numero di posizioni di cui spostare la selezione
     */
    public void navigateMenu(int delta) {
        if (menuOptions.isEmpty()) {
            menuIndex = 0;
            return;
        }
        menuIndex = (menuIndex + delta) % menuOptions.size();
        if (menuIndex < 0) {
            menuIndex += menuOptions.size();
        }
    }

    /**
     * Torna al menu se lo stato corrente non prevede un'altra gestione.
     */
    public void goBack() {
        changeState("MENU");
    }

    /**
     * Aggiunge un effetto visivo temporaneo nella posizione indicata.
     *
     * @param text testo da conservare o rappresentare
     * @param x coordinata orizzontale in pixel del mondo
     * @param y coordinata verticale in pixel del mondo
     */
    public void addEffect(String text, double x, double y) {
        effects.add(new VisualEffect(text, x, y, 900));
    }

    /**
     * Aggiorna il contatore usato dalle animazioni dei menu.
     *
     * @param deltaMs tempo trascorso in millisecondi
     */
    public void tickTitleAnimation(long deltaMs) {
        titleClockMs += Math.max(0, deltaMs);
    }

    /**
     * Richiede al controller di chiudere la finestra.
     */
    public void requestExit() {
        exitRequested = true;
    }

    private void placePlayerAtLevelStart() {
        Level level = levelManager.getCurrentLevel();
        player.setPosition(level.getStartX(), level.getStartY());
        if (!isSafeRespawn(level)) {
            boolean found = false;
            for (int row = 0; row < GameConfig.MAP_ROWS && !found; row++) {
                for (int column = 0; column < GameConfig.MAP_COLUMNS; column++) {
                    if (level.getTile(column, row) != jzelda.levels.TileType.FLOOR) {
                        continue;
                    }
                    player.setPosition(GameConfig.toPlayX(column) + 4, GameConfig.toPlayY(row) + 4);
                    if (isSafeRespawn(level)) {
                        found = true;
                        break;
                    }
                }
            }
            if (!found) {
                throw new IllegalStateException("Nessuna posizione libera per riprendere la partita");
            }
        }
        exitTransitionLocked = true;
        player.restoreFullHealth();
    }

    /** Evita che il continua collochi il giocatore in un muro o dentro un nemico. */
    private boolean isSafeRespawn(Level level) {
        Rectangle2D.Double bounds = player.getCollisionBounds();
        return !level.isBlocked(bounds) && level.activeEnemies()
                .noneMatch(enemy -> enemy.blocksMovement() && enemy.getCollisionBounds().intersects(bounds));
    }

    /**
     * Restituisce services dei servizi.
     * @return services dei servizi
     */
    public GameServices getServices() {
        return services;
    }

    /**
     * Restituisce giocatore corrente.
     * @return giocatore corrente
     */
    public Player getPlayer() {
        return player;
    }

    /**
     * Restituisce gestore del dungeon.
     * @return gestore del dungeon
     */
    public LevelManager getLevelManager() {
        return levelManager;
    }

    /**
     * Restituisce stanza corrente.
     * @return stanza corrente
     */
    public Level getCurrentLevel() {
        return levelManager.getCurrentLevel();
    }

    /**
     * Restituisce offerte del negozio fisico conservate nella partita.
     * @return offerte del negozio fisico conservate nella partita
     */
    public RoomShop getRoomShop() {
        return roomShop;
    }

    /**
     * Mostra un messaggio temporaneo sul bordo inferiore della stanza.
     *
     * @param text testo da conservare o rappresentare
     * @param durationMs durata in millisecondi
     */
    public void showBottomMessage(String text, long durationMs) {
        bottomMessage = text == null ? "" : text;
        bottomMessageMs = Math.max(0L, durationMs);
    }

    /**
     * Restituisce messaggio inferiore attivo, oppure una stringa vuota.
     * @return messaggio inferiore attivo, oppure una stringa vuota
     */
    public String getBottomMessage() {
        return bottomMessage;
    }

    /**
     * Restituisce punteggio corrente.
     * @return punteggio corrente
     */
    public int getScore() {
        return score;
    }

    /**
     * Restituisce durata della partita in millisecondi, esclusi menu e pausa.
     * @return durata della partita in millisecondi, esclusi menu e pausa
     */
    public long getRunElapsedMs() {
        return runElapsedMs;
    }

    /**
     * Restituisce bonus tempo assegnato alla vittoria.
     * @return bonus tempo assegnato alla vittoria
     */
    public int getFinalTimeBonus() {
        return finalTimeBonus;
    }

    /**
     * Restituisce indice dell'opzione selezionata.
     * @return indice dell'opzione selezionata
     */
    public int getMenuIndex() {
        return menuIndex;
    }

    /**
     * Restituisce opzioni del menu.
     * @return opzioni del menu
     */
    public List<String> getMenuOptions() {
        return new ArrayList<>(menuOptions);
    }

    /**
     * Restituisce messaggio corrente dell'HUD.
     * @return messaggio corrente dell'HUD
     */
    public String getMessage() {
        return message;
    }

    /**
     * Imposta il messaggio da mostrare.
     *
     * @param message messaggio associato all’operazione
     */
    public void setMessage(String message) {
        this.message = message == null ? "" : message;
    }

    /**
     * Restituisce nome dello stato corrente.
     * @return nome dello stato corrente
     */
    public String getStateName() {
        return currentState == null ? "NONE" : currentState.getName();
    }

    /**
     * Restituisce effetti visivi ancora attivi.
     * @return effetti visivi ancora attivi
     */
    public List<VisualEffect> getEffects() {
        return new ArrayList<>(effects);
    }

    /**
     * Restituisce tempo usato dalle animazioni dell'interfaccia.
     * @return tempo usato dalle animazioni dell'interfaccia
     */
    public long getTitleClockMs() {
        return titleClockMs;
    }

    /**
     * Restituisce true durante l'animazione di apertura di una porta.
     * @return true durante l'animazione di apertura di una porta
     */
    public boolean isDoorOpening() {
        return "DOOR_OPENING".equals(getStateName());
    }


    /**
     * Divide i 420 millisecondi di apertura in tre fotogrammi e limita il risultato a 0, 1 o 2 per selezionare lo sprite corretto.
     * @return divide i 420 millisecondi di apertura in tre fotogrammi e limita il risultato a 0, 1 o 2 per selezionare lo sprite corretto
     */
    public int getDoorOpeningFrame() {
        return (int) Math.min(2L, doorOpeningElapsedMs / 140L);
    }

    /**
     * Restituisce lo stato visivo della porta considerando i progressi condivisi.
     *
     * @param exit uscita della stanza da esaminare
     * @return lo stato visivo della porta considerando i progressi condivisi
     */
    public DoorVisualState getDoorVisualState(LevelExit exit) {
        if (exit == null || !exit.isInitiallyLocked()) {
            return DoorVisualState.OPEN;
        }
        if (isDoorOpening() && exit.getId().equals(openingDoorExitId)
                && levelManager.getCurrentRoomId().equals(openingDoorRoomId)) {
            return DoorVisualState.OPENING;
        }
        return levelManager.getDungeonProgress().isDoorOpen(exit.getDoorStateId())
                ? DoorVisualState.OPEN : DoorVisualState.CLOSED;
    }

    
    /**
     * Restituisce millisecondi trascorsi dall'inizio dell'attacco.
     * @return millisecondi trascorsi dall'inizio dell'attacco
     */
    public long getAttackAnimationElapsedMs() {
        if (!isAttackFlashVisible()) {
            return 0L;
        }
        return Math.max(0L, attackAnimationDurationMs - attackFlashMs);
    }

    /**
     * Restituisce durata visiva dell'attacco corrente.
     * @return durata visiva dell'attacco corrente
     */
    public long getAttackAnimationDurationMs() {
        return attackAnimationDurationMs;
    }

    /**
     * Restituisce direzione fissata all'inizio dell'attacco.
     * @return direzione fissata all'inizio dell'attacco
     */
    public Direction getAttackDirection() {
        return attackDirection;
    }

    /**
     * Restituisce true durante l'animazione dell'attacco.
     * @return true durante l'animazione dell'attacco
     */
    public boolean isAttackFlashVisible() {
        return attackFlashMs > 0 && lastAttackBounds != null;
    }

    /**
     * Restituisce true se è stata richiesta la chiusura della finestra.
     * @return true se è stata richiesta la chiusura della finestra
     */
    public boolean isExitRequested() {
        return exitRequested;
    }
}
