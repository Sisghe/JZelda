package jzelda.entities;

import jzelda.entities.behaviors.MageRangedBehavior;

/** Nemico mago a distanza; la hitbox resta 24×24 mentre la vista scala gli sprite. */
public final class MageEnemy extends Enemy {
    /** Fasi visive usate dall'animazione e dalla strategia del mago. */
    public enum VisualState {
        NORMAL,
        ATTACK,
        TELEPORT_OUT,
        TELEPORT_IN
    }

    public static final long ATTACK_DURATION_MS = 510L;
    public static final long TELEPORT_PHASE_DURATION_MS = 300L;

    private VisualState visualState = VisualState.NORMAL;
    private long visualClockMs;
    private boolean fireballReleased;

    /**
     * Costruisce MageEnemy con i dati ricevuti e inizializza i campi.
     *
     * @param x coordinata orizzontale in pixel del mondo
     * @param y coordinata verticale in pixel del mondo
     */
    public MageEnemy(double x, double y) {
        super(x, y, 4, "enemy_mage", new MageRangedBehavior());
        setContactDamage(1);
    }

    /**
     * Restituisce fase NORMAL, ATTACK, TELEPORT_OUT o TELEPORT_IN del mago. Non modifica lo stato.
     * @return valore di visual state; il tipo e il chiamante ne precisano l’uso. Non modifica lo stato
     */
    public VisualState getVisualState() {
        return visualState;
    }

    /**
     * Restituisce tempo trascorso nella fase speciale del mago. Non modifica lo stato.
     * @return valore di visual clock ms; il tipo e il chiamante ne precisano l’uso. Non modifica lo stato
     */
    public long getVisualClockMs() {
        return visualClockMs;
    }

    /**
     * Somma il tempo non negativo al contatore della fase visiva corrente.
     *
     * @param deltaMs tempo trascorso in millisecondi
     */
    public void advanceVisualClock(long deltaMs) {
        visualClockMs += Math.max(0L, deltaMs);
    }

    /**
     * Orienta il mago, ferma il movimento e attiva ATTACK azzerando il contatore e il flag di rilascio della palla di fuoco.
     *
     * @param direction direzione cardinale dell’operazione
     */
    public void beginRangedAttack(Direction direction) {
        setDirection(direction);
        setMoving(false);
        visualState = VisualState.ATTACK;
        visualClockMs = 0L;
        fireballReleased = false;
    }

    /**
     * Restituisce true nella fase ATTACK dopo 270 millisecondi, solo finché la palla di fuoco non è stata già rilasciata.
     * @return true nella fase ATTACK dopo 270 millisecondi, solo finché la palla di fuoco non è stata già rilasciata
     */
    public boolean shouldReleaseFireball() {
        return visualState == VisualState.ATTACK && !fireballReleased && visualClockMs >= 270L;
    }

    /**
     * Segna il tiro come effettuato: i tick successivi della stessa animazione non generano altre palle di fuoco.
     */
    public void markFireballReleased() {
        fireballReleased = true;
    }

    /**
     * Ferma il movimento e avvia la fase di scomparsa con contatore azzerato.
     */
    public void beginTeleportOut() {
        setMoving(false);
        visualState = VisualState.TELEPORT_OUT;
        visualClockMs = 0L;
    }

    /**
     * Avvia la fase di ricomparsa con contatore azzerato dopo lo spostamento del mago.
     */
    public void beginTeleportIn() {
        visualState = VisualState.TELEPORT_IN;
        visualClockMs = 0L;
    }

    /**
     * Riporta il mago alla fase NORMAL e azzera contatore e flag del tiro.
     */
    public void finishSpecialAnimation() {
        visualState = VisualState.NORMAL;
        visualClockMs = 0L;
        fireballReleased = false;
    }

    /**
     * Restituisce il fotogramma dell'attacco a distanza, da 0 a 3.
     * @return il fotogramma dell'attacco a distanza, da 0 a 3
     */
    public int getRangedAttackFrame() {
        if (visualClockMs < 120L) {
            return 0;
        }
        if (visualClockMs < 270L) {
            return 1;
        }
        if (visualClockMs < 370L) {
            return 2;
        }
        return 3;
    }

    /**
     * Usa i fotogrammi 0, 1, 2 per scomparire e 2, 1, 0 per ricomparire.
     * @return usa i fotogrammi 0, 1, 2 per scomparire e 2, 1, 0 per ricomparire
     */
    public int getTeleportFrame() {
        int frame = (int) Math.min(2L, visualClockMs / 100L);
        return visualState == VisualState.TELEPORT_IN ? 2 - frame : frame;
    }

    /**
     * Permette di colpire soltanto un mago vivo che non stia scomparendo o ricomparendo.
     * @return permette di colpire soltanto un mago vivo che non stia scomparendo o ricomparendo
     */
    @Override
    public boolean isTargetable() {
        return isAlive() && visualState != VisualState.TELEPORT_OUT && visualState != VisualState.TELEPORT_IN;
    }

    /**
     * Usa la stessa condizione di bersagliabilità: durante il teletrasporto il mago non costituisce un ostacolo.
     * @return usa la stessa condizione di bersagliabilità: durante il teletrasporto il mago non costituisce un ostacolo
     */
    @Override
    public boolean blocksMovement() {
        return isTargetable();
    }
}
