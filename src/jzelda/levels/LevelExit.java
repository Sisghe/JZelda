package jzelda.levels;

import java.awt.geom.Rectangle2D;
import jzelda.entities.Direction;

/** Definizione di un'uscita con direzione, area di attivazione e dati della porta. */
public final class LevelExit {
    private final String id;
    private final Rectangle2D.Double bounds;
    private final Direction direction;
    private final String targetLevelId;
    private final String targetExitId;
    private final ExitType type;
    private final boolean requiresKey;
    private final boolean requiresEnemiesDefeated;
    private final boolean initiallyLocked;
    private final String doorStateId;
    private final String visualId;
    private final int mapRow;
    private final int mapColumn;

    /**
     * Crea un'uscita con i dati logici e grafici della porta.
     *
     * @param id identificativo logico dell’oggetto
     * @param bounds rettangolo nelle coordinate del mondo
     * @param direction direzione cardinale dell’operazione
     * @param targetLevelId identificativo esplicito della stanza di destinazione
     * @param targetExitId identificativo dell’uscita di arrivo
     * @param type tipo logico richiesto
     * @param requiresKey true se l’uscita richiede una chiave
     * @param requiresEnemiesDefeated true se il passaggio richiede l’eliminazione dei nemici
     * @param initiallyLocked true se la mappa definisce la porta inizialmente chiusa
     * @param doorStateId identificativo logico condiviso dai due lati della porta
     * @param visualId identificativo grafico della porta
     * @param mapRow riga del marker nella mappa
     * @param mapColumn colonna del marker nella mappa
     * @throws IllegalArgumentException se i dati non rispettano il contratto o l’operazione delegata non riesce
     */
    public LevelExit(String id, Rectangle2D.Double bounds, Direction direction, String targetLevelId,
            String targetExitId, ExitType type, boolean requiresKey, boolean requiresEnemiesDefeated,
            boolean initiallyLocked, String doorStateId, String visualId, int mapRow, int mapColumn) {
        if (id == null || id.trim().isEmpty()) {
            throw new IllegalArgumentException("Exit id cannot be null/empty");
        }
        if (bounds == null) {
            throw new IllegalArgumentException("Exit bounds cannot be null");
        }
        if (direction == null) {
            throw new IllegalArgumentException("Exit direction cannot be null");
        }
        if (type == null) {
            throw new IllegalArgumentException("Exit type cannot be null");
        }
        this.id = id;
        this.bounds = bounds;
        this.direction = direction;
        this.targetLevelId = targetLevelId;
        this.targetExitId = targetExitId;
        this.type = type;
        this.requiresKey = requiresKey;
        this.requiresEnemiesDefeated = requiresEnemiesDefeated;
        this.initiallyLocked = initiallyLocked;
        this.doorStateId = doorStateId;
        this.visualId = visualId;
        this.mapRow = mapRow;
        this.mapColumn = mapColumn;
    }

    /**
     * Restituisce identificativo dell'uscita.
     * @return identificativo dell'uscita
     */
    public String getId() {
        return id;
    }

    /**
     * Restituisce area che attiva il passaggio.
     * @return area che attiva il passaggio
     */
    public Rectangle2D.Double getBounds() {
        return bounds;
    }

    /**
     * Restituisce lato della stanza su cui si trova l'uscita.
     * @return lato della stanza su cui si trova l'uscita
     */
    public Direction getDirection() {
        return direction;
    }

    /**
     * Restituisce stanza di destinazione esplicita, se presente.
     * @return stanza di destinazione esplicita, se presente
     */
    public String getTargetLevelId() {
        return targetLevelId;
    }

    /**
     * Restituisce identificativo dell'uscita di destinazione, se presente.
     * @return identificativo dell'uscita di destinazione, se presente
     */
    public String getTargetExitId() {
        return targetExitId;
    }

    /**
     * Restituisce tipo di transizione.
     * @return tipo di transizione
     */
    public ExitType getType() {
        return type;
    }

    /**
     * Restituisce true se l'uscita richiede una chiave.
     * @return true se l'uscita richiede una chiave
     */
    public boolean isRequiresKey() {
        return requiresKey;
    }

    /**
     * Restituisce true se l'uscita richiede di sconfiggere prima i nemici.
     * @return true se l'uscita richiede di sconfiggere prima i nemici
     */
    public boolean isRequiresEnemiesDefeated() {
        return requiresEnemiesDefeated;
    }

    /**
     * Restituisce true se la mappa definisce la porta inizialmente chiusa. Non modifica lo stato.
     * @return valore di initially locked; il tipo e il chiamante ne precisano l’uso. Non modifica lo stato
     */
    public boolean isInitiallyLocked() {
        return initiallyLocked;
    }

    /**
     * Restituisce identificativo logico condiviso dai due lati della porta. Non modifica lo stato.
     * @return valore di door state id; il tipo e il chiamante ne precisano l’uso. Non modifica lo stato
     */
    public String getDoorStateId() {
        return doorStateId;
    }

    /**
     * Restituisce identificativo grafico della porta. Non modifica lo stato.
     * @return valore di visual id; il tipo e il chiamante ne precisano l’uso. Non modifica lo stato
     */
    public String getVisualId() {
        return visualId;
    }

    /**
     * Restituisce riga del marker nella mappa. Non modifica lo stato.
     * @return valore di map row; il tipo e il chiamante ne precisano l’uso. Non modifica lo stato
     */
    public int getMapRow() {
        return mapRow;
    }

    /**
     * Restituisce colonna del marker nella mappa. Non modifica lo stato.
     * @return valore di map column; il tipo e il chiamante ne precisano l’uso. Non modifica lo stato
     */
    public int getMapColumn() {
        return mapColumn;
    }

}
