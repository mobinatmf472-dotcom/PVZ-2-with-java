package models;

import models.gameModels.CurrentGameData;
import models.gameModels.Wave;
import models.gameModels.entities.Entity;
import models.gameModels.entities.Sun;
import models.gameModels.entities.tiles.Tile;
import models.gameModels.entities.zombies.Zombie;
import models.gameModels.enums.GameStrategyType;
import models.gameModels.enums.PlantType;
import models.gameModels.enums.SpecialLevelType;
import models.gameModels.enums.TileType;
import models.gameModels.enums.ZombieType;
import models.gameStrategies.GameStrategy;

import java.util.ArrayList;
import java.util.List;

public class Game {

    // ==========================================================
    // 🌟 ابعاد زمین بازی
    // زمین واقعی 5×9 است. ستون دهم (ایندکس 9) یک ستون «فرضی» است که فقط
    // برای ورود تدریجی زامبی‌هاست تا اول بازی یک‌دفعه وسط زمین ظاهر نشوند.
    // کاشت گیاه، ساخت قبر، افتادن خورشید و ... فقط در ستون‌های 0 تا 8 مجاز است.
    // ==========================================================
    public static final int ROWS = 5;
    /** تعداد ستون‌های واقعی (قابل کاشت): ایندکس 0 تا 8 */
    public static final int PLAYABLE_COLS = 9;
    /** کل ستون‌های آرایه شامل ستون فرضی ورود زامبی (ایندکس 9) */
    public static final int TOTAL_COLS = 10;

    private Tile[][] gameplay;
    private int chapterLevel, chapter;
    private List<ZombieType> allowedZombies;
    // Allowed plants of THIS level (defined per chapter+level in Chapter subclasses).
    // Choose-plant menu: "available plants" = this list AND the player's unlocked plants.
    private List<PlantType> allowedPlants = new ArrayList<>();
    private List<Sun> gameSuns = new ArrayList<>();
    private int elapsedTick;
    private List<Wave> waves;

    // 🌟 معماری جدید: نوع استراتژی به کانستراکتور داده می‌شود و خود Game استراتژی را با this می‌سازد
    private GameStrategyType strategyType;

    // ==========================================================
    // 🌟 مرحله‌های ویژه (شب عملیات، نبرد زمان‌دار، از دست نده)
    // ==========================================================
    /** نوع مرحله ویژه؛ NONE یعنی مرحله عادی */
    private SpecialLevelType specialLevelType = SpecialLevelType.NONE;
    /** نبرد زمان‌دار: تعداد زامبی‌ای که باید کشته شود */
    private int timedWarTargetKills;
    /** نبرد زمان‌دار: طول تایمر بر حسب تیک */
    private int timedWarDurationTicks;
    /** از دست نده: سقف گیاهانی که می‌توان از دست داد */
    private int maxPlantLosses;

    public SpecialLevelType getSpecialLevelType() { return specialLevelType; }
    public void setSpecialLevelType(SpecialLevelType specialLevelType) { this.specialLevelType = specialLevelType; }
    public int getTimedWarTargetKills() { return timedWarTargetKills; }
    public void setTimedWarTargetKills(int timedWarTargetKills) { this.timedWarTargetKills = timedWarTargetKills; }
    public int getTimedWarDurationTicks() { return timedWarDurationTicks; }
    public void setTimedWarDurationTicks(int timedWarDurationTicks) { this.timedWarDurationTicks = timedWarDurationTicks; }
    public int getMaxPlantLosses() { return maxPlantLosses; }
    public void setMaxPlantLosses(int maxPlantLosses) { this.maxPlantLosses = maxPlantLosses; }

    /** Score game (MioPoint): like a normal level, but the score at the moment the game ends is what matters */
    private boolean scoreGame = false;
    public boolean isScoreGame() { return scoreGame; }
    public void setScoreGame(boolean scoreGame) { this.scoreGame = scoreGame; }
    private GameStrategy gameStrategy;

    /** آیا آماده‌سازی اولیه محیط فصل (setUpSurrounding) انجام شده؟ گارد برای جلوگیری از اجرای دوباره */
    private boolean surroundingSetUp = false;

    public boolean isSurroundingSetUp() { return surroundingSetUp; }

    public void setSurroundingSetUp(boolean surroundingSetUp) { this.surroundingSetUp = surroundingSetUp; }

    private CurrentGameData currentGameData;

