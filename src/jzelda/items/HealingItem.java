package jzelda.items;

import jzelda.model.GameModel;

/** Ripristina la salute quando viene raccolto o acquistato. */
public class HealingItem extends Item {
    /**
     * Crea il cuore curativo.
     */
    public HealingItem() {
        super("healing", "Cuore curativo", "item_heal");
    }

    /**
     * Applica al giocatore l’effetto di HealingItem e aggiorna inventario ed eventuale audio secondo la regola dell’oggetto. Viene richiamato alla raccolta o all’acquisto.
     *
     * @param model modello su cui opera il componente
     */
    @Override
    public void apply(GameModel model) {
        model.getPlayer().heal(2);
        model.addEffect("+salute", model.getPlayer().getX(), model.getPlayer().getY());
        model.getServices().audio().playEffect("hit.wav");
    }
}
