package jzelda.controller.commands;

import jzelda.entities.Direction;
import jzelda.model.GameModel;

/** Muove il giocatore in una direzione. */
public class MoveCommand implements InputCommand {
    private final Direction direction;

    /**
     * Costruisce MoveCommand con i dati ricevuti e inizializza i campi.
     *
     * @param direction direzione cardinale dell’operazione
     */
    public MoveCommand(Direction direction) {
        this.direction = direction;
    }

    /**
     * Restituisce direzione del movimento.
     *
     * @param model modello su cui opera il componente
     */
    @Override
    public void execute(GameModel model) {
        model.movePlayer(direction);
    }

    /**
     * Restituisce l’identificativo del comando, usato per riconoscerlo e descriverlo.
     * @return l’identificativo del comando, usato per riconoscerlo e descriverlo
     */
    @Override
    public String getName() {
        return "MOVE_" + direction;
    }
}
