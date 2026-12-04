package jzelda.persistence;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;

/** Repository dei profili su file, senza librerie esterne. */
public class FileProfileRepository implements ProfileRepository {
    private final Path file;

    /**
     * Usa il file resources/profiles/profiles.csv.
     */
    public FileProfileRepository() {
        this(Paths.get("resources", "profiles", "profiles.csv"));
    }

    /**
     * Usa il percorso indicato per conservare i profili.
     *
     * @param file percorso del file persistente
     */
    public FileProfileRepository(Path file) {
        this.file = file;
    }

    /**
     * Legge le righe UTF-8 dei profili. Salta righe vuote e segnala quelle non valide, mantenendo i dati leggibili. Se il file non esiste o non è leggibile restituisce una lista vuota.
     * @return legge le righe UTF-8 dei profili. Salta righe vuote e segnala quelle non valide, mantenendo i dati leggibili. Se il file non esiste o non è leggibile restituisce una lista vuota
     */
    @Override
    public List<Profile> loadProfiles() {
        if (!Files.exists(file)) {
            return new ArrayList<>();
        }
        try {
            List<String> rows = Files.readAllLines(file, StandardCharsets.UTF_8);
            List<Profile> profiles = new ArrayList<>();
            for (int index = 0; index < rows.size(); index++) {
                String row = rows.get(index);
                if (row.trim().isEmpty()) {
                    continue;
                }
                try {
                    profiles.add(Profile.fromStorageRow(row));
                } catch (IllegalArgumentException ex) {
                    System.err.println("Profilo ignorato alla riga " + (index + 1) + ": " + ex.getMessage());
                }
            }
            return profiles;
        } catch (IOException ex) {
            System.err.println("Impossibile caricare profili: " + ex.getMessage());
            return new ArrayList<>();
        }
    }

    /**
     * Crea la cartella del file e scrive una riga per ciascuno dei profili. Segnala un fallimento di scrittura con IllegalStateException senza nasconderlo al chiamante.
     *
     * @param profiles elenco dei profili da conservare
     * @throws IllegalStateException se i dati non rispettano il contratto o l’operazione delegata non riesce
     */
    @Override
    public void saveProfiles(List<Profile> profiles) {
        try {
            Files.createDirectories(file.getParent());
            List<String> rows = new ArrayList<>();
            for (Profile profile : profiles) {
                rows.add(profile.toStorageRow());
            }
            Files.write(file, rows, StandardCharsets.UTF_8);
        } catch (IOException ex) {
            throw new IllegalStateException("Impossibile salvare profili in " + file + ": " + ex.getMessage(), ex);
        }
    }
}
