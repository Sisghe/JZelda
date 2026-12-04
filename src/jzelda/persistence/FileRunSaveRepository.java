package jzelda.persistence;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.util.*;
import java.util.stream.Stream;

/** Salva una partita per profilo in un semplice file properties UTF-8. */
public final class FileRunSaveRepository implements RunSaveRepository {
    private static final int MAX_SAVES = 10;
    private static final int MAX_COLLECTION_SIZE = 10_000;
    private final Path directory;

    /**
     * Prepara l’istanza con i valori iniziali definiti nei campi.
     */
    public FileRunSaveRepository() {
        this(Paths.get("resources", "saves"));
    }

    /**
     * Costruisce FileRunSaveRepository con i dati ricevuti e inizializza i campi.
     *
     * @param directory cartella dei salvataggi
     */
    public FileRunSaveRepository(Path directory) {
        this.directory = Objects.requireNonNull(directory);
    }

    /**
     * Legge il file properties del profilo, decodifica e controlla l’identità del proprietario. Restituisce Optional vuoto se il file manca; un file presente ma non valido produce RunSaveException.
     *
     * @param profileId nickname che identifica il profilo
     * @return legge il file properties del profilo, decodifica e controlla l’identità del proprietario. Restituisce Optional vuoto se il file manca; un file presente ma non valido produce RunSaveException
     * @throws RunSaveException se i dati non rispettano il contratto o l’operazione delegata non riesce
     */
    @Override
    public Optional<RunSave> loadActive(String profileId) {
        Path file = savePath(profileId);
        if (!Files.exists(file)) {
            return Optional.empty();
        }
        try (Reader reader = Files.newBufferedReader(file, StandardCharsets.UTF_8)) {
            Properties properties = new Properties();
            properties.load(reader);
            RunSave save = decode(properties);
            if (!save.getProfileId().equalsIgnoreCase(profileId.trim())) {
                throw new RunSaveException("Il salvataggio appartiene a un altro profilo");
            }
            return Optional.of(save);
        } catch (IOException | IllegalArgumentException ex) {
            throw new RunSaveException("Salvataggio non valido per " + profileId, ex);
        }
    }

    /**
     * Conta i salvataggi per rispettare il limite di dieci, scrive un file temporaneo completo e poi sostituisce quello del profilo. La sovrascrittura non usa un posto aggiuntivo; il finally tenta di rimuovere il temporaneo.
     *
     * @param save snapshot stabile della partita
     * @throws RunSaveException se i dati non rispettano il contratto o l’operazione delegata non riesce
     */
    @Override
    public void save(RunSave save) {
        Objects.requireNonNull(save);
        Path target = savePath(save.getProfileId());
        Path temporary = null;
        try {
            Files.createDirectories(directory);
            // La sovrascrittura non occupa un posto aggiuntivo.
            try (Stream<Path> files = Files.list(directory)) {
                long count = files.filter(Files::isRegularFile)
                        .filter(file -> file.toString().endsWith(".properties")).count();
                if (!Files.exists(target) && count >= MAX_SAVES) {
                    throw new RunSaveException("Limite raggiunto: già presenti 10 salvataggi.");
                }
            }
            // Prima completa la scrittura, poi sostituisce il file precedente.
            temporary = Files.createTempFile(directory, "partita-", ".tmp");
            try (Writer writer = Files.newBufferedWriter(temporary, StandardCharsets.UTF_8)) {
                encode(save).store(writer, "Partita JZelda");
            }
            Files.move(temporary, target, StandardCopyOption.REPLACE_EXISTING);
        } catch (IOException ex) {
            throw new RunSaveException("Impossibile salvare la partita: " + ex.getMessage(), ex);
        } finally {
            if (temporary != null) {
                try {
                    Files.deleteIfExists(temporary);
                } catch (IOException ex) {
                    System.err.println("File temporaneo non rimosso: " + temporary);
                }
            }
        }
    }

    /**
     * Elimina il salvataggio del profilo se presente, segnalando un errore di I/O con RunSaveException.
     *
     * @param profileId nickname che identifica il profilo
     * @throws RunSaveException se i dati non rispettano il contratto o l’operazione delegata non riesce
     */
    @Override
    public void delete(String profileId) {
        try {
            Files.deleteIfExists(savePath(profileId));
        } catch (IOException ex) {
            throw new RunSaveException("Impossibile eliminare il salvataggio di " + profileId, ex);
        }
    }

    private Path savePath(String profileId) {
        // La codifica esadecimale è reversibile e impedisce caratteri di percorso.
        byte[] bytes = requireText(profileId, "profile.id").toLowerCase(Locale.ROOT)
                .getBytes(StandardCharsets.UTF_8);
        StringBuilder name = new StringBuilder("profilo-");
        for (byte value : bytes) {
            name.append(Character.forDigit((value & 255) / 16, 16));
            name.append(Character.forDigit(value & 15, 16));
        }
        return directory.resolve(name + ".properties");
    }

