package models.gameChapters;

import models.Game;
import models.GeneralApp;
import models.gameModels.CurrentGameData;
import models.gameModels.Wave;
import models.gameModels.enums.PlantType;
import models.gameModels.enums.ZombieType;
import models.gameModels.enums.GameStrategyType;

import java.util.ArrayList;
import java.util.List;

/**
 * کلاس پایه هر فصل (Chapter) بخش Adventure.
 *
 * طراحی به صورت Template Method است:
 * - منطق مشترک ساخت و سیم‌کشی یک مرحله (Game + CurrentGameData + Waveها + استراتژی)
 *   یک بار اینجا در buildLevel نوشته شده.
 * - هر فصل (مثل AncientEgyptChapter) فقط «تنظیمات» خودش را از طریق متدهای abstract می‌دهد:
 *   گیاه/زامبی‌های مجاز، cost موج‌ها، استراتژی بازی و چیدمان اولیه زمین (مثل قبرها).
 *
 * به این ترتیب اضافه کردن فصل جدید = فقط یک کلاس فرزند جدید، بدون دست زدن به منطق مشترک.
 */
public abstract class Chapter {

    /** هر فصل طبق داک ۴ مرحله دارد (مرحله ۳ = ویژه، مرحله ۴ = رئیس — فعلا پیاده نشده‌اند) */
    public static final int LEVELS_PER_CHAPTER = 4;

    /** فعلا فقط ۳ مرحله اول هر فصل پیاده شده‌اند؛ با بردن مرحله ۳، بازیکن به مرحله ۱ فصل بعد می‌رود */
    public static final int IMPLEMENTED_LEVELS = 3;

    private final String chapterName;
    private final int chapterNumber;

    /** مرحله‌های ساخته‌شدهٔ این فصل */
    private final List<Game> gamesChapter = new ArrayList<>();

    /** مرحله‌ای که بازیکن الان روی آن است (۱ تا ۴) */
    private int currentLevel = 1;

    /** بالاترین مرحله‌ای که بازیکن تمام کرده (۰ یعنی هیچکدام) — برای باز شدن مراحل/فصل بعد */
    private int completedLevels = 0;

    /** فصل بعدی که با تمام شدن این فصل باز می‌شود */
    private Chapter nextChapter;

    /** آیا این فصل برای بازیکن باز شده است؟ */
    private boolean unlocked;

    /** آمار زامبی‌های کشته‌شده در این فصل (برای آمار/کوئست‌های آینده) */
    private int killedZombies;

    protected Chapter(String chapterName, int chapterNumber, boolean unlocked) {
        this.chapterName = chapterName;
        this.chapterNumber = chapterNumber;
        this.unlocked = unlocked;
    }

    // ==========================================================
    // Template Method: ساخت کامل یک مرحله آمادهٔ اجرا
    // ==========================================================

    /**
     * یک مرحله کامل و آمادهٔ اجرا می‌سازد. ترتیب مراحل مهم است:
     * ۱) ساخت Game (🌟 استراتژی داخل کانستراکتور خود Game و با this ساخته می‌شود)
     * → ۲) ساخت و اتصال CurrentGameData (چون کانستراکتور Wave به آن نیاز دارد)
     * → ۳) ساخت Waveها → ۴) چیدمان زمین (مثل قبرها)
     */
    public Game buildLevel(int level) {
        if (level < 1 || level > LEVELS_PER_CHAPTER) {
            throw new IllegalArgumentException("Level must be between 1 and " + LEVELS_PER_CHAPTER);
        }

        // ۱) ساخت بازی — 🌟 فقط «نوع» استراتژی پاس داده می‌شود؛ خود Game در کانستراکتورش آن را با this می‌سازد
        Game game = new Game(
                new ArrayList<>(getAllowedZombies(level)),
                new ArrayList<>(),
                chapterNumber,
                level,
                getStrategyType(level)
        );

        // 🌟 تنظیم مرحله ویژه توسط فصل (شب عملیات، نبرد زمان‌دار، از دست نده)
        configureSpecialLevel(game, level);

        // Allowed plants of this level: the choose plant menu only lets the player
        // pick from (this list) AND (plants the player has unlocked)
        game.setAllowedPlants(new ArrayList<>(getAllowedPlants(level)));

        // ۲) ساخت دیتای بازی و اتصال دوطرفه (قبل از ساخت Waveها لازم است)
        CurrentGameData gameData = new CurrentGameData(game);
        gameData.setCurrGame(game);
        GeneralApp.getInstance().setCurrentGameData(gameData);
        game.setCurrentGameData(gameData);

        // ۳) ساخت موج‌ها از روی costهای سلیقه‌ای فصل
        int[] waveCosts = getWaveCosts(level);
        for (int i = 0; i < waveCosts.length; i++) {
            game.getWaves().add(new Wave(waveCosts[i], i));
        }

        // ۴) چیدمان اولیه زمین (مثلا گذاشتن سنگ قبرها)
        setUpLevelGround(game, level);

        // ۵) آماده‌سازی محیط خاص فصل توسط استراتژی (ستون‌های آبی ساحل، زامبی‌های یخ‌زده و...)
        if (game.getGameStrategy() != null) {
            game.getGameStrategy().setUpSurrounding();
        }
        game.setSurroundingSetUp(true);

        gamesChapter.add(game);
        return game;
    }

