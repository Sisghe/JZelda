package jzelda.levels;

import java.util.*;
import jzelda.entities.Direction;
import jzelda.resources.ResourceManager;

/** Gestisce le nove stanze e i progressi dell'unico dungeon del gioco. */
public class LevelManager {
    private static final int REQUIRED_GRID_ROWS = 3;
    private static final int REQUIRED_GRID_COLUMNS = 4;
    private final LevelFactory levelFactory;
    private final ResourceManager resources;
    private final Map<String, Level> roomCache = new HashMap<>();
    private final DungeonProgress dungeonProgress = new DungeonProgress();
    private DungeonLayout currentDungeonLayout;
    private String currentRoomId;

    /**
     * Costruisce LevelManager con i dati ricevuti e inizializza i campi.
     *
     * @param levelFactory factory che costruisce le stanze dalle mappe
     */
    public LevelManager(LevelFactory levelFactory) {
        this.levelFactory = levelFactory;
        this.resources = levelFactory.getResources();
        reloadCampaign();
    }

    /**
     * Ricrea le stanze soltanto quando inizia una nuova partita.
     */
    public final void reloadCampaign() {
        roomCache.clear();
        dungeonProgress.reset();
        currentDungeonLayout = loadDungeonLayout();
        new DungeonValidator(resources, levelFactory).validate(currentDungeonLayout);
        for (String roomId : currentDungeonLayout.declaredRooms()) {
            roomCache.put(roomId, levelFactory.createLevel(roomId));
        }
        currentDungeonLayout.reset();
        currentRoomId = currentDungeonLayout.getCurrentRoomId();
        dungeonProgress.visitRoom(currentRoomId);
    }

    /**
     * Normalizza l’identificativo, recupera la stanza già caricata e le applica i progressi condivisi delle porte. Non ricrea nemici o pickup.
     *
     * @param roomId identificativo della stanza
     * @return normalizza l’identificativo, recupera la stanza già caricata e le applica i progressi condivisi delle porte. Non ricrea nemici o pickup
     */
    public Level getLevelById(String roomId) {
        if (roomId == null) {
            return null;
        }
        Level room = roomCache.get(roomId.trim().toLowerCase(Locale.ROOT));
        return applyDungeonProgress(room);
    }

    /**
     * Restituisce la stanza associata all’identificativo corrente, aggiornandone le aperture condivise.
     * @return la stanza associata all’identificativo corrente, aggiornandone le aperture condivise
     */
    public Level getCurrentLevel() {
        return getLevelById(currentRoomId);
    }

    /**
     * Restituisce topologia del dungeon caricato. Non modifica lo stato.
     * @return valore di current dungeon layout; il tipo e il chiamante ne precisano l’uso. Non modifica lo stato
     */
    public DungeonLayout getCurrentDungeonLayout() {
        return currentDungeonLayout;
    }

    /**
     * Restituisce progressi condivisi delle porte del dungeon.
     * @return progressi condivisi delle porte del dungeon
     */
    public DungeonProgress getDungeonProgress() {
        return dungeonProgress;
    }

    /**
     * Sincronizza i due lati della porta e aggiorna anche le stanze già caricate.
     *
     * @param sourceRoomId identificativo della stanza di partenza
     * @param sourceLevel stanza da cui si parte
     * @param sourceExit uscita attraverso cui si parte
     * @param targetRoomId identificativo della stanza di arrivo risolto
     * @param targetLevel stanza di destinazione già caricata
     * @param targetExit uscita della stanza di arrivo
     */
    public void synchronizeRoomConnection(String sourceRoomId, Level sourceLevel, LevelExit sourceExit,
            String targetRoomId, Level targetLevel, LevelExit targetExit) {
        if (sourceRoomId == null || targetRoomId == null || sourceExit == null || targetExit == null
                || sourceExit.getType() != ExitType.ROOM || targetExit.getType() != ExitType.ROOM) {
            return;
        }
        String doorStateId = sourceExit.getDoorStateId();
        if (doorStateId != null && !doorStateId.trim().isEmpty()) {
            dungeonProgress.openDoor(doorStateId);
            dungeonProgress.openDoorForRooms(sourceRoomId, sourceExit.getDirection(), targetRoomId,
                    targetExit.getDirection());
        }
        applyDungeonProgress(sourceLevel);
        applyDungeonProgress(targetLevel);
        Level cachedSource = roomCache.get(sourceRoomId.trim().toLowerCase(Locale.ROOT));
        Level cachedTarget = roomCache.get(targetRoomId.trim().toLowerCase(Locale.ROOT));
        applyDungeonProgress(cachedSource);
        applyDungeonProgress(cachedTarget);
    }

