package jzelda.items;

import jzelda.model.GameModel;

/** Aumenta temporaneamente la velocità di movimento. */
public class SpeedBoostItem extends Item {
    /**
     * Crea il potenziamento della velocità.
     */
    public SpeedBoostItem() {
        super("speed", "Stivali leggeri", "item_speed");
    }

    /**
     * Applica al giocatore l’effetto di SpeedBoostItem e aggiorna inventario ed eventuale audio secondo la regola dell’oggetto. Viene richiamato alla raccolta o all’acquisto.
     *
     * @param model modello su cui opera il componente
     */
    @Override
    public void apply(GameModel model) {
        model.getPlayer().activateSpeedBoost(10_000);
        model.getPlayer().addInventory("speed", 1);
        model.addEffect("veloce", model.getPlayer().getX(), model.getPlayer().getY());
        model.getServices().audio().playEffect("purchase.wav");
    }
}
