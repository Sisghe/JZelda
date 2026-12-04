package jzelda.items;

import jzelda.model.GameModel;

/** La spada aumenta danno e portata dell'attacco per tutta la partita. */
public class SwordItem extends Item {
    /**
     * Crea l'oggetto spada.
     */
    public SwordItem() {
        super("sword", "Spada", "item_sword");
    }

    /**
     * Applica al giocatore l’effetto di SwordItem e aggiorna inventario ed eventuale audio secondo la regola dell’oggetto. Viene richiamato alla raccolta o all’acquisto.
     *
     * @param model modello su cui opera il componente
     */
    @Override
    public void apply(GameModel model) {
        if (!model.getPlayer().hasSwordEquipped()) {
            model.getPlayer().equipSword();
            model.getPlayer().addInventory("sword", 1);
            model.addScore(150);
            model.addEffect("spada equipaggiata", model.getPlayer().getX(), model.getPlayer().getY());
            model.getServices().audio().playEffect("purchase.wav");
            model.setMessage("Hai trovato la spada: attacco potenziato.");
        } else {
            model.addEffect("spada gia' equipaggiata", model.getPlayer().getX(), model.getPlayer().getY());
            model.setMessage("La spada e' gia' equipaggiata.");
        }
    }
}
