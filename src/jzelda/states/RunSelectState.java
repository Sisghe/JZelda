package jzelda.states;

import jzelda.controller.commands.BackCommand;
import jzelda.controller.commands.ConfirmCommand;
import jzelda.controller.commands.InputCommand;
import jzelda.controller.commands.NavigateMenuCommand;
import jzelda.model.GameModel;

/** Elenca le partite salvate, accessibili soltanto da Continua nel menu iniziale. */
public final class RunSelectState implements GameState {
    /**
     * Prepara opzioni e messaggio della schermata RunSelectState quando GameModel.changeState la rende attiva.
     *
     * @param model modello su cui opera il componente
     */
    @Override
    public void enter(GameModel model) {
        model.refreshSavedGames();
    }

    /**
     * Interpreta i tipi di comando accettati da RunSelectState e delega al modello l’azione o la transizione corrispondente; gli altri comandi vengono ignorati.
     *
     * @param model modello su cui opera il componente
     * @param command comando da interpretare nello stato corrente
     */
    @Override
    public void handleCommand(GameModel model, InputCommand command) {
        if (command instanceof NavigateMenuCommand) {
            command.execute(model);
        } else if (command instanceof ConfirmCommand) {
            model.continueSelectedSavedGame();
        } else if (command instanceof BackCommand) {
            model.changeState("MENU");
        }
    }

    /**
     * Restituisce l’identificativo del componente, usato per riconoscerlo e descriverlo.
     * @return l’identificativo del componente, usato per riconoscerlo e descriverlo
     */
    @Override
    public String getName() {
        return "RUN_SELECT";
    }
}
