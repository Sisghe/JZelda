package jzelda.states;

import java.util.Arrays;
import jzelda.controller.commands.BackCommand;
import jzelda.controller.commands.ConfirmCommand;
import jzelda.controller.commands.InputCommand;
import jzelda.controller.commands.NavigateMenuCommand;
import jzelda.controller.commands.PauseCommand;
import jzelda.model.GameModel;

/** Chiede conferma prima di consumare una chiave per aprire una porta. */
public final class DoorPromptState implements GameState {
    /**
     * Prepara opzioni e messaggio della schermata DoorPromptState quando GameModel.changeState la rende attiva.
     *
     * @param model modello su cui opera il componente
     */
    @Override
    public void enter(GameModel model) {
        model.setMenuOptions(Arrays.asList("Usa chiave", "Annulla"));
        model.setMessage("Vuoi usare una chiave?");
    }

    /**
     * Interpreta i tipi di comando accettati da DoorPromptState e delega al modello l’azione o la transizione corrispondente; gli altri comandi vengono ignorati.
     *
     * @param model modello su cui opera il componente
     * @param command comando da interpretare nello stato corrente
     */
    @Override
    public void handleCommand(GameModel model, InputCommand command) {
        if (command instanceof NavigateMenuCommand) {
            command.execute(model);
        } else if (command instanceof ConfirmCommand) {
            model.confirmDoorPrompt();
        } else if (command instanceof BackCommand || command instanceof PauseCommand) {
            model.pause();
        }
    }

    /**
     * Restituisce l’identificativo del componente, usato per riconoscerlo e descriverlo.
     * @return l’identificativo del componente, usato per riconoscerlo e descriverlo
     */
    @Override
    public String getName() {
        return "DOOR_PROMPT";
    }
}
