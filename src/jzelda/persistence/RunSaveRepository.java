package jzelda.persistence;

import java.util.Optional;

/** Conserva al massimo una partita attiva per ciascun profilo. */
public interface RunSaveRepository {
    /**
     * Definisce la lettura facoltativa della partita attiva del profilo.
     *
     * @param profileId nickname che identifica il profilo
     * @return definisce la lettura facoltativa della partita attiva del profilo
     */
    Optional<RunSave> loadActive(String profileId);

    /**
     * Definisce la scrittura dello snapshot della partita.
     *
     * @param save snapshot stabile della partita
     */
    void save(RunSave save);

    /**
     * Definisce la rimozione della partita attiva del profilo.
     *
     * @param profileId nickname che identifica il profilo
     */
    void delete(String profileId);
}
