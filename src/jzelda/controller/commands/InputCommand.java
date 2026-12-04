package jzelda.controller.commands;

import jzelda.model.GameModel;

/** Interfaccia del pattern Command per le azioni della tastiera. */
public interface InputCommand {
    /**
     * Esegue il comando sul modello.
     *
     * @param model modello su cui opera il componente
     */
    void execute(GameModel model);

    /**
     * Restituisce nome del comando.
     * @return nome del comando
     */
    String getName();
}