    /**
     * Restituisce valore di visited rooms count; il tipo e il chiamante ne precisano l’uso. Non modifica lo stato.
     * @return valore di visited rooms count; il tipo e il chiamante ne precisano l’uso. Non modifica lo stato
     */
    public int getVisitedRoomsCount() {
        return dungeonProgress.getVisitedRooms().size();
    }

    /**
     * Restituisce identificativo della stanza attiva. Non modifica lo stato.
     * @return valore di current room id; il tipo e il chiamante ne precisano l’uso. Non modifica lo stato
     */
    public String getCurrentRoomId() {
        return currentRoomId;
    }

    /**
     * Cerca le coordinate della stanza nella topologia; restituisce un Optional vuoto quando il dungeon non è disponibile o la stanza non esiste.
     *
     * @param roomId identificativo della stanza
     * @return cerca le coordinate della stanza nella topologia; restituisce un Optional vuoto quando il dungeon non è disponibile o la stanza non esiste
     */
    public Optional<RoomPosition> findRoomPosition(String roomId) {
        return currentDungeonLayout == null ? Optional.empty() : currentDungeonLayout.findRoom(roomId);
    }

    /**
     * Restituisce gli identificativi dichiarati dalla griglia oppure un insieme vuoto se non è stato caricato un dungeon.
     * @return gli identificativi dichiarati dalla griglia oppure un insieme vuoto se non è stato caricato un dungeon
     */
    public Set<String> getDeclaredRooms() {
        return currentDungeonLayout == null ? Collections.emptySet() : currentDungeonLayout.declaredRooms();
    }

    /**
     * Restituisce una copia non modificabile delle istanze persistenti delle stanze.
     * @return una copia non modificabile delle istanze persistenti delle stanze
     * @throws IllegalStateException se i dati non rispettano il contratto o l’operazione delegata non riesce
     */
    public List<Level> getDungeonRooms() {
        List<String> roomIds = new ArrayList<>(currentDungeonLayout.declaredRooms());
        Collections.sort(roomIds);
        List<Level> rooms = new ArrayList<>();
        for (String roomId : roomIds) {
            Level room = roomCache.get(roomId);
            if (room == null) {
                throw new IllegalStateException("Room dichiarata ma non precaricata: " + roomId);
            }
            rooms.add(room);
        }
        return Collections.unmodifiableList(rooms);
    }

    /**
     * Restituisce numero totale di nemici configurati, vivi o sconfitti.
     * @return numero totale di nemici configurati, vivi o sconfitti
     */
    public int countDungeonEnemies() {
        int total = 0;
        for (Level room : getDungeonRooms()) {
            total += room.getEnemies().size();
        }
        return total;
    }

    /**
     * Restituisce nemici ancora vivi nell'intero dungeon.
     * @return nemici ancora vivi nell'intero dungeon
     */
    public long countActiveDungeonEnemies() {
        long total = 0L;
        for (Level room : getDungeonRooms()) {
            total += room.countActiveEnemies();
        }
        return total;
    }

    /**
     * La vittoria richiede almeno un nemico configurato e la sconfitta di tutti i nemici.
     * @return la vittoria richiede almeno un nemico configurato e la sconfitta di tutti i nemici
     */
    public boolean areAllDungeonEnemiesDefeated() {
        return countDungeonEnemies() > 0 && countActiveDungeonEnemies() == 0L;
    }

    /**
     * Segna tutte le stanze come completate dopo la vittoria globale.
     */
    public void markDungeonCompleted() {
        for (Level room : getDungeonRooms()) {
            room.markCompleted();
        }
    }

