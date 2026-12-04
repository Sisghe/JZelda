package jzelda.controller.commands;

import jzelda.model.GameModel;

/** Torna al menu precedente o chiude la pausa. */
public class BackCommand implements InputCommand {
    /**
     * Delega al modello l’azione del comando BackCommand, usando gli eventuali dati conservati nel costruttore.
     *
     * @param model modello su cui opera il componente
     */
    @Override
    public void execute(GameModel model) {
        model.goBack();
    }

    /**
     * Restituisce l’identificativo del comando, usato per riconoscerlo e descriverlo.
     * @return l’identificativo del comando, usato per riconoscerlo e descriverlo
     */
    @Override
    public String getName() {
        return "BACK";
    }
}
