package jzelda.controller.commands;

import jzelda.model.GameModel;

/** Conferma la selezione corrente del menu. */
public class ConfirmCommand implements InputCommand {
    /**
     * Lo stato attivo interpreta direttamente la conferma; questa operazione non modifica il modello.
     *
     * @param model modello su cui opera il componente
     */
    @Override
    public void execute(GameModel model) {
        // Lo stato attivo interpreta la conferma nel proprio handleCommand.
    }

    /**
     * Restituisce l’identificativo del comando, usato per riconoscerlo e descriverlo.
     * @return l’identificativo del comando, usato per riconoscerlo e descriverlo
     */
    @Override
    public String getName() {
        return "CONFIRM";
    }
}