    /**
     * Ricava i vicini dalle vere uscite ROOM: usa il target esplicito oppure l’adiacenza geometrica. Non considera automaticamente collegate due celle confinanti.
     *
     * @param roomId identificativo della stanza
     * @return ricava i vicini dalle vere uscite ROOM: usa il target esplicito oppure l’adiacenza geometrica. Non considera automaticamente collegate due celle confinanti
     */
    public Set<String> getRoomNeighbors(String roomId) {
        if (currentDungeonLayout == null || roomId == null) {
            return Collections.emptySet();
        }
        RoomPosition position = currentDungeonLayout.findRoom(roomId).orElse(null);
        if (position == null) {
            return Collections.emptySet();
        }
        Set<String> neighbors = new HashSet<>();
        Level level = getLevelById(roomId);
        if (level == null) {
            return neighbors;
        }
        for (LevelExit exit : level.getExits()) {
            if (exit.getType() != ExitType.ROOM) {
                continue;
            }
            String explicitTarget = exit.getTargetLevelId();
            if (explicitTarget != null && !explicitTarget.trim().isEmpty()) {
                String normalizedTarget = explicitTarget.trim().toLowerCase(Locale.ROOT);
                if (currentDungeonLayout.findRoom(normalizedTarget).isPresent()) {
                    neighbors.add(normalizedTarget);
                }
                continue;
            }
            currentDungeonLayout.getAdjacentRoom(position.row(), position.column(), exit.getDirection())
                    .ifPresent(neighbors::add);
        }
        return neighbors;
    }

    /**
     * Calcola le stanze rivelate: visitate più vicine collegate da vere uscite ROOM.
     * @return calcola le stanze rivelate: visitate più vicine collegate da vere uscite ROOM
     */
    public Set<String> getRevealedRooms() {
        Set<String> revealed = new HashSet<>(dungeonProgress.getVisitedRooms());
        for (String visitedRoom : dungeonProgress.getVisitedRooms()) {
            revealed.addAll(getRoomNeighbors(visitedRoom));
        }
        return Collections.unmodifiableSet(revealed);
    }

    /**
     * Chiede alla topologia la stanza adiacente alla posizione corrente nella direzione richiesta, senza spostare il giocatore.
     *
     * @param direction direzione cardinale dell’operazione
     * @return chiede alla topologia la stanza adiacente alla posizione corrente nella direzione richiesta, senza spostare il giocatore
     */
    public Optional<String> resolveAdjacentRoom(Direction direction) {
        if (currentDungeonLayout == null) {
            return Optional.empty();
        }
        return currentDungeonLayout.getAdjacentRoom(direction);
    }

    /**
     * Normalizza l’identificativo e, se la topologia accetta lo spostamento, aggiorna la stanza corrente e la segna come visitata.
     *
     * @param roomId identificativo della stanza
     * @return normalizza l’identificativo e, se la topologia accetta lo spostamento, aggiorna la stanza corrente e la segna come visitata
     */
    public boolean setCurrentRoom(String roomId) {
        if (currentDungeonLayout == null || roomId == null) {
            return false;
        }
        String normalized = roomId.trim().toLowerCase(Locale.ROOT);
        if (currentDungeonLayout.moveTo(normalized)) {
            currentRoomId = normalized;
            dungeonProgress.visitRoom(currentRoomId);
            return true;
        }
        return false;
    }

