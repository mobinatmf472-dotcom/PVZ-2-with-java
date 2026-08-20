package com.workshop.views.audio;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.audio.Music;
import com.badlogic.gdx.audio.Sound;
import com.badlogic.gdx.files.FileHandle;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

/**
 * مدیریتِ متمرکزِ همه‌ی نیازهای صوتیِ بازی — «یک فایل، همه‌ی صداها».
 *
 * همه‌ی متدها static هستند، پس از هر جای پروژه فقط با AudioManager.xxx(...) صدا زده
 * می‌شوند و لازم نیست جایی new شود یا آبجکتش پاس داده شود (همان الگویی که Uimanager و
 * PamAssets در این پروژه دارند).
 *
 * ---------------------------------------------------------------------------
 *  دو کانالِ صوتیِ مستقل (دقیقاً همان چیزی که خواستی)
 * ---------------------------------------------------------------------------
 *  ۱) کانالِ موسیقی (کلاس Music در libGDX): همیشه فقط «یک» آهنگ پخش می‌شود و لوپ است.
 *     موسیقیِ منوها یا موسیقیِ داخلِ بازی. با هر بار صدا زدنِ playMenuMusic/playGameMusic
 *     آهنگِ قبلی قطع و آهنگِ جدید شروع می‌شود. اگر همان آهنگی که در حال پخش است را دوباره
 *     بدهی، هیچ کاری نمی‌کند و از اول شروع نمی‌شود؛ پس می‌توانی این متد را روی دکمه‌ی ورودِ
 *     هر منو (یا داخل show() هر منو) بدون نگرانی صدا بزنی.
 *
 *  ۲) کانالِ افکتِ صوتی (کلاس Sound در libGDX): چند صدا هم‌زمان و «روی» موسیقیِ پس‌زمینه
 *     پخش می‌شوند (صدای دمیج، شوت، انفجار، کاشتنِ گیاه، کلیکِ دکمه...). این کانال هیچ‌وقت
 *     موسیقی را قطع نمی‌کند، چون libGDX برای Sound و Music دو مسیرِ کاملاً جدا دارد:
 *     Music استریم می‌شود (مناسبِ فایل‌های چند مگابایتیِ طولانی) و Sound کامل در حافظه لود
 *     می‌شود (مناسبِ افکت‌های کوتاهی که باید بی‌تأخیر و پشت‌سرهم پخش شوند).
 *
 * ---------------------------------------------------------------------------
 *  آدرسِ فایل‌ها
 * ---------------------------------------------------------------------------
 *  ثابتِ {@link #AUDIO_FOLDER} تنها جایی است که مسیر نوشته شده. به همه‌ی متدها فقط «اسمِ
 *  فایل» را می‌دهی (مثل "pea_splat.ogg") و خودش داخلِ آن پوشه دنبالش می‌گردد. اگر پسوند
 *  ندهی (مثل "pea_splat") به‌ترتیب .ogg و .mp3 و .wav را امتحان می‌کند.
 *  اگر فایل پیدا نشد، بازی کرش نمی‌کند: فقط یک بار در کنسول اخطار می‌دهد و بی‌صدا ادامه می‌دهد.
 *
 * ---------------------------------------------------------------------------
 *  خلاصه‌ی استفاده
 * ---------------------------------------------------------------------------
 *  AudioManager.playMenuMusic();                  // موسیقیِ پیش‌فرضِ منوها
 *  AudioManager.playMenuMusic("shop_theme.ogg");  // عوض‌کردنِ موسیقی هنگام ورود به یک منوی دیگر
 *  AudioManager.playGameMusic("lawn_day.ogg");    // موسیقیِ داخلِ بازی
 *  AudioManager.playSound("pea_splat.ogg");       // افکتِ صوتی، روی موسیقی
 *  AudioManager.playSoundVaried("zombie_hit.ogg");// افکت با پیچِ کمی تصادفی (برای دمیج‌های پشت‌سرهم)
 *  AudioManager.pauseMusic() / resumeMusic();     // منوی پاز
 *  AudioManager.setMusicVolume(0.5f);             // منوی تنظیمات
 *  AudioManager.dispose();                        // در Main.dispose()
 */
public final class AudioManager {

    // =========================================================================
    //  ۱) ثابت‌های مسیر و نامِ فایل‌ها
    // =========================================================================

