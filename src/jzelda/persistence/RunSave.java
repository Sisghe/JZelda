package jzelda.persistence;

import java.util.*;

/** Dati della partita da salvare: contiene solo valori del modello, senza immagini o componenti Swing. */
public final class RunSave {
    private final String profileId;
    private final String avatar;
    private final String currentRoomId;
    private final int score;
    private final long elapsedMs;
    private final boolean minimapVisible;
    private final PlayerData player;
    private final Map<String, RoomData> rooms;
    private final Set<String> openedDoorIds;
    private final Set<String> visitedRooms;
    private final List<OfferData> roomShopOffers;

    /**
     * Costruisce RunSave con i dati ricevuti e inizializza i campi.
     *
     * @param profileId nickname che identifica il profilo
     * @param currentRoomId identificativo della stanza attiva
     * @param score punteggio non negativo
     * @param elapsedMs tempo già trascorso in millisecondi
     * @param minimapVisible true per minimappa completa, false per quella compatta
     * @param player giocatore coinvolto nel calcolo
     * @param rooms snapshot delle stanze indicizzati per identificativo
     * @param openedDoorIds identificativi delle porte aperte
     * @param visitedRooms identificativi delle stanze visitate
     * @param roomShopOffers offerte persistenti del negozio
     */
    public RunSave(String profileId, String currentRoomId,
            int score, long elapsedMs, boolean minimapVisible, PlayerData player,
            Map<String, RoomData> rooms, Set<String> openedDoorIds, Set<String> visitedRooms,
            List<OfferData> roomShopOffers) {
        this(profileId, currentRoomId, score, elapsedMs, minimapVisible, player, rooms,
                openedDoorIds, visitedRooms, roomShopOffers, "");
    }

    /**
     * Conserva l'avatar della partita indipendentemente dalle successive scelte del profilo.
     *
     * @param profileId nickname che identifica il profilo
     * @param currentRoomId identificativo della stanza attiva
     * @param score punteggio non negativo
     * @param elapsedMs tempo già trascorso in millisecondi
     * @param minimapVisible true per minimappa completa, false per quella compatta
     * @param player giocatore coinvolto nel calcolo
     * @param rooms snapshot delle stanze indicizzati per identificativo
     * @param openedDoorIds identificativi delle porte aperte
     * @param visitedRooms identificativi delle stanze visitate
     * @param roomShopOffers offerte persistenti del negozio
     * @param avatar identificativo dell’immagine del profilo
     * @throws IllegalArgumentException se i dati non rispettano il contratto o l’operazione delegata non riesce
     */
    public RunSave(String profileId, String currentRoomId,
            int score, long elapsedMs, boolean minimapVisible, PlayerData player,
            Map<String, RoomData> rooms, Set<String> openedDoorIds, Set<String> visitedRooms,
            List<OfferData> roomShopOffers, String avatar) {
        this.profileId = requireText(profileId, "profileId");
        this.avatar = avatar == null ? "" : avatar;
        this.currentRoomId = requireText(currentRoomId, "currentRoomId");
        if (score < 0 || elapsedMs < 0 || player == null) {
            throw new IllegalArgumentException("Run save con valori negativi o player mancante");
        }
        this.score = score;
        this.elapsedMs = elapsedMs;
        this.minimapVisible = minimapVisible;
        this.player = player;
        this.rooms = Collections.unmodifiableMap(new LinkedHashMap<>(rooms));
        this.openedDoorIds = Collections.unmodifiableSet(new LinkedHashSet<>(openedDoorIds));
        this.visitedRooms = Collections.unmodifiableSet(new LinkedHashSet<>(visitedRooms));
        this.roomShopOffers = Collections.unmodifiableList(new ArrayList<>(roomShopOffers));
    }

    private static String requireText(String value, String field) {
        if (value == null || value.trim().isEmpty()) {
            throw new IllegalArgumentException("Campo salvataggio mancante: " + field);
        }
        return value.trim();
    }

