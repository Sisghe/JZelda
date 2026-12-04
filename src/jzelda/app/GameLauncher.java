package jzelda.app;

import jzelda.audio.AudioManager;
import jzelda.controller.GameController;
import jzelda.model.GameModel;
import jzelda.model.GameServices;
import jzelda.persistence.FileLeaderboardRepository;
import jzelda.persistence.FileProfileRepository;
import jzelda.persistence.FileRunSaveRepository;
import jzelda.persistence.Leaderboard;
import jzelda.persistence.ProfileManager;
import jzelda.resources.ResourceManager;
import jzelda.view.GameView;

/** Punto di composizione: crea e collega modello, vista, controller e servizi. */
public class GameLauncher {
    /**
     * Crea i componenti e mostra la finestra del gioco.
     */
    public void start() {
        ResourceManager resources = ResourceManager.getInstance();
        AudioManager audio = AudioManager.getInstance();
        ProfileManager profileManager = new ProfileManager(new FileProfileRepository());
        Leaderboard leaderboard = new Leaderboard(new FileLeaderboardRepository());
        GameServices services = new GameServices(resources, audio, profileManager, leaderboard,
                new FileRunSaveRepository());
        GameModel model = new GameModel(services);
        GameView view = new GameView(model);
        GameController controller = new GameController(model, view);
        model.addObserver(view);
        view.addGameKeyListener(controller);
        view.setVisible(true);
        view.focusGame();
        controller.start();
    }
}
