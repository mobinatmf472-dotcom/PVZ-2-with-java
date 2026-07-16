package models.gameChapters;

import models.Game;
import models.gameModels.CurrentGameData;
import models.gameModels.entities.Grave;
import models.gameModels.enums.*;

import java.util.List;

/**
 * فصل مصر باستان (Ancient Egypt) — اولین فصل Adventure.
 *
 * طبق داک فقط دو ویژگی خاص دارد:
 * ۱) قبر: در ابتدای هر مرحله تعدادی قبر (با ۷۰۰ جان) روی زمین هست که جلوی تیرهای مستقیم را می‌گیرد.
 * ۲) گردباد: فقط در موج آخر، زامبی‌ها ممکن است ۱ تا ۴ ستون جلوتر از حالت عادی وارد شوند.
 *
 * ⚠️ همهٔ موارد سلیقه‌ای در بخش «تنظیمات سلیقه‌ای» پایین جمع شده‌اند — فقط همین‌ها را عوض کن.
 *
 * فقط مرحله‌های ۱ و ۲ پیاده شده‌اند؛ مرحله ۳ (ویژه) و ۴ (رئیس) بعدا اضافه می‌شوند.
 */
public class AncientEgyptChapter extends Chapter {

    // ==========================================================
    // 🎨 تنظیمات سلیقه‌ای — اینجا را مطابق میل خودت عوض کن
    // ==========================================================

    /** جای قبرهای مرحله ۱ — هر عضو = {ردیف، ستون} (ردیف | ۰ تا ۴، ستون | ۰ تا ۸) */
    private static final int[][] GRAVE_POSITIONS_LEVEL_1 = {
            {1, 5},
            {3, 6},
            {4, 7},
    };

    /** جای قبرهای مرحله ۲ — کمی سخت‌تر از مرحله ۱ */
    private static final int[][] GRAVE_POSITIONS_LEVEL_2 = {
            {0, 5},
            {2, 4},
            {4, 6},
            {3, 7},
    };

    /** cost موج‌های مرحله ۱ — طول آرایه = تعداد موج‌ها */
    private static final int[] WAVE_COSTS_LEVEL_1 = {1000, 1500, 2100};

    /** cost موج‌های مرحله ۲ */
    private static final int[] WAVE_COSTS_LEVEL_2 = {1200, 1700, 2300, 2800};

    /** cost موج‌های مرحله ۳ (ویژه — شب عملیات) */
    private static final int[] WAVE_COSTS_LEVEL_3 = {1500, 2000, 2600, 3200}; // to complete

    /** جای قبرهای مرحله ۳ */
    private static final int[][] GRAVE_POSITIONS_LEVEL_3 = { // to complete
            {1, 4},
            {3, 6},
            {2, 6},
            {4, 5}
    };


    /** شانس اینکه یک زامبی موج آخر با گردباد بیاید (درصد، ۰ تا ۱۰۰) */
    public static final int TORNADO_CHANCE_PERCENT = 30;

    /** زامبی‌های مجاز این فصل — زامبی‌های عمومی + زامبی‌های مخصوص مصر طبق داک (Ra، Explorer، Tomb Raiser) */
    // Allowed zombies PER LEVEL - adjust each level list freely
    private static final List<ZombieType> ALLOWED_ZOMBIES_LEVEL_1 = List.of(
            ZombieType.DEFAULT,
            ZombieType.DEFAULT,
            ZombieType.DEFAULT,
            ZombieType.CONE_HEAD,
            ZombieType.CONE_HEAD,
            ZombieType.RA
    );
    private static final List<ZombieType> ALLOWED_ZOMBIES_LEVEL_2 = List.of(
            ZombieType.DEFAULT,
            ZombieType.DEFAULT,
            ZombieType.CONE_HEAD,
            ZombieType.BUCKET_HEAD,
            ZombieType.BUCKET_HEAD,
            ZombieType.RA,
            ZombieType.RA,
            ZombieType.TURQUOISE,
            ZombieType.IMP,
            ZombieType.TOMB_RAISER
    );
    private static final List<ZombieType> ALLOWED_ZOMBIES_LEVEL_3 = List.of(
            ZombieType.DEFAULT,
            ZombieType.BRICK_HEAD,
            ZombieType.BUCKET_HEAD,
            ZombieType.RA,
            ZombieType.EXPLORER,
            ZombieType.TOMB_RAISER,
            ZombieType.GARGANTUAR
    );

