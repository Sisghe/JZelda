package jzelda.entities.behaviors;

import jzelda.entities.Enemy;
import jzelda.model.GameModel;

/** Strategia dell'intelligenza artificiale, separata dai dati del nemico. */
public interface EnemyBehavior {
    /**
     * Aggiorna il nemico controllato usando lo stato del gioco e il tempo trascorso.
     *
     * @param enemy nemico da aggiornare o controllare
     * @param model modello su cui opera il componente
     * @param deltaMs tempo trascorso in millisecondi
     */
    void update(Enemy enemy, GameModel model, long deltaMs);

    /**
     * Restituisce nome del comportamento.
     * @return nome del comportamento
     */
    String getName();
}
