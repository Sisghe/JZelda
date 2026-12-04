package jzelda.states;

import jzelda.controller.commands.BackCommand;
import jzelda.controller.commands.ConfirmCommand;
import jzelda.controller.commands.InputCommand;
import jzelda.model.GameModel;

/** Schermata di sconfitta: consente di continuare se restano vite. */
public class GameOverState implements GameState {
    /**
     * Prepara opzioni e messaggio della schermata GameOverState quando GameModel.changeState la rende attiva.
     *
     * @param model modello su cui opera il componente
     */
    @Override
    public void enter(GameModel model) {
        model.setMessage(model.getPlayer().getLives() > 0
                ? "Invio = continua. Vite rimaste: " + model.getPlayer().getLives()
                : "Game Over definitivo - Esc = menu.");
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
     * Interpreta i tipi di comando accettati da GameOverState e delega al modello l’azione o la transizione corrispondente; gli altri comandi vengono ignorati.
     *
     * @param model modello su cui opera il componente
     * @param command comando da interpretare nello stato corrente
     */
    @Override
    public void handleCommand(GameModel model, InputCommand command) {
        if (command instanceof ConfirmCommand && model.getPlayer().getLives() > 0) {
            model.continueRun();
        } else if (command instanceof BackCommand && model.getPlayer().getLives() == 0) {
            model.changeState("MENU");
        }
    }

    /**
     * Restituisce l’identificativo del componente, usato per riconoscerlo e descriverlo.
     * @return l’identificativo del componente, usato per riconoscerlo e descriverlo
     */
    @Override
    public String getName() {
        return "GAME_OVER";
    }
}