    public Game(List<ZombieType> allowedZombies, List<Wave> waves,
                int chapter, int chapterLevel, GameStrategyType strategyType) {
        gameplay = new Tile[ROWS][TOTAL_COLS];

        for (int i = 0; i < ROWS; i++) {
            for (int j = 0; j < TOTAL_COLS; j++) {
                // 🌟 معماری جدید تایل: نوع زمین با TileType مشخص می‌شود + مختصات هم ست می‌شود
                gameplay[i][j] = new Tile(TileType.NORMAL, i, j);
            }
        }

        this.elapsedTick = 0;
        this.chapter = chapter;
        this.chapterLevel = chapterLevel;
        this.allowedZombies = allowedZombies;
        this.waves = waves;

        // 🌟 ساخت استراتژی با this — این باید آخرین کار کانستراکتور باشد چون استراتژی
        // به فیلدهای Game (زمین و لیست Wave ها) نیاز دارد.
        // داده‌هایی که این لحظه هنوز آماده نیستند (CurrentGameData و محتوای Wave ها)
        // را NormalGame به صورت lazy در اولین تیک می‌گیرد.
        this.strategyType = (strategyType != null) ? strategyType : GameStrategyType.NORMAL;
        this.gameStrategy = this.strategyType.createStrategy(this);
    }

    public Tile[][] getGameplay() {
        return gameplay;
    }

    public void setGameplay(Tile[][] gameplay) {
        this.gameplay = gameplay;
    }

    public CurrentGameData getCurrentGameData() {
        return currentGameData;
    }

    public void setCurrentGameData(CurrentGameData currentGameData) {
        this.currentGameData = currentGameData;
    }

    public int getElapsedTime() {
        return elapsedTick;
    }

    public GameStrategy getGameStrategy() {
        return gameStrategy;
    }

    public GameStrategyType getStrategyType() {
        return strategyType;
    }

    public List<Sun> getSuns() {
        return gameSuns;
    }

    public String update() {
        StringBuilder stringBuilder = new StringBuilder();
        CurrentGameData gameData = CurrentGameData.getCurrentGameData();

        if (gameData != null && gameData.getCurrentLivingThings() != null) {
            // ساخت یک کپی از لیست برای جلوگیری از خطای ConcurrentModificationException هنگام مرگ موجودات
            List<Entity> livingThingsCopy = new ArrayList<>(gameData.getCurrentLivingThings());

            for (Entity entity : livingThingsCopy) {
                if (entity != null) {
                    String updateResult = entity.update();
                    if (updateResult != null && !updateResult.isEmpty()) {
                        stringBuilder.append(updateResult).append("\n");
                    }
                }
            }
        }
        // Re-sync tile membership after all entities moved this tick.
        // Without this, zombies stay in the spawn tile's list forever and
        // show map / plant attacks / lawn mowers never see them advance.
        if (gameData != null) syncZombieTiles(gameData);

        return stringBuilder.toString();
    }

    /**
     * Keeps each tile's zombie list in sync with the zombies' real positions.
     * Tiles never own zombies between ticks; the zombie list + position is the
     * source of truth and tiles are refilled from it every tick.
     */
    private void syncZombieTiles(CurrentGameData gameData) {
        Tile[][] grid = gameData.getGamePlay();
        if (grid == null) return;
        for (Tile[] rowTiles : grid) {
            for (Tile tile : rowTiles) {
                if (tile != null && tile.getZombies() != null) tile.getZombies().clear();
            }
        }
        for (Zombie zombie : new ArrayList<>(gameData.getZombies())) {
            if (zombie == null || zombie.getHp() <= 0) continue;
            Tile tile = gameData.findTile(zombie.getRow(), zombie.getColumn());
            if (tile != null && !tile.getZombies().contains(zombie)) tile.addZombie(zombie);
        }
    }

    public List<ZombieType> getAllowedZombies() {
        return allowedZombies;
    }

    public List<PlantType> getAllowedPlants() {
        return allowedPlants;
    }

    public void setAllowedPlants(List<PlantType> allowedPlants) {
        this.allowedPlants = (allowedPlants != null) ? allowedPlants : new ArrayList<>();
    }

    public List<Sun> getGameSuns() {
        return gameSuns;
    }

    public int getElapsedTick() {
        return elapsedTick;
    }

    public void setElapsedTick(int elapsedTick) {
        this.elapsedTick = elapsedTick;
    }

    public int getChapterLevel() {
        return chapterLevel;
    }

    public int getChapter() { return chapter; }

    public List<Wave> getWaves() {
        return waves;
    }

    /** آیا بازی باخته شده؟ (زامبی بعد از مصرف ماشین چمن‌زنی به انتهای ردیف برسد) */
    private boolean gameOver = false;

    public boolean isGameOver() {
        return gameOver;
    }

    public void setGameOver(boolean gameOver) {
        this.gameOver = gameOver;
    }
}
