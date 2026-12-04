package jzelda.entities;

import jzelda.entities.behaviors.ReaperBehavior;

/** Reaper che pattuglia una zona e attacca il giocatore da vicino. */
public class ReaperEnemy extends Enemy {
    /**
     * Crea il nemico nella posizione indicata dalla mappa.
     *
     * @param x coordinata orizzontale in pixel del mondo
     * @param y coordinata verticale in pixel del mondo
     */
    public ReaperEnemy(double x, double y) {
        // Il simbolo A della mappa identifica il Reaper.
        super(x, y, 2, "enemy_reaper", new ReaperBehavior());
    }
}
