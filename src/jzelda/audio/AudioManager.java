package jzelda.audio;

import java.io.BufferedInputStream;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.Map;
import java.util.HashMap;

import javax.sound.sampled.AudioInputStream;
import javax.sound.sampled.AudioSystem;
import javax.sound.sampled.Clip;
import javax.sound.sampled.FloatControl;
import javax.sound.sampled.LineEvent;
import javax.sound.sampled.LineUnavailableException;
import javax.sound.sampled.UnsupportedAudioFileException;

/** Gestore audio Singleton basato sulle API standard AudioInputStream e Clip. */
public final class AudioManager {
    private static final AudioManager INSTANCE = new AudioManager();
    private final Map<String, Long> lastPlayed = new HashMap<>();
    private static final float VOLUME = 0.80f;

    private AudioManager() {
        // Il costruttore privato mantiene una sola istanza.
    }

    /**
     * Restituisce l’unico gestore audio creato all’inizializzazione della classe.
     * @return l’unico gestore audio creato all’inizializzazione della classe
     */
    public static AudioManager getInstance() {
        return INSTANCE;
    }

    /**
     * Riproduce un file WAV; segnala l'eventuale indisponibilità dell'audio senza fermare il gioco.
     *
     * @param filename nome o percorso della risorsa da leggere
     */
    public synchronized void play(String filename) {
        if (filename == null || filename.isBlank()) {
            return;
        }
        long now = System.currentTimeMillis();
        long last = lastPlayed.getOrDefault(filename, 0L);
        if (now - last < 50L) {
            return;
        }
        lastPlayed.put(filename, now);
        try (InputStream in = new BufferedInputStream(new FileInputStream(filename));
                AudioInputStream audioIn = AudioSystem.getAudioInputStream(in)) {
            playClip(audioIn);
        } catch (IOException | UnsupportedAudioFileException | LineUnavailableException | IllegalArgumentException ex) {
            System.err.println("Audio non disponibile per '" + filename + "': " + ex.getMessage());
        }
    }

    /**
     * Riproduce l'effetto indicato dalla cartella resources/audio.
     *
     * @param effectName nome del campione WAV nella cartella audio
     */
    public void playEffect(String effectName) {
        play("resources/audio/" + effectName);
    }

    /** Chiude la linea a fine riproduzione e anche se apertura o avvio falliscono. */
    private void playClip(AudioInputStream audioIn) throws IOException, LineUnavailableException {
        Clip clip = AudioSystem.getClip();
        boolean started = false;
        try {
            clip.open(audioIn);
            applyVolume(clip);
            clip.addLineListener(event -> {
                if (event.getType() == LineEvent.Type.STOP) {
                    clip.close();
                }
            });
            clip.start();
            started = true;
        } finally {
            if (!started) {
                clip.close();
            }
        }
    }

    /** Applica il volume comune ai campioni riprodotti. */
    private void applyVolume(Clip clip) {
        if (clip.isControlSupported(FloatControl.Type.MASTER_GAIN)) {
            FloatControl gain = (FloatControl) clip.getControl(FloatControl.Type.MASTER_GAIN);
            float min = gain.getMinimum();
            float max = gain.getMaximum();
            float db = min + (max - min) * VOLUME;
            gain.setValue(db);
        }
    }
}
