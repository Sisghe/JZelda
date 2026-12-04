package jzelda.entities;

import java.awt.geom.Rectangle2D;
import jzelda.entities.behaviors.EnemyBehavior;
import jzelda.model.GameConfig;
import jzelda.model.GameModel;

/** Base dei nemici: delega l'intelligenza artificiale a EnemyBehavior e conserva attacco e direzione. */
public abstract class Enemy extends Entity {
    private EnemyBehavior behavior;
    private int contactDamage = 1;
    private long frameClockMs;

    // Direzione e stato del movimento.
    private Direction direction = Direction.DOWN;
    private boolean moving = false;

    // Stato dell'attacco ravvicinato.
    private boolean attacking = false;
    private long attackClockMs = 0L;
    private boolean attackDamageApplied = false;
    private long attackCooldownMs = 0L;

    // Tempi e fotogrammi dell'attacco del Reaper.
    public static final int ATTACK_FRAME_COUNT = 7;
    public static final long ATTACK_FRAME_DURATION_MS = 80L;
    public static final long ATTACK_COOLDOWN_MS = 1000L;
    public static final int ATTACK_IMPACT_FRAME = 3;

    /**
     * Crea un nemico con la strategia indicata.
     *
     * @param x coordinata orizzontale in pixel del mondo
     * @param y coordinata verticale in pixel del mondo
     * @param health salute attuale
     * @param spriteKey chiave logica dello sprite, senza immagine nel modello
     * @param behavior strategia delegata all’intelligenza artificiale
     */
    protected Enemy(double x, double y, int health, String spriteKey, EnemyBehavior behavior) {
        super(x, y, 24, 24, health, spriteKey);
        this.behavior = behavior;
    }

    /**
     * Aggiorna animazione e strategia del nemico.
     *
     * @param model modello su cui opera il componente
     * @param deltaMs tempo trascorso in millisecondi
     */
    public void update(GameModel model, long deltaMs) {
        long dt = Math.max(0, deltaMs);
        frameClockMs += dt;

        // Aggiorna il tempo dell'attacco e l'attesa fra due colpi.
        if (attackCooldownMs > 0) {
            attackCooldownMs = Math.max(0, attackCooldownMs - dt);
        }
        if (attacking) {
            attackClockMs += dt;
            // L'animazione avanza qui; la strategia applica il danno
            // al fotogramma d'impatto tramite applyMeleeDamageIfNeeded(model).
            // Il controllo del danno resta quindi nella strategia.
            if (attackClockMs >= ATTACK_FRAME_COUNT * ATTACK_FRAME_DURATION_MS) {
                // L'animazione di attacco è terminata.
                attacking = false;
                attackClockMs = 0L;
                attackCooldownMs = ATTACK_COOLDOWN_MS;
                attackDamageApplied = false; // Prepara il controllo del prossimo attacco.
            }
        }

        if (isAlive() && behavior != null) {
            behavior.update(this, model, deltaMs);
        }
    }

    /**
     * Restituisce danno da contatto.
     * @return danno da contatto
     */
    public int getContactDamage() {
        return contactDamage;
    }

    /**
     * Imposta il danno da contatto.
     *
     * @param contactDamage danno inflitto dal contatto
     */
    public void setContactDamage(int contactDamage) {
        this.contactDamage = Math.max(1, contactDamage);
    }

    /**
     * Restituisce fotogramma di animazione 0 o 1.
     * @return fotogramma di animazione 0 o 1
     */
    public int getAnimationFrame() {
        return (int) ((frameClockMs / 220) % 2);
    }

    /**
     * Direzione usata dalla vista e dalle strategie.
     * @return direzione usata dalla vista e dalle strategie
     */
    public Direction getDirection() {
        return direction;
    }

    /**
     * Aggiorna direction con il valore ricevuto, rispettando i controlli presenti nel metodo.
     *
     * @param direction direzione cardinale dell’operazione
     */
    public void setDirection(Direction direction) {
        if (direction != null) {
            this.direction = direction;
        }
    }

    /**
     * Restituisce indicatore di movimento per l’animazione. Non modifica lo stato.
     * @return valore di moving; il tipo e il chiamante ne precisano l’uso. Non modifica lo stato
     */
    public boolean isMoving() {
        return moving;
    }

    /**
     * Aggiorna moving con il valore ricevuto, rispettando i controlli presenti nel metodo.
     *
     * @param moving indicatore di movimento per l’animazione
     */
    public void setMoving(boolean moving) {
        this.moving = moving;
    }

    /**
     * Restituisce true se il nemico può essere colpito nello stato corrente.
     * @return true se il nemico può essere colpito nello stato corrente
     */
    public boolean isTargetable() {
        return isAlive();
    }

