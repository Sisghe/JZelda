package jzelda.entities;

/** Direzioni usate per movimento, attacchi e orientamento degli sprite. */
public enum Direction {
    /** Movimento verso l'alto. */
    UP(0, -1),
    /** Movimento verso il basso. */
    DOWN(0, 1),
    /** Movimento verso sinistra. */
    LEFT(-1, 0),
    /** Movimento verso destra. */
    RIGHT(1, 0),
    /** Nessun movimento. */
    NONE(0, 0);

    private final int dx;
    private final int dy;

    Direction(int dx, int dy) {
        this.dx = dx;
        this.dy = dy;
    }

    /**
     * Restituisce componente orizzontale dello spostamento.
     * @return componente orizzontale dello spostamento
     */
    public int dx() {
        return dx;
    }

    /**
     * Restituisce componente verticale dello spostamento.
     * @return componente verticale dello spostamento
     */
    public int dy() {
        return dy;
    }

    /**
     * Restituisce la direzione opposta sullo stesso asse.
     * @return la direzione opposta sullo stesso asse
     */
    public Direction opposite() {
        if (this == UP) {
            return DOWN;
        }
        if (this == DOWN) {
            return UP;
        }
        if (this == LEFT) {
            return RIGHT;
        }
        if (this == RIGHT) {
            return LEFT;
        }
        return NONE;
    }
}
