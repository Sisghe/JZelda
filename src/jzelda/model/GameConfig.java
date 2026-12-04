package jzelda.model;

import java.awt.geom.Rectangle2D;

/** Dimensioni e tempi condivisi da modello, vista e controller. */
public final class GameConfig {
    /** Dimensione in pixel di una casella. */
    public static final int TILE_SIZE = 32;
    /** Colonne della mappa usate per collisioni e posizionamento. */
    public static final int MAP_COLUMNS = 16;
    /** Righe della mappa usate per collisioni e posizionamento. */
    public static final int MAP_ROWS = 11;
    /** Larghezza della stanza in pixel, pari a 16 caselle da 32. */
    public static final int ROOM_WIDTH = MAP_COLUMNS * TILE_SIZE;
    /** Altezza della stanza in pixel, pari a 11 caselle da 32. */
    public static final int ROOM_HEIGHT = MAP_ROWS * TILE_SIZE;
    /** Altezza dell'HUD superiore. */
    public static final int HUD_HEIGHT = 96;
    /** Larghezza dell'area di gioco nella finestra. */
    public static final int PLAY_WIDTH = 640;
    /** Altezza dell'area di gioco nella finestra. */
    public static final int PLAY_HEIGHT = 448;
    /** Margine orizzontale della stanza nell'area di gioco. */
    public static final int ROOM_OFFSET_X = (PLAY_WIDTH - ROOM_WIDTH) / 2;
    /** Margine verticale della stanza nell'area di gioco. */
    public static final int ROOM_OFFSET_Y = (PLAY_HEIGHT - ROOM_HEIGHT) / 2;
    /** Larghezza complessiva del pannello. */
    public static final int WINDOW_WIDTH = PLAY_WIDTH;
    /** Altezza complessiva del pannello. */
    public static final int WINDOW_HEIGHT = HUD_HEIGHT + PLAY_HEIGHT;
    /** Coordinata del bordo destro della stanza. */
    public static final int ROOM_MAX_X = ROOM_OFFSET_X + ROOM_WIDTH;
    /** Coordinata del bordo inferiore della stanza. */
    public static final int ROOM_MAX_Y = ROOM_OFFSET_Y + ROOM_HEIGHT;
    /** Intervallo del timer Swing, per circa 60 aggiornamenti al secondo. */
    public static final int FRAME_DELAY_MS = 16;
    /** Vite iniziali di una nuova partita. */
    public static final int STARTING_LIVES = 3;
    private GameConfig() {
        // La classe contiene soltanto costanti.
    }

    /**
     * Converte una colonna della mappa nella coordinata x dell'area di gioco.
     *
     * @param tileColumn colonna della casella
     * @return converte una colonna della mappa nella coordinata x dell'area di gioco
     */
    public static int toPlayX(int tileColumn) {
        return ROOM_OFFSET_X + tileColumn * TILE_SIZE;
    }

    /**
     * Converte una riga della mappa nella coordinata y dell'area di gioco.
     *
     * @param tileRow riga della casella
     * @return converte una riga della mappa nella coordinata y dell'area di gioco
     */
    public static int toPlayY(int tileRow) {
        return ROOM_OFFSET_Y + tileRow * TILE_SIZE;
    }

    /**
     * Converte la coordinata x in una colonna della mappa, che può essere esterna alla stanza.
     *
     * @param playX coordinata orizzontale del mondo
     * @return converte la coordinata x in una colonna della mappa, che può essere esterna alla stanza
     */
    public static int toTileColumn(double playX) {
        return (int) Math.floor((playX - ROOM_OFFSET_X) / TILE_SIZE);
    }

    /**
     * Converte la coordinata y in una riga della mappa, che può essere esterna alla stanza.
     *
     * @param playY coordinata verticale del mondo
     * @return converte la coordinata y in una riga della mappa, che può essere esterna alla stanza
     */
    public static int toTileRow(double playY) {
        return (int) Math.floor((playY - ROOM_OFFSET_Y) / TILE_SIZE);
    }

    /**
     * Controlla che il rettangolo sia interamente dentro la stanza.
     *
     * @param rectangle rettangolo da controllare per collisioni
     * @return controlla che il rettangolo sia interamente dentro la stanza
     */
    public static boolean isInsideRoom(Rectangle2D rectangle) {
        return rectangle.getMinX() >= ROOM_OFFSET_X && rectangle.getMinY() >= ROOM_OFFSET_Y
                && rectangle.getMaxX() <= ROOM_MAX_X && rectangle.getMaxY() <= ROOM_MAX_Y;
    }

}
