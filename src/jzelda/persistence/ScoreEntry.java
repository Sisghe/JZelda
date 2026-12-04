package jzelda.persistence;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/** Voce della classifica con punteggio, avanzamento e risultato. */
public class ScoreEntry {
    private static final DateTimeFormatter FORMATTER = DateTimeFormatter.ISO_LOCAL_DATE_TIME;
    private final String nickname;
    private final String avatar;
    private final int score;
    private final int levelReached;
    private final boolean victory;
    private final LocalDateTime dateTime;

    /**
     * Crea una voce della classifica con nickname, punteggio, avanzamento, risultato e data.
     *
     * @param nickname nome del profilo
     * @param score punteggio non negativo
     * @param levelReached numero di stanze visitate nella partita
     * @param victory true per vittoria, false per sconfitta
     * @param dateTime data e ora del risultato
     */
    public ScoreEntry(String nickname, int score, int levelReached, boolean victory, LocalDateTime dateTime) {
        this(nickname, score, levelReached, victory, dateTime, "link");
    }

    /**
     * Conserva l'avatar della partita conclusa, senza dipendere dal profilo attuale.
     *
     * @param nickname nome del profilo
     * @param score punteggio non negativo
     * @param levelReached numero di stanze visitate nella partita
     * @param victory true per vittoria, false per sconfitta
     * @param dateTime data e ora del risultato
     * @param avatar identificativo dell’immagine del profilo
     * @throws IllegalArgumentException se i dati non rispettano il contratto o l’operazione delegata non riesce
     */
    public ScoreEntry(String nickname, int score, int levelReached, boolean victory, LocalDateTime dateTime,
            String avatar) {
        if (nickname == null || nickname.trim().isEmpty()) {
            throw new IllegalArgumentException("Il nickname del punteggio non può essere vuoto");
        }
        if (score < 0 || levelReached < 1) {
            throw new IllegalArgumentException("Punteggio o livello non valido");
        }
        if (dateTime == null) {
            throw new IllegalArgumentException("La data del punteggio non può essere nulla");
        }
        this.nickname = nickname.trim();
        this.avatar = avatar == null || avatar.isBlank() ? "link" : avatar.trim();
        this.score = score;
        this.levelReached = levelReached;
        this.victory = victory;
        this.dateTime = dateTime;
    }

    /**
     * Restituisce nickname del profilo.
     * @return nickname del profilo
     */
    public String getNickname() {
        return nickname;
    }

    /**
     * Restituisce avatar della partita, oppure Link per le vecchie voci.
     * @return avatar della partita, oppure Link per le vecchie voci
     */
    public String getAvatar() {
        return avatar;
    }

    /**
     * Restituisce punteggio.
     * @return punteggio
     */
    public int getScore() {
        return score;
    }

    /**
     * Restituisce numero di stanze raggiunte.
     * @return numero di stanze raggiunte
     */
    public int getLevelReached() {
        return levelReached;
    }

    /**
     * Restituisce true se la partita è stata vinta.
     * @return true se la partita è stata vinta
     */
    public boolean isVictory() {
        return victory;
    }

    /**
     * Restituisce data e ora del punteggio.
     * @return data e ora del punteggio
     */
    public LocalDateTime getDateTime() {
        return dateTime;
    }

    /**
     * Restituisce riga da scrivere nel file.
     * @return riga da scrivere nel file
     */
    public String toStorageRow() {
        return escape(nickname) + "|" + score + "|" + levelReached + "|" + victory + "|" + dateTime.format(FORMATTER)
                + "|" + escape(avatar);
    }

    /**
     * Legge una voce della classifica da una riga del file.
     *
     * @param row indice della riga, a partire da zero
     * @return legge una voce della classifica da una riga del file
     * @throws IllegalArgumentException se i dati non rispettano il contratto o l’operazione delegata non riesce
     */
    public static ScoreEntry fromStorageRow(String row) {
        String[] parts = row.split("\\|", -1);
        if (parts.length < 5) {
            throw new IllegalArgumentException("Riga classifica non valida: " + row);
        }
        return new ScoreEntry(unescape(parts[0]), parseInt(parts[1], "punteggio"), parseInt(parts[2], "livello"), Boolean.parseBoolean(parts[3]),
                LocalDateTime.parse(parts[4], FORMATTER), parts.length > 5 ? unescape(parts[5]) : "link");
    }

    private static int parseInt(String value, String fieldName) {
        try {
            return Integer.parseInt(value);
        } catch (NumberFormatException ex) {
            throw new IllegalArgumentException("Valore non valido per " + fieldName + ": " + value, ex);
        }
    }

    private static String escape(String value) {
        return value == null ? "" : value.replace("|", "%7C").replace("\n", " ");
    }

    private static String unescape(String value) {
        return value.replace("%7C", "|");
    }
}