    /**
     * Restituisce nickname che identifica il profilo. Non modifica lo stato.
     * @return nickname che identifica il profilo. Non modifica lo stato
     */
    public String getProfileId() { return profileId; }
    /**
     * Restituisce identificativo dell’immagine del profilo. Non modifica lo stato.
     * @return identificativo dell’immagine del profilo. Non modifica lo stato
     */
    public String getAvatar() { return avatar; }
    /**
     * Restituisce identificativo della stanza attiva. Non modifica lo stato.
     * @return valore di current room id; il tipo e il chiamante ne precisano l’uso. Non modifica lo stato
     */
    public String getCurrentRoomId() { return currentRoomId; }
    /**
     * Restituisce punteggio non negativo. Non modifica lo stato.
     * @return punteggio non negativo. Non modifica lo stato
     */
    public int getScore() { return score; }
    /**
     * Restituisce tempo già trascorso in millisecondi. Non modifica lo stato.
     * @return valore di elapsed ms; il tipo e il chiamante ne precisano l’uso. Non modifica lo stato
     */
    public long getElapsedMs() { return elapsedMs; }
    /**
     * Restituisce true per minimappa completa, false per quella compatta. Non modifica lo stato.
     * @return valore di minimap visible; il tipo e il chiamante ne precisano l’uso. Non modifica lo stato
     */
    public boolean isMinimapVisible() { return minimapVisible; }
    /**
     * Restituisce giocatore coinvolto nel calcolo. Non modifica lo stato.
     * @return giocatore coinvolto nel calcolo. Non modifica lo stato
     */
    public PlayerData getPlayer() { return player; }
    /**
     * Restituisce snapshot delle stanze indicizzati per identificativo. Non modifica lo stato.
     * @return valore di rooms; il tipo e il chiamante ne precisano l’uso. Non modifica lo stato
     */
    public Map<String, RoomData> getRooms() { return rooms; }
    /**
     * Restituisce identificativi delle porte aperte. Non modifica lo stato.
     * @return valore di opened door ids; il tipo e il chiamante ne precisano l’uso. Non modifica lo stato
     */
    public Set<String> getOpenedDoorIds() { return openedDoorIds; }
    /**
     * Restituisce identificativi delle stanze visitate. Non modifica lo stato.
     * @return valore di visited rooms; il tipo e il chiamante ne precisano l’uso. Non modifica lo stato
     */
    public Set<String> getVisitedRooms() { return visitedRooms; }
    /**
     * Restituisce offerte persistenti del negozio. Non modifica lo stato.
     * @return valore di room shop offers; il tipo e il chiamante ne precisano l’uso. Non modifica lo stato
     */
    public List<OfferData> getRoomShopOffers() { return roomShopOffers; }

    /** Stato del giocatore, inclusi i tempi residui dei potenziamenti. */
    public static final class PlayerData {
        private final double x;
        private final double y;
        private final int health;
        private final int maxHealth;
        private final int lives;
        private final int rupees;
        private final String direction;
        private final boolean swordEquipped;
        private final int shieldBlocksRemaining;
        private final long speedBoostMs;
        private final long invulnerableMs;
        private final long attackCooldownMs;
        private final long frameClockMs;
        private final Map<String, Integer> inventory;

        /**
         * Costruisce RunSave.PlayerData con i dati ricevuti e inizializza i campi dopo aver verificato la validità degli argomenti.
         *
         * @param x coordinata orizzontale in pixel del mondo
         * @param y coordinata verticale in pixel del mondo
         * @param health salute attuale
         * @param maxHealth salute massima raggiunta
         * @param lives vite residue
         * @param rupees saldo del giocatore o elenco dei pickup di rupie, secondo il tipo dichiarato
         * @param direction direzione cardinale dell’operazione
         * @param swordEquipped indicatore della spada equipaggiata
         * @param shieldBlocksRemaining parate dello scudo ancora disponibili
         * @param speedBoostMs durata residua del potenziamento di velocità
         * @param invulnerableMs durata residua dell’immunità ai danni
         * @param attackCooldownMs attesa residua prima del prossimo attacco, in millisecondi
         * @param frameClockMs tempo dell’animazione ordinaria in millisecondi
         * @param inventory quantità degli oggetti posseduti, indicizzate per identificativo
         * @throws IllegalArgumentException se i dati non rispettano il contratto o l’operazione delegata non riesce
         */
        public PlayerData(double x, double y, int health, int maxHealth, int lives, int rupees,
                String direction, boolean swordEquipped, int shieldBlocksRemaining, long speedBoostMs,
                long invulnerableMs, long attackCooldownMs, long frameClockMs, Map<String, Integer> inventory) {
            if (!Double.isFinite(x) || !Double.isFinite(y) || health < 0 || maxHealth < 1 || health > maxHealth
                    || lives < 0 || rupees < 0 || shieldBlocksRemaining < 0 || speedBoostMs < 0
                    || invulnerableMs < 0 || attackCooldownMs < 0 || frameClockMs < 0) {
                throw new IllegalArgumentException("Stato player non valido nel salvataggio");
            }
            this.x = x;
            this.y = y;
            this.health = health;
            this.maxHealth = maxHealth;
            this.lives = lives;
            this.rupees = rupees;
            this.direction = requireText(direction, "player.direction");
            this.swordEquipped = swordEquipped;
            this.shieldBlocksRemaining = shieldBlocksRemaining;
            this.speedBoostMs = speedBoostMs;
            this.invulnerableMs = invulnerableMs;
            this.attackCooldownMs = attackCooldownMs;
            this.frameClockMs = frameClockMs;
            this.inventory = Collections.unmodifiableMap(new LinkedHashMap<>(inventory));
        }