    /**
     * پوشه‌ی صداها. «تنها» جایی است که باید مسیر را تغییر بدهی؛ بقیه‌ی کد فقط اسمِ فایل
     * می‌گیرد. اگر ساختارِ پوشه‌ات فرق دارد فقط همین یک خط را عوض کن.
     * (طبق قراردادِ همین پروژه: assets/maps برای نقشه‌ها، پس assets/sounds برای صداها)
     */
    public static final String AUDIO_FOLDER = "sounds/";

    /** اگر اسمِ فایل بدون پسوند داده شود، این پسوندها به‌ترتیب امتحان می‌شوند. */
    public static final String[] AUDIO_EXTENSIONS = { ".ogg", ".mp3", ".wav" };

    /**
     * موسیقیِ پیش‌فرضِ منوها. اسمِ فایلِ خودت را اینجا بنویس تا در همه‌ی منوها فقط
     * playMenuMusic() (بدون ورودی) را صدا بزنی.
     */
    public static final String MENU_MUSIC = "menu_theme.mp3";

    /** موسیقیِ پیش‌فرضِ داخلِ بازی (وقتی playGameMusic() بدون ورودی صدا زده شود). */
    public static final String GAME_MUSIC = "lawn_day.mp3";

    /**
     * افکتِ صوتیِ پرتابِ پروجکتایل (شات). با هر پرتابِ پروجکتایل (گیاه یا زامبی) پخش می‌شود.
     * فقط اسمِ فایلِ خودت را اینجا بگذار؛ بقیه‌ی کد (ProjectileAudioBridge) خودش هندلش می‌کند.
     */
    public static final String PROJECTILE_LAUNCH_SOUND = "projectile_launch.wav";

    /**
     * افکتِ صوتیِ برخوردِ پروجکتایل. با هر برخوردِ پروجکتایل (به زامبی/گیاه/قبر/انتهای زمین)‬
     * پخش می‌شود. فقط اسمِ فایلِ خودت را اینجا بگذار.
     */
    public static final String PROJECTILE_HIT_SOUND = "projectile_hit.wav";

    /**
     * اگر ریشه‌ی فایل‌های internal در کانفیگِ اجرا خودِ پوشه‌ی assets باشد (همان حالتی که در
     * GameView هم برایش fallback گذاشته شده)، مسیر باید بدونِ پیشوندِ assets/ امتحان شود.
     */
    private static final String ASSETS_PREFIX = "";

    // =========================================================================
    //  ۲) وضعیت و تنظیمات
    // =========================================================================

    /** بلندیِ موسیقی؛ بین ۰ تا ۱. منوی تنظیمات همین را عوض می‌کند. */
    private static float musicVolume = 0.6f;
    /** بلندیِ افکت‌های صوتی؛ بین ۰ تا ۱. */
    private static float sfxVolume = 1.0f;

    private static boolean musicMuted = false;
    private static boolean sfxMuted = false;

    /** کانالِ موسیقی: فقط یک آهنگِ فعال. */
    private static Music currentMusic;
    private static String currentMusicName;

    /**
     * کشِ صداها: هر فایل فقط یک بار از دیسک لود می‌شود. برای افکت‌هایی مثل صدای دمیج که
     * ممکن است در ثانیه چند بار پخش شوند حیاتی است (وگرنه هر بار لودِ فایل = لگ).
     */
    private static final Map<String, Sound> SOUND_CACHE = new HashMap<>();
    private static final Map<String, Music> MUSIC_CACHE = new HashMap<>();
    /** کشِ «اسمِ فایل ← فایلِ پیداشده» تا هر بار دنبالِ فایل روی دیسک نگردیم. */
    private static final Map<String, FileHandle> RESOLVED_FILES = new HashMap<>();
    /** برای اینکه اخطارِ «فایل پیدا نشد» فقط یک بار چاپ شود، نه هر فریم. */
    private static final Set<String> MISSING_WARNED = new HashSet<>();

    // --- فید (محوشدنِ نرمِ موسیقیِ قبلی و آمدنِ موسیقیِ جدید) ---
    private static final int FADE_NONE = 0;
    private static final int FADE_OUT = 1;
    private static final int FADE_IN = 2;

    /** ۰ = بدونِ فید (تعویضِ لحظه‌ای). با setFadeSeconds(0.6f) فعال می‌شود. */
    private static float fadeSeconds = 0f;
    private static int fadeState = FADE_NONE;
    private static float fadeTimer = 0f;
    private static String pendingMusicName;
    private static boolean pendingMusicLooping = true;
    /** فید فقط وقتی ممکن است که update(delta) در حلقه‌ی رندر صدا زده شود. */
    private static boolean updateWired = false;

