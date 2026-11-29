package audio;

import javax.sound.sampled.AudioFormat;
import javax.sound.sampled.AudioInputStream;
import javax.sound.sampled.AudioSystem;
import javax.sound.sampled.Clip;
import javax.sound.sampled.FloatControl;
import java.io.BufferedInputStream;
import java.io.ByteArrayInputStream;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;

public class SoundManager {

    private final Map<String, Clip> soundEffects = new HashMap<>();
    private final List<Clip> playerHurtClips = new ArrayList<>();
    private final Random random = new Random();

    private Clip backgroundMusic;
    private boolean muted = false;

    public SoundManager() {
        loadSoundEffect("throw", "/audio/throw.wav");
        loadSoundEffect("hit", "/audio/hit.wav");
        loadSoundEffect("levelcomplete", "/audio/levelcomplete.wav");
        loadSoundEffect("death", "/audio/death.wav");
        loadSoundEffect("dash", "/audio/dash.wav");

        loadSlicedHurtSounds("/audio/playerHurt.wav");
    }

    private void loadSoundEffect(String name, String path) {
        try (InputStream rawStream = getClass().getResourceAsStream(path)) {
            if (rawStream == null) {
                System.err.println("Brak pliku audio: " + path);
                return;
            }
            try (BufferedInputStream bufferedStream = new BufferedInputStream(rawStream);
                 AudioInputStream audioIn = AudioSystem.getAudioInputStream(bufferedStream)) {
                Clip clip = AudioSystem.getClip();
                clip.open(audioIn);
                soundEffects.put(name, clip);
            }
        } catch (Exception e) {
            System.err.println("Błąd ładowania dźwięku " + path + ": " + e.getMessage());
        }
    }

    private void loadSlicedHurtSounds(String path) {
        try (InputStream rawStream = getClass().getResourceAsStream(path)) {
            if (rawStream == null) {
                System.err.println("Brak pliku audio: " + path);
                return;
            }
            try (BufferedInputStream bufferedStream = new BufferedInputStream(rawStream);
                 AudioInputStream audioIn = AudioSystem.getAudioInputStream(bufferedStream)) {

                AudioFormat format = audioIn.getFormat();
                byte[] pcmData = audioIn.readAllBytes();
                int frameSize = format.getFrameSize();
                int totalFrames = pcmData.length / frameSize;

                // Detekcja fragmentów dźwięku oddzielonych ciszą (dla 16-bit PCM)
                int silenceThreshold = 600;
                int minSilenceFrames = (int) (format.getSampleRate() * 0.12); // min. 120 ms ciszy między okrzykami
                int silentCount = 0;
                int startFrame = -1;

                for (int f = 0; f < totalFrames; f++) {
                    int byteIdx = f * frameSize;
                    // Odczyt próbki 16-bit signed little-endian
                    int sample = (pcmData[byteIdx + 1] << 8) | (pcmData[byteIdx] & 0xFF);
                    int amplitude = Math.abs(sample);

                    if (amplitude > silenceThreshold) {
                        if (startFrame == -1) {
                            startFrame = Math.max(0, f - 400); // mały margines przed atakiem dźwięku
                        }
                        silentCount = 0;
                    } else if (startFrame != -1) {
                        silentCount++;
                        if (silentCount >= minSilenceFrames) {
                            createClipFromSlice(pcmData, startFrame, f, frameSize, format);
                            startFrame = -1;
                            silentCount = 0;
                        }
                    }
                }

                // Domknięcie ostatniego (4.) okrzyku, jeśli plik kończy się bez długiej ciszy
                if (startFrame != -1) {
                    createClipFromSlice(pcmData, startFrame, totalFrames, frameSize, format);
                }

                System.out.println("Wycięto wariantów obrażeń gracza: " + playerHurtClips.size());
            }
        } catch (Exception e) {
            System.err.println("Błąd cięcia dźwięku " + path + ": " + e.getMessage());
        }
    }

    private void createClipFromSlice(byte[] pcmData, int startFrame, int endFrame, int frameSize, AudioFormat format) throws Exception {
        int offset = startFrame * frameSize;
        int length = (endFrame - startFrame) * frameSize;
        if (length <= 0) return;

        try (ByteArrayInputStream bais = new ByteArrayInputStream(pcmData, offset, length);
             AudioInputStream sliceStream = new AudioInputStream(bais, format, endFrame - startFrame)) {
            Clip clip = AudioSystem.getClip();
            clip.open(sliceStream);
            playerHurtClips.add(clip);
        }
    }

    public void playPlayerHurt() {
        if (muted || playerHurtClips.isEmpty()) return;

        Clip clip = playerHurtClips.get(random.nextInt(playerHurtClips.size()));
        if (clip.isRunning()) {
            clip.stop();
        }
        clip.setFramePosition(0);
        clip.start();
    }

    public void playMusic(String path) {
        stopMusic();
        try (InputStream rawStream = getClass().getResourceAsStream(path)) {
            if (rawStream == null) {
                System.err.println("Brak muzyki tła: " + path);
                return;
            }
            try (BufferedInputStream bufferedStream = new BufferedInputStream(rawStream);
                 AudioInputStream audioIn = AudioSystem.getAudioInputStream(bufferedStream)) {
                backgroundMusic = AudioSystem.getClip();
                backgroundMusic.open(audioIn);

                if (backgroundMusic.isControlSupported(FloatControl.Type.MASTER_GAIN)) {
                    FloatControl gainControl = (FloatControl) backgroundMusic.getControl(FloatControl.Type.MASTER_GAIN);
                    gainControl.setValue(-10.0f);
                }

                if (!muted) {
                    backgroundMusic.loop(Clip.LOOP_CONTINUOUSLY);
                }
            }
        } catch (Exception e) {
            System.err.println("Błąd odtwarzania muzyki tła: " + e.getMessage());
        }
    }

    public void playEffect(String name) {
        if (muted) return;
        Clip clip = soundEffects.get(name);
        if (clip != null) {
            if (clip.isRunning()) {
                clip.stop();
            }
            clip.setFramePosition(0);
            clip.start();
        }
    }

    public void toggleMute() {
        muted = !muted;
        if (backgroundMusic != null) {
            if (muted) {
                backgroundMusic.stop();
            } else {
                backgroundMusic.loop(Clip.LOOP_CONTINUOUSLY);
            }
        }
    }

    public void stopMusic() {
        if (backgroundMusic != null && backgroundMusic.isRunning()) {
            backgroundMusic.stop();
            backgroundMusic.close();
        }
    }

    public boolean isMuted() {
        return muted;
    }
}