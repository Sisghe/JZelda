package jzelda.levels;

import java.awt.geom.Rectangle2D;

/** Moneta raccoglibile collocata in una stanza. */
public class RupeePickup {
    private final double x;
    private final double y;
    private final int value;
    private boolean collected;

    /**
     * Crea una moneta con posizione e valore in rupie.
     *
     * @param x coordinata orizzontale in pixel del mondo
     * @param y coordinata verticale in pixel del mondo
     * @param value valore da convertire o verificare
     */
    public RupeePickup(double x, double y, int value) {
        this.x = x;
        this.y = y;
        this.value = value;
    }

    /**
     * Restituisce coordinata x.
     * @return coordinata x
     */
    public double getX() {
        return x;
    }

    /**
     * Restituisce coordinata y.
     * @return coordinata y
     */
    public double getY() {
        return y;
    }

    /**
     * Restituisce valore in rupie.
     * @return valore in rupie
     */
    public int getValue() {
        return value;
    }

    /**
     * Restituisce rettangolo di collisione.
     * @return rettangolo di collisione
     */
    public Rectangle2D.Double getBounds() {
        return new Rectangle2D.Double(x + 8, y + 8, 16, 16);
    }

    /**
     * Restituisce true se la moneta è già stata raccolta.
     * @return true se la moneta è già stata raccolta
     */
    public boolean isCollected() {
        return collected;
    }

    /**
     * Segna la moneta come raccolta.
     */
    public void collect() {
        collected = true;
    }
}
