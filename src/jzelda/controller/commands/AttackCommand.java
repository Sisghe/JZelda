package jzelda.controller.commands;

import jzelda.model.GameModel;

/** Avvia l'attacco del giocatore. */
public class AttackCommand implements InputCommand {
    /**
     * Delega al modello l’azione del comando AttackCommand, usando gli eventuali dati conservati nel costruttore.
     *
     * @param model modello su cui opera il componente
     */
    @Override
    public void execute(GameModel model) {
        model.attack();
    }

    /**
     * Restituisce l’identificativo del comando, usato per riconoscerlo e descriverlo.
     * @return l’identificativo del comando, usato per riconoscerlo e descriverlo
     */
    @Override
    public String getName() {
        return "ATTACK";
    }
}
