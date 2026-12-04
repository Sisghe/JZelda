package jzelda.entities;

/** Palla di fuoco animata che esplode quando raggiunge la destinazione. */
public final class FireballProjectile extends Projectile {
    private static final long TRAVEL_LIFETIME_MS = 3000L;
    private static final long TRAVEL_FRAME_DURATION_MS = 80L;
    private static final long IMPACT_FRAME_DURATION_MS = 65L;
    private static final int IMPACT_FRAME_COUNT = 4;

    private long travelLifeMs = TRAVEL_LIFETIME_MS;
    private long animationClockMs;
    private long impactClockMs;
    private boolean impacting;
    private boolean ignitionPending;
    private double previousX;
    private double previousY;
    private final double targetX;
    private final double targetY;

    /**
     * Costruisce FireballProjectile con i dati ricevuti e inizializza i campi.
     *
     * @param x coordinata orizzontale in pixel del mondo
     * @param y coordinata verticale in pixel del mondo
     * @param targetX coordinata orizzontale del bersaglio acquisito
     * @param targetY coordinata verticale del bersaglio acquisito
     */
    public FireballProjectile(double x, double y, double targetX, double targetY) {
        super(x, y, velocityX(x, y, targetX, targetY), velocityY(x, y, targetX, targetY), 1);
        setSpriteKey("enemy_mage_fireball");
        previousX = x;
        previousY = y;
        this.targetX = targetX;
        this.targetY = targetY;
    }

    /**
     * Durante il volo conserva la posizione precedente, avanza verso il punto acquisito e avvia l’impatto all’arrivo o dopo tre secondi. Durante l’impatto conta i quattro fotogrammi e disattiva il proiettile al termine.
     *
     * @param deltaMs tempo trascorso in millisecondi
     */
    @Override
    public void update(long deltaMs) {
        long dt = Math.max(0L, deltaMs);
        if (impacting) {
            impactClockMs += dt;
            if (impactClockMs >= IMPACT_FRAME_COUNT * IMPACT_FRAME_DURATION_MS) {
                setAlive(false);
            }
            return;
        }

        previousX = getX();
        previousY = getY();
        animationClockMs += dt;
        travelLifeMs -= dt;

        double remainingX = targetX - getX();
        double remainingY = targetY - getY();
        double remainingDistance = Math.hypot(remainingX, remainingY);
        double stepDistance = Math.hypot(getVelocityX(), getVelocityY());
        if (remainingDistance <= stepDistance || travelLifeMs <= 0L) {
            setPosition(targetX, targetY);
            startImpact();
            return;
        }
        translate(getVelocityX(), getVelocityY());
    }

    /**
     * Attiva una sola volta l’esplosione, azzera il relativo contatore e prepara una richiesta di incendio da consumare nel modello.
     */
    public void startImpact() {
        if (impacting) {
            return;
        }
        impacting = true;
        impactClockMs = 0L;
        ignitionPending = true;
    }

    /**
     * Restituisce flag della fase di impatto della palla di fuoco. Non modifica lo stato.
     * @return valore di impacting; il tipo e il chiamante ne precisano l’uso. Non modifica lo stato
     */
    public boolean isImpacting() {
        return impacting;
    }

    /**
     * Alterna quattro fotogrammi di volo usando intervalli da 80 millisecondi.
     * @return alterna quattro fotogrammi di volo usando intervalli da 80 millisecondi
     */
    public int getTravelFrame() {
        return (int) ((animationClockMs / TRAVEL_FRAME_DURATION_MS) % 4L);
    }

    /**
     * Converte il tempo di impatto in quattro fotogrammi da 65 millisecondi, senza superare il fotogramma 3.
     * @return converte il tempo di impatto in quattro fotogrammi da 65 millisecondi, senza superare il fotogramma 3
     */
    public int getImpactFrame() {
        return (int) Math.min(IMPACT_FRAME_COUNT - 1L, impactClockMs / IMPACT_FRAME_DURATION_MS);
    }

    /**
     * Restituisce coordinata orizzontale precedente al movimento del proiettile. Non modifica lo stato.
     * @return valore di previous x; il tipo e il chiamante ne precisano l’uso. Non modifica lo stato
     */
    public double getPreviousX() {
        return previousX;
    }

    /**
     * Restituisce coordinata verticale precedente al movimento del proiettile. Non modifica lo stato.
     * @return valore di previous y; il tipo e il chiamante ne precisano l’uso. Non modifica lo stato
     */
    public double getPreviousY() {
        return previousY;
    }

    /**
     * Restituisce true una sola volta per ogni esplosione.
     * @return true una sola volta per ogni esplosione
     */
    public boolean consumeIgnitionRequest() {
        if (!ignitionPending) {
            return false;
        }
        ignitionPending = false;
        return true;
    }


    /**
     * Restituisce angolo della traiettoria in radianti.
     * @return angolo della traiettoria in radianti
     */
    public double getTravelAngleRadians() {
        return Math.atan2(getVelocityY(), getVelocityX());
    }

    private static double velocityX(double x, double y, double targetX, double targetY) {
        double distance = Math.max(1.0, Math.hypot(targetX - x, targetY - y));
        return (targetX - x) / distance * 2.6;
    }

    private static double velocityY(double x, double y, double targetX, double targetY) {
        double distance = Math.max(1.0, Math.hypot(targetX - x, targetY - y));
        return (targetY - y) / distance * 2.6;
    }
}
