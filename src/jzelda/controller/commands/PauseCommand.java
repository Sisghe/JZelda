package jzelda.controller.commands;

import jzelda.model.GameModel;

/** Apre o chiude la pausa. */
public class PauseCommand implements InputCommand {
    /**
     * Delega al modello l’azione del comando PauseCommand, usando gli eventuali dati conservati nel costruttore.
     *
     * @param model modello su cui opera il componente
     */
    @Override
    public void execute(GameModel model) {
        model.pause();
    }

    /**
     * Restituisce l’identificativo del comando, usato per riconoscerlo e descriverlo.
     * @return l’identificativo del comando, usato per riconoscerlo e descriverlo
     */
    @Override
    public String getName() {
        return "PAUSE";
    }
}
