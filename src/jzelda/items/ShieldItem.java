package jzelda.items;

import jzelda.model.GameModel;

/** Fornisce uno scudo capace di parare tre colpi frontali. */
public class ShieldItem extends Item {
    /**
     * Crea l'oggetto scudo.
     */
    public ShieldItem() {
        super("shield", "Scudo di legno", "item_shield");
    }

    /**
     * Applica al giocatore l’effetto di ShieldItem e aggiorna inventario ed eventuale audio secondo la regola dell’oggetto. Viene richiamato alla raccolta o all’acquisto.
     *
     * @param model modello su cui opera il componente
     */
    @Override
    public void apply(GameModel model) {
        model.getPlayer().equipShield();
        model.getPlayer().addInventory("shield", 1);
        model.addEffect("scudo", model.getPlayer().getX(), model.getPlayer().getY());
        model.getServices().audio().playEffect("purchase.wav");
    }
}
