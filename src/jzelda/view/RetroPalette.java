package jzelda.view;

import java.awt.Color;

/** Colori usati dall'interfaccia in stile retrò. */
public final class RetroPalette {
    /** Colore dello sfondo. */
    public static final Color INK = new Color(18, 18, 28);
    /** Sfondo dell'HUD. */
    public static final Color HUD = new Color(38, 43, 55);
    /** Colore del pavimento. */
    public static final Color FLOOR = new Color(86, 126, 83);
    /** Colore dei muri. */
    public static final Color WALL = new Color(54, 68, 89);
    /** Giallo di evidenziazione. */
    public static final Color GOLD = new Color(238, 196, 66);
    /** Colore del testo. */
    public static final Color TEXT = new Color(238, 232, 208);
    /** Colore di danni e cuori. */
    public static final Color RED = new Color(211, 71, 74);
    /** Colore delle rupie. */
    public static final Color GREEN = new Color(78, 190, 110);
    /** Blu di evidenziazione. */
    public static final Color BLUE = new Color(85, 159, 205);
    /** Colore delle ombre. */
    public static final Color SHADOW = new Color(0, 0, 0, 120);

    private RetroPalette() {
        // La classe contiene soltanto costanti.
    }
}
