package models.gameChapters;

import models.Game;
import models.gameModels.CurrentGameData;
import models.gameModels.entities.Grave;
import models.gameModels.entities.tiles.Tile;
import models.gameModels.enums.SpecialLevelType;
import models.gameModels.enums.GameStrategyType;
import models.gameModels.enums.PlantType;
import models.gameModels.enums.TileType;
import models.gameModels.enums.ZombieType;

import java.util.List;

/**
 * فصل قرون وسطی / عصر تاریکی (Dark Ages) — فصل چهارم Adventure.
 *
 * ویژگی‌ها طبق داک:
 * - شب است و از آسمان خورشید نمی‌افتد (DarkAgeStrategy.sunMaking خنثی شده)
 * - قبرهای تصادفی اول هر موج + قبرهای دارای ۵۰ خورشید یا غذای گیاه (در DarkAgeStrategy)
 * - نکرومنسی: خانه‌های NECROMANCY اگر قبر داشته باشند، اول هر موج زامبی بیرون می‌دهند
 *
 * فقط مرحله‌های ۱ و ۲ پیاده شده‌اند؛ مرحله ۳ (ویژه) و ۴ (رئیس) بعدا اضافه می‌شوند.
 */
public class DarkAgesChapter extends Chapter {

    // ==========================================================
    // تنظیمات سلیقه‌ای این فصل
    // ==========================================================

    /** خانه‌های نکرومنسی هر مرحله: {ردیف، ستون} */
    private static final int[][] NECROMANCY_TILES_LEVEL_1 = { // to complete
            {1, 4},
            {3, 6},
            {2, 5},
    };
    private static final int[][] NECROMANCY_TILES_LEVEL_2 = { // to complete
            {1, 4},
            {3, 6},
    };

    /** قبرهای ابتدای مرحله: {ردیف، ستون} */
    private static final int[][] INITIAL_GRAVE_POSITIONS_LEVEL_1 = { // to complete
            {2, 5},
            {0, 6},
    };
    private static final int[][] INITIAL_GRAVE_POSITIONS_LEVEL_2 = { // to complete
            {1, 5},
            {3, 6},
            {4, 5},
            {0, 4}
    };

    private static final int[][] NECROMANCY_TILES_LEVEL_3 = { // to complete
            {0, 5},
            {2, 6},
            {4, 4},
    };

    private static final int[][] INITIAL_GRAVE_POSITIONS_LEVEL_3 = { // to complete
            {2, 6},
            {1, 4},
            {3, 5},
    };

    /** حداقل/حداکثر قبر تصادفی که اول هر موج سبز می‌شود */
    public static final int MIN_GRAVES_PER_WAVE = 0; // to complete
    public static final int MAX_GRAVES_PER_WAVE = 3; // to complete

    /** شانس اینکه قبر جدید ۵۰ خورشید یا غذای گیاه داشته باشد (درصد) */
    public static final int GRAVE_SUN_CHANCE_PERCENT = 30; // to complete
    public static final int GRAVE_PLANT_FOOD_CHANCE_PERCENT = 15; // to complete

    /** Rolls the contents of a grave (same chances for initial and wave-spawned graves). */
    public static Grave.GraveBonus rollGraveBonus() {
        int roll = java.util.concurrent.ThreadLocalRandom.current().nextInt(100);
        if (roll < GRAVE_SUN_CHANCE_PERCENT) return Grave.GraveBonus.SUN_50;
        if (roll < GRAVE_SUN_CHANCE_PERCENT + GRAVE_PLANT_FOOD_CHANCE_PERCENT) return Grave.GraveBonus.PLANT_FOOD;
        return Grave.GraveBonus.NONE;
    }

    private static final int[] WAVE_COSTS_LEVEL_1 = {1300,1700}; // to complete
    private static final int[] WAVE_COSTS_LEVEL_2 = {1400, 1900, 2400}; // to complete
    private static final int[] WAVE_COSTS_LEVEL_3 = {1600, 2100, 2700}; // to complete

    /** زامبی‌های عمومی + زامبی‌های مخصوص این فصل (Knight، Juggler، Wizard، King، Imp Dragon) */
    // Allowed zombies PER LEVEL - adjust each level list freely
    private static final List<ZombieType> ALLOWED_ZOMBIES_LEVEL_1 = List.of(
            ZombieType.DEFAULT,
            ZombieType.DEFAULT,
            ZombieType.BUCKET_HEAD,
            ZombieType.WIZARD,
            ZombieType.IMP_DRAGON
    );
    private static final List<ZombieType> ALLOWED_ZOMBIES_LEVEL_2 = List.of(
            ZombieType.DEFAULT,
            ZombieType.PROSPECTOR,
            ZombieType.KNIGHT,
            ZombieType.KING,
            ZombieType.BARREL_ROLLER,
            ZombieType.IMP,
            ZombieType.JUGGLER,
            ZombieType.WIZARD
    );
    private static final List<ZombieType> ALLOWED_ZOMBIES_LEVEL_3 = List.of(
            ZombieType.DEFAULT,
            ZombieType.CONE_HEAD,
            ZombieType.KNIGHT,
            ZombieType.GARGANTUAR,
            ZombieType.JUGGLER,
            ZombieType.JUGGLER,
            ZombieType.WIZARD,
            ZombieType.WIZARD,
            ZombieType.KING,
            ZombieType.KING,
            ZombieType.IMP_DRAGON,
            ZombieType.IMP_DRAGON
    );

