package jzelda.persistence;

import java.util.List;

/** Interfaccia del repository della classifica. */
public interface LeaderboardRepository {
    /**
     * Carica tutte le voci della classifica.
     * @return carica tutte le voci della classifica
     */
    List<ScoreEntry> loadEntries();

    /**
     * Salva le voci della classifica.
     *
     * @param entries risultati della classifica da conservare
     */
    void saveEntries(List<ScoreEntry> entries);
}
