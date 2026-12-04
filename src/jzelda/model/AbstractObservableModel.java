package jzelda.model;

import java.util.ArrayList;
import java.util.List;

/** Notifica gli osservatori su una copia dell'elenco, così eventuali rimozioni non interrompono la notifica. */
public abstract class AbstractObservableModel {
    private final List<ModelObserver> observers = new ArrayList<>();

    /**
     * Registra un osservatore non nullo soltanto se non è già presente: la stessa vista riceve una sola notifica per evento.
     *
     * @param observer destinatario degli eventi del modello
     */
    public void addObserver(ModelObserver observer) {
        if (observer != null && !observers.contains(observer)) {
            observers.add(observer);
        }
    }

    /**
     * Rimuove l’osservatore dall’elenco; le notifiche successive non lo chiameranno più.
     *
     * @param observer destinatario degli eventi del modello
     */
    public void removeObserver(ModelObserver observer) {
        observers.remove(observer);
    }

    /**
     * Costruisce un ModelEvent e chiama onModelChanged su una copia dell’elenco. Un osservatore può quindi rimuoversi durante la notifica senza interrompere l’iterazione.
     *
     * @param type tipo logico richiesto
     * @param message messaggio associato all’operazione
     */
    public void notifyObservers(String type, String message) {
        ModelEvent event = new ModelEvent(type, message, this);
        for (ModelObserver observer : new ArrayList<>(observers)) {
            observer.onModelChanged(event);
        }
    }
}
