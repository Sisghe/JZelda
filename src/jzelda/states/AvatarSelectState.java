package jzelda.states;

import java.util.List;
import jzelda.controller.commands.*;
import jzelda.model.GameModel;

/** Permette di scegliere uno dei tre avatar già presenti nelle risorse. */
public final class AvatarSelectState implements GameState {
    /**
     * Prepara opzioni e messaggio della schermata AvatarSelectState quando GameModel.changeState la rende attiva.
     *
     * @param model modello su cui opera il componente
     */
    @Override
    public void enter(GameModel model) {
        model.setMenuOptions(List.of("Link", "Mercante", "Mago"));
        model.setMessage("Seleziona l'avatar con le frecce e conferma con Invio.");
    }

    /**
     * Interpreta i tipi di comando accettati da AvatarSelectState e delega al modello l’azione o la transizione corrispondente; gli altri comandi vengono ignorati.
     *
     * @param model modello su cui opera il componente
     * @param command comando da interpretare nello stato corrente
     */
    @Override
    public void handleCommand(GameModel model, InputCommand command) {
        if (command instanceof NavigateMenuCommand) {
            command.execute(model);
        } else if (command instanceof ConfirmCommand) {
            model.selectAvatar(model.getMenuIndex());
        } else if (command instanceof BackCommand) {
            model.changeState("PROFILE");
        }
    }

    /**
     * Restituisce l’identificativo del componente, usato per riconoscerlo e descriverlo.
     * @return l’identificativo del componente, usato per riconoscerlo e descriverlo
     */
    @Override
    public String getName() {
        return "AVATAR";
    }
}
