package jzelda.controller.commands;

import jzelda.model.GameModel;

/** Sposta il cursore di un menu. */
public class NavigateMenuCommand implements InputCommand {
    private final int delta;

    /**
     * Costruisce NavigateMenuCommand con i dati ricevuti e inizializza i campi.
     *
     * @param delta numero di posizioni di cui spostare la selezione
     */
    public NavigateMenuCommand(int delta) {
        this.delta = delta;
    }

    /**
     * Restituisce spostamento del cursore.
     *
     * @param model modello su cui opera il componente
     */
    @Override
    public void execute(GameModel model) {
        model.navigateMenu(delta);
    }

    /**
     * Restituisce l’identificativo del comando, usato per riconoscerlo e descriverlo.
     * @return l’identificativo del comando, usato per riconoscerlo e descriverlo
     */
    @Override
    public String getName() {
        return "NAVIGATE_" + delta;
    }
}
