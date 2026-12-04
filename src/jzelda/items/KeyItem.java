package jzelda.items;

import jzelda.model.GameModel;

/** Aggiunge una chiave utilizzabile per aprire le porte. */
public class KeyItem extends Item {
    /**
     * Crea l'oggetto chiave.
     */
    public KeyItem() {
        super("key", "Chiave antica", "item_key");
    }

    /**
     * Applica al giocatore l’effetto di KeyItem e aggiorna inventario ed eventuale audio secondo la regola dell’oggetto. Viene richiamato alla raccolta o all’acquisto.
     *
     * @param model modello su cui opera il componente
     */
    @Override
    public void apply(GameModel model) {
        model.getPlayer().addInventory("key", 1);
        model.addScore(25);
        model.addEffect("chiave", model.getPlayer().getX(), model.getPlayer().getY());
        model.getServices().audio().playEffect("rupee.wav");
    }
}
