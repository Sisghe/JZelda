import java.awt.Frame;
import java.awt.Window;
import javax.swing.SwingUtilities;

/** Avvia il vero main e controlla che compaia la finestra; eseguire in un processo separato. */
public final class StartupSmokeTest {
    public static void main(String[] args) throws Exception {
        JZelda.main(new String[0]);
        // La barriera EDT attende la costruzione della finestra richiesta dal main.
        SwingUtilities.invokeAndWait(() -> {
            boolean found = false;
            for (Window window : Window.getWindows()) {
                if (window instanceof Frame && window.isShowing()) {
                    found = true;
                    window.dispose();
                }
            }
            if (!found) { throw new AssertionError("Finestra JZelda assente"); }
        });
        System.out.println("PASS: JZelda.main apre una finestra Swing.");
        System.exit(0);
    }
}
