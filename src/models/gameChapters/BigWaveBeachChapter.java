package models.gameChapters;

import models.Game;
import models.gameModels.enums.*;

import java.util.List;

/**
 * فصل ساحل موج بزرگ (Big Wave Beach) — فصل سوم Adventure.
 *
 * ویژگی‌ها طبق داک:
 * - موج آب: تعدادی از ستون‌های سمت راست دریا هستند؛ کاشت روی آب فقط با Lily Pad
 *   (یا گیاهان آبی) ممکن است — قانونش در GameMechanismServices.checkCanPlant هندل شده
 * - سطح آب با هر موج زامبی تغییر می‌کند (تا یک خط حداکثر) و گیاهان غیرآبیِ زیر آب از بین می‌روند
 * - ساحل پست: اگر آب رویشان باشد ممکن است زامبی از زیرشان بیرون بیاید
 * (منطق حین بازی در WaterWaveStrategy است)
 *
 * فقط مرحله‌های ۱ و ۲ پیاده شده‌اند؛ مرحله ۳ (ویژه) و ۴ (رئیس) بعدا اضافه می‌شوند.
 */
public class BigWaveBeachChapter extends Chapter {

    // ==========================================================
    // تنظیمات سلیقه‌ای این فصل
    // ==========================================================

    /** تعداد ستون‌های آبی ابتدای مرحله (از سمت راست زمین واقعی ۹ ستونی) */
    public static final int INITIAL_WATER_COLUMNS = 3; // to complete

    /** خط حداکثر آب: سطح آب هیچوقت بیشتر از این تعداد ستون بالا نمی‌آید */
    public static final int MAX_WATER_COLUMNS = 5; // to complete

    /** خانه‌های ساحل پست — هر لول موقعیت‌های متفاوتی دارد */
    public static final int[][] LOW_BEACH_POSITIONS_LEVEL_1 = { // to complete
            {1, 6},
            {4, 8},
    };
    public static final int[][] LOW_BEACH_POSITIONS_LEVEL_2 = { // to complete
            {0, 7},
            {2, 6},
            {3, 5},
    };
    public static final int[][] LOW_BEACH_POSITIONS_LEVEL_3 = { // to complete
            {1, 5},
            {2, 8},
            {4, 6},
    };

    /** انتخاب خانه‌های ساحل پست بر اساس شماره مرحله (برای WaterWaveStrategy) */
    public static int[][] getLowBeachPositions(int level) {
        if (level == 1) return LOW_BEACH_POSITIONS_LEVEL_1;
        if (level == 2) return LOW_BEACH_POSITIONS_LEVEL_2;
        return LOW_BEACH_POSITIONS_LEVEL_3;
    }

    /** از دست نده: با از بین رفتن این تعداد گیاه، بازیکن می‌بازد */
    public static final int MAX_PLANT_LOSSES = 5; // to complete

    /** شانس بیرون آمدن زامبی از هر ساحل پستِ زیر آب در شروع هر موج (درصد) */
    public static final int LOW_BEACH_ZOMBIE_CHANCE_PERCENT = 30; // to complete

    private static final int[] WAVE_COSTS_LEVEL_1 = {1100, 1600,2200}; // to complete
    private static final int[] WAVE_COSTS_LEVEL_2 = {1300, 1700, 2300, 2800}; // to complete
    /** cost موج‌های مرحله ۳ (ویژه — از دست نده) */
    private static final int[] WAVE_COSTS_LEVEL_3 = {1500, 1900, 2500, 3000}; // to complete

