package jzelda.model;

/** Notifica non modificabile inviata dal modello ai suoi osservatori. */
public final class ModelEvent {
    private final String type;
    private final String message;
    private final AbstractObservableModel model;

    /**
     * Crea l'evento con tipo, messaggio e modello che lo ha prodotto.
     *
     * @param type tipo logico richiesto
     * @param message messaggio associato all’operazione
     * @param model modello su cui opera il componente
     */
    public ModelEvent(String type, String message, AbstractObservableModel model) {
        this.type = type;
        this.message = message;
        this.model = model;
    }

    /**
     * Restituisce tipo dell'evento.
     * @return tipo dell'evento
     */
    public String getType() {
        return type;
    }

    /**
     * Restituisce messaggio associato all'evento.
     * @return messaggio associato all'evento
     */
    public String getMessage() {
        return message;
    }

    /**
     * Restituisce modello che ha generato l'evento.
     * @return modello che ha generato l'evento
     */
    public AbstractObservableModel getModel() {
        return model;
    }
}
