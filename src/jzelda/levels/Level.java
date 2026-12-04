package jzelda.levels;

import java.awt.geom.Rectangle2D;
import java.util.*;
import java.util.stream.Stream;
import jzelda.entities.Enemy;
import jzelda.entities.Projectile;
import jzelda.model.GameConfig;

/** Stato di una stanza: collisioni, nemici, oggetti, proiettili e porte. */
public class Level {
    private final int id;
    private final String name;
    private final TileType[][] tiles;
    private final List<Enemy> enemies;
    private final List<ItemDrop> itemDrops;
    private final List<RupeePickup> rupees;
    private final List<RoomObject> roomObjects;
    private final List<Projectile> projectiles = new ArrayList<>();
    private final List<FireHazard> fireHazards = new ArrayList<>();
    private final double startX;
    private final double startY;
    private final List<LevelExit> exits;
    private boolean completed;

    /**
     * Crea una stanza dai dati letti nella mappa.
     *
     * @param id identificativo logico dell’oggetto
     * @param name nome leggibile dell’elemento
     * @param tiles matrice delle caselle della stanza
     * @param enemies nemici della stanza nell’ordine della mappa
     * @param itemDrops oggetti collocati nella stanza
     * @param rupees saldo del giocatore o elenco dei pickup di rupie, secondo il tipo dichiarato
     * @param roomObjects oggetti scenici del negozio letti dalla mappa
     * @param startX coordinata orizzontale di ingresso nella stanza
     * @param startY coordinata verticale di ingresso nella stanza
     * @param exits uscite configurate della stanza
     */
    public Level(int id, String name, TileType[][] tiles, List<Enemy> enemies, List<ItemDrop> itemDrops,
            List<RupeePickup> rupees, List<RoomObject> roomObjects, double startX, double startY,
            List<LevelExit> exits) {
        this.id = id;
        this.name = name;
        this.tiles = tiles;
        this.enemies = new ArrayList<>(enemies);
        this.itemDrops = new ArrayList<>(itemDrops);
        this.rupees = new ArrayList<>(rupees);
        this.roomObjects = new ArrayList<>(roomObjects == null ? List.of() : roomObjects);
        this.startX = startX;
        this.startY = startY;
        this.exits = new ArrayList<>(exits == null ? List.of() : exits);
    }

    /**
     * Restituisce nome da mostrare.
     * @return nome da mostrare
     */
    public String getName() {
        return name;
    }

    /**
     * Restituisce la casella alla riga e colonna indicate; fuori dalla mappa restituisce un muro.
     *
     * @param col indice della colonna, a partire da zero
     * @param row indice della riga, a partire da zero
     * @return la casella alla riga e colonna indicate; fuori dalla mappa restituisce un muro
     */
    public TileType getTile(int col, int row) {
        if (row < 0 || row >= tiles.length || col < 0 || col >= tiles[row].length) {
            return TileType.WALL;
        }
        return tiles[row][col];
    }

    /**
     * Controlla se il rettangolo incontra un ostacolo o esce dalla stanza.
     *
     * @param rectangle rettangolo da controllare per collisioni
     * @return controlla se il rettangolo incontra un ostacolo o esce dalla stanza
     */
    public boolean isBlocked(Rectangle2D rectangle) {
        if (!GameConfig.isInsideRoom(rectangle)) {
            return true;
        }
        int minCol = GameConfig.toTileColumn(rectangle.getMinX());
        int maxCol = GameConfig.toTileColumn(rectangle.getMaxX() - 1);
        int minRow = GameConfig.toTileRow(rectangle.getMinY());
        int maxRow = GameConfig.toTileRow(rectangle.getMaxY() - 1);
        for (int row = minRow; row <= maxRow; row++) {
            for (int col = minCol; col <= maxCol; col++) {
                if (getTile(col, row).isBlocked()) {
                    return true;
                }
            }
        }
        return false;
    }

    /**
     * Applica alla matrice della stanza le aperture delle porte condivise.
     *
     * @param progress progressi condivisi delle porte del dungeon
     */
    public void applyDungeonProgress(DungeonProgress progress) {
        if (progress == null) {
            return;
        }
        for (LevelExit exit : exits) {
            if (!exit.isInitiallyLocked() || !progress.isDoorOpen(exit.getDoorStateId())) {
                continue;
            }
            Rectangle2D bounds = exit.getBounds();
            for (int row = 0; row < tiles.length; row++) {
                for (int col = 0; col < tiles[row].length; col++) {
                    if (tiles[row][col] == TileType.DOOR_LOCKED
                            && bounds.contains(GameConfig.toPlayX(col) + GameConfig.TILE_SIZE / 2.0,
                                    GameConfig.toPlayY(row) + GameConfig.TILE_SIZE / 2.0)) {
                        tiles[row][col] = TileType.EXIT;
                    }
                }
            }
        }
    }

    /**
     * Restituisce elenco non modificabile dei nemici.
     * @return elenco non modificabile dei nemici
     */
    public List<Enemy> getEnemies() {
        return Collections.unmodifiableList(enemies);
    }

    /**
     * Restituisce stream dei nemici ancora vivi.
     * @return stream dei nemici ancora vivi
     */
    public Stream<Enemy> activeEnemies() {
        return enemies.stream().filter(Enemy::isAlive);
    }

