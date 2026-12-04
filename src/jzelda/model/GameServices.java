package jzelda.model;

import jzelda.audio.AudioManager;
import jzelda.persistence.Leaderboard;
import jzelda.persistence.ProfileManager;
import jzelda.persistence.RunSaveRepository;
import jzelda.resources.ResourceManager;

/** Riunisce i servizi condivisi: evita di passarli separatamente a ogni componente. */
public final class GameServices {
    private final ResourceManager resources;
    private final AudioManager audio;
    private final ProfileManager profileManager;
    private final Leaderboard leaderboard;
    private final RunSaveRepository runSaveRepository;

    /**
     * Conserva i servizi già creati dal punto di avvio, senza costruire dipendenze nascoste.
     *
     * @param resources gestore delle mappe, configurazioni e immagini
     * @param audio gestore dei campioni audio
     * @param profileManager gestore dei profili e della selezione corrente
     * @param leaderboard classifica persistente
     * @param runSaveRepository archivio delle partite attive
     */
    public GameServices(ResourceManager resources, AudioManager audio, ProfileManager profileManager,
            Leaderboard leaderboard, RunSaveRepository runSaveRepository) {
        this.resources = resources;
        this.audio = audio;
        this.profileManager = profileManager;
        this.leaderboard = leaderboard;
        this.runSaveRepository = runSaveRepository;
    }

    /**
     * Restituisce gestore delle risorse.
     * @return gestore delle risorse
     */
    public ResourceManager resources() {
        return resources;
    }

    /**
     * Restituisce gestore audio.
     * @return gestore audio
     */
    public AudioManager audio() {
        return audio;
    }

    /**
     * Restituisce gestore dei profili.
     * @return gestore dei profili
     */
    public ProfileManager profiles() {
        return profileManager;
    }

    /**
     * Restituisce classifica persistente.
     * @return classifica persistente
     */
    public Leaderboard leaderboard() {
        return leaderboard;
    }

    /**
     * Restituisce repository della partita salvata per ciascun profilo.
     * @return repository della partita salvata per ciascun profilo
     */
    public RunSaveRepository runSaves() {
        return runSaveRepository;
    }
}
