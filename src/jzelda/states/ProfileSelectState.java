package jzelda.states;

import java.util.List;
import java.util.stream.Collectors;

import jzelda.controller.commands.BackCommand;
import jzelda.controller.commands.ConfirmCommand;
import jzelda.controller.commands.InputCommand;
import jzelda.controller.commands.NavigateMenuCommand;
import jzelda.model.GameModel;
import jzelda.persistence.Profile;

/** Mostra i profili disponibili e le loro statistiche. */
public class ProfileSelectState implements GameState {
    /**
     * Prepara opzioni e messaggio della schermata ProfileSelectState quando GameModel.changeState la rende attiva.
     *
     * @param model modello su cui opera il componente
     */
    @Override
    public void enter(GameModel model) {
        List<String> options = model.getServices().profiles().getProfiles().stream()
                .map(profile -> profile.getNickname() + "  W:" + profile.getGamesWon() + " L:" + profile.getGamesLost()
                        + " Best:" + profile.getBestScore())
                .collect(Collectors.toList());
        if (options.isEmpty()) {
            options.add("Nessun profilo - premi N per crearne uno");
        }
        model.setMenuOptions(options);
        model.setMessage("Seleziona profilo. Premi N per creare un nuovo nickname.");
    }

    /**
     * Interpreta i tipi di comando accettati da ProfileSelectState e delega al modello l’azione o la transizione corrispondente; gli altri comandi vengono ignorati.
     *
     * @param model modello su cui opera il componente
     * @param command comando da interpretare nello stato corrente
     */
    @Override
    public void handleCommand(GameModel model, InputCommand command) {
        if (command instanceof NavigateMenuCommand) {
            command.execute(model);
        } else if (command instanceof ConfirmCommand) {
            Profile selected = model.getServices().profiles().selectByIndex(model.getMenuIndex());
            if (selected != null) {
                model.changeState("AVATAR");
            }
        } else if (command instanceof BackCommand) {
            model.changeState("MENU");
        }
    }

    /**
     * Restituisce l’identificativo del componente, usato per riconoscerlo e descriverlo.
     * @return l’identificativo del componente, usato per riconoscerlo e descriverlo
     */
    @Override
    public String getName() {
        return "PROFILE";
    }
}