    // Allowed plants PER LEVEL - "available plants" in the choose plant menu =
    // (this list) AND (plants the player has unlocked). Adjust freely.
    private static final List<PlantType> ALLOWED_PLANTS_LEVEL_1 = List.of(
            PlantType.SUNFLOWER,
            PlantType.PEASHOOTER,
            PlantType.WALL_NUT,
            PlantType.POTATO_MINE
    );
    private static final List<PlantType> ALLOWED_PLANTS_LEVEL_2 = List.of(
            PlantType.SUNFLOWER,
            PlantType.PEASHOOTER,
            PlantType.WALL_NUT,
            PlantType.POTATO_MINE,
            PlantType.CABBAGE_PULT,
            PlantType.ICEBERG_LETTUCE,
            PlantType.REPEATER,
            PlantType.TWIN_SUNFLOWER,
            PlantType.GRAVE_BUSTER,
            PlantType.BONK_CHOY
    );
    private static final List<PlantType> ALLOWED_PLANTS_LEVEL_3 = List.of(
            PlantType.SUNFLOWER,
            PlantType.TWIN_SUNFLOWER,
            PlantType.PEASHOOTER,
            PlantType.REPEATER,
            PlantType.SNOW_PEA,
            PlantType.POTATO_MINE,
            PlantType.SQUASH,
            PlantType.BONK_CHOY,
            PlantType.CABBAGE_PULT,
            PlantType.KERNEL_PULT,
            PlantType.CHERRY_BOMB,
            PlantType.ICEBERG_LETTUCE,
            PlantType.GRAVE_BUSTER
    );

    // ==========================================================
    // پیاده‌سازی تنظیمات فصل
    // ==========================================================

    public AncientEgyptChapter() {
        // فصل اول Adventure است و از ابتدا باز است
        super("Ancient Egypt", 1, true);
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
        // 🌟 معماری جدید: فصل فقط «نوع» استراتژی را اعلام می‌کند؛ خود Game آن را با this می‌سازد
        return GameStrategyType.ANCIENT_EGYPT;
    }

    @Override
    protected void setUpLevelGround(Game game, int level) {
        checkLevelImplemented(level);
        int[][] gravePositions = (level == 1) ? GRAVE_POSITIONS_LEVEL_1
                : (level == 2) ? GRAVE_POSITIONS_LEVEL_2
                : GRAVE_POSITIONS_LEVEL_3;

        CurrentGameData gameData = game.getCurrentGameData();
        for (int[] pos : gravePositions) {
            int row = pos[0];
            int col = pos[1];

            // هم نقشهٔ پایهٔ Game و هم نقشهٔ در حال بازی CurrentGameData آپدیت می‌شوند
            // (چون CurrentGameData کپی جدای خودش را از زمین نگه می‌دارد و findTile از آن می‌خواند)
            // 🌟 معماری جدید تایل: تایل عوض نمی‌شود، فقط قبر رویش گذاشته می‌شود
            game.getGameplay()[row][col].setGrave(new Grave());
            if (gameData != null && gameData.findTile(row, col) != null) {
                gameData.findTile(row, col).setGrave(new Grave());
            }
        }
    }

    /** 🌟 مرحله ۳ این فصل = مرحله ویژه «شب عملیات» (هیچ خورشیدی از آسمان نمی‌بارد) */
    @Override
    protected void configureSpecialLevel(Game game, int level) {
        if (level == 3) {
            game.setSpecialLevelType(SpecialLevelType.NIGHT_OPS);
        }
    }

    /** فقط مرحله ۴ (رئیس) هنوز پیاده نشده است */
    private void checkLevelImplemented(int level) {
        if (level > 3) {
            throw new UnsupportedOperationException(
                    "Ancient Egypt level " + level + " (boss) is not implemented yet.");
        }
    }
}