    // Allowed plants PER LEVEL - "available plants" in the choose plant menu =
    // (this list) AND (plants the player has unlocked). Adjust freely.
    private static final List<PlantType> ALLOWED_PLANTS_LEVEL_1 = List.of(
            PlantType.SUN_SHROOM,
            PlantType.PUFF_SHROOM,
            PlantType.PEASHOOTER,
            PlantType.POTATO_MINE
    );
    private static final List<PlantType> ALLOWED_PLANTS_LEVEL_2 = List.of(
            PlantType.SUN_SHROOM,
            PlantType.PUFF_SHROOM,
            PlantType.FUME_SHROOM,
            PlantType.PEASHOOTER,
            PlantType.BONK_CHOY,
            PlantType.CHERRY_BOMB,
            PlantType.POTATO_MINE,
            PlantType.TORCHWOOD,
            PlantType.IMITATER,
            PlantType.ENCHANT_MINT,
            PlantType.HYPNO_SHROOM
    );
    private static final List<PlantType> ALLOWED_PLANTS_LEVEL_3 = List.of(
            PlantType.SUN_SHROOM,
            PlantType.PUFF_SHROOM,
            PlantType.FUME_SHROOM,
            PlantType.PEASHOOTER,
            PlantType.BONK_CHOY,
            PlantType.CHERRY_BOMB,
            PlantType.POTATO_MINE,
            PlantType.TORCHWOOD,
            PlantType.IMITATER,
            PlantType.ENCHANT_MINT,
            PlantType.HYPNO_SHROOM,
            PlantType.PEA_POD,
            PlantType.SNOW_PEA,
            PlantType.KERNEL_PULT
    );

    // ==========================================================
    // پیاده‌سازی تنظیمات فصل
    // ==========================================================

    public DarkAgesChapter() {
        // فصل چهارم Adventure؛ با تمام شدن ساحل موج بزرگ باز می‌شود
        super("Dark Ages", 4, false);
    }


    @Override
    protected List<ZombieType> getAllowedZombies(int level) {
        checkLevelImplemented(level);
        if (level == 1) return ALLOWED_ZOMBIES_LEVEL_1;
        if (level == 2) return ALLOWED_ZOMBIES_LEVEL_2;
        return ALLOWED_ZOMBIES_LEVEL_3;
    }

    @Override
    protected List<PlantType> getAllowedPlants(int level) {
        checkLevelImplemented(level);
        if (level == 1) return ALLOWED_PLANTS_LEVEL_1;
        if (level == 2) return ALLOWED_PLANTS_LEVEL_2;
        return ALLOWED_PLANTS_LEVEL_3;
    }

    @Override
    protected int[] getWaveCosts(int level) {
        checkLevelImplemented(level);
        if (level == 1) return WAVE_COSTS_LEVEL_1;
        if (level == 2) return WAVE_COSTS_LEVEL_2;
        return WAVE_COSTS_LEVEL_3;
    }

    @Override
    protected GameStrategyType getStrategyType(int level) {
        checkLevelImplemented(level);
        return GameStrategyType.DARK_AGE;
    }

    @Override
    protected void setUpLevelGround(Game game, int level) {
        checkLevelImplemented(level);
        CurrentGameData gameData = game.getCurrentGameData();

        // ۱) خانه‌های نکرومنسی (پتانسیل زامبی‌زایی از زیر قبر)
        int[][] necromancyTiles = (level == 1) ? NECROMANCY_TILES_LEVEL_1 : (level == 2) ? NECROMANCY_TILES_LEVEL_2 : NECROMANCY_TILES_LEVEL_3;
        for (int[] pos : necromancyTiles) {
            int row = pos[0];
            int col = pos[1];

            game.getGameplay()[row][col].setType(TileType.NECROMANCY);
            Tile tile = (gameData != null) ? gameData.findTile(row, col) : null;
            if (tile != null) {
                tile.setType(TileType.NECROMANCY);
            }
        }

        // ۲) قبرهای ابتدای مرحله (مثل مصر باستان، بدون محتوا)
        int[][] gravePositions = (level == 1) ? INITIAL_GRAVE_POSITIONS_LEVEL_1 : (level == 2) ? INITIAL_GRAVE_POSITIONS_LEVEL_2 : INITIAL_GRAVE_POSITIONS_LEVEL_3;
        for (int[] pos : gravePositions) {
            int row = pos[0];
            int col = pos[1];

            // Initial graves can also hold 50 sun / plant food with the same chances
            // (bonus lives on the CurrentGameData grid only, so it is not counted twice;
            //  show map reads that grid, so G$/GF appear for initial graves too)
            Grave.GraveBonus bonus = rollGraveBonus();
            game.getGameplay()[row][col].setGrave(new Grave());
            Tile tile = (gameData != null) ? gameData.findTile(row, col) : null;
            if (tile != null) {
                tile.setGrave(new Grave(bonus));
            }
        }
    }

    /** مرحله ۳ (ویژه) و ۴ (رئیس) هنوز پیاده نشده‌اند */
    private void checkLevelImplemented(int level) {
        if (level > 3) {
            throw new UnsupportedOperationException(
                    "Dark Ages level " + level + " (boss) is not implemented yet.");
        }
    }

    /** \ud83c\udf1f مرحله 3 این فصل ویژه است: «گیاهان زندانی» نوع اول (از هر خانواده فقط یک گیاه) */
    @Override
    protected void configureSpecialLevel(Game game, int level) {
        if (level == 3) {
            game.setSpecialLevelType(SpecialLevelType.LOCKED_PLANTS);
        }
    }
}
