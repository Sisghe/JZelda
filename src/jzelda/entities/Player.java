package jzelda.entities;

import java.awt.geom.Rectangle2D;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;
import jzelda.model.GameConfig;

/** Conserva salute, vite, inventario, equipaggiamento e contatori del giocatore. */
public class Player extends Entity {
    private static final int BASE_SPEED = 4;
    private static final int UNARMED_ATTACK_REACH = 18;
    private static final int SWORD_ATTACK_REACH = 30;
    private static final int UNARMED_ATTACK_DAMAGE = 1;
    private static final int SWORD_ATTACK_DAMAGE = 2;

    private int maxHealth = 6;
    private int lives = GameConfig.STARTING_LIVES;
    private int rupees;
    private Direction direction = Direction.DOWN;
    private boolean swordEquipped;
    private long attackCooldownMs;
    private long invulnerableMs;
    private int shieldBlocksRemaining;
    private long speedBoostMs;
    private long frameClockMs;
    private final Map<String, Integer> inventory = new LinkedHashMap<>();

    /** Pixel di margine orizzontale usati dalla hitbox di movimento. */
    private static final int COLLISION_LEFT_INSET = 4;
    private static final int COLLISION_RIGHT_INSET = 4;
    /** Margini verticali: lascia visibili cappello/capo e limita l'invasione del muro con il corpo. */
    private static final int COLLISION_TOP_INSET = 20;
    private static final int COLLISION_BOTTOM_INSET = 0;

    /**
     * Crea il giocatore nella posizione indicata.
     *
     * @param x coordinata orizzontale in pixel del mondo
     * @param y coordinata verticale in pixel del mondo
     */
    public Player(double x, double y) {
        super(x, y, 24, 24, 6, "player");
    }

    /**
     * Aggiorna i tempi di attesa, i potenziamenti e l'animazione.
     *
     * @param deltaMs tempo trascorso in millisecondi
     */
    public void updateTimers(long deltaMs) {
        attackCooldownMs = Math.max(0, attackCooldownMs - deltaMs);
        invulnerableMs = Math.max(0, invulnerableMs - deltaMs);
        speedBoostMs = Math.max(0, speedBoostMs - deltaMs);
        frameClockMs += Math.max(0, deltaMs);
    }

    /**
     * Le cure non superano la salute massima del giocatore.
     *
     * @param amount quantità da applicare
     */
    @Override
    public void heal(int amount) {
        if (amount > 0) {
            setHealth((int) Math.min((long) maxHealth, (long) getHealth() + amount));
        }
    }

    /**
     * Ripristina tutta la salute e azzera l'invulnerabilità temporanea.
     */
    public void restoreFullHealth() {
        setHealth(maxHealth);
        invulnerableMs = 0;
    }

    /**
     * Restituisce salute massima.
     * @return salute massima
     */
    public int getMaxHealth() {
        return maxHealth;
    }

    /**
     * Aumenta la salute massima e cura della stessa quantità.
     *
     * @param amount quantità da applicare
     */
    public void increaseMaxHealth(int amount) {
        if (amount > 0) {
            maxHealth += amount;
            heal(amount);
        }
    }

    /**
     * Restituisce vite rimaste nella partita.
     * @return vite rimaste nella partita
     */
    public int getLives() {
        return lives;
    }

    /**
     * Consuma una vita quando il giocatore muore.
     */
    public void loseLife() {
        lives = Math.max(0, lives - 1);
    }

    /**
     * Restituisce rupie possedute.
     * @return rupie possedute
     */
    public int getRupees() {
        return rupees;
    }

    /**
     * Aggiunge rupie al saldo.
     *
     * @param amount quantità da applicare
     */
    public void addRupees(int amount) {
        if (amount > 0) {
            rupees += amount;
        }
    }

    /**
     * Spende le rupie solo se il prezzo è valido e il saldo è sufficiente.
     *
     * @param amount quantità da applicare
     * @return spende le rupie solo se il prezzo è valido e il saldo è sufficiente
     */
    public boolean spendRupees(int amount) {
        if (amount >= 0 && amount <= rupees) {
            rupees -= amount;
            return true;
        }
        return false;
    }

