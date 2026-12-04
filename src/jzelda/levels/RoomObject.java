package jzelda.levels;

import java.awt.geom.Rectangle2D;

import jzelda.model.GameConfig;

/** Oggetto scenico collocato da un simbolo della mappa. */
public final class RoomObject {
    /** Tipi di oggetto scenico supportati. */
    public enum Type {
        SHOP_NPC,
        ETERNAL_FIRE,
        SHOP_PRICE_SLOT
    }

    private final Type type;
    private final double x;
    private final double y;

    /**
     * Costruisce RoomObject con i dati ricevuti e inizializza i campi dopo aver verificato la validità degli argomenti.
     *
     * @param type tipo logico richiesto
     * @param row indice della riga, a partire da zero
     * @param column indice della colonna, a partire da zero
     * @throws IllegalArgumentException se i dati non rispettano il contratto o l’operazione delegata non riesce
     */
    public RoomObject(Type type, int row, int column) {
        if (type == null) {
            throw new IllegalArgumentException("Room object type cannot be null");
        }
        this.type = type;
        this.x = GameConfig.toPlayX(column);
        this.y = GameConfig.toPlayY(row);
    }

    /**
     * Restituisce tipo logico richiesto. Non modifica lo stato.
     * @return tipo logico richiesto. Non modifica lo stato
     */
    public Type getType() {
        return type;
    }


    /**
     * Restituisce coordinata orizzontale in pixel del mondo. Non modifica lo stato.
     * @return coordinata orizzontale in pixel del mondo. Non modifica lo stato
     */
    public double getX() {
        return x;
    }

    /**
     * Restituisce coordinata verticale in pixel del mondo. Non modifica lo stato.
     * @return coordinata verticale in pixel del mondo. Non modifica lo stato
     */
    public double getY() {
        return y;
    }

    /**
     * Restituisce l'area dell'oggetto acquistabile, collocato sopra il suo prezzo.
     * @return l'area dell'oggetto acquistabile, collocato sopra il suo prezzo
     */
    public Rectangle2D.Double getShopItemBounds() {
        return new Rectangle2D.Double(x, y - GameConfig.TILE_SIZE,
                GameConfig.TILE_SIZE, GameConfig.TILE_SIZE);
    }

}