    /**
     * Restituisce true se il nemico blocca il movimento del giocatore.
     * @return true se il nemico blocca il movimento del giocatore
     */
    public boolean blocksMovement() {
        return isAlive();
    }

    /**
     * Dati dell'attacco ravvicinato.
     * @return dati dell'attacco ravvicinato
     */
    public boolean isAttacking() {
        return attacking;
    }

    /**
     * Restituisce flag che impedisce un secondo controllo danno nello stesso attacco. Non modifica lo stato.
     * @return valore di attack damage applied; il tipo e il chiamante ne precisano l’uso. Non modifica lo stato
     */
    public boolean isAttackDamageApplied() {
        return attackDamageApplied;
    }

    /**
     * Avvia un attacco solo se non è già in corso e il cooldown è terminato; azzera il tempo dell’animazione e il flag del controllo danno.
     */
    public void startAttack() {
        if (attacking || attackCooldownMs > 0) {
            return;
        }
        this.attacking = true;
        this.attackClockMs = 0L;
        this.attackDamageApplied = false;
    }

    /**
     * Converte il tempo dell’attacco in uno dei sette fotogrammi, limitandolo all’ultimo. Fuori dall’attacco restituisce zero.
     * @return converte il tempo dell’attacco in uno dei sette fotogrammi, limitandolo all’ultimo. Fuori dall’attacco restituisce zero
     */
    public int getAttackFrame() {
        if (!attacking) {
            return 0;
        }
        return (int) Math.min(ATTACK_FRAME_COUNT - 1, attackClockMs / ATTACK_FRAME_DURATION_MS);
    }

    /**
     * Restituisce attesa residua prima del prossimo attacco, in millisecondi. Non modifica lo stato.
     * @return valore di attack cooldown ms; il tipo e il chiamante ne precisano l’uso. Non modifica lo stato
     */
    public long getAttackCooldownMs() {
        return attackCooldownMs;
    }

    /**
     * Ripristina il nemico; le animazioni transitorie ripartono dallo stato fermo.
     *
     * @param x coordinata orizzontale in pixel del mondo
     * @param y coordinata verticale in pixel del mondo
     * @param health salute attuale
     * @param restoredDirection direzione cardinale dell’operazione, da ripristinare dal salvataggio
     * @throws IllegalArgumentException se i dati non rispettano il contratto o l’operazione delegata non riesce
     */
    public void restorePersistentState(double x, double y, int health, Direction restoredDirection) {
        if (!Double.isFinite(x) || !Double.isFinite(y) || health < 0 || restoredDirection == null
                || restoredDirection == Direction.NONE) {
            throw new IllegalArgumentException("Stato persistente nemico non valido");
        }
        setPosition(x, y);
        setHealth(health);
        direction = restoredDirection;
        moving = false;
        attacking = false;
        attackClockMs = 0L;
        attackDamageApplied = false;
        attackCooldownMs = 0L;
    }

    /**
     * Restituisce l'area dell'attacco davanti al nemico.
     * @return l'area dell'attacco davanti al nemico
     */
    public Rectangle2D.Double getMeleeAttackBounds() {
        Rectangle2D.Double body = getCollisionBounds();
        double tx = body.x;
        double ty = body.y;
        double tw = GameConfig.TILE_SIZE;
        double th = GameConfig.TILE_SIZE;
        switch (direction) {
        case UP:
            tx = body.x;
            ty = body.y - th;
            tw = th = GameConfig.TILE_SIZE;
            break;
        case DOWN:
            tx = body.x;
            ty = body.y + body.height;
            tw = th = GameConfig.TILE_SIZE;
            break;
        case LEFT:
            tx = body.x - tw;
            ty = body.y;
            tw = th = GameConfig.TILE_SIZE;
            break;
        case RIGHT:
            tx = body.x + body.width;
            ty = body.y;
            tw = th = GameConfig.TILE_SIZE;
            break;
        default:
            break;
        }
        return new Rectangle2D.Double(tx, ty, tw, th);
    }

    /**
     * Applica al massimo una volta il danno del fotogramma d'impatto.
     *
     * @param model modello su cui opera il componente
     * @return applica al massimo una volta il danno del fotogramma d'impatto
     */
    public boolean applyMeleeDamageIfNeeded(GameModel model) {
        if (attackDamageApplied) {
            return false;
        }
        Player player = model.getPlayer();
        if (player.getCollisionBounds().intersects(getMeleeAttackBounds())) {
            model.damagePlayer(1, "Morso del Reaper", model.directionFromPlayerTo(this));
            attackDamageApplied = true;
            return true;
        }
        attackDamageApplied = true; // Segna il controllo come eseguito anche quando il colpo manca il bersaglio.
        return false;
    }
}

