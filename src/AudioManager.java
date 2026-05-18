import javax.sound.sampled.AudioFormat;
import javax.sound.sampled.AudioInputStream;
import javax.sound.sampled.AudioSystem;
import javax.sound.sampled.Clip;
import javax.sound.sampled.FloatControl;
import javax.sound.sampled.LineEvent;
import javax.sound.sampled.LineListener;
import java.io.File;
//import java.io.IOException;
import java.util.HashMap;
import java.util.Map;
import java.util.prefs.Preferences;

public final class AudioManager {
    private static final Preferences PREFS = Preferences.userNodeForPackage(AudioManager.class);
    private static final Map<String, Clip> MUSIC_CLIPS = new HashMap<>();
    private static Clip rollDiceClip;
    private static String currentMusicKey;
    private static int musicVolume = clamp(PREFS.getInt("musicVolume", 70));
    private static int sfxVolume = clamp(PREFS.getInt("sfxVolume", 75));

    private AudioManager() {
    }

    public static int getMusicVolume() {
        return musicVolume;
    }

    public static int getSfxVolume() {
        return sfxVolume;
    }

    public static void setMusicVolume(int value) {
        musicVolume = clamp(value);
        PREFS.putInt("musicVolume", musicVolume);
        Clip clip = MUSIC_CLIPS.get(currentMusicKey);
        applyVolume(clip, musicVolume);
    }

    public static void setSfxVolume(int value) {
        sfxVolume = clamp(value);
        PREFS.putInt("sfxVolume", sfxVolume);
        applyVolume(rollDiceClip, sfxVolume);
    }

    public static void playMusic(String key) {
        String normalizedKey = normalizeMusicKey(key);
        if (normalizedKey == null) {
            stopMusic();
            return;
        }

        Clip clip = MUSIC_CLIPS.get(normalizedKey);
        if (clip == null) {
            clip = loadClip(getMusicPath(normalizedKey));
            if (clip == null) {
                return;
            }
            MUSIC_CLIPS.put(normalizedKey, clip);
        }

        if (currentMusicKey != null && !currentMusicKey.equals(normalizedKey)) {
            Clip previous = MUSIC_CLIPS.get(currentMusicKey);
            if (previous != null && previous.isRunning()) {
                previous.stop();
            }
        }

        currentMusicKey = normalizedKey;
        applyVolume(clip, musicVolume);
        if (!clip.isRunning()) {
            if (clip.getFramePosition() >= clip.getFrameLength() - 1) {
                clip.setFramePosition(0);
            }
            clip.loop(Clip.LOOP_CONTINUOUSLY);
        }
    }

    public static void pauseMusic(String key) {
        String normalizedKey = normalizeMusicKey(key);
        if (normalizedKey == null) {
            pauseCurrentMusic();
            return;
        }

        Clip clip = MUSIC_CLIPS.get(normalizedKey);
        if (clip != null && clip.isRunning()) {
            clip.stop();
        }
        if (normalizedKey.equals(currentMusicKey)) {
            currentMusicKey = normalizedKey;
        }
    }

    public static void pauseCurrentMusic() {
        if (currentMusicKey == null) {
            return;
        }
        Clip clip = MUSIC_CLIPS.get(currentMusicKey);
        if (clip != null && clip.isRunning()) {
            clip.stop();
        }
    }

    public static void stopMusic() {
        for (Clip clip : MUSIC_CLIPS.values()) {
            if (clip != null && clip.isRunning()) {
                clip.stop();
            }
        }
        currentMusicKey = null;
    }

    public static void playCoin() {
        playOneShot("SoundFX/coin.wav");
    }

    public static void playExplode() {
        playOneShot("SoundFX/explote.wav");
    }

    public static void playSlimy() {
        playOneShot("SoundFX/Siimy.wav");
    }

    public static void playRollDiceLoop() {
        if (rollDiceClip == null) {
            rollDiceClip = loadClip("SoundFX/rollDice.wav");
        }
        if (rollDiceClip == null) {
            return;
        }
        applyVolume(rollDiceClip, sfxVolume);
        if (rollDiceClip.isRunning()) {
            return;
        }
        if (rollDiceClip.getFramePosition() >= rollDiceClip.getFrameLength() - 1) {
            rollDiceClip.setFramePosition(0);
        }
        rollDiceClip.loop(Clip.LOOP_CONTINUOUSLY);
    }

    public static void stopRollDiceLoop() {
        if (rollDiceClip != null && rollDiceClip.isRunning()) {
            rollDiceClip.stop();
        }
    }

    public static void playOutcomeSfx(String gameKey, int delta) {
        if (delta > 0) {
            playCoin();
            return;
        }
        if (delta < 0) {
            if (isExplodeGame(gameKey)) {
                playExplode();
            } else {
                playSlimy();
            }
        }
    }

