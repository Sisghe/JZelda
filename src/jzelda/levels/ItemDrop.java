package jzelda.levels;

import java.awt.geom.Rectangle2D;

import jzelda.items.Item;

/** Oggetto raccoglibile collocato nella mappa. */
public class ItemDrop {
    private final Item item;
    private final double x;
    private final double y;
    private boolean collected;

    /**
     * Colloca un oggetto nelle coordinate indicate.
     *
     * @param item oggetto raccoglibile o acquistabile
     * @param x coordinata orizzontale in pixel del mondo
     * @param y coordinata verticale in pixel del mondo
     */
    public ItemDrop(Item item, double x, double y) {
        this.item = item;
        this.x = x;
        this.y = y;
    }

    /**
     * Restituisce oggetto contenuto.
     * @return oggetto contenuto
     */
    public Item getItem() {
        return item;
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
     * Restituisce rettangolo di collisione.
     * @return rettangolo di collisione
     */
    public Rectangle2D.Double getBounds() {
        return new Rectangle2D.Double(x + 4, y + 4, 24, 24);
    }

    /**
     * Restituisce true se l'oggetto è stato raccolto.
     * @return true se l'oggetto è stato raccolto
     */
    public boolean isCollected() {
        return collected;
    }

    /**
     * Segna l'oggetto come raccolto.
     */
    public void collect() {
        collected = true;
    }
}
