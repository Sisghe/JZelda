package jzelda.persistence;

import java.util.List;

/** Interfaccia del repository dei profili. */
public interface ProfileRepository {
    /**
     * Carica i profili dal file.
     * @return carica i profili dal file
     */
    List<Profile> loadProfiles();

    /**
     * Salva tutti i profili.
     *
     * @param profiles elenco dei profili da conservare
     */
    void saveProfiles(List<Profile> profiles);
}