    /** زامبی‌های عمومی + زامبی‌های مخصوص این فصل (Snorkel، Fisherman، Octopus) */
    // Allowed zombies PER LEVEL - adjust each level list freely
    private static final List<ZombieType> ALLOWED_ZOMBIES_LEVEL_1 = List.of(
            ZombieType.DEFAULT,
            ZombieType.DEFAULT,
            ZombieType.CONE_HEAD,
            ZombieType.CONE_HEAD,
            ZombieType.SNORKEL,
            ZombieType.PIANO
    );
    private static final List<ZombieType> ALLOWED_ZOMBIES_LEVEL_2 = List.of(
            ZombieType.DEFAULT,
            ZombieType.DEFAULT,
            ZombieType.CONE_HEAD,
            ZombieType.BUCKET_HEAD,
            ZombieType.SNORKEL,
            ZombieType.FISHERMAN,
            ZombieType.NEWS_PAPER,
            ZombieType.TURQUOISE
    );
    private static final List<ZombieType> ALLOWED_ZOMBIES_LEVEL_3 = List.of(
            ZombieType.DEFAULT,
            ZombieType.CONE_HEAD,
            ZombieType.BUCKET_HEAD,
            ZombieType.SNORKEL,
            ZombieType.SNORKEL,
            ZombieType.FISHERMAN,
            ZombieType.FISHERMAN,
            ZombieType.OCTOPUS,
            ZombieType.OCTOPUS,
            ZombieType.PARASOL,
            ZombieType.TURQUOISE,
            ZombieType.ALLSTAR
    );

    // Allowed plants PER LEVEL - "available plants" in the choose plant menu =
    // (this list) AND (plants the player has unlocked). Adjust freely.
    private static final List<PlantType> ALLOWED_PLANTS_LEVEL_1 = List.of(
            PlantType.SUNFLOWER,
            PlantType.PEASHOOTER,
            PlantType.TANGLE_KELP,
            PlantType.CABBAGE_PULT,
            PlantType.WALL_NUT,
            PlantType.LILY_PAD,
            PlantType.TANGLE_KELP,
            PlantType.SQUASH,
            PlantType.SEA_SHROOM
    );
    private static final List<PlantType> ALLOWED_PLANTS_LEVEL_2 = List.of(
            PlantType.SUNFLOWER,
            PlantType.PEASHOOTER,
            PlantType.TANGLE_KELP,
            PlantType.SEA_SHROOM,
            PlantType.SNOW_PEA,
            PlantType.CABBAGE_PULT,
            PlantType.POTATO_MINE,
            PlantType.LILY_PAD,
            PlantType.TANGLE_KELP,
            PlantType.SQUASH,
            PlantType.SEA_SHROOM,
            PlantType.TALL_NUT,
            PlantType.PEA_POD,
            PlantType.GOLD_BLOOM,
            PlantType.PHAT_BEET,
            PlantType.ICEBERG_LETTUCE
    );
    private static final List<PlantType> ALLOWED_PLANTS_LEVEL_3 = List.of(
            PlantType.SUNFLOWER,
            PlantType.TWIN_SUNFLOWER,
            PlantType.PEASHOOTER,
            PlantType.REPEATER,
            PlantType.TANGLE_KELP,
            PlantType.SEA_SHROOM,
            PlantType.SNOW_PEA,
            PlantType.SQUASH,
            PlantType.MELON_PULT,
            PlantType.CABBAGE_PULT,
            PlantType.POTATO_MINE
    );

    // ==========================================================
    // پیاده‌سازی تنظیمات فصل
    // ==========================================================

    public BigWaveBeachChapter() {
        // فصل سوم Adventure؛ با تمام شدن غارهای یخی باز می‌شود
        super("Big Wave Beach", 3, false);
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
        return GameStrategyType.WATER_WAVE;
    }

    @Override
    protected void setUpLevelGround(Game game, int level) {
        checkLevelImplemented(level);
        // ستون‌های آبی اولیه در WaterWaveStrategy.setUpSurrounding اعمال می‌شوند
        // (چون سطح آب وسط بازی هم تغییر می‌کند و منطقش باید یکجا باشد)
    }

    /** 🌟 مرحله ۳ این فصل = مرحله ویژه «از دست نده» (Love Your Plants) */
    @Override
    protected void configureSpecialLevel(Game game, int level) {
        if (level == 3) {
            game.setSpecialLevelType(SpecialLevelType.LOVE_YOUR_PLANTS);
            game.setMaxPlantLosses(MAX_PLANT_LOSSES);
        }
    }

    /** فقط مرحله ۴ (رئیس) هنوز پیاده نشده است */
    private void checkLevelImplemented(int level) {
        if (level > 3) {
            throw new UnsupportedOperationException(
                    "Big Wave Beach level " + level + " (boss) is not implemented yet.");
        }
    }
}