    // ==========================================================
    // تنظیماتی که هر فصل باید مشخص کند
    // ==========================================================

    /** زامبی‌های مجاز این مرحله (زامبی‌های مخصوص هر فصل طبق داک) */
    protected abstract List<ZombieType> getAllowedZombies(int level);

    /** Allowed plants of this specific level (per chapter+level) - the menu offers only its unlocked subset */
    protected abstract List<PlantType> getAllowedPlants(int level);

    /** cost هر موج این مرحله — طول آرایه = تعداد موج‌ها (سلیقه‌ای) */
    protected abstract int[] getWaveCosts(int level);

    /** 🌟 نوع استراتژی این مرحله — خود Game در کانستراکتورش استراتژی را با this می‌سازد */
    protected abstract GameStrategyType getStrategyType(int level);

    /** چیدمان اولیه زمین (قبر، آب، یخ و...) — بعد از آماده شدن کامل بازی صدا زده می‌شود */
    protected abstract void setUpLevelGround(Game game, int level);

    // ==========================================================
    // پیشرفت بازیکن در فصل
    // ==========================================================

    /** با بردن مرحله فعلی صدا زده شود: پیشرفت ثبت و مرحله/فصل بعدی باز می‌شود */
    public void completeCurrentLevel() {
        completedLevels = Math.max(completedLevels, currentLevel);
        if (currentLevel < IMPLEMENTED_LEVELS) {
            currentLevel++;
        } else if (nextChapter != null) {
            // مرحله ۴ (رئیس) هنوز پیاده نشده؛ با بردن مرحله ۳ فصل بعدی باز می‌شود
            nextChapter.setUnlocked(true);
        }
    }

    public boolean isChapterCompleted() {
        // تا وقتی مرحله ۴ پیاده نشده، تمام کردن ۳ مرحله = تمام شدن فصل
        return completedLevels >= IMPLEMENTED_LEVELS;
    }

    public boolean isLevelUnlocked(int level) {
        return unlocked && level <= completedLevels + 1;
    }

    // ==========================================================
    // Getter / Setter
    // ==========================================================

    public String getChapterName() { return chapterName; }
    public int getChapterNumber() { return chapterNumber; }
    public List<Game> getGamesChapter() { return gamesChapter; }

    public int getCurrentLevel() { return currentLevel; }
    public void setCurrentLevel(int currentLevel) { this.currentLevel = currentLevel; }

    public int getCompletedLevels() { return completedLevels; }
    public void setCompletedLevels(int completedLevels) { this.completedLevels = completedLevels; }

    public Chapter getNextChapter() { return nextChapter; }
    public void setNextChapter(Chapter nextChapter) { this.nextChapter = nextChapter; }

    public boolean isUnlocked() { return unlocked; }
    public void setUnlocked(boolean unlocked) { this.unlocked = unlocked; }

    public int getKilledZombies() { return killedZombies; }
    public void increaseKilledZombies() { this.killedZombies++; }

    /**
     * 🌟 هوک مراحل ویژه: هر فصل برای مرحله ویژه‌اش (مرحله ۳) override می‌کند.
     * عمدا abstract نیست تا فصلی که هنوز مرحله ویژه ندارد (عصر تاریکی) مجبور به پیاده‌سازی نباشد.
     */
    protected void configureSpecialLevel(Game game, int level) {
    }

    public void setKilledZombies(int killedZombies) {
        this.killedZombies = killedZombies;
    }
}
