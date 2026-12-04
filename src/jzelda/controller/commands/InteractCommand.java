package jzelda.controller.commands;

import jzelda.model.GameModel;

/** Esegue l'interazione contestuale. */
public class InteractCommand implements InputCommand {
    /**
     * Delega al modello l’azione del comando InteractCommand, usando gli eventuali dati conservati nel costruttore.
     *
     * @param model modello su cui opera il componente
     */
    @Override
    public void execute(GameModel model) {
        model.interact();
    }

    /**
     * Restituisce l’identificativo del comando, usato per riconoscerlo e descriverlo.
     * @return l’identificativo del comando, usato per riconoscerlo e descriverlo
     */
    @Override
    public String getName() {
        return "INTERACT";
    }
}
