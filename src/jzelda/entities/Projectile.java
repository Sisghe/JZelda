package jzelda.entities;

/** Proiettile appartenente a una stanza, aggiornato dal modello. */
public class Projectile extends Entity {
    private final double dx;
    private final double dy;
    private final int damage;
    private long lifeMs = 2500;

    /**
     * Crea un proiettile con posizione, velocità e danno.
     *
     * @param x coordinata orizzontale in pixel del mondo
     * @param y coordinata verticale in pixel del mondo
     * @param dx spostamento orizzontale
     * @param dy spostamento verticale
     * @param damage punti salute sottratti dal colpo
     */
    public Projectile(double x, double y, double dx, double dy, int damage) {
        super(x, y, 10, 10, 1, "projectile");
        this.dx = dx;
        this.dy = dy;
        this.damage = damage;
    }

    /**
     * Aggiorna la posizione del proiettile.
     *
     * @param deltaMs tempo trascorso in millisecondi
     */
    public void update(long deltaMs) {
        translate(dx, dy);
        lifeMs -= Math.max(0, deltaMs);
        if (lifeMs <= 0) {
            setAlive(false);
        }
    }

    /**
     * Restituisce danno del proiettile.
     * @return danno del proiettile
     */
    public int getDamage() {
        return damage;
    }

    /**
     * Restituisce valore di velocity x; il tipo e il chiamante ne precisano l’uso. Non modifica lo stato.
     * @return valore di velocity x; il tipo e il chiamante ne precisano l’uso. Non modifica lo stato
     */
    public double getVelocityX() {
        return dx;
    }

    /**
     * Restituisce valore di velocity y; il tipo e il chiamante ne precisano l’uso. Non modifica lo stato.
     * @return valore di velocity y; il tipo e il chiamante ne precisano l’uso. Non modifica lo stato
     */
    public double getVelocityY() {
        return dy;
    }
}
