package jzelda.controller.commands;

import jzelda.model.GameModel;

/** Mostra o nasconde la mappa completa a ogni pressione del tasto M. */
public final class ToggleMinimapCommand implements InputCommand {
    /**
     * Delega al modello l’azione del comando ToggleMinimapCommand, usando gli eventuali dati conservati nel costruttore.
     *
     * @param model modello su cui opera il componente
     */
    @Override
    public void execute(GameModel model) {
        model.toggleMinimap();
    }

    /**
     * Restituisce l’identificativo del comando, usato per riconoscerlo e descriverlo.
     * @return l’identificativo del comando, usato per riconoscerlo e descriverlo
     */
    @Override
    public String getName() {
        return "TOGGLE_MINIMAP";
    }
}
