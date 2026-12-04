package jzelda.levels;

import java.util.*;
import jzelda.entities.Direction;

/** Topologia del dungeon: una matrice di stanze con celle null dove non esiste una stanza. */
public final class DungeonLayout {
    private static final String GRID_PREFIX = "cell.";
    private final String dungeonId;
    private final String[][] roomIds;
    private final int rows;
    private final int columns;
    private final int startRow;
    private final int startColumn;
    private int currentRow;
    private int currentColumn;
    private final Map<String, RoomPosition> roomPositions;

    private DungeonLayout(String dungeonId, String[][] roomIds, int rows, int cols, int startRow, int startCol) {
        this.dungeonId = Objects.requireNonNull(dungeonId, "dungeonId cannot be null");
        this.roomIds = roomIds;
        this.rows = rows;
        this.columns = cols;
        this.startRow = startRow;
        this.startColumn = startCol;
        this.currentRow = startRow;
        this.currentColumn = startCol;
        this.roomPositions = buildRoomPositions(roomIds);
    }

    /**
     * Crea la griglia dalle stanze e dalle coordinate iniziali.
     *
     * @param dungeonId identificativo del dungeon
     * @param roomIds matrice o insieme degli identificativi delle stanze
     * @param rows numero di righe della matrice
     * @param columns numero di colonne della matrice
     * @param startRow riga della stanza iniziale
     * @param startColumn colonna della stanza iniziale
     * @return crea la griglia dalle stanze e dalle coordinate iniziali
     */
    public static DungeonLayout of(String dungeonId, String[][] roomIds, int rows, int columns, int startRow, int startColumn) {
        return new DungeonLayout(dungeonId, roomIds, rows, columns, startRow, startColumn);
    }

    /** Associa ogni identificativo alle sue coordinate per velocizzare la ricerca. */
    private static Map<String, RoomPosition> buildRoomPositions(String[][] matrix) {
        Map<String, RoomPosition> map = new HashMap<>();
        for (int r = 0; r < matrix.length; r++) {
            for (int c = 0; c < matrix[r].length; c++) {
                String roomId = matrix[r][c];
                if (roomId != null) {
                    map.put(roomId, new RoomPosition(r, c));
                }
            }
        }
        return map;
    }

    /**
     * Restituisce identificativo del dungeon.
     * @return identificativo del dungeon
     */
    public String getDungeonId() {
        return dungeonId;
    }

    /**
     * Restituisce numero di righe della griglia.
     * @return numero di righe della griglia
     */
    public int getRows() {
        return rows;
    }

    /**
     * Restituisce numero di colonne della griglia.
     * @return numero di colonne della griglia
     */
    public int getColumns() {
        return columns;
    }

    /**
     * Restituisce riga della stanza corrente.
     * @return riga della stanza corrente
     */
    public int getCurrentRow() {
        return currentRow;
    }

    /**
     * Restituisce colonna della stanza corrente.
     * @return colonna della stanza corrente
     */
    public int getCurrentColumn() {
        return currentColumn;
    }

    /**
     * Restituisce riga iniziale configurata.
     * @return riga iniziale configurata
     */
    public int getStartRow() {
        return startRow;
    }

    /**
     * Restituisce colonna iniziale configurata.
     * @return colonna iniziale configurata
     */
    public int getStartColumn() {
        return startColumn;
    }

    /**
     * Restituisce identificativo della stanza corrente.
     * @return identificativo della stanza corrente
     */
    public String getCurrentRoomId() {
        return roomIds[currentRow][currentColumn];
    }

    /**
     * Riporta le coordinate alla stanza iniziale.
     */
    public void reset() {
        currentRow = startRow;
        currentColumn = startColumn;
    }

    /**
     * Controlla che le coordinate corrispondano a una stanza esistente.
     *
     * @param row indice della riga, a partire da zero
     * @param column indice della colonna, a partire da zero
     * @return controlla che le coordinate corrispondano a una stanza esistente
     */
    public boolean hasRoom(int row, int column) {
        return isInsideBounds(row, column) && roomIds[row][column] != null;
    }