        /**
         * Restituisce coordinata orizzontale in pixel del mondo. Non modifica lo stato.
         * @return coordinata orizzontale in pixel del mondo. Non modifica lo stato
         */
        public double getX() { return x; }
        /**
         * Restituisce coordinata verticale in pixel del mondo. Non modifica lo stato.
         * @return coordinata verticale in pixel del mondo. Non modifica lo stato
         */
        public double getY() { return y; }
        /**
         * Restituisce salute attuale. Non modifica lo stato.
         * @return salute attuale. Non modifica lo stato
         */
        public int getHealth() { return health; }
        /**
         * Restituisce salute massima raggiunta. Non modifica lo stato.
         * @return valore di max health; il tipo e il chiamante ne precisano l’uso. Non modifica lo stato
         */
        public int getMaxHealth() { return maxHealth; }
        /**
         * Restituisce vite residue. Non modifica lo stato.
         * @return valore di lives; il tipo e il chiamante ne precisano l’uso. Non modifica lo stato
         */
        public int getLives() { return lives; }
        /**
         * Restituisce saldo del giocatore o elenco dei pickup di rupie, secondo il tipo dichiarato. Non modifica lo stato.
         * @return valore di rupees; il tipo e il chiamante ne precisano l’uso. Non modifica lo stato
         */
        public int getRupees() { return rupees; }
        /**
         * Restituisce direzione cardinale dell’operazione. Non modifica lo stato.
         * @return direzione cardinale dell’operazione. Non modifica lo stato
         */
        public String getDirection() { return direction; }
        /**
         * Restituisce indicatore della spada equipaggiata. Non modifica lo stato.
         * @return valore di sword equipped; il tipo e il chiamante ne precisano l’uso. Non modifica lo stato
         */
        public boolean isSwordEquipped() { return swordEquipped; }
        /**
         * Restituisce parate dello scudo ancora disponibili. Non modifica lo stato.
         * @return valore di shield blocks remaining; il tipo e il chiamante ne precisano l’uso. Non modifica lo stato
         */
        public int getShieldBlocksRemaining() { return shieldBlocksRemaining; }
        /**
         * Restituisce durata residua del potenziamento di velocità. Non modifica lo stato.
         * @return valore di speed boost ms; il tipo e il chiamante ne precisano l’uso. Non modifica lo stato
         */
        public long getSpeedBoostMs() { return speedBoostMs; }
        /**
         * Restituisce durata residua dell’immunità ai danni. Non modifica lo stato.
         * @return valore di invulnerable ms; il tipo e il chiamante ne precisano l’uso. Non modifica lo stato
         */
        public long getInvulnerableMs() { return invulnerableMs; }
        /**
         * Restituisce attesa residua prima del prossimo attacco, in millisecondi. Non modifica lo stato.
         * @return valore di attack cooldown ms; il tipo e il chiamante ne precisano l’uso. Non modifica lo stato
         */
        public long getAttackCooldownMs() { return attackCooldownMs; }
        /**
         * Restituisce tempo dell’animazione ordinaria in millisecondi. Non modifica lo stato.
         * @return valore di frame clock ms; il tipo e il chiamante ne precisano l’uso. Non modifica lo stato
         */
        public long getFrameClockMs() { return frameClockMs; }
        /**
         * Restituisce quantità degli oggetti posseduti, indicizzate per identificativo. Non modifica lo stato.
         * @return valore di inventory; il tipo e il chiamante ne precisano l’uso. Non modifica lo stato
         */
        public Map<String, Integer> getInventory() { return inventory; }
    }

    /** Stato del nemico, associato alla posizione nell'elenco della mappa. */
    public static final class EnemyData {
        private final String type;
        private final double x;
        private final double y;
        private final int health;
        private final String direction;

        /**
         * Costruisce RunSave.EnemyData con i dati ricevuti e inizializza i campi dopo aver verificato la validità degli argomenti.
         *
         * @param type tipo logico richiesto
         * @param x coordinata orizzontale in pixel del mondo
         * @param y coordinata verticale in pixel del mondo
         * @param health salute attuale
         * @param direction direzione cardinale dell’operazione
         * @throws IllegalArgumentException se i dati non rispettano il contratto o l’operazione delegata non riesce
         */
        public EnemyData(String type, double x, double y, int health, String direction) {
            if (!Double.isFinite(x) || !Double.isFinite(y) || health < 0) {
                throw new IllegalArgumentException("Stato nemico non valido");
            }
            this.type = requireText(type, "enemy.type");
            this.x = x;
            this.y = y;
            this.health = health;
            this.direction = requireText(direction, "enemy.direction");
        }