    private Properties encode(RunSave save) {
        Properties p = new Properties();
        p.setProperty("profile.id", save.getProfileId());
        p.setProperty("profile.avatar", save.getAvatar());
        p.setProperty("current.room", save.getCurrentRoomId());
        p.setProperty("score", Integer.toString(save.getScore()));
        p.setProperty("elapsed.ms", Long.toString(save.getElapsedMs()));
        p.setProperty("minimap.visible", Boolean.toString(save.isMinimapVisible()));
        writePlayer(p, save.getPlayer());
        writeStrings(p, "doors", save.getOpenedDoorIds());
        writeStrings(p, "visited", save.getVisitedRooms());

        p.setProperty("rooms.count", Integer.toString(save.getRooms().size()));
        int roomIndex = 0;
        for (Map.Entry<String, RunSave.RoomData> entry : save.getRooms().entrySet()) {
            String prefix = "rooms." + roomIndex + ".";
            RunSave.RoomData room = entry.getValue();
            p.setProperty(prefix + "id", entry.getKey());
            p.setProperty(prefix + "completed", Boolean.toString(room.isCompleted()));
            p.setProperty(prefix + "enemies.count", Integer.toString(room.getEnemies().size()));
            for (int i = 0; i < room.getEnemies().size(); i++) {
                RunSave.EnemyData enemy = room.getEnemies().get(i);
                String enemyPrefix = prefix + "enemies." + i + ".";
                p.setProperty(enemyPrefix + "type", enemy.getType());
                p.setProperty(enemyPrefix + "x", Double.toString(enemy.getX()));
                p.setProperty(enemyPrefix + "y", Double.toString(enemy.getY()));
                p.setProperty(enemyPrefix + "health", Integer.toString(enemy.getHealth()));
                p.setProperty(enemyPrefix + "direction", enemy.getDirection());
            }
            writeBooleans(p, prefix + "items", room.getCollectedItems());
            writeBooleans(p, prefix + "rupees", room.getCollectedRupees());
            roomIndex++;
        }

        p.setProperty("offers.count", Integer.toString(save.getRoomShopOffers().size()));
        for (int i = 0; i < save.getRoomShopOffers().size(); i++) {
            RunSave.OfferData offer = save.getRoomShopOffers().get(i);
            String prefix = "offers." + i + ".";
            p.setProperty(prefix + "item", offer.getItemId());
            p.setProperty(prefix + "price", Integer.toString(offer.getPrice()));
            p.setProperty(prefix + "purchased", Boolean.toString(offer.isPurchased()));
        }
        return p;
    }

    private void writePlayer(Properties p, RunSave.PlayerData player) {
        p.setProperty("player.x", Double.toString(player.getX()));
        p.setProperty("player.y", Double.toString(player.getY()));
        p.setProperty("player.health", Integer.toString(player.getHealth()));
        p.setProperty("player.maxHealth", Integer.toString(player.getMaxHealth()));
        p.setProperty("player.lives", Integer.toString(player.getLives()));
        p.setProperty("player.rupees", Integer.toString(player.getRupees()));
        p.setProperty("player.direction", player.getDirection());
        p.setProperty("player.sword", Boolean.toString(player.isSwordEquipped()));
        p.setProperty("player.shieldBlocks", Integer.toString(player.getShieldBlocksRemaining()));
        p.setProperty("player.speedBoostMs", Long.toString(player.getSpeedBoostMs()));
        p.setProperty("player.invulnerableMs", Long.toString(player.getInvulnerableMs()));
        p.setProperty("player.attackCooldownMs", Long.toString(player.getAttackCooldownMs()));
        p.setProperty("player.frameClockMs", Long.toString(player.getFrameClockMs()));
        p.setProperty("inventory.count", Integer.toString(player.getInventory().size()));
        int index = 0;
        for (Map.Entry<String, Integer> entry : player.getInventory().entrySet()) {
            p.setProperty("inventory." + index + ".id", entry.getKey());
            p.setProperty("inventory." + index + ".amount", Integer.toString(entry.getValue()));
            index++;
        }
    }

    private void writeStrings(Properties p, String prefix, Set<String> values) {
        p.setProperty(prefix + ".count", Integer.toString(values.size()));
        int index = 0;
        for (String value : values) {
            p.setProperty(prefix + "." + index, value);
            index++;
        }
    }

    private void writeBooleans(Properties p, String prefix, List<Boolean> values) {
        p.setProperty(prefix + ".count", Integer.toString(values.size()));
        for (int i = 0; i < values.size(); i++) {
            p.setProperty(prefix + "." + i, Boolean.toString(Boolean.TRUE.equals(values.get(i))));
        }
    }

