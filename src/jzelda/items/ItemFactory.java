package jzelda.items;

/** Factory degli oggetti usati nelle mappe e nel negozio. */
public class ItemFactory {
    /**
     * Crea un oggetto dal simbolo H, K, S, L, B o T; rifiuta i simboli sconosciuti.
     *
     * @param code simbolo della mappa o codice del tasto, secondo il chiamante
     * @return crea un oggetto dal simbolo H, K, S, L, B o T; rifiuta i simboli sconosciuti
     * @throws IllegalArgumentException se i dati non rispettano il contratto o l’operazione delegata non riesce
     */
    public Item createItem(char code) {
        switch (code) {
        case 'H':
            return new HealingItem();
        case 'K':
            return new KeyItem();
        case 'S':
            return new ShieldItem();
        case 'L':
            return new LifeUpItem();
        case 'B':
            return new SpeedBoostItem();
        case 'T':
            return new SwordItem();
        default:
            throw new IllegalArgumentException("Codice item non supportato: " + code);
        }
    }

    /**
     * Crea un oggetto dal suo identificativo.
     *
     * @param id identificativo logico dell’oggetto
     * @return crea un oggetto dal suo identificativo
     * @throws IllegalArgumentException se i dati non rispettano il contratto o l’operazione delegata non riesce
     */
    public Item createById(String id) {
        if ("healing".equals(id)) {
            return new HealingItem();
        }
        if ("key".equals(id)) {
            return new KeyItem();
        }
        if ("shield".equals(id)) {
            return new ShieldItem();
        }
        if ("life_up".equals(id)) {
            return new LifeUpItem();
        }
        if ("speed".equals(id)) {
            return new SpeedBoostItem();
        }
        if ("sword".equals(id)) {
            return new SwordItem();
        }
        throw new IllegalArgumentException("Id item non supportato: " + id);
    }
}