    private static boolean isExplodeGame(String gameKey) {
        if (gameKey == null) {
            return false;
        }
        String normalized = gameKey.trim().toLowerCase();
        return "chicken".equals(normalized) || "mines".equals(normalized) || "minesweeper".equals(normalized);
    }

    private static void playOneShot(String path) {
        Clip clip = loadClip(path);
        if (clip == null) {
            return;
        }

        applyVolume(clip, sfxVolume);
        clip.addLineListener(new LineListener() {
            @Override
            public void update(LineEvent event) {
                if (event.getType() == LineEvent.Type.STOP) {
                    clip.close();
                }
            }
        });
        clip.start();
    }

    private static Clip loadClip(String relativePath) {
        File file = resolveAudioFile(relativePath);
        if (!file.exists()) {
            return null;
        }

        AudioInputStream sourceStream = null;
        AudioInputStream workingStream = null;
        try {
            sourceStream = AudioSystem.getAudioInputStream(file);
            AudioFormat format = sourceStream.getFormat();
            workingStream = sourceStream;
            boolean needsDecode = format.getEncoding() != AudioFormat.Encoding.PCM_SIGNED
                    || format.getSampleSizeInBits() != 16;
            if (needsDecode) {
                AudioFormat decodedFormat = new AudioFormat(
                        AudioFormat.Encoding.PCM_SIGNED,
                        format.getSampleRate(),
                        16,
                        format.getChannels(),
                        format.getChannels() * 2,
                        format.getSampleRate(),
                        false
                );
                workingStream = AudioSystem.getAudioInputStream(decodedFormat, sourceStream);
            }

            Clip clip = AudioSystem.getClip();
            clip.open(workingStream);
            return clip;
        } catch (Exception ex) {
            return null;
        } finally {
            if (workingStream != null) {
                try {
                    workingStream.close();
                } catch (Exception ignored) {
                }
            }
            if (sourceStream != null && sourceStream != workingStream) {
                try {
                    sourceStream.close();
                } catch (Exception ignored) {
                }
            }
        }
    }

    private static void applyVolume(Clip clip, int volumePercent) {
        if (clip == null) {
            return;
        }
        if (clip.isControlSupported(FloatControl.Type.MASTER_GAIN)) {
            FloatControl control = (FloatControl) clip.getControl(FloatControl.Type.MASTER_GAIN);
            float min = control.getMinimum();
            float max = control.getMaximum();
            float gain = min + ((max - min) * (volumePercent / 100.0f));
            control.setValue(Math.max(min, Math.min(max, gain)));
        }
    }

    private static String normalizeMusicKey(String key) {
        if (key == null) {
            return null;
        }
        String normalized = key.trim().toLowerCase();
        if (normalized.isEmpty()) {
            return null;
        }
        if ("minesweeper".equals(normalized)) {
            return "minesweeper";
        }
        return normalized;
    }

    private static String getMusicPath(String key) {
        switch (key) {
            case "lobby":
                return "Wav/Lobby.wav";
            case "dice":
                return "Wav/Dices.wav";
            case "penny":
                return "Wav/Penny.wav";
            case "slot":
                return "Wav/Slots.wav";
            case "blackjack":
                return "Wav/BlackJack.wav";
            case "chicken":
                return "Wav/Pollo_Galatsssiaaaa.wav";
            case "minesweeper":
            case "mines":
                return "Wav/Mines.wav";
            case "roulette":
                return "Wav/Roulette.wav";
            case "gacha":
                return "Wav/Gacha.wav";
            default:
                return null;
        }
    }

    private static File resolveAudioFile(String relativePath) {
        File direct = new File(relativePath);
        if (direct.exists()) {
            return direct;
        }

        File workingDir = new File(System.getProperty("user.dir", "."));
        for (int depth = 0; depth < 4 && workingDir != null; depth++) {
            File candidate = new File(workingDir, relativePath);
            if (candidate.exists()) {
                return candidate;
            }
            workingDir = workingDir.getParentFile();
        }

        try {
            File codeLocation = new File(AudioManager.class.getProtectionDomain().getCodeSource().getLocation().toURI());
            File base = codeLocation.isDirectory() ? codeLocation : codeLocation.getParentFile();
            for (int depth = 0; depth < 4 && base != null; depth++) {
                File candidate = new File(base, relativePath);
                if (candidate.exists()) {
                    return candidate;
                }
                base = base.getParentFile();
            }
        } catch (Exception ignored) {
        }

        return direct;
    }

    private static int clamp(int value) {
        return Math.max(0, Math.min(100, value));
    }
}