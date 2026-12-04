package jzelda.states;

import jzelda.controller.commands.BackCommand;
import jzelda.controller.commands.InputCommand;
import jzelda.controller.commands.PauseCommand;
import jzelda.model.GameModel;

/** Gestisce l'animazione di apertura senza bloccare il thread di Swing. */
public final class DoorOpeningState implements GameState {
    /**
     * Prepara opzioni e messaggio della schermata DoorOpeningState quando GameModel.changeState la rende attiva.
     *
     * @param model modello su cui opera il componente
     */
    @Override
    public void enter(GameModel model) {
        model.setMessage("La porta si sta aprendo...");
    }

    /**
     * Aggiorna la modalità attiva delegando al modello; nelle schermate statiche il default non esegue operazioni.
     *
     * @param model modello su cui opera il componente
     * @param deltaMs tempo trascorso in millisecondi
     */
    @Override
    public void update(GameModel model, long deltaMs) {
        model.updateDoorOpening(deltaMs);
    }

    /**
     * Interpreta i tipi di comando accettati da DoorOpeningState e delega al modello l’azione o la transizione corrispondente; gli altri comandi vengono ignorati.
     *
     * @param model modello su cui opera il componente
     * @param command comando da interpretare nello stato corrente
     */
    @Override
    public void handleCommand(GameModel model, InputCommand command) {
        if (command instanceof BackCommand || command instanceof PauseCommand) {
            model.pause();
        }
    }

    /**
     * Restituisce l’identificativo del componente, usato per riconoscerlo e descriverlo.
     * @return l’identificativo del componente, usato per riconoscerlo e descriverlo
     */
    @Override
    public String getName() {
        return "DOOR_OPENING";
    }
}
