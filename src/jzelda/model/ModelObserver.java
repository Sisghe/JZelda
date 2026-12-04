package jzelda.model;

/** Osservatore usato dalla vista per ricevere gli aggiornamenti del modello. */
@FunctionalInterface
public interface ModelObserver {
    /**
     * Riceve una notifica di cambiamento del modello.
     *
     * @param event evento ricevuto dal sistema di notifica
     */
    void onModelChanged(ModelEvent event);
}
