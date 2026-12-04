package jzelda.entities;

/** Factory dei due tipi di nemico presenti nelle mappe. */
public class EntityFactory {
    /**
     * Crea il nemico dal simbolo A o M; rifiuta i simboli sconosciuti.
     *
     * @param code simbolo della mappa o codice del tasto, secondo il chiamante
     * @param x coordinata orizzontale in pixel del mondo
     * @param y coordinata verticale in pixel del mondo
     * @return crea il nemico dal simbolo A o M; rifiuta i simboli sconosciuti
     * @throws IllegalArgumentException se i dati non rispettano il contratto o l’operazione delegata non riesce
     */
    public Enemy createEnemy(char code, double x, double y) {
        switch (code) {
        case 'A':
            return new ReaperEnemy(x, y);
        case 'M':
            return new MageEnemy(x, y);
        default:
            throw new IllegalArgumentException("Codice nemico non supportato: " + code);
        }
    }
}
