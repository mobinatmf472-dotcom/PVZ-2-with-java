package com.workshop.views.audio;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.audio.Music;
import com.badlogic.gdx.audio.Sound;
import com.badlogic.gdx.files.FileHandle;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;


public final class AudioManager {

    public static final String AUDIO_FOLDER = "sounds/";
    public static final String MENU_MUSIC = "menu_theme.mp3";
    public static final String GAME_MUSIC = "lawn_day.mp3";
    public static final String PROJECTILE_LAUNCH_SOUND = "projectile_launch.wav";
    public static final String PROJECTILE_HIT_SOUND = "projectile_hit.wav";
    private static float musicVolume = 0.6f;    private static float sfxVolume = 1.0f;
    private static boolean musicMuted = false;
    private static boolean sfxMuted = false;
    private static Music currentMusic;
    private static String currentMusicName;

    private static final Map<String, Sound> SOUND_CACHE = new HashMap<>();
    private static final Map<String, Music> MUSIC_CACHE = new HashMap<>();

    private static final Map<String, FileHandle> RESOLVED_FILES = new HashMap<>();

    private static final Set<String> MISSING_WARNED = new HashSet<>();

    private static final int FADE_NONE = 0;
    private static final int FADE_OUT = 1;
    private static final int FADE_IN = 2;

    private static float fadeSeconds = 0f;
    private static int fadeState = FADE_NONE;
    private static float fadeTimer = 0f;
    private static String pendingMusicName;
    private static boolean pendingMusicLooping = true;

    private static boolean updateWired = false;

    private AudioManager() {
    }

    public static boolean isAvailable() {
        try {
            return Gdx.audio != null && Gdx.files != null;
        } catch (Throwable ignored) {
            return false;
        }
    }


    public static long playSound(String fileName, float relativeVolume, float pitch, float pan) {
        if (sfxMuted || !isAvailable()) return -1;
        Sound sound = loadSound(fileName);
        if (sound == null) return -1;
        try {
            return sound.play(clamp01(sfxVolume * relativeVolume), pitch, clampPan(pan));
        } catch (Throwable ignored) {
            return -1;
        }
    }

    public static long playSoundVaried(String fileName) {
        float pitch = 0.9f + (float) Math.random() * 0.2f;
        return playSound(fileName, 1f, pitch, 0f);
    }


    public static void stopAllSounds() {
        for (Sound sound : SOUND_CACHE.values()) {
            try {
                sound.stop();
            } catch (Throwable ignored) {
            }
        }
    }


    public static void preloadSounds(String... fileNames) {
        if (fileNames == null || !isAvailable()) return;
        for (String fileName : fileNames) {
            loadSound(fileName);
        }
    }

    public static void playMenuMusic() {
        playMusic(MENU_MUSIC, true);
    }



    public static void playGameMusic() {
        playMusic(GAME_MUSIC, true);
    }



    public static void playMusic(String fileName, boolean looping) {
        if (!isAvailable()) return;
        String key = normalize(fileName);
        if (key.isEmpty()) return;


        if (key.equals(currentMusicName) && currentMusic != null && isPlayingSafe(currentMusic)) {
            try {
                currentMusic.setLooping(looping);
            } catch (Throwable ignored) {
            }
            return;
        }
        if (key.equals(pendingMusicName)) return;

        if (fadeSeconds > 0f && updateWired && currentMusic != null && isPlayingSafe(currentMusic)) {
            pendingMusicName = key;
            pendingMusicLooping = looping;
            fadeState = FADE_OUT;
            fadeTimer = 0f;
            return;
        }

        startMusicNow(key, looping);
    }

    public static void stopMusic() {
        fadeState = FADE_NONE;
        pendingMusicName = null;
        stopMusicInternal();
    }

    public static void pauseMusic() {
        if (currentMusic == null) return;
        try {
            if (isPlayingSafe(currentMusic)) currentMusic.pause();
        } catch (Throwable ignored) {
        }
    }

    public static void resumeMusic() {
        if (currentMusic == null || musicMuted) return;
        try {
            if (!isPlayingSafe(currentMusic)) currentMusic.play();
        } catch (Throwable ignored) {
        }
    }


    public static void setMusicVolume(float volume) {
        musicVolume = clamp01(volume);

        if (currentMusic != null && fadeState == FADE_NONE) {
            try {
                currentMusic.setVolume(targetMusicVolume());
            } catch (Throwable ignored) {
            }
        }
    }
    public static float getMusicVolume() {
        return musicVolume;
    }


    public static void setSfxVolume(float volume) {
        sfxVolume = clamp01(volume);
    }

    public static float getSfxVolume() {
        return sfxVolume;
    }


    public static void setMusicMuted(boolean muted) {
        musicMuted = muted;
        if (currentMusic == null) return;
        try {
            if (muted) {
                currentMusic.pause();
            } else {
                currentMusic.setVolume(targetMusicVolume());
                currentMusic.play();
            }
        } catch (Throwable ignored) {
        }
    }

    public static boolean isMusicMuted() {
        return musicMuted;
    }

    public static void setSfxMuted(boolean muted) {
        sfxMuted = muted;
        if (muted) stopAllSounds();
    }

    public static void setFadeSeconds(float seconds) {
        fadeSeconds = Math.max(0f, seconds);
    }

