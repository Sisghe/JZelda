package jzelda.levels;

/** Tipi di casella usati per collisioni e disegno. */
public enum TileType {
    /** Pavimento attraversabile. */
    FLOOR(false),
    /** Muro o ostacolo. */
    WALL(true),
    /** Porta chiusa: diventa attraversabile quando viene aperta. */
    DOOR_LOCKED(true),
    /** Casella di uscita verso un'altra stanza. */
    EXIT(false);

    private final boolean blocked;

    TileType(boolean blocked) {
        this.blocked = blocked;
    }

    /**
     * Restituisce true se la casella impedisce il passaggio.
     * @return true se la casella impedisce il passaggio
     */
    public boolean isBlocked() {
        return blocked;
    }
}
