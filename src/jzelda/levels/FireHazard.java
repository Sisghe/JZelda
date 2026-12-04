package jzelda.levels;

import java.awt.geom.Rectangle2D;
import jzelda.model.GameConfig;

/** Casella in fiamme lasciata dall'esplosione di una palla di fuoco del mago. */
public final class FireHazard {
    public static final long DURATION_MS = 6000L;
    private static final long FRAME_DURATION_MS = 500L;

    private final int tileRow;
    private final int tileColumn;
    private long remainingMs = DURATION_MS;
    private long animationClockMs;

    /**
     * Costruisce FireHazard con i dati ricevuti e inizializza i campi.
     *
     * @param tileRow riga della casella
     * @param tileColumn colonna della casella
     */
    public FireHazard(int tileRow, int tileColumn) {
        this.tileRow = tileRow;
        this.tileColumn = tileColumn;
    }

    /**
     * Sottrae il tempo non negativo alla durata residua e lo aggiunge al contatore di animazione.
     *
     * @param deltaMs tempo trascorso in millisecondi
     */
    public void update(long deltaMs) {
        long dt = Math.max(0L, deltaMs);
        remainingMs -= dt;
        animationClockMs += dt;
    }

    /**
     * Rinnova l’incendio a sei secondi e fa ripartire l’animazione dalla prima fase.
     */
    public void refresh() {
        remainingMs = DURATION_MS;
        animationClockMs = 0L;
    }

    /**
     * Restituisce indicatore di attività dell’entità. Non modifica lo stato.
     * @return valore di alive; il tipo e il chiamante ne precisano l’uso. Non modifica lo stato
     */
    public boolean isAlive() {
        return remainingMs > 0L;
    }

    /**
     * Divide l’incendio in tre fasi da due secondi e alterna due fotogrammi per fase ogni 500 millisecondi.
     * @return divide l’incendio in tre fasi da due secondi e alterna due fotogrammi per fase ogni 500 millisecondi
     */
    public int getFrame() {
        int phase = (int) Math.min(2L, animationClockMs / 2000L);
        int alternateFrame = (int) ((animationClockMs / FRAME_DURATION_MS) % 2L);
        return phase * 2 + alternateFrame;
    }

    /**
     * Restituisce riga della casella. Non modifica lo stato.
     * @return riga della casella. Non modifica lo stato
     */
    public int getTileRow() {
        return tileRow;
    }

    /**
     * Restituisce colonna della casella. Non modifica lo stato.
     * @return colonna della casella. Non modifica lo stato
     */
    public int getTileColumn() {
        return tileColumn;
    }

    /**
     * Converte la colonna dell’incendio nella coordinata orizzontale del mondo.
     * @return converte la colonna dell’incendio nella coordinata orizzontale del mondo
     */
    public double getX() {
        return GameConfig.toPlayX(tileColumn);
    }

    /**
     * Converte la riga dell’incendio nella coordinata verticale del mondo.
     * @return converte la riga dell’incendio nella coordinata verticale del mondo
     */
    public double getY() {
        return GameConfig.toPlayY(tileRow);
    }

    /**
     * Costruisce il rettangolo di una casella 32x32 nella posizione dell’incendio, per verificare il danno da contatto.
     * @return costruisce il rettangolo di una casella 32x32 nella posizione dell’incendio, per verificare il danno da contatto
     */
    public Rectangle2D.Double getBounds() {
        return new Rectangle2D.Double(getX(), getY(), GameConfig.TILE_SIZE, GameConfig.TILE_SIZE);
    }
}
