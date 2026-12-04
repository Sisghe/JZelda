package jzelda.states;

import jzelda.controller.commands.BackCommand;
import jzelda.controller.commands.ConfirmCommand;
import jzelda.controller.commands.InputCommand;
import jzelda.model.GameModel;

/** Schermata di vittoria dopo la sconfitta di tutti i nemici del dungeon. */
public class VictoryState implements GameState {
    /**
     * Prepara opzioni e messaggio della schermata VictoryState quando GameModel.changeState la rende attiva.
     *
     * @param model modello su cui opera il componente
     */
    @Override
    public void enter(GameModel model) {
        model.setMessage("WIN - tutti i nemici delle otto stanze sono stati sconfitti. Invio per menu.");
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
     * Interpreta i tipi di comando accettati da VictoryState e delega al modello l’azione o la transizione corrispondente; gli altri comandi vengono ignorati.
     *
     * @param model modello su cui opera il componente
     * @param command comando da interpretare nello stato corrente
     */
    @Override
    public void handleCommand(GameModel model, InputCommand command) {
        if (command instanceof ConfirmCommand || command instanceof BackCommand) {
            model.changeState("MENU");
        }
    }

    /**
     * Restituisce l’identificativo del componente, usato per riconoscerlo e descriverlo.
     * @return l’identificativo del componente, usato per riconoscerlo e descriverlo
     */
    @Override
    public String getName() {
        return "VICTORY";
    }
}
