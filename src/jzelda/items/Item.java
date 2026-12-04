package jzelda.items;

import jzelda.model.GameModel;

/** Dati comuni degli oggetti; ogni sottoclasse applica un effetto diverso. */
public abstract class Item {
    private final String id;
    private final String name;
    private final String spriteKey;

    /**
     * Costruisce Item con i dati ricevuti e inizializza i campi.
     *
     * @param id identificativo logico dell’oggetto
     * @param name nome leggibile dell’elemento
     * @param spriteKey chiave logica dello sprite, senza immagine nel modello
     */
    protected Item(String id, String name, String spriteKey) {
        this.id = id;
        this.name = name;
        this.spriteKey = spriteKey;
    }

    /**
     * Applica al giocatore l’effetto di Item e aggiorna inventario ed eventuale audio secondo la regola dell’oggetto. Viene richiamato alla raccolta o all’acquisto.
     *
     * @param model modello su cui opera il componente
     */
    public abstract void apply(GameModel model);

    /**
     * Restituisce identificativo logico dell’oggetto. Non modifica lo stato.
     * @return valore di id; il tipo e il chiamante ne precisano l’uso. Non modifica lo stato
     */
    public String getId() {
        return id;
    }

    /**
     * Restituisce l’identificativo del componente, usato per riconoscerlo e descriverlo.
     * @return l’identificativo del componente, usato per riconoscerlo e descriverlo
     */
    public String getName() {
        return name;
    }

    /**
     * Restituisce chiave logica dello sprite, senza immagine nel modello. Non modifica lo stato.
     * @return chiave logica dello sprite, senza immagine nel modello. Non modifica lo stato
     */
    public String getSpriteKey() {
        return spriteKey;
    }
}
