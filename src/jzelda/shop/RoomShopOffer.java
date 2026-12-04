package jzelda.shop;

import jzelda.items.Item;

/** Offerta del negozio presente in una stanza, conservata per tutta la partita. */
public final class RoomShopOffer {
    private final Item item;
    private final int price;
    private boolean purchased;

    RoomShopOffer(Item item, int price) {
        if (item == null) {
            throw new IllegalArgumentException("Shop item cannot be null");
        }
        if (price < 1 || price > 3) {
            throw new IllegalArgumentException("Room shop price must be between 1 and 3");
        }
        this.item = item;
        this.price = price;
    }

    /**
     * Restituisce oggetto raccoglibile o acquistabile. Non modifica lo stato.
     * @return valore di item; il tipo e il chiamante ne precisano l’uso. Non modifica lo stato
     */
    public Item getItem() {
        return item;
    }

    /**
     * Restituisce prezzo dell’offerta in rupie. Non modifica lo stato.
     * @return valore di price; il tipo e il chiamante ne precisano l’uso. Non modifica lo stato
     */
    public int getPrice() {
        return price;
    }

    /**
     * Restituisce flag di acquisto o lista dei flag nell’ordine delle offerte. Non modifica lo stato.
     * @return valore di purchased; il tipo e il chiamante ne precisano l’uso. Non modifica lo stato
     */
    public boolean isPurchased() {
        return purchased;
    }

    void markPurchased() {
        purchased = true;
    }

    void restorePurchased(boolean restoredPurchased) {
        purchased = restoredPurchased;
    }
}
