package jzelda.model;

/** Effetto temporaneo prodotto dal modello e disegnato dalla vista, per esempio il testo di un danno. */
public class VisualEffect {
    private final String text;
    private final double x;
    private final double y;
    private final long totalMs;
    private long remainingMs;

    /**
     * Crea un effetto con testo, posizione e durata.
     *
     * @param text testo da conservare o rappresentare
     * @param x coordinata orizzontale in pixel del mondo
     * @param y coordinata verticale in pixel del mondo
     * @param durationMs durata in millisecondi
     */
    public VisualEffect(String text, double x, double y, long durationMs) {
        this.text = text;
        this.x = x;
        this.y = y;
        this.totalMs = durationMs;
        this.remainingMs = durationMs;
    }

    /**
     * Aggiorna la durata residua.
     *
     * @param deltaMs tempo trascorso in millisecondi
     */
    public void update(long deltaMs) {
        remainingMs -= Math.max(0, deltaMs);
    }

    /**
     * Restituisce true se l'effetto deve ancora essere disegnato.
     * @return true se l'effetto deve ancora essere disegnato
     */
    public boolean isAlive() {
        return remainingMs > 0;
    }

    /**
     * Restituisce testo dell'effetto.
     * @return testo dell'effetto
     */
    public String getText() {
        return text;
    }

    /**
     * Restituisce coordinata x.
     * @return coordinata x
     */
    public double getX() {
        return x;
    }

    /**
     * Restituisce coordinata y.
     * @return coordinata y
     */
    public double getY() {
        return y;
    }

    /**
     * Restituisce avanzamento dell'animazione tra 0 e 1.
     * @return avanzamento dell'animazione tra 0 e 1
     */
    public double getProgress() {
        return totalMs <= 0 ? 1.0 : 1.0 - (remainingMs / (double) totalMs);
    }
}