    /**
     * Restituisce direzione di movimento e attacco.
     * @return direzione di movimento e attacco
     */
    public Direction getDirection() {
        return direction;
    }

    /**
     * Cambia la direzione ignorando Direction.NONE.
     *
     * @param direction direzione cardinale dell’operazione
     */
    public void setDirection(Direction direction) {
        if (direction != null && direction != Direction.NONE) {
            this.direction = direction;
        }
    }

    /**
     * Restituisce la breve area di interazione davanti al giocatore.
     * @return la breve area di interazione davanti al giocatore
     */
    public Rectangle2D.Double getInteractionBounds() {
        return forwardBounds(8);
    }

    /**
     * Restituisce velocità corrente, incluso l'eventuale potenziamento.
     * @return velocità corrente, incluso l'eventuale potenziamento
     */
    public int getSpeed() {
        return speedBoostMs > 0 ? BASE_SPEED + 2 : BASE_SPEED;
    }

    /**
     * Restituisce true se il giocatore può iniziare un altro attacco.
     * @return true se il giocatore può iniziare un altro attacco
     */
    public boolean canAttack() {
        return attackCooldownMs <= 0;
    }

    /**
     * Avvia il tempo di attesa fra due attacchi.
     */
    public void resetAttackCooldown() {
        attackCooldownMs = 280;
    }

    /**
     * Restituisce true se il giocatore è temporaneamente immune ai danni.
     * @return true se il giocatore è temporaneamente immune ai danni
     */
    public boolean isInvulnerable() {
        return invulnerableMs > 0;
    }

    /**
     * Concede invulnerabilità per la durata indicata in millisecondi.
     *
     * @param durationMs durata in millisecondi
     */
    public void grantInvulnerability(long durationMs) {
        invulnerableMs = Math.max(invulnerableMs, durationMs);
    }

    /**
     * Restituisce true se lo scudo può ancora parare.
     * @return true se lo scudo può ancora parare
     */
    public boolean hasShield() {
        return shieldBlocksRemaining > 0;
    }

    /**
     * Equipaggia lo scudo con tre parate disponibili.
     */
    public void equipShield() {
        if (shieldBlocksRemaining <= 0) {
            shieldBlocksRemaining = 3;
        }
    }

    /**
     * Consuma una parata se il colpo arriva frontalmente.
     *
     * @param sourceDirection lato da cui arriva il danno; null per danno senza direzione
     * @return consuma una parata se il colpo arriva frontalmente
     */
    public boolean parryHit(Direction sourceDirection) {
        if (!hasShield() || sourceDirection == null || sourceDirection != direction) {
            return false;
        }
        shieldBlocksRemaining--;
        return true;
    }

    /**
     * Attiva un aumento temporaneo della velocità.
     *
     * @param durationMs durata in millisecondi
     */
    public void activateSpeedBoost(long durationMs) {
        speedBoostMs = Math.max(speedBoostMs, durationMs);
    }

    /**
     * Equipaggia la spada per tutta la partita.
     */
    public void equipSword() {
        swordEquipped = true;
    }

    /**
     * Restituisce true se la spada è equipaggiata.
     * @return true se la spada è equipaggiata
     */
    public boolean hasSwordEquipped() {
        return swordEquipped;
    }

    /**
     * Restituisce danno dell'arma attualmente equipaggiata.
     * @return danno dell'arma attualmente equipaggiata
     */
    public int getAttackDamage() {
        return swordEquipped ? SWORD_ATTACK_DAMAGE : UNARMED_ATTACK_DAMAGE;
    }

    /**
     * Aggiunge la quantità indicata all'inventario.
     *
     * @param key chiave logica del dato richiesto
     * @param amount quantità da applicare
     */
    public void addInventory(String key, int amount) {
        if (key != null && !key.trim().isEmpty() && amount > 0) {
            inventory.merge(key.trim(), amount, Integer::sum);
        }
    }

