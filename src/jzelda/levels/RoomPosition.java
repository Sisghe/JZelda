package jzelda.levels;

/** Coppia non modificabile di coordinate nella griglia del dungeon. */
public final class RoomPosition {
    private final int row;
    private final int column;

    /**
     * Crea una posizione con riga e colonna.
     *
     * @param row indice della riga, a partire da zero
     * @param column indice della colonna, a partire da zero
     */
    public RoomPosition(int row, int column) {
        this.row = row;
        this.column = column;
    }

    /**
     * Restituisce indice della riga.
     * @return indice della riga
     */
    public int row() {
        return row;
    }

    /**
     * Restituisce indice della colonna.
     * @return indice della colonna
     */
    public int column() {
        return column;
    }

    /**
     * Costruisce una rappresentazione testuale dei dati per poterli leggere durante il controllo del programma.
     * @return costruisce una rappresentazione testuale dei dati per poterli leggere durante il controllo del programma
     */
    @Override
    public String toString() {
        return "RoomPosition{row=" + row + ", column=" + column + '}';
    }
}