    public static void update(float delta) {
        updateWired = true;
        if (fadeState == FADE_NONE || fadeSeconds <= 0f) return;

        fadeTimer += delta;
        float progress = Math.min(1f, fadeTimer / fadeSeconds);

        if (fadeState == FADE_OUT) {
            setMusicVolumeRaw(targetMusicVolume() * (1f - progress));
            if (progress >= 1f) {
                String next = pendingMusicName;
                boolean looping = pendingMusicLooping;
                pendingMusicName = null;
                fadeState = FADE_NONE;
                if (next != null) {
                    startMusicNow(next, looping);
                } else {
                    stopMusicInternal();
                }
            }
            return;
        }

        setMusicVolumeRaw(targetMusicVolume() * progress);
        if (progress >= 1f) {
            fadeState = FADE_NONE;
            setMusicVolumeRaw(targetMusicVolume());
        }
    }

    public static void dispose() {
        stopMusic();
        for (Sound sound : SOUND_CACHE.values()) {
            try {
                sound.dispose();
            } catch (Throwable ignored) {
            }
        }
        for (Music music : MUSIC_CACHE.values()) {
            try {
                music.dispose();
            } catch (Throwable ignored) {
            }
        }
        SOUND_CACHE.clear();
        MUSIC_CACHE.clear();
        RESOLVED_FILES.clear();
        MISSING_WARNED.clear();
        fadeState = FADE_NONE;
        pendingMusicName = null;
    }

    private static void startMusicNow(String key, boolean looping) {
        stopMusicInternal();
        Music music = loadMusic(key);
        if (music == null) return;
        currentMusic = music;
        currentMusicName = key;
        try {
            music.setLooping(looping);
            boolean fadeIn = fadeSeconds > 0f && updateWired;
            music.setVolume(fadeIn ? 0f : targetMusicVolume());
            music.setOnCompletionListener(new Music.OnCompletionListener() {
                @Override
                public void onCompletion(Music finished) {
                    if (finished == currentMusic) {
                        currentMusic = null;
                        currentMusicName = null;
                    }
                }
            });
            if (!musicMuted) music.play();
            if (fadeIn) {
                fadeState = FADE_IN;
                fadeTimer = 0f;
            }
        } catch (Throwable ignored) {
        }
    }

    private static void stopMusicInternal() {
        if (currentMusic != null) {
            try {
                currentMusic.stop();
            } catch (Throwable ignored) {
            }
        }
        currentMusic = null;
        currentMusicName = null;
    }
    private static Sound loadSound(String fileName) {
        String key = normalize(fileName);
        if (key.isEmpty()) return null;
        Sound cached = SOUND_CACHE.get(key);
        if (cached != null) return cached;
        FileHandle file = resolveFile(key);
        if (file == null) return null;
        try {
            Sound sound = Gdx.audio.newSound(file);
            SOUND_CACHE.put(key, sound);
            return sound;
        } catch (Throwable error) {
            warnOnce(key, "لود نشد (فرمتش پشتیبانی نمی‌شود؟): " + error);
            return null;
        }
    }
    private static Music loadMusic(String fileName) {
        String key = normalize(fileName);
        if (key.isEmpty()) return null;
        Music cached = MUSIC_CACHE.get(key);
        if (cached != null) return cached;
        FileHandle file = resolveFile(key);
        if (file == null) return null;
        try {
            Music music = Gdx.audio.newMusic(file);
            MUSIC_CACHE.put(key, music);
            return music;
        } catch (Throwable error) {
            warnOnce(key, "لود نشد (فرمتش پشتیبانی نمی‌شود؟): " + error);
            return null;
        }
    }

    private static FileHandle resolveFile(String fileName) {
        FileHandle cached = RESOLVED_FILES.get(fileName);
        if (cached != null) return cached;
        FileHandle handle = internalIfExists(AUDIO_FOLDER + fileName);
        if (handle != null) {
            RESOLVED_FILES.put(fileName, handle);
            return handle;
        }
        warnOnce(fileName, "پیدا نشد؛ دنبالش گشتم در: " + AUDIO_FOLDER);
        return null;
    }
    private static FileHandle internalIfExists(String path) {
        try {
            FileHandle handle = Gdx.files.internal(path);
            if (handle.exists()) return handle;
        } catch (Throwable ignored) {
        }
        return null;
    }
    private static void warnOnce(String fileName, String reason) {
        if (MISSING_WARNED.add(fileName)) {
            System.err.println("AudioManager: صدای '" + fileName + "' " + reason
                + " — بازی بدونِ این صدا ادامه می‌دهد.");
        }
    }
    private static float targetMusicVolume() {
        return musicMuted ? 0f : musicVolume;
    }

    private static void setMusicVolumeRaw(float volume) {
        if (currentMusic == null) return;
        try {
            currentMusic.setVolume(clamp01(volume));
        } catch (Throwable ignored) {
        }
    }
    private static boolean isPlayingSafe(Music music) {
        try {
            return music.isPlaying();
        } catch (Throwable ignored) {
            return false;
        }
    }
    private static String normalize(String fileName) {
        return fileName == null ? "" : fileName.trim();
    }

    private static float clamp01(float value) {
        if (value < 0f) return 0f;
        if (value > 1f) return 1f;
        return value;
    }
    private static float clampPan(float pan) {
        if (pan < -1f) return -1f;
        if (pan > 1f) return 1f;
        return pan;
    }
}