    /**
     * Consuma oggetti dall'inventario solo se la quantità è disponibile.
     *
     * @param key chiave logica del dato richiesto
     * @param amount quantità da applicare
     * @return consuma oggetti dall'inventario solo se la quantità è disponibile
     */
    public boolean consumeInventory(String key, int amount) {
        if (key == null || key.trim().isEmpty() || amount <= 0) {
            return false;
        }
        String normalizedKey = key.trim();
        int current = inventory.getOrDefault(normalizedKey, 0);
        if (current >= amount) {
            if (current == amount) {
                inventory.remove(normalizedKey);
            } else {
                inventory.put(normalizedKey, current - amount);
            }
            return true;
        }
        return false;
    }

    /**
     * Restituisce copia non modificabile dell'inventario.
     * @return copia non modificabile dell'inventario
     */
    public Map<String, Integer> getInventory() {
        return Collections.unmodifiableMap(new LinkedHashMap<>(inventory));
    }

    /**
     * Restituisce parate dello scudo ancora disponibili. Non modifica lo stato.
     * @return valore di shield blocks remaining; il tipo e il chiamante ne precisano l’uso. Non modifica lo stato
     */
    public int getShieldBlocksRemaining() {
        return shieldBlocksRemaining;
    }

    /**
     * Restituisce durata residua del potenziamento di velocità. Non modifica lo stato.
     * @return valore di speed boost ms; il tipo e il chiamante ne precisano l’uso. Non modifica lo stato
     */
    public long getSpeedBoostMs() {
        return speedBoostMs;
    }

    /**
     * Restituisce durata residua dell’immunità ai danni. Non modifica lo stato.
     * @return valore di invulnerable ms; il tipo e il chiamante ne precisano l’uso. Non modifica lo stato
     */
    public long getInvulnerableMs() {
        return invulnerableMs;
    }

    /**
     * Restituisce attesa residua prima del prossimo attacco, in millisecondi. Non modifica lo stato.
     * @return valore di attack cooldown ms; il tipo e il chiamante ne precisano l’uso. Non modifica lo stato
     */
    public long getAttackCooldownMs() {
        return attackCooldownMs;
    }

    /**
     * Restituisce tempo dell’animazione ordinaria in millisecondi. Non modifica lo stato.
     * @return valore di frame clock ms; il tipo e il chiamante ne precisano l’uso. Non modifica lo stato
     */
    public long getFrameClockMs() {
        return frameClockMs;
    }