    /**
     * Valida i progressi salvati, ricostruisce gli sprite e seleziona la stanza corrente.
     *
     * @param openedDoors identificativi delle porte aperte da ripristinare
     * @param visitedRooms identificativi delle stanze visitate
     * @param restoredCurrentRoomId identificativo della stanza attiva, da ripristinare dal salvataggio
     * @throws IllegalArgumentException se i dati non rispettano il contratto o l’operazione delegata non riesce
     */
    public void restoreDungeonProgress(Set<String> openedDoors, Set<String> visitedRooms,
            String restoredCurrentRoomId) {
        if (currentDungeonLayout == null || restoredCurrentRoomId == null) {
            throw new IllegalArgumentException("Dungeon o current room mancanti nel salvataggio");
        }
        Set<String> declared = currentDungeonLayout.declaredRooms();
        String current = restoredCurrentRoomId.trim().toLowerCase(Locale.ROOT);
        if (!declared.contains(current) || !declared.containsAll(visitedRooms)) {
            throw new IllegalArgumentException("Il salvataggio contiene room non dichiarate");
        }
        Set<String> configuredDoorIds = new HashSet<>();
        for (Level room : getDungeonRooms()) {
            for (LevelExit exit : room.getExits()) {
                if (exit.getDoorStateId() != null && !exit.getDoorStateId().trim().isEmpty()) {
                    configuredDoorIds.add(exit.getDoorStateId());
                }
            }
        }
        if (!configuredDoorIds.containsAll(openedDoors)) {
            throw new IllegalArgumentException("Il salvataggio contiene porte sconosciute");
        }
        dungeonProgress.restore(openedDoors, visitedRooms);
        for (Map.Entry<String, Level> entry : roomCache.entrySet()) {
            for (LevelExit exit : entry.getValue().getExits()) {
                if (exit.isInitiallyLocked() && dungeonProgress.isDoorOpen(exit.getDoorStateId())) {
                    dungeonProgress.openRoomDoor(entry.getKey(), exit.getDirection());
                }
            }
        }
        for (Level room : getDungeonRooms()) {
            room.applyDungeonProgress(dungeonProgress);
        }
        if (!setCurrentRoom(current)) {
            throw new IllegalArgumentException("Current room non ripristinabile: " + current);
        }
    }

    private DungeonLayout loadDungeonLayout() {
        int levelId = 1;
        Properties properties = resources.loadDungeonProperties();
        if (properties.isEmpty()) {
            throw new IllegalStateException("Configurazione del dungeon level1 mancante");
        }
        int rows = parseRequiredInt(properties, "grid.rows", "level" + levelId);
        int cols = parseRequiredInt(properties, "grid.cols", "level" + levelId);
        if (rows != REQUIRED_GRID_ROWS || cols != REQUIRED_GRID_COLUMNS) {
            throw new IllegalStateException("Dungeon per level" + levelId + " richiede rows=" + REQUIRED_GRID_ROWS + ", cols="
                    + REQUIRED_GRID_COLUMNS);
        }
        int startRow = parseRequiredInt(properties, "grid.startRow", "level" + levelId);
        int startCol = parseRequiredInt(properties, "grid.startCol", "level" + levelId);
        String[][] roomIds = new String[rows][cols];
        Set<String> declared = new HashSet<>();
        for (String key : properties.stringPropertyNames()) {
            if (!key.startsWith("cell.")) {
                continue;
            }
            String[] coord = DungeonLayout.parseCellCoordinates(key);
            int row = parseInt(coord[0], key);
            int col = parseInt(coord[1], key);
            String roomId = properties.getProperty(key).trim().toLowerCase(Locale.ROOT);
            if (row < 0 || row >= rows || col < 0 || col >= cols) {
                throw new IllegalStateException("Cell coord fuori limite in level" + levelId + ": " + key);
            }
            if (roomId.isEmpty()) {
                continue;
            }
            if (!declared.add(roomId)) {
                throw new IllegalStateException("Room id duplicato in dungeon level" + levelId + ": " + roomId);
            }
            validateRoomFileExists(roomId);
            roomIds[row][col] = roomId;
        }
        DungeonLayout layout = DungeonLayout.of("level1", roomIds, rows, cols, startRow, startCol);
        if (!layout.hasRoom(startRow, startCol)) {
            throw new IllegalStateException("Cella start non valida in level" + levelId + ": (" + startRow + "," + startCol + ")");
        }
        return layout;
    }

    private int parseRequiredInt(Properties properties, String key, String context) {
        String raw = properties.getProperty(key);
        if (raw == null || raw.isBlank()) {
            throw new IllegalStateException("Proprietà mancante in dungeon " + context + ": " + key);
        }
        return parseInt(raw.trim(), key);
    }

    private int parseInt(String raw, String context) {
        try {
            return Integer.parseInt(raw);
        } catch (NumberFormatException ex) {
            throw new IllegalStateException("Valore non valido in " + context + ": " + raw);
        }
    }

    private void validateRoomFileExists(String roomId) {
        if (resources != null) {
            resources.loadMapLinesForRoom(roomId);
        }
    }


    private Level applyDungeonProgress(Level room) {
        if (room != null) {
            room.applyDungeonProgress(dungeonProgress);
        }
        return room;
    }
}