    private RunSave decode(Properties p) {
        if ("FINISHED".equals(p.getProperty("status"))) {
            throw new RunSaveException("La partita salvata è già conclusa");
        }
        RunSave.PlayerData player = readPlayer(p);
        Map<String, RunSave.RoomData> rooms = new LinkedHashMap<>();
        int roomCount = count(p, "rooms.count");
        for (int roomIndex = 0; roomIndex < roomCount; roomIndex++) {
            String prefix = "rooms." + roomIndex + ".";
            String roomId = required(p, prefix + "id");
            List<RunSave.EnemyData> enemies = new ArrayList<>();
            int enemyCount = count(p, prefix + "enemies.count");
            for (int i = 0; i < enemyCount; i++) {
                String enemyPrefix = prefix + "enemies." + i + ".";
                String enemyType = required(p, enemyPrefix + "type");
                // Riconosce l'identificativo del Reaper anche nei salvataggi già presenti.
                if ("PatrolEnemy".equals(enemyType)) {
                    enemyType = "ReaperEnemy";
                }
                enemies.add(new RunSave.EnemyData(enemyType,
                        decimal(p, enemyPrefix + "x"), decimal(p, enemyPrefix + "y"),
                        integer(p, enemyPrefix + "health"), required(p, enemyPrefix + "direction")));
            }
            RunSave.RoomData previous = rooms.put(roomId, new RunSave.RoomData(bool(p, prefix + "completed"),
                    enemies, readBooleans(p, prefix + "items"), readBooleans(p, prefix + "rupees")));
            if (previous != null) {
                throw new RunSaveException("Room duplicata nel salvataggio: " + roomId);
            }
        }
        List<RunSave.OfferData> offers = new ArrayList<>();
        int offerCount = count(p, "offers.count");
        for (int i = 0; i < offerCount; i++) {
            String prefix = "offers." + i + ".";
            offers.add(new RunSave.OfferData(required(p, prefix + "item"), integer(p, prefix + "price"),
                    bool(p, prefix + "purchased")));
        }
        return new RunSave(required(p, "profile.id"), required(p, "current.room"), integer(p, "score"),
                longValue(p, "elapsed.ms"), bool(p, "minimap.visible"), player, rooms,
                readStrings(p, "doors"), readStrings(p, "visited"), offers,
                p.getProperty("profile.avatar", ""));
    }

    private RunSave.PlayerData readPlayer(Properties p) {
        Map<String, Integer> inventory = new LinkedHashMap<>();
        int inventoryCount = count(p, "inventory.count");
        for (int i = 0; i < inventoryCount; i++) {
            String id = required(p, "inventory." + i + ".id");
            int amount = integer(p, "inventory." + i + ".amount");
            if (amount <= 0 || inventory.put(id, amount) != null) {
                throw new RunSaveException("Inventario non valido nel salvataggio");
            }
        }
        return new RunSave.PlayerData(decimal(p, "player.x"), decimal(p, "player.y"),
                integer(p, "player.health"), integer(p, "player.maxHealth"), integer(p, "player.lives"),
                integer(p, "player.rupees"), required(p, "player.direction"), bool(p, "player.sword"),
                integer(p, "player.shieldBlocks"), longValue(p, "player.speedBoostMs"),
                longValue(p, "player.invulnerableMs"), longValue(p, "player.attackCooldownMs"),
                longValue(p, "player.frameClockMs"), inventory);
    }

    private Set<String> readStrings(Properties p, String prefix) {
        Set<String> values = new LinkedHashSet<>();
        int count = count(p, prefix + ".count");
        for (int i = 0; i < count; i++) {
            if (!values.add(required(p, prefix + "." + i))) {
                throw new RunSaveException("Valore duplicato in " + prefix);
            }
        }
        return values;
    }

    private List<Boolean> readBooleans(Properties p, String prefix) {
        List<Boolean> values = new ArrayList<>();
        int count = count(p, prefix + ".count");
        for (int i = 0; i < count; i++) {
            values.add(bool(p, prefix + "." + i));
        }
        return values;
    }

    private String required(Properties p, String key) {
        return requireText(p.getProperty(key), key);
    }

    private String requireText(String value, String key) {
        if (value == null || value.trim().isEmpty()) {
            throw new RunSaveException("Campo mancante nel salvataggio: " + key);
        }
        return value.trim();
    }

    private int count(Properties p, String key) {
        int value = integer(p, key);
        if (value < 0 || value > MAX_COLLECTION_SIZE) {
            throw new RunSaveException("Dimensione non valida per " + key + ": " + value);
        }
        return value;
    }

    private int integer(Properties p, String key) {
        try {
            return Integer.parseInt(required(p, key));
        } catch (NumberFormatException ex) {
            throw new RunSaveException("Intero non valido per " + key, ex);
        }
    }

    private long longValue(Properties p, String key) {
        try {
            return Long.parseLong(required(p, key));
        } catch (NumberFormatException ex) {
            throw new RunSaveException("Long non valido per " + key, ex);
        }
    }

    private double decimal(Properties p, String key) {
        try {
            double value = Double.parseDouble(required(p, key));
            if (!Double.isFinite(value)) {
                throw new NumberFormatException("non finite");
            }
            return value;
        } catch (NumberFormatException ex) {
            throw new RunSaveException("Numero non valido per " + key, ex);
        }
    }

    private boolean bool(Properties p, String key) {
        String value = required(p, key);
        if (!"true".equalsIgnoreCase(value) && !"false".equalsIgnoreCase(value)) {
            throw new RunSaveException("Boolean non valido per " + key);
        }
        return Boolean.parseBoolean(value);
    }
}
