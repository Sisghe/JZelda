package jzelda.states;

import java.util.Arrays;

import jzelda.controller.commands.ConfirmCommand;
import jzelda.controller.commands.InputCommand;
import jzelda.controller.commands.NavigateMenuCommand;
import jzelda.model.GameModel;

/** Menu principale del gioco. */
public class MenuState implements GameState {
    /**
     * Prepara opzioni e messaggio della schermata MenuState quando GameModel.changeState la rende attiva.
     *
     * @param model modello su cui opera il componente
     */
    @Override
    public void enter(GameModel model) {
        model.setMenuOptions(Arrays.asList("Nuova partita", "Continua", "Classifica", "Esci"));
        model.setMessage("JZelda - avventura retrò originale");
    }

    /**
     * Aggiorna la modalità attiva delegando al modello; nelle schermate statiche il default non esegue operazioni.
     *
     * @param model modello su cui opera il componente
     * @param deltaMs tempo trascorso in millisecondi
     */
    @Override
    public void update(GameModel model, long deltaMs) {
        model.tickTitleAnimation(deltaMs);
    }

    /**
     * Interpreta i tipi di comando accettati da MenuState e delega al modello l’azione o la transizione corrispondente; gli altri comandi vengono ignorati.
     *
     * @param model modello su cui opera il componente
     * @param command comando da interpretare nello stato corrente
     */
    @Override
    public void handleCommand(GameModel model, InputCommand command) {
        if (command instanceof NavigateMenuCommand) {
            command.execute(model);
        } else if (command instanceof ConfirmCommand) {
            int index = model.getMenuIndex();
            if (index == 0) {
                model.changeState("PROFILE");
            } else if (index == 1) {
                model.changeState("RUN_SELECT");
            } else if (index == 2) {
                model.changeState("LEADERBOARD");
            } else {
                model.requestExit();
            }
        }
    }

    /**
     * Restituisce l’identificativo del componente, usato per riconoscerlo e descriverlo.
     * @return l’identificativo del componente, usato per riconoscerlo e descriverlo
     */
    @Override
    public String getName() {
        return "MENU";
    }
}
