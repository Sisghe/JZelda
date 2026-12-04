package jzelda.persistence;

import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

/** Gestisce la classifica usando Stream per filtrare e ordinare i risultati. */
public class Leaderboard {
    private final LeaderboardRepository repository;
    private final List<ScoreEntry> entries = new ArrayList<>();

    /**
     * Crea la classifica e carica i risultati esistenti.
     *
     * @param repository archivio delegato alla lettura e scrittura
     */
    public Leaderboard(LeaderboardRepository repository) {
        this.repository = repository;
        load();
    }

    /**
     * Carica i risultati dal repository.
     */
    public final void load() {
        entries.clear();
        entries.addAll(repository.loadEntries());
    }

    /**
     * Salva i risultati nel repository.
     */
    public void save() {
        repository.saveEntries(entries);
    }

    /**
     * Aggiunge alla classifica il risultato di una partita conclusa.
     *
     * @param nickname nome del profilo
     * @param score punteggio non negativo
     * @param levelReached numero di stanze visitate nella partita
     * @param victory true per vittoria, false per sconfitta
     */
    public void addEntry(String nickname, int score, int levelReached, boolean victory) {
        addEntry(nickname, score, levelReached, victory, "link");
    }

    /**
     * Registra anche l'avatar scelto per questa partita.
     *
     * @param nickname nome del profilo
     * @param score punteggio non negativo
     * @param levelReached numero di stanze visitate nella partita
     * @param victory true per vittoria, false per sconfitta
     * @param avatar identificativo dell’immagine del profilo
     */
    public void addEntry(String nickname, int score, int levelReached, boolean victory, String avatar) {
        entries.add(new ScoreEntry(nickname, score, levelReached, victory, LocalDateTime.now(), avatar));
        save();
    }

    /**
     * Restituisce i migliori punteggi usando filter, sorted, limit e collect.
     *
     * @param limit numero massimo di risultati
     * @return i migliori punteggi usando filter, sorted, limit e collect
     */
    public List<ScoreEntry> topScores(int limit) {
        return entries.stream().filter(entry -> entry.getScore() >= 0)
                .sorted(Comparator.comparingInt(ScoreEntry::getScore).reversed().thenComparing(ScoreEntry::getDateTime))
                .limit(limit).collect(Collectors.toList());
    }

    /**
     * Restituisce copia non modificabile di tutte le voci.
     * @return copia non modificabile di tutte le voci
     */
    public List<ScoreEntry> getEntries() {
        return Collections.unmodifiableList(new ArrayList<>(entries));
    }
}
