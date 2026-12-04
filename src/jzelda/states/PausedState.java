package jzelda.states;

import java.util.List;

import jzelda.controller.commands.BackCommand;
import jzelda.controller.commands.ConfirmCommand;
import jzelda.controller.commands.InputCommand;
import jzelda.controller.commands.NavigateMenuCommand;
import jzelda.controller.commands.PauseCommand;
import jzelda.model.GameModel;

/** Menu di pausa della partita. */
public class PausedState implements GameState {
    /**
     * Prepara opzioni e messaggio della schermata PausedState quando GameModel.changeState la rende attiva.
     *
     * @param model modello su cui opera il componente
     */
    @Override
    public void enter(GameModel model) {
        model.setMenuOptions(List.of("Riprendi", "Salva partita", "Classifica", "Torna al menu"));
        model.setMessage("Pausa - Riprendi o Esc per tornare alla sessione in memoria.");
    }

    /**
     * Interpreta i tipi di comando accettati da PausedState e delega al modello l’azione o la transizione corrispondente; gli altri comandi vengono ignorati.
     *
     * @param model modello su cui opera il componente
     * @param command comando da interpretare nello stato corrente
     */
    @Override
    public void handleCommand(GameModel model, InputCommand command) {
        if (command instanceof NavigateMenuCommand) {
            command.execute(model);
        } else if (command instanceof PauseCommand || command instanceof BackCommand) {
            model.resumePausedGame();
        } else if (command instanceof ConfirmCommand) {
            int option = model.getMenuIndex();
            if (option == 0) {
                model.resumePausedGame();
            } else if (option == 1) {
                model.saveGame();
            } else if (option == 2) {
                model.changeState("LEADERBOARD");
            } else {
                model.changeState("MENU");
            }
        }
    }

    /**
     * Restituisce l’identificativo del componente, usato per riconoscerlo e descriverlo.
     * @return l’identificativo del componente, usato per riconoscerlo e descriverlo
     */
    @Override
    public String getName() {
        return "PAUSED";
    }
}