    /**
     * Restituisce numero di nemici ancora vivi.
     * @return numero di nemici ancora vivi
     */
    public long countActiveEnemies() {
        return activeEnemies().count();
    }

    /**
     * Restituisce elenco non modificabile degli oggetti.
     * @return elenco non modificabile degli oggetti
     */
    public List<ItemDrop> getItemDrops() {
        return Collections.unmodifiableList(itemDrops);
    }

    /**
     * Restituisce stream degli oggetti non raccolti.
     * @return stream degli oggetti non raccolti
     */
    public Stream<ItemDrop> activeItemDrops() {
        return itemDrops.stream().filter(drop -> !drop.isCollected());
    }

    /**
     * Restituisce elenco non modificabile delle monete.
     * @return elenco non modificabile delle monete
     */
    public List<RupeePickup> getRupees() {
        return Collections.unmodifiableList(rupees);
    }

    /**
     * Restituisce stream delle monete non raccolte.
     * @return stream delle monete non raccolte
     */
    public Stream<RupeePickup> activeRupees() {
        return rupees.stream().filter(rupee -> !rupee.isCollected());
    }

    /**
     * Restituisce oggetti scenici letti dai simboli N, F e C.
     * @return oggetti scenici letti dai simboli N, F e C
     */
    public List<RoomObject> getRoomObjects() {
        return Collections.unmodifiableList(roomObjects);
    }

    /**
     * Restituisce oggetti scenici del tipo richiesto nell'ordine della mappa.
     *
     * @param type tipo logico richiesto
     * @return oggetti scenici del tipo richiesto nell'ordine della mappa
     */
    public List<RoomObject> getRoomObjects(RoomObject.Type type) {
        List<RoomObject> matches = new ArrayList<>();
        for (RoomObject object : roomObjects) {
            if (object.getType() == type) {
                matches.add(object);
            }
        }
        return Collections.unmodifiableList(matches);
    }

    /**
     * Restituisce proiettili aggiornati dal modello.
     * @return proiettili aggiornati dal modello
     */
    public List<Projectile> getProjectiles() {
        return projectiles;
    }

    /**
     * Aggiunge un proiettile alla stanza.
     *
     * @param projectile proiettile da creare o esaminare
     */
    public void addProjectile(Projectile projectile) {
        projectiles.add(projectile);
    }

    /**
     * Rimuove i proiettili non più attivi.
     */
    public void removeInactiveProjectiles() {
        projectiles.removeIf(projectile -> !projectile.isAlive());
    }

    /**
     * Restituisce caselle in fiamme create dalle palle di fuoco.
     * @return caselle in fiamme create dalle palle di fuoco
     */
    public List<FireHazard> getFireHazards() {
        return Collections.unmodifiableList(fireHazards);
    }

    /**
     * Accende una casella o rinnova la durata del fuoco già presente.
     *
     * @param row indice della riga, a partire da zero
     * @param column indice della colonna, a partire da zero
     */
    public void igniteTile(int row, int column) {
        for (FireHazard hazard : fireHazards) {
            if (hazard.getTileRow() == row && hazard.getTileColumn() == column) {
                hazard.refresh();
                return;
            }
        }
        fireHazards.add(new FireHazard(row, column));
    }

    /**
     * Rimuove le fiamme dopo la loro durata di sei secondi.
     */
    public void removeInactiveFireHazards() {
        fireHazards.removeIf(hazard -> !hazard.isAlive());
    }

    /**
     * Restituisce coordinata x iniziale del giocatore.
     * @return coordinata x iniziale del giocatore
     */
    public double getStartX() {
        return startX;
    }

    /**
     * Restituisce coordinata y iniziale del giocatore.
     * @return coordinata y iniziale del giocatore
     */
    public double getStartY() {
        return startY;
    }

    /**
     * Restituisce elenco non modificabile delle uscite.
     * @return elenco non modificabile delle uscite
     */
    public List<LevelExit> getExits() {
        return Collections.unmodifiableList(exits);
    }

    /**
     * Cerca un'uscita tramite il suo identificativo.
     *
     * @param id identificativo logico dell’oggetto
     * @return cerca un'uscita tramite il suo identificativo
     */
    public Optional<LevelExit> findExitById(String id) {
        return exits.stream().filter(exit -> exit.getId().equals(id)).findFirst();
    }

    /**
     * Restituisce l'identificativo del dungeon a cui appartiene la stanza.
     * @return l'identificativo del dungeon a cui appartiene la stanza
     */
    public String getLevelId() {
        return "level" + id;
    }

    /**
     * Restituisce true se la stanza è completata.
     * @return true se la stanza è completata
     */
    public boolean isCompleted() {
        return completed;
    }

    /**
     * Segna la stanza come completata.
     */
    public void markCompleted() {
        completed = true;
    }

    /**
     * Ripristina l'indicatore di completamento della stanza.
     *
     * @param restoredCompleted indicatore di completamento della stanza, da ripristinare dal salvataggio
     */
    public void restoreCompleted(boolean restoredCompleted) {
        completed = restoredCompleted;
    }

    /**
     * Rimuove gli effetti di combattimento transitori non conservati nel salvataggio.
     */
    public void clearTransientCombatObjects() {
        projectiles.clear();
        fireHazards.clear();
    }

}
