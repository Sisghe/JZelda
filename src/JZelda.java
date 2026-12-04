import javax.swing.SwingUtilities;

import jzelda.app.GameLauncher;

/** Avvio del gioco: JZelda resta nel package predefinito per essere eseguibile da Eclipse. */
public final class JZelda {

    private JZelda() {
        // Questa classe contiene solo metodi statici.
    }

    /**
     * Avvia Swing sul thread degli eventi.
     *
     * @param args argomenti della riga di comando; non usati dal gioco
     */
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new GameLauncher().start());
    }
}