    /** این کلاس فقط یک جعبه‌ابزارِ static است و نباید new شود. */
    private AudioManager() {
    }

    /**
     * آیا سیستمِ صوتی در دسترس است؟ در حالتِ ترمینالی/بدون‌گرافیکِ پروژه Gdx.audio وجود
     * ندارد؛ در آن حالت همه‌ی متدها بی‌صدا و بی‌خطا رد می‌شوند و بازی به کارش ادامه می‌دهد.
     */
    public static boolean isAvailable() {
        try {
            return Gdx.audio != null && Gdx.files != null;
        } catch (Throwable ignored) {
            return false;
        }
    }

    // =========================================================================
    //  ۳) افکت‌های صوتی (SFX) — روی موسیقیِ پس‌زمینه پخش می‌شوند
    // =========================================================================

    /**
     * پخشِ یک افکتِ صوتی. موسیقیِ پس‌زمینه قطع نمی‌شود و چند افکت هم‌زمان هم مشکلی ندارند.
     * مثال: AudioManager.playSound("pea_splat.ogg") بعد از هر دمیج.
     *
     * @param fileName فقط اسمِ فایل داخلِ AUDIO_FOLDER (پسوند اختیاری)
     * @return شناسه‌ی این پخش برای کنترلِ بعدی، یا -1 اگر پخش نشد
     */
    public static long playSound(String fileName) {
        return playSound(fileName, 1f, 1f, 0f);
    }

    /**
     * پخشِ افکت با بلندیِ نسبی؛ ۱ = کاملِ sfxVolume، ۰.۵ = نصفِ آن.
     * برای صداهایی که باید کم‌رنگ‌تر باشند (مثلاً هاورِ دکمه) خوب است.
     */
    public static long playSound(String fileName, float relativeVolume) {
        return playSound(fileName, relativeVolume, 1f, 0f);
    }

    /**
     * کامل‌ترین حالتِ پخشِ افکت.
     *
     * @param relativeVolume ضریبِ بلندی روی sfxVolume (۰ تا ۱)
     * @param pitch          سرعت/زیرِ صدا؛ ۱ = عادی، ۲ = دو برابر تندتر و زیرتر، ۰.۵ = بم‌تر
     * @param pan            جای صدا بین دو گوش؛ -۱ چپ، ۰ وسط، ۱ راست
     */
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

    /**
     * مثلِ playSound ولی با پیچِ کمی تصادفی (۰.۹ تا ۱.۱). وقتی یک افکت پشتِ‌سرِ‌هم و زیاد
     * پخش می‌شود (سری دمیج‌ها، رگبارِ تیر، جویدنِ زامبی) با این کار صدا ماشینی و تکراری
     * به‌گوش نمی‌رسد. همان ترفندی که بازی‌های واقعی استفاده می‌کنند.
     */
    public static long playSoundVaried(String fileName) {
        float pitch = 0.9f + (float) Math.random() * 0.2f;
        return playSound(fileName, 1f, pitch, 0f);
    }

    /**
     * پخشِ افکتِ لوپ‌شده (مثلاً صدای ممتدِ چمن‌زن یا مهِ Fume). خودش قطع نمی‌شود؛ با
     * stopSound(fileName) یا stopSound(fileName, id) متوقفش کن.
     */
    public static long playSoundLooping(String fileName) {
        if (sfxMuted || !isAvailable()) return -1;
        Sound sound = loadSound(fileName);
        if (sound == null) return -1;
        try {
            return sound.loop(clamp01(sfxVolume));
        } catch (Throwable ignored) {
            return -1;
        }
    }

    /** قطعِ همه‌ی پخش‌های یک افکتِ مشخص. */
    public static void stopSound(String fileName) {
        Sound sound = SOUND_CACHE.get(normalize(fileName));
        if (sound == null) return;
        try {
            sound.stop();
        } catch (Throwable ignored) {
        }
    }

    /** قطعِ یک پخشِ مشخص با همان شناسه‌ای که playSound برگردانده بود. */
    public static void stopSound(String fileName, long soundId) {
        Sound sound = SOUND_CACHE.get(normalize(fileName));
        if (sound == null || soundId == -1) return;
        try {
            sound.stop(soundId);
        } catch (Throwable ignored) {
        }
    }

