package jzelda.states;

import jzelda.controller.commands.InputCommand;
import jzelda.model.GameModel;

/** Definisce le operazioni comuni agli stati del gioco. */
public interface GameState {
    /**
     * Prepara lo stato quando diventa attivo.
     *
     * @param model modello su cui opera il componente
     */
    void enter(GameModel model);

    /**
     * Aggiorna la logica dello stato con il tempo trascorso.
     *
     * @param model modello su cui opera il componente
     * @param deltaMs tempo trascorso in millisecondi
     */
    default void update(GameModel model, long deltaMs) {
        // Le schermate statiche attendono soltanto i comandi.
    }

    /**
     * Gestisce un comando della tastiera nello stato corrente.
     *
     * @param model modello su cui opera il componente
     * @param command comando da interpretare nello stato corrente
     */
    void handleCommand(GameModel model, InputCommand command);

    /**
     * Restituisce nome dello stato.
     * @return nome dello stato
     */
    String getName();
}
