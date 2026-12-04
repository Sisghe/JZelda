package jzelda.items;

import jzelda.model.GameModel;

/** Aumenta la salute massima per la partita in corso. */
public class LifeUpItem extends Item {
    /**
     * Crea il frammento vitale.
     */
    public LifeUpItem() {
        super("life_up", "Frammento vitale", "item_life");
    }

    /**
     * Applica al giocatore l’effetto di LifeUpItem e aggiorna inventario ed eventuale audio secondo la regola dell’oggetto. Viene richiamato alla raccolta o all’acquisto.
     *
     * @param model modello su cui opera il componente
     */
    @Override
    public void apply(GameModel model) {
        model.getPlayer().increaseMaxHealth(2);
        model.addScore(100);
        model.addEffect("vita+", model.getPlayer().getX(), model.getPlayer().getY());
        model.getServices().audio().playEffect("levelcomplete.wav");
    }
}