    /**
     * Ripristina lo stato del giocatore senza applicare di nuovo gli effetti degli oggetti.
     *
     * @param health salute attuale
     * @param restoredMaxHealth salute massima raggiunta, da ripristinare dal salvataggio
     * @param restoredLives vite residue, da ripristinare dal salvataggio
     * @param restoredRupees saldo del giocatore o elenco dei pickup di rupie, secondo il tipo dichiarato, da ripristinare dal salvataggio
     * @param restoredDirection direzione cardinale dell’operazione, da ripristinare dal salvataggio
     * @param restoredSwordEquipped indicatore della spada equipaggiata, da ripristinare dal salvataggio
     * @param restoredShieldBlocks parate dello scudo ancora disponibili, da ripristinare dal salvataggio
     * @param restoredSpeedBoostMs durata residua del potenziamento di velocità, da ripristinare dal salvataggio
     * @param restoredInvulnerableMs durata residua dell’immunità ai danni, da ripristinare dal salvataggio
     * @param restoredAttackCooldownMs attesa residua prima del prossimo attacco, in millisecondi, da ripristinare dal salvataggio
     * @param restoredFrameClockMs tempo dell’animazione ordinaria in millisecondi, da ripristinare dal salvataggio
     * @param restoredInventory quantità degli oggetti posseduti, indicizzate per identificativo, da ripristinare dal salvataggio
     * @throws IllegalArgumentException se i dati non rispettano il contratto o l’operazione delegata non riesce
     */
    public void restorePersistentState(int health, int restoredMaxHealth, int restoredLives, int restoredRupees,
            Direction restoredDirection, boolean restoredSwordEquipped, int restoredShieldBlocks,
            long restoredSpeedBoostMs, long restoredInvulnerableMs, long restoredAttackCooldownMs,
            long restoredFrameClockMs, Map<String, Integer> restoredInventory) {
        if (restoredMaxHealth < 1 || health < 0 || health > restoredMaxHealth || restoredLives < 0
                || restoredRupees < 0 || restoredDirection == null || restoredDirection == Direction.NONE
                || restoredShieldBlocks < 0 || restoredSpeedBoostMs < 0 || restoredInvulnerableMs < 0
                || restoredAttackCooldownMs < 0 || restoredFrameClockMs < 0 || restoredInventory == null) {
            throw new IllegalArgumentException("Stato persistente player non valido");
        }
        for (Map.Entry<String, Integer> entry : restoredInventory.entrySet()) {
            if (entry.getKey() == null || entry.getKey().trim().isEmpty() || entry.getValue() == null
                    || entry.getValue() <= 0) {
                throw new IllegalArgumentException("Inventario persistente non valido");
            }
        }
        maxHealth = restoredMaxHealth;
        setHealth(health);
        lives = restoredLives;
        rupees = restoredRupees;
        direction = restoredDirection;
        swordEquipped = restoredSwordEquipped;
        shieldBlocksRemaining = restoredShieldBlocks;
        speedBoostMs = restoredSpeedBoostMs;
        invulnerableMs = restoredInvulnerableMs;
        attackCooldownMs = restoredAttackCooldownMs;
        frameClockMs = restoredFrameClockMs;
        inventory.clear();
        inventory.putAll(restoredInventory);
    }

    /**
     * Restituisce fotogramma 0 o 1 calcolato dal tempo trascorso.
     * @return fotogramma 0 o 1 calcolato dal tempo trascorso
     */
    public int getAnimationFrame() {
        return (int) ((frameClockMs / 180) % 2);
    }

    /**
     * Restituisce valore di collision bounds; il tipo e il chiamante ne precisano l’uso. Non modifica lo stato.
     * @return valore di collision bounds; il tipo e il chiamante ne precisano l’uso. Non modifica lo stato
     */
    @Override
    public Rectangle2D.Double getCollisionBounds() {
        return new Rectangle2D.Double(
                getX() + COLLISION_LEFT_INSET,
                getY() + COLLISION_TOP_INSET,
                getWidth() - COLLISION_LEFT_INSET - COLLISION_RIGHT_INSET,
                getHeight() - COLLISION_TOP_INSET - COLLISION_BOTTOM_INSET);
    }

    /**
     * Restituisce rettangolo occupato dall'attacco corrente.
     * @return rettangolo occupato dall'attacco corrente
     */
    public Rectangle2D.Double getAttackBounds() {
        int reach = swordEquipped ? SWORD_ATTACK_REACH : UNARMED_ATTACK_REACH;
        return forwardBounds(reach);
    }

    /** Calcola una fascia davanti alla hitbox; la portata distingue interazione e attacco. */
    private Rectangle2D.Double forwardBounds(int reach) {
        Rectangle2D.Double body = getCollisionBounds();
        if (direction == Direction.UP) {
            return new Rectangle2D.Double(body.x, body.y - reach, body.width, reach);
        }
        if (direction == Direction.DOWN) {
            return new Rectangle2D.Double(body.x, body.y + body.height, body.width, reach);
        }
        if (direction == Direction.LEFT) {
            return new Rectangle2D.Double(body.x - reach, body.y, reach, body.height);
        }
        if (direction == Direction.RIGHT) {
            return new Rectangle2D.Double(body.x + body.width, body.y, reach, body.height);
        }
        return new Rectangle2D.Double(body.x, body.y, body.width, body.height);
    }
}
