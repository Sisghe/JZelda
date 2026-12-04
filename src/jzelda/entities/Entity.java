package jzelda.entities;

import java.awt.geom.Rectangle2D;

/** Classe base delle entità: conserva posizione e salute, mentre la vista gestisce il disegno. */
public abstract class Entity {
    private double x;
    private double y;
    private final int width;
    private final int height;
    private int health;
    private boolean alive = true;
    private String spriteKey;

    /**
     * Crea un'entità con posizione, dimensioni, salute e chiave dello sprite.
     *
     * @param x coordinata orizzontale in pixel del mondo
     * @param y coordinata verticale in pixel del mondo
     * @param width larghezza in pixel
     * @param height altezza in pixel
     * @param health salute attuale
     * @param spriteKey chiave logica dello sprite, senza immagine nel modello
     */
    protected Entity(double x, double y, int width, int height, int health, String spriteKey) {
        this.x = x;
        this.y = y;
        this.width = width;
        this.height = height;
        this.health = Math.max(0, health);
        this.alive = this.health > 0;
        this.spriteKey = spriteKey;
    }

    /**
     * Restituisce coordinata x corrente.
     * @return coordinata x corrente
     */
    public double getX() {
        return x;
    }

    /**
     * Restituisce coordinata y corrente.
     * @return coordinata y corrente
     */
    public double getY() {
        return y;
    }

    /**
     * Sposta l'entità nella posizione assoluta indicata.
     *
     * @param x coordinata orizzontale in pixel del mondo
     * @param y coordinata verticale in pixel del mondo
     */
    public void setPosition(double x, double y) {
        this.x = x;
        this.y = y;
    }

    /**
     * Applica uno spostamento relativo.
     *
     * @param dx spostamento orizzontale
     * @param dy spostamento verticale
     */
    public void translate(double dx, double dy) {
        x += dx;
        y += dy;
    }

    /**
     * Restituisce larghezza in pixel.
     * @return larghezza in pixel
     */
    public int getWidth() {
        return width;
    }

    /**
     * Restituisce altezza in pixel.
     * @return altezza in pixel
     */
    public int getHeight() {
        return height;
    }

    /**
     * Restituisce salute corrente.
     * @return salute corrente
     */
    public int getHealth() {
        return health;
    }

    /**
     * Aggiorna la salute e lo stato vitale dell'entità.
     *
     * @param health salute attuale
     */
    public void setHealth(int health) {
        this.health = Math.max(0, health);
        alive = this.health > 0;
    }

    /**
     * Sottrae il danno indicato alla salute.
     *
     * @param amount quantità da applicare
     */
    public void damage(int amount) {
        if (amount > 0) {
            setHealth(health - amount);
        }
    }

    /**
     * Ripristina la salute e riattiva l'entità se torna positiva.
     *
     * @param amount quantità da applicare
     */
    public void heal(int amount) {
        if (amount > 0) {
            setHealth(health + amount);
        }
    }

    /**
     * Restituisce true se l'entità è attiva nel gioco.
     * @return true se l'entità è attiva nel gioco
     */
    public boolean isAlive() {
        return alive;
    }

    /**
     * Cambia lo stato attivo; per i personaggi si usano normalmente danni e cure.
     *
     * @param alive indicatore di attività dell’entità
     */
    public void setAlive(boolean alive) {
        this.alive = alive;
    }

    /**
     * Restituisce chiave logica dello sprite.
     * @return chiave logica dello sprite
     */
    public String getSpriteKey() {
        return spriteKey;
    }

    /**
     * Cambia la chiave dello sprite usata dalla vista.
     *
     * @param spriteKey chiave logica dello sprite, senza immagine nel modello
     */
    public void setSpriteKey(String spriteKey) {
        this.spriteKey = spriteKey;
    }

    /**
     * Restituisce rettangolo di collisione nelle coordinate del gioco.
     * @return rettangolo di collisione nelle coordinate del gioco
     */
    public Rectangle2D.Double getBounds() {
        return new Rectangle2D.Double(x, y, width, height);
    }

    /**
     * Restituisce la hitbox usata per movimento e interazioni.
     * @return la hitbox usata per movimento e interazioni
     */
    public Rectangle2D.Double getCollisionBounds() {
        return getBounds();
    }

    /**
     * Calcola la hitbox che l'entità avrebbe nella posizione proposta.
     *
     * @param candidateX coordinata orizzontale proposta
     * @param candidateY coordinata verticale proposta
     * @return calcola la hitbox che l'entità avrebbe nella posizione proposta
     */
    public Rectangle2D.Double getCollisionBounds(double candidateX, double candidateY) {
        Rectangle2D.Double bounds = getCollisionBounds();
        return new Rectangle2D.Double(candidateX + (bounds.x - x), candidateY + (bounds.y - y), bounds.width, bounds.height);
    }
}