    /** قطعِ همه‌ی افکت‌ها (موسیقی دست‌نخورده می‌ماند). */
    public static void stopAllSounds() {
        for (Sound sound : SOUND_CACHE.values()) {
            try {
                sound.stop();
            } catch (Throwable ignored) {
            }
        }
    }

    /**
     * لودِ زودهنگامِ افکت‌ها در حافظه. قبلِ شروعِ لِوِل صدا بزن تا اولین پخشِ هر افکت
     * وسطِ بازی باعثِ پرشِ فریم نشود.
     * مثال: AudioManager.preloadSounds("pea_splat.ogg", "zombie_hit.ogg", "plant.ogg");
     */
    public static void preloadSounds(String... fileNames) {
        if (fileNames == null || !isAvailable()) return;
        for (String fileName : fileNames) {
            loadSound(fileName);
        }
    }

    // =========================================================================
    //  ۴) موسیقیِ پس‌زمینه — همیشه فقط یکی، لوپ
    // =========================================================================

    /** موسیقیِ پیش‌فرضِ منوها (همان ثابتِ MENU_MUSIC). */
    public static void playMenuMusic() {
        playMusic(MENU_MUSIC, true);
    }

    /**
     * موسیقیِ منو با اسمِ دلخواه. همین را روی دکمه‌ی ورود به هر منو صدا بزن تا موسیقی
     * هنگامِ عوض‌شدنِ منو عوض شود. اگر همین آهنگ در حال پخش باشد، دست نمی‌خورد (از اول
     * شروع نمی‌شود)، پس صدا زدنِ تکراری‌اش هیچ ضرری ندارد.
     */
    public static void playMenuMusic(String fileName) {
        playMusic(fileName, true);
    }

    /** موسیقیِ پیش‌فرضِ داخلِ بازی (همان ثابتِ GAME_MUSIC). */
    public static void playGameMusic() {
        playMusic(GAME_MUSIC, true);
    }

    /** موسیقیِ داخلِ بازی با اسمِ دلخواه؛ مثلاً موسیقیِ مخصوصِ هر چپتر یا مینی‌گیم. */
    public static void playGameMusic(String fileName) {
        playMusic(fileName, true);
    }

    /**
     * پخشِ یک قطعه‌ی بدونِ لوپ روی کانالِ موسیقی (مثلِ جینگلِ برد/باخت). چون کانالِ موسیقی
     * یکی است، موسیقیِ فعلی را جایگزین می‌کند؛ اگر می‌خواهی روی موسیقی پخش شود، به‌جای این
     * از playSound استفاده کن.
     */
    public static void playMusicOnce(String fileName) {
        playMusic(fileName, false);
    }

    /**
     * هسته‌ی کانالِ موسیقی. همه‌ی متدهای بالا در نهایت همین را صدا می‌زنند.
     *
     * @param looping آیا آهنگ بی‌نهایت تکرار شود؟
     */
    public static void playMusic(String fileName, boolean looping) {
        if (!isAvailable()) return;
        String key = normalize(fileName);
        if (key.isEmpty()) return;

        // ۱) همین آهنگ در حال پخش است ← کاری نکن (تا با ورودِ دوباره به منو از اول شروع نشود)
        if (key.equals(currentMusicName) && currentMusic != null && isPlayingSafe(currentMusic)) {
            try {
                currentMusic.setLooping(looping);
            } catch (Throwable ignored) {
            }
            return;
        }
        // ۲) همین آهنگ مقصدِ فیدِ در جریان است ← کاری نکن
        if (key.equals(pendingMusicName)) return;

        // ۳) اگر فید فعال است و آهنگی در حال پخش است، اول نرم محو شود و بعد آهنگِ جدید بیاید
        if (fadeSeconds > 0f && updateWired && currentMusic != null && isPlayingSafe(currentMusic)) {
            pendingMusicName = key;
            pendingMusicLooping = looping;
            fadeState = FADE_OUT;
            fadeTimer = 0f;
            return;
        }
        // ۴) حالتِ عادی: تعویضِ لحظه‌ای
        startMusicNow(key, looping);
    }

    /** قطعِ کاملِ موسیقی (دفعه‌ی بعد از اولِ آهنگ شروع می‌شود). */
    public static void stopMusic() {
        fadeState = FADE_NONE;
        pendingMusicName = null;
        stopMusicInternal();
    }

