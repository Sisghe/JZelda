package jzelda.shop;

import java.util.*;

import jzelda.items.Item;
import jzelda.items.ItemFactory;
import jzelda.model.GameModel;

/** Genera tre offerte diverse all'inizio della partita e le conserva durante l'esplorazione. */
public final class RoomShop {
    /** Esiti distinti del tentativo di acquisto, usati dal modello per scegliere il messaggio. */
    public enum PurchaseResult {
        PURCHASED,
        INSUFFICIENT_FUNDS,
        ALREADY_PURCHASED,
        INVALID_SLOT
    }

    private static final int OFFER_COUNT = 3;
    private static final String[] ITEM_IDS = {
            "healing", "key", "shield", "life_up", "speed", "sword"
    };

    private final ItemFactory itemFactory = new ItemFactory();
    private final Random random = new Random();
    private final List<RoomShopOffer> offers = new ArrayList<>();

    /**
     * Prepara l’istanza con i valori iniziali definiti nei campi.
     */
    public RoomShop() {
        reset();
    }

    /**
     * Genera nuove offerte per una nuova partita.
     */
    public void reset() {
        List<String> candidates = new ArrayList<>();
        Collections.addAll(candidates, ITEM_IDS);
        Collections.shuffle(candidates, random);
        offers.clear();
        for (int index = 0; index < OFFER_COUNT; index++) {
            Item item = itemFactory.createById(candidates.get(index));
            offers.add(new RoomShopOffer(item, 1 + random.nextInt(3)));
        }
    }

    /**
     * Restituisce tre offerte del negozio conservate per la partita. Non modifica lo stato.
     * @return valore di offers; il tipo e il chiamante ne precisano l’uso. Non modifica lo stato
     */
    public List<RoomShopOffer> getOffers() {
        return Collections.unmodifiableList(offers);
    }

    /**
     * Ripristina le offerte senza applicare di nuovo gli effetti degli acquisti.
     *
     * @param itemIds identificativi degli item delle offerte da ripristinare
     * @param prices prezzi delle offerte da ripristinare
     * @param purchased flag di acquisto o lista dei flag nell’ordine delle offerte
     * @throws IllegalArgumentException se i dati non rispettano il contratto o l’operazione delegata non riesce
     */
    public void restoreOffers(List<String> itemIds, List<Integer> prices, List<Boolean> purchased) {
        if (itemIds == null || prices == null || purchased == null || itemIds.size() != OFFER_COUNT
                || prices.size() != OFFER_COUNT || purchased.size() != OFFER_COUNT) {
            throw new IllegalArgumentException("Snapshot offerte stanza non valido");
        }
        List<RoomShopOffer> restored = new ArrayList<>();
        for (int index = 0; index < OFFER_COUNT; index++) {
            RoomShopOffer offer = new RoomShopOffer(itemFactory.createById(itemIds.get(index)), prices.get(index));
            offer.restorePurchased(Boolean.TRUE.equals(purchased.get(index)));
            restored.add(offer);
        }
        offers.clear();
        offers.addAll(restored);
    }

    /**
     * Prova ad acquistare l'offerta associata alla casella della mappa.
     *
     * @param model modello su cui opera il componente
     * @param slotIndex indice dell’offerta da acquistare
     * @return prova ad acquistare l'offerta associata alla casella della mappa
     */
    public PurchaseResult purchase(GameModel model, int slotIndex) {
        if (slotIndex < 0 || slotIndex >= offers.size()) {
            return PurchaseResult.INVALID_SLOT;
        }
        RoomShopOffer offer = offers.get(slotIndex);
        if (offer.isPurchased()) {
            return PurchaseResult.ALREADY_PURCHASED;
        }
        if (!model.getPlayer().spendRupees(offer.getPrice())) {
            return PurchaseResult.INSUFFICIENT_FUNDS;
        }
        offer.getItem().apply(model);
        offer.markPurchased();
        model.addScore(offer.getPrice() * 2);
        return PurchaseResult.PURCHASED;
    }
}
