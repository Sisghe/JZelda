package jzelda.states;

import jzelda.controller.commands.BackCommand;
import jzelda.controller.commands.ConfirmCommand;
import jzelda.controller.commands.InputCommand;
import jzelda.model.GameModel;

/** Schermata della classifica. */
public class LeaderboardState implements GameState {
    /**
     * Prepara opzioni e messaggio della schermata LeaderboardState quando GameModel.changeState la rende attiva.
     *
     * @param model modello su cui opera il componente
     */
    @Override
    public void enter(GameModel model) {
        model.setMessage("Classifica - Invio/Esc per tornare al menu.");
    }

    /**
     * Interpreta i tipi di comando accettati da LeaderboardState e delega al modello l’azione o la transizione corrispondente; gli altri comandi vengono ignorati.
     *
     * @param model modello su cui opera il componente
     * @param command comando da interpretare nello stato corrente
     */
    @Override
    public void handleCommand(GameModel model, InputCommand command) {
        if (command instanceof BackCommand || command instanceof ConfirmCommand) {
            model.changeState("MENU");
        }
    }

    /**
     * Restituisce l’identificativo del componente, usato per riconoscerlo e descriverlo.
     * @return l’identificativo del componente, usato per riconoscerlo e descriverlo
     */
    @Override
    public String getName() {
        return "LEADERBOARD";
    }
}
