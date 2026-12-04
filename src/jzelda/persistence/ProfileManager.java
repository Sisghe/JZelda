package jzelda.persistence;

import java.util.*;

/** Gestisce creazione, selezione, statistiche e persistenza dei profili. */
public class ProfileManager {
    private static final String DEFAULT_NICKNAME = "Link";
    private final ProfileRepository repository;
    private final List<Profile> profiles = new ArrayList<>();
    private Profile currentProfile;

    /**
     * Crea il gestore e carica i profili esistenti.
     *
     * @param repository archivio delegato alla lettura e scrittura
     */
    public ProfileManager(ProfileRepository repository) {
        this.repository = repository;
        load();
    }

    /**
     * Carica i profili; se il file è vuoto crea il profilo iniziale Link.
     */
    public final void load() {
        profiles.clear();
        profiles.addAll(repository.loadProfiles());
        if (profiles.isEmpty()) {
            profiles.add(new Profile(DEFAULT_NICKNAME, "foglia"));
        }
        currentProfile = profiles.get(0);
    }

    /**
     * Salva tutti i profili.
     */
    public void save() {
        repository.saveProfiles(profiles);
    }

    /**
     * Crea il profilo se il nickname è libero, altrimenti seleziona quello esistente.
     *
     * @param nickname nome del profilo
     * @param avatar identificativo dell’immagine del profilo
     * @return crea il profilo se il nickname è libero, altrimenti seleziona quello esistente
     */
    public Profile createProfile(String nickname, String avatar) {
        String clean = sanitizeNickname(nickname);
        Optional<Profile> existing = findByNickname(clean);
        if (existing.isPresent()) {
            currentProfile = existing.get();
            return currentProfile;
        }
        Profile profile = new Profile(clean, avatar == null || avatar.isBlank() ? "foglia" : avatar);
        profiles.add(profile);
        currentProfile = profile;
        save();
        return profile;
    }

    /**
     * Seleziona il profilo tramite la sua posizione nell'elenco.
     *
     * @param index posizione dell’elemento nell’elenco
     * @return seleziona il profilo tramite la sua posizione nell'elenco
     */
    public Profile selectByIndex(int index) {
        if (profiles.isEmpty()) {
            currentProfile = createProfile(DEFAULT_NICKNAME, "foglia");
        } else {
            int bounded = Math.max(0, Math.min(index, profiles.size() - 1));
            currentProfile = profiles.get(bounded);
        }
        return currentProfile;
    }

    /**
     * Seleziona il profilo cercandolo per nickname.
     *
     * @param nickname nome del profilo
     * @return seleziona il profilo cercandolo per nickname
     */
    public Optional<Profile> selectByNickname(String nickname) {
        Optional<Profile> result = findByNickname(nickname);
        result.ifPresent(profile -> currentProfile = profile);
        return result;
    }

    /**
     * Cerca il nickname tramite un filtro Stream.
     *
     * @param nickname nome del profilo
     * @return cerca il nickname tramite un filtro Stream
     */
    public Optional<Profile> findByNickname(String nickname) {
        return profiles.stream().filter(profile -> profile.getNickname().equalsIgnoreCase(nickname)).findFirst();
    }

    /**
     * Restituisce copia non modificabile dei profili nell'ordine del menu.
     * @return copia non modificabile dei profili nell'ordine del menu
     */
    public List<Profile> getProfiles() {
        return Collections.unmodifiableList(new ArrayList<>(profiles));
    }

    /**
     * Restituisce profilo selezionato.
     * @return profilo selezionato
     */
    public Profile getCurrentProfile() {
        return currentProfile;
    }

    /**
     * Calcola le partite totali dei profili usando map e reduce.
     * @return calcola le partite totali dei profili usando map e reduce
     */
    public int calculateTotalGames() {
        return profiles.stream().map(Profile::getGamesPlayed).reduce(0, Integer::sum);
    }

    private String sanitizeNickname(String nickname) {
        String clean = nickname == null ? "" : nickname.trim();
        if (clean.isEmpty()) {
            clean = DEFAULT_NICKNAME;
        }
        return clean.length() > 16 ? clean.substring(0, 16) : clean;
    }
}
