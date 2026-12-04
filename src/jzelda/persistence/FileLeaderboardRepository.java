package jzelda.persistence;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;

/** Repository della classifica nel file resources/profiles/leaderboard.csv. */
public class FileLeaderboardRepository implements LeaderboardRepository {
    private final Path file;

    /**
     * Crea il repository sul percorso predefinito.
     */
    public FileLeaderboardRepository() {
        this(Paths.get("resources", "profiles", "leaderboard.csv"));
    }

    /**
     * Crea il repository sul percorso indicato.
     *
     * @param file percorso del file persistente
     */
    public FileLeaderboardRepository(Path file) {
        this.file = file;
    }

    /**
     * Legge le righe UTF-8 dei risultati. Salta righe vuote e segnala quelle non valide, mantenendo i dati leggibili. Se il file non esiste o non è leggibile restituisce una lista vuota.
     * @return legge le righe UTF-8 dei risultati. Salta righe vuote e segnala quelle non valide, mantenendo i dati leggibili. Se il file non esiste o non è leggibile restituisce una lista vuota
     */
    @Override
    public List<ScoreEntry> loadEntries() {
        if (!Files.exists(file)) {
            return new ArrayList<>();
        }
        try {
            List<String> rows = Files.readAllLines(file, StandardCharsets.UTF_8);
            List<ScoreEntry> entries = new ArrayList<>();
            for (int index = 0; index < rows.size(); index++) {
                String row = rows.get(index);
                if (row.trim().isEmpty()) {
                    continue;
                }
                try {
                    entries.add(ScoreEntry.fromStorageRow(row));
                } catch (IllegalArgumentException ex) {
                    System.err.println("Punteggio ignorato alla riga " + (index + 1) + ": " + ex.getMessage());
                }
            }
            return entries;
        } catch (IOException ex) {
            System.err.println("Impossibile caricare classifica: " + ex.getMessage());
            return new ArrayList<>();
        }
    }

    /**
     * Crea la cartella del file e scrive una riga per ciascuno dei risultati. Segnala un fallimento di scrittura con IllegalStateException senza nasconderlo al chiamante.
     *
     * @param entries risultati della classifica da conservare
     * @throws IllegalStateException se i dati non rispettano il contratto o l’operazione delegata non riesce
     */
    @Override
    public void saveEntries(List<ScoreEntry> entries) {
        try {
            Files.createDirectories(file.getParent());
            List<String> rows = new ArrayList<>();
            for (ScoreEntry entry : entries) {
                rows.add(entry.toStorageRow());
            }
            Files.write(file, rows, StandardCharsets.UTF_8);
        } catch (IOException ex) {
            throw new IllegalStateException("Impossibile salvare classifica in " + file + ": " + ex.getMessage(), ex);
        }
    }
}
