package jzelda.persistence;

/** Profilo persistente con nickname, avatar e statistiche delle partite concluse. */
public class Profile {
    private final String nickname;
    private String avatar;
    private int gamesPlayed;
    private int gamesWon;
    private int gamesLost;
    private int bestScore;

    /**
     * Crea un profilo con nickname e avatar.
     *
     * @param nickname nome del profilo
     * @param avatar identificativo dell’immagine del profilo
     * @throws IllegalArgumentException se i dati non rispettano il contratto o l’operazione delegata non riesce
     */
    public Profile(String nickname, String avatar) {
        if (nickname == null || nickname.trim().isEmpty()) {
            throw new IllegalArgumentException("Il nickname non può essere vuoto");
        }
        this.nickname = nickname.trim();
        this.avatar = normalizeAvatar(avatar);
    }

    /**
     * Restituisce nickname univoco.
     * @return nickname univoco
     */
    public String getNickname() {
        return nickname;
    }

    /**
     * Restituisce identificativo dell'avatar.
     * @return identificativo dell'avatar
     */
    public String getAvatar() {
        return avatar;
    }

    /**
     * Cambia l'avatar del profilo.
     *
     * @param avatar identificativo dell’immagine del profilo
     */
    public void setAvatar(String avatar) {
        this.avatar = normalizeAvatar(avatar);
    }

    /**
     * Restituisce partite concluse dal profilo.
     * @return partite concluse dal profilo
     */
    public int getGamesPlayed() {
        return gamesPlayed;
    }

    /**
     * Restituisce partite vinte.
     * @return partite vinte
     */
    public int getGamesWon() {
        return gamesWon;
    }

    /**
     * Restituisce partite perse.
     * @return partite perse
     */
    public int getGamesLost() {
        return gamesLost;
    }

    /**
     * Restituisce miglior punteggio ottenuto.
     * @return miglior punteggio ottenuto
     */
    public int getBestScore() {
        return bestScore;
    }

    /**
     * Registra il risultato della partita e aggiorna il miglior punteggio.
     *
     * @param won true se il profilo ha vinto la partita
     * @param score punteggio non negativo
     */
    public void recordResult(boolean won, int score) {
        gamesPlayed++;
        if (won) {
            gamesWon++;
        } else {
            gamesLost++;
        }
        bestScore = Math.max(bestScore, Math.max(0, score));
    }

    /**
     * Converte il profilo in una riga con campi separati da barre verticali.
     * @return converte il profilo in una riga con campi separati da barre verticali
     */
    public String toStorageRow() {
        return escape(nickname) + "|" + escape(avatar) + "|" + gamesPlayed + "|" + gamesWon + "|" + gamesLost + "|"
                + bestScore;
    }

    /**
     * Legge il profilo da una riga del file.
     *
     * @param row indice della riga, a partire da zero
     * @return legge il profilo da una riga del file
     * @throws IllegalArgumentException se i dati non rispettano il contratto o l’operazione delegata non riesce
     */
    public static Profile fromStorageRow(String row) {
        String[] parts = row.split("\\|", -1);
        if (parts.length < 6) {
            throw new IllegalArgumentException("Riga profilo non valida: " + row);
        }
        Profile profile = new Profile(unescape(parts[0]), unescape(parts[1]));
        profile.gamesPlayed = parseNonNegativeInt(parts[2], "partite giocate");
        profile.gamesWon = parseNonNegativeInt(parts[3], "vittorie");
        profile.gamesLost = parseNonNegativeInt(parts[4], "sconfitte");
        profile.bestScore = parseNonNegativeInt(parts[5], "miglior punteggio");
        if (profile.gamesWon + profile.gamesLost > profile.gamesPlayed) {
            throw new IllegalArgumentException("Statistiche profilo incoerenti: " + row);
        }
        return profile;
    }

    private static int parseNonNegativeInt(String value, String fieldName) {
        try {
            int parsed = Integer.parseInt(value);
            if (parsed < 0) {
                throw new IllegalArgumentException(fieldName + " non può essere negativo: " + value);
            }
            return parsed;
        } catch (NumberFormatException ex) {
            throw new IllegalArgumentException("Valore numerico non valido per " + fieldName + ": " + value, ex);
        }
    }

    private static String normalizeAvatar(String avatar) {
        return avatar == null || avatar.trim().isEmpty() ? "foglia" : avatar.trim();
    }

    private static String escape(String value) {
        return value == null ? "" : value.replace("|", "%7C").replace("\n", " ");
    }

    private static String unescape(String value) {
        return value.replace("%7C", "|");
    }
}