    /**
     * توقفِ موقتِ موسیقی — برای منوی پاز. با resumeMusic از همان‌جا ادامه پیدا می‌کند
     * (برخلافِ stopMusic که از اول شروع می‌کند).
     */
    public static void pauseMusic() {
        if (currentMusic == null) return;
        try {
            if (isPlayingSafe(currentMusic)) currentMusic.pause();
        } catch (Throwable ignored) {
        }
    }

    /** ادامه‌ی موسیقی بعد از pauseMusic. */
    public static void resumeMusic() {
        if (currentMusic == null || musicMuted) return;
        try {
            if (!isPlayingSafe(currentMusic)) currentMusic.play();
        } catch (Throwable ignored) {
        }
    }

    /** آیا الان موسیقی پخش می‌شود؟ */
    public static boolean isMusicPlaying() {
        return currentMusic != null && isPlayingSafe(currentMusic);
    }

    /** اسمِ آهنگِ در حال پخش (یا null). برای تصمیم‌گیری در منوها به کار می‌آید. */
    public static String getCurrentMusicName() {
        return currentMusicName;
    }

    // =========================================================================
    //  ۵) بلندیِ صدا و سایلنت — همان چیزی که منوی تنظیمات لازم دارد
    // =========================================================================

    public static void setMusicVolume(float volume) {
        musicVolume = clamp01(volume);
        // موسیقیِ در حال پخش هم فوری تغییر می‌کند (مثلاً هم‌زمان با کشیدنِ اسلایدر)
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

    /** فقط روی افکت‌هایی که «از این به بعد» پخش می‌شوند اثر دارد. */
    public static void setSfxVolume(float volume) {
        sfxVolume = clamp01(volume);
    }

    public static float getSfxVolume() {
        return sfxVolume;
    }

    /** سایلنت/آنسایلنتِ موسیقی؛ حالتِ پخش حفظ می‌شود و با آنسایلنت از همان‌جا ادامه می‌دهد. */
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

    public static void toggleMusicMuted() {
        setMusicMuted(!musicMuted);
    }

    /** سایلنتِ افکت‌ها؛ افکت‌های در حال پخش هم قطع می‌شوند. */
    public static void setSfxMuted(boolean muted) {
        sfxMuted = muted;
        if (muted) stopAllSounds();
    }

    public static boolean isSfxMuted() {
        return sfxMuted;
    }

    public static void toggleSfxMuted() {
        setSfxMuted(!sfxMuted);
    }

    /** سایلنتِ کاملِ بازی (هم موسیقی هم افکت) — مناسبِ یک دکمه‌ی بلندگو در HUD. */
    public static void setAllMuted(boolean muted) {
        setMusicMuted(muted);
        setSfxMuted(muted);
    }

    // =========================================================================
    //  ۶) چرخه‌ی عمر: فید و آزادسازیِ حافظه
    // =========================================================================

    /**
     * مدتِ فیدِ بینِ دو موسیقی (ثانیه). ۰ = تعویضِ لحظه‌ای (پیش‌فرض).
     * توجه: فید فقط وقتی کار می‌کند که update(delta) در حلقه‌ی رندر صدا زده شود؛ در
     * غیرِ این‌صورت خودکار به تعویضِ لحظه‌ای برمی‌گردد و هیچ‌وقت صدا قطع نمی‌ماند.
     */
    public static void setFadeSeconds(float seconds) {
        fadeSeconds = Math.max(0f, seconds);
    }

    public static float getFadeSeconds() {
        return fadeSeconds;
    }

    /**
     * در هر فریم از Main.render() صدا زده می‌شود. تنها کارش مدیریتِ فیدِ موسیقی است؛
     * اگر فید را لازم نداری، صدا زدنش هم ضرری ندارد.
     */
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
                    startMusicNow(next, looping); // خودش فیدِ ورودی را شروع می‌کند
                } else {
                    stopMusicInternal();
                }
            }
            return;
        }

        // FADE_IN
        setMusicVolumeRaw(targetMusicVolume() * progress);
        if (progress >= 1f) {
            fadeState = FADE_NONE;
            setMusicVolumeRaw(targetMusicVolume());
        }
    }

    /**
     * آزادسازیِ همه‌ی صداها. در Main.dispose() صدا زده شود. فایل‌های صوتی حافظه‌ی نیتیو
     * می‌گیرند و libGDX خودش آزادشان نمی‌کند.
     */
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

    // =========================================================================
    //  ۷) کارهای داخلی (پیدا کردن و لود کردنِ فایل)
    // =========================================================================

    /** شروعِ فوریِ یک آهنگ روی کانالِ موسیقی. */
    private static void startMusicNow(String key, boolean looping) {
        stopMusicInternal();
        Music music = loadMusic(key);
        if (music == null) return;

        currentMusic = music;
        currentMusicName = key;
        try {
            music.setLooping(looping);
            // اگر فید فعال است، از صفر بالا می‌آید؛ وگرنه مستقیم با بلندیِ نهایی
            boolean fadeIn = fadeSeconds > 0f && updateWired;
            music.setVolume(fadeIn ? 0f : targetMusicVolume());
            // آهنگِ بدونِ لوپ که تمام شد، کانال آزاد شود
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

    /** قطعِ آهنگِ فعلی بدونِ dispose (چون در کش می‌ماند و بارِ بعد سریع پخش می‌شود). */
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

    /**
     * قلبِ «فقط اسمِ فایل را بده»: اسم را داخلِ AUDIO_FOLDER می‌گردد و اگر پسوند نداشت،
     * پسوندهای AUDIO_EXTENSIONS را هم امتحان می‌کند. نتیجه کش می‌شود.
     */
    private static FileHandle resolveFile(String fileName) {
        FileHandle cached = RESOLVED_FILES.get(fileName);
        if (cached != null) return cached;

        String[] candidates = hasKnownExtension(fileName)
                ? new String[] { fileName }
                : buildExtensionCandidates(fileName);

        for (String candidate : candidates) {
            FileHandle found = firstExisting(candidate);
            if (found != null) {
                RESOLVED_FILES.put(fileName, found);
                return found;
            }
        }
        warnOnce(fileName, "پیدا نشد؛ دنبالش گشتم در: " + AUDIO_FOLDER);
        return null;
    }

    /**
     * یک اسم را در چند مسیرِ ممکن امتحان می‌کند و اولین فایلِ موجود را برمی‌گرداند:
     * ۱) AUDIO_FOLDER داخلِ internal (حالتِ عادیِ اجرا)
     * ۲) AUDIO_FOLDER داخلِ local (وقتی صداها کنارِ فایلِ اجرایی‌اند)
     * ۳) همان مسیر بدونِ پیشوندِ assets/ (وقتی ریشه‌ی internal خودش پوشه‌ی assets است)
     * ۴) خودِ رشته‌ی ورودی به‌عنوان مسیرِ کامل (اگر کسی مسیرِ کامل داد)
     */
    private static FileHandle firstExisting(String candidate) {
        String folderPath = AUDIO_FOLDER + candidate;
        String shortFolderPath = AUDIO_FOLDER.startsWith(ASSETS_PREFIX)
                ? AUDIO_FOLDER.substring(ASSETS_PREFIX.length()) + candidate
                : folderPath;

        FileHandle handle = internalIfExists(folderPath);
        if (handle != null) return handle;
        handle = localIfExists(folderPath);
        if (handle != null) return handle;
        handle = internalIfExists(shortFolderPath);
        if (handle != null) return handle;
        handle = localIfExists(shortFolderPath);
        if (handle != null) return handle;
        handle = internalIfExists(candidate);
        if (handle != null) return handle;
        handle = localIfExists(candidate);
        if (handle != null) return handle;

        if (candidate.startsWith("/")) {
            try {
                FileHandle absolute = Gdx.files.absolute(candidate);
                if (absolute.exists()) return absolute;
            } catch (Throwable ignored) {
            }
        }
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

    private static FileHandle localIfExists(String path) {
        try {
            FileHandle handle = Gdx.files.local(path);
            if (handle.exists()) return handle;
        } catch (Throwable ignored) {
        }
        return null;
    }

    private static String[] buildExtensionCandidates(String fileName) {
        String[] candidates = new String[AUDIO_EXTENSIONS.length];
        for (int index = 0; index < AUDIO_EXTENSIONS.length; index++) {
            candidates[index] = fileName + AUDIO_EXTENSIONS[index];
        }
        return candidates;
    }

    private static boolean hasKnownExtension(String fileName) {
        String lower = fileName.toLowerCase();
        for (String extension : AUDIO_EXTENSIONS) {
            if (lower.endsWith(extension)) return true;
        }
        return false;
    }

    /** اخطارِ یک‌بارمصرف؛ تا کنسول در هر فریم پر نشود و بازی هم کرش نکند. */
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
