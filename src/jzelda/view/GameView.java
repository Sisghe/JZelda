package jzelda.view;

import java.awt.BorderLayout;
import javax.swing.JFrame;
import javax.swing.JOptionPane;
import javax.swing.WindowConstants;
import jzelda.model.GameModel;
import jzelda.model.ModelEvent;
import jzelda.model.ModelObserver;

/** Finestra Swing: osserva il modello e aggiorna il pannello quando cambia lo stato. */
public class GameView extends JFrame implements ModelObserver {
    private static final long serialVersionUID = 1L;
    private final GamePanel panel;

    /**
     * Crea la finestra principale del gioco.
     *
     * @param model modello su cui opera il componente
     */
    public GameView(GameModel model) {
        super("JZelda - Retro Adventure");

        this.panel = new GamePanel(model);

        setDefaultCloseOperation(WindowConstants.EXIT_ON_CLOSE);
        setLayout(new BorderLayout());

        setResizable(true);

        add(panel, BorderLayout.CENTER);
        pack();

        setMinimumSize(getSize());
        setLocationRelativeTo(null);
    }

    /**
     * Richiede repaint al pannello quando riceve un evento Observer. Swing pianifica il disegno sull’EDT; la vista non esegue regole del gioco.
     *
     * @param event evento ricevuto dal sistema di notifica
     */
    @Override
    public void onModelChanged(ModelEvent event) {
        panel.repaint();
    }

    /**
     * Assegna il focus della tastiera al pannello.
     */
    public void focusGame() {
        panel.requestFocusInWindow();
    }

    /**
     * Collega il controller agli eventi della tastiera.
     *
     * @param listener destinatario degli eventi della tastiera
     */
    public void addGameKeyListener(java.awt.event.KeyListener listener) {
        panel.addKeyListener(listener);
    }

    /**
     * Chiede il nickname; restituisce null se l'utente annulla.
     * @return chiede il nickname; restituisce null se l'utente annulla
     */
    public String promptForProfileNickname() {
        return JOptionPane.showInputDialog(this, "Inserisci nickname profilo:", "Nuovo profilo",
                JOptionPane.PLAIN_MESSAGE);
    }
}