        /**
         * Restituisce tipo logico richiesto. Non modifica lo stato.
         * @return tipo logico richiesto. Non modifica lo stato
         */
        public String getType() { return type; }
        /**
         * Restituisce coordinata orizzontale in pixel del mondo. Non modifica lo stato.
         * @return coordinata orizzontale in pixel del mondo. Non modifica lo stato
         */
        public double getX() { return x; }
        /**
         * Restituisce coordinata verticale in pixel del mondo. Non modifica lo stato.
         * @return coordinata verticale in pixel del mondo. Non modifica lo stato
         */
        public double getY() { return y; }
        /**
         * Restituisce salute attuale. Non modifica lo stato.
         * @return salute attuale. Non modifica lo stato
         */
        public int getHealth() { return health; }
        /**
         * Restituisce direzione cardinale dell’operazione. Non modifica lo stato.
         * @return direzione cardinale dell’operazione. Non modifica lo stato
         */
        public String getDirection() { return direction; }
    }

    /** Stato persistente di una stanza del dungeon. */
    public static final class RoomData {
        private final boolean completed;
        private final List<EnemyData> enemies;
        private final List<Boolean> collectedItems;
        private final List<Boolean> collectedRupees;

        /**
         * Costruisce RunSave.RoomData con i dati ricevuti e inizializza i campi.
         *
         * @param completed indicatore di completamento della stanza
         * @param enemies nemici della stanza nell’ordine della mappa
         * @param collectedItems flag di raccolta degli item nell’ordine della mappa
         * @param collectedRupees flag di raccolta delle rupie nell’ordine della mappa
         */
        public RoomData(boolean completed, List<EnemyData> enemies, List<Boolean> collectedItems,
                List<Boolean> collectedRupees) {
            this.completed = completed;
            this.enemies = Collections.unmodifiableList(new ArrayList<>(enemies));
            this.collectedItems = Collections.unmodifiableList(new ArrayList<>(collectedItems));
            this.collectedRupees = Collections.unmodifiableList(new ArrayList<>(collectedRupees));
        }

        /**
         * Restituisce indicatore di completamento della stanza. Non modifica lo stato.
         * @return valore di completed; il tipo e il chiamante ne precisano l’uso. Non modifica lo stato
         */
        public boolean isCompleted() { return completed; }
        /**
         * Restituisce nemici della stanza nell’ordine della mappa. Non modifica lo stato.
         * @return valore di enemies; il tipo e il chiamante ne precisano l’uso. Non modifica lo stato
         */
        public List<EnemyData> getEnemies() { return enemies; }
        /**
         * Restituisce flag di raccolta degli item nell’ordine della mappa. Non modifica lo stato.
         * @return valore di collected items; il tipo e il chiamante ne precisano l’uso. Non modifica lo stato
         */
        public List<Boolean> getCollectedItems() { return collectedItems; }
        /**
         * Restituisce flag di raccolta delle rupie nell’ordine della mappa. Non modifica lo stato.
         * @return valore di collected rupees; il tipo e il chiamante ne precisano l’uso. Non modifica lo stato
         */
        public List<Boolean> getCollectedRupees() { return collectedRupees; }
    }

    /** Stato di un'offerta del negozio fisico. */
    public static final class OfferData {
        private final String itemId;
        private final int price;
        private final boolean purchased;

        /**
         * Costruisce RunSave.OfferData con i dati ricevuti e inizializza i campi dopo aver verificato la validità degli argomenti.
         *
         * @param itemId identificativo del tipo di item
         * @param price prezzo dell’offerta in rupie
         * @param purchased flag di acquisto o lista dei flag nell’ordine delle offerte
         * @throws IllegalArgumentException se i dati non rispettano il contratto o l’operazione delegata non riesce
         */
        public OfferData(String itemId, int price, boolean purchased) {
            this.itemId = requireText(itemId, "offer.itemId");
            if (price < 1 || price > 3) {
                throw new IllegalArgumentException("Prezzo offerta stanza non valido");
            }
            this.price = price;
            this.purchased = purchased;
        }

        /**
         * Restituisce identificativo del tipo di item. Non modifica lo stato.
         * @return valore di item id; il tipo e il chiamante ne precisano l’uso. Non modifica lo stato
         */
        public String getItemId() { return itemId; }
        /**
         * Restituisce prezzo dell’offerta in rupie. Non modifica lo stato.
         * @return valore di price; il tipo e il chiamante ne precisano l’uso. Non modifica lo stato
         */
        public int getPrice() { return price; }
        /**
         * Restituisce flag di acquisto o lista dei flag nell’ordine delle offerte. Non modifica lo stato.
         * @return valore di purchased; il tipo e il chiamante ne precisano l’uso. Non modifica lo stato
         */
        public boolean isPurchased() { return purchased; }
    }
}
