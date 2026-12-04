package jzelda.persistence;

/** Segnala un errore di lettura o scrittura del salvataggio conservandone la causa. */
public final class RunSaveException extends RuntimeException {
    private static final long serialVersionUID = 1L;

    /**
     * Costruisce l’eccezione con il messaggio e l’eventuale causa originale, per segnalare al modello un salvataggio non riuscito.
     *
     * @param message messaggio associato all’operazione
     */
    public RunSaveException(String message) {
        super(message);
    }

    /**
     * Costruisce l’eccezione con il messaggio e l’eventuale causa originale, per segnalare al modello un salvataggio non riuscito.
     *
     * @param message messaggio associato all’operazione
     * @param cause eccezione originale che ha causato il fallimento
     */
    public RunSaveException(String message, Throwable cause) {
        super(message, cause);
    }
}