    /**
     * Restituisce la stanza alle coordinate indicate, se esiste.
     *
     * @param row indice della riga, a partire da zero
     * @param column indice della colonna, a partire da zero
     * @return la stanza alle coordinate indicate, se esiste
     */
    public Optional<String> getRoomId(int row, int column) {
        if (!isInsideBounds(row, column)) {
            return Optional.empty();
        }
        return Optional.ofNullable(roomIds[row][column]);
    }

    /**
     * Restituisce la stanza adiacente nella direzione indicata, se esiste.
     *
     * @param direction direzione cardinale dell’operazione
     * @return la stanza adiacente nella direzione indicata, se esiste
     */
    public Optional<String> getAdjacentRoom(Direction direction) {
        int nextRow = currentRow + deltaRow(direction);
        int nextColumn = currentColumn + deltaColumn(direction);
        return getRoomId(nextRow, nextColumn);
    }

    /**
     * Cerca la stanza adiacente alle coordinate indicate senza spostare la posizione corrente.
     *
     * @param row indice della riga, a partire da zero
     * @param column indice della colonna, a partire da zero
     * @param direction direzione cardinale dell’operazione
     * @return cerca la stanza adiacente alle coordinate indicate senza spostare la posizione corrente
     */
    public Optional<String> getAdjacentRoom(int row, int column, Direction direction) {
        int nextRow = row + deltaRow(direction);
        int nextColumn = column + deltaColumn(direction);
        return getRoomId(nextRow, nextColumn);
    }

    /**
     * Restituisce coordinate della stanza, se dichiarata nel dungeon.
     *
     * @param roomId identificativo della stanza
     * @return coordinate della stanza, se dichiarata nel dungeon
     */
    public Optional<RoomPosition> findRoom(String roomId) {
        if (roomId == null) {
            return Optional.empty();
        }
        return Optional.ofNullable(roomPositions.get(roomId));
    }

    /** Controlla i limiti di righe e colonne. */
    private boolean isInsideBounds(int row, int column) {
        return row >= 0 && row < rows && column >= 0 && column < columns;
    }

    private int deltaRow(Direction direction) {
        switch (direction) {
        case UP:
            return -1;
        case DOWN:
            return 1;
        default:
            return 0;
        }
    }

    private int deltaColumn(Direction direction) {
        switch (direction) {
        case LEFT:
            return -1;
        case RIGHT:
            return 1;
        default:
            return 0;
        }
    }

    /**
     * Legge riga e colonna da una chiave come cell.0.1.
     *
     * @param propertyName nome della proprietà richiesta
     * @return legge riga e colonna da una chiave come cell.0.1
     * @throws IllegalStateException se i dati non rispettano il contratto o l’operazione delegata non riesce
     */
    public static String[] parseCellCoordinates(String propertyName) {
        String tail = propertyName.substring(GRID_PREFIX.length());
        String[] parts = tail.split("\\.");
        if (parts.length < 2) {
            throw new IllegalStateException("Configurazione dungeon non valida: " + propertyName);
        }
        return new String[] { parts[0].trim().toLowerCase(Locale.ROOT), parts[1].trim().toLowerCase(Locale.ROOT) };
    }

    /**
     * Restituisce identificativi delle stanze dichiarate.
     * @return identificativi delle stanze dichiarate
     */
    public java.util.Set<String> declaredRooms() {
        return Collections.unmodifiableSet(new HashSet<>(roomPositions.keySet()));
    }

    /**
     * Seleziona una stanza tramite identificativo; restituisce false se non esiste.
     *
     * @param roomId identificativo della stanza
     * @return seleziona una stanza tramite identificativo; restituisce false se non esiste
     */
    public boolean moveTo(String roomId) {
        RoomPosition position = roomPositions.get(roomId);
        if (position == null) {
            return false;
        }
        currentRow = position.row();
        currentColumn = position.column();
        return true;
    }
}
