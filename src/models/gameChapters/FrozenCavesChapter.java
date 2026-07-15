package models.gameChapters;

import models.Game;
import models.gameModels.CurrentGameData;
import models.gameModels.entities.tiles.Tile;
import models.gameModels.enums.Direction;
import models.gameModels.enums.GameStrategyType;
import models.gameModels.enums.SpecialLevelType;
import models.gameModels.enums.PlantType;
import models.gameModels.enums.TileType;
import models.gameModels.enums.ZombieType;

import java.util.List;

/**
 * فصل غارهای یخی (Frozen Caves) — فصل دوم Adventure.
 *
 * ویژگی‌ها طبق داک:
 * - زامبی‌ها با تیر یخی گیاهان یخ/سرما نمی‌زنند (در CollisionService با چک نوع استراتژی هندل شده)
 * - باد یخی، زمین لیز و زامبی یخ‌زده (منطق حین بازی در FrozenLandStrategy است)
 *
 * فقط مرحله‌های ۱ و ۲ پیاده شده‌اند؛ مرحله ۳ (ویژه) و ۴ (رئیس) بعدا اضافه می‌شوند.
 */
public class FrozenCavesChapter extends Chapter {

    // ==========================================================
    // تنظیمات سلیقه‌ای این فصل
    // ==========================================================

    /** خانه‌های لیز هر مرحله: {ردیف، ستون، جهت} — جهت: 0 = بالا، 1 = پایین */
    private static final int[][] SLIPPERY_TILES_LEVEL_1 = { // to complete
            {1, 4, 1},
            {3, 6, 0},
    };
    private static final int[][] SLIPPERY_TILES_LEVEL_2 = { // to complete
            {0, 3, 1},
            {2, 5, 0},
            {4, 6, 0},
            {3, 4, 1},
    };
    private static final int[][] SLIPPERY_TILES_LEVEL_3 = { // to complete
            {1, 3, 0},
            {3, 5, 1},
            {4, 4, 0},
    };

    /** جای زامبی‌های یخ‌زدهٔ ابتدای مرحله — هر لول موقعیت‌های متفاوتی دارد */
    public static final int[][] FROZEN_ZOMBIE_POSITIONS_LEVEL_1 = { // to complete
            {1, 8},
            {4, 7},
    };
    public static final int[][] FROZEN_ZOMBIE_POSITIONS_LEVEL_2 = { // to complete
            {0, 5},
            {2, 6},
            {4, 7},
    };
    public static final int[][] FROZEN_ZOMBIE_POSITIONS_LEVEL_3 = { // to complete
            {1, 6},
            {3, 8},
            {4, 5},
    };

    /** انتخاب موقعیت زامبی‌های یخ‌زده بر اساس شماره مرحله (برای FrozenLandStrategy) */
    public static int[][] getFrozenZombiePositions(int level) {
        if (level == 1) return FROZEN_ZOMBIE_POSITIONS_LEVEL_1;
        if (level == 2) return FROZEN_ZOMBIE_POSITIONS_LEVEL_2;
        return FROZEN_ZOMBIE_POSITIONS_LEVEL_3;
    }

    /** مدت یخ بودن زامبی‌های ابتدای مرحله (تیک) */
    public static final int STARTING_ZOMBIE_ICE_DURATION_TICKS = 200; // to complete

    /** شانس وزیدن باد یخی در شروع هر موج (درصد) */
    public static final int ICY_WIND_CHANCE_PERCENT = 40; // to complete

    /** حداکثر تعداد ردیف‌هایی که باد یخی می‌زند */
    public static final int ICY_WIND_MAX_ROWS = 2; // to complete

    /** طبق داک (سلیقه‌ای نیست): گیاه آتشین مجاور یخ را با نرخ ۶۰ جان بر ثانیه = ۶ در هر تیک آب می‌کند */
    public static final int FIRE_MELT_DAMAGE_PER_TICK = 6;

    private static final int[] WAVE_COSTS_LEVEL_1 = {1200, 1700, 2200}; // to complete
    private static final int[] WAVE_COSTS_LEVEL_2 = {1300, 1800, 2300, 2800}; // to complete
    /** cost موج‌های مرحله ۳ (ویژه — نبرد زمان‌دار) */
    private static final int[] WAVE_COSTS_LEVEL_3 = {1400, 1900, 2400, 2900}; // to complete

    /** نبرد زمان‌دار (نوع اول): تعداد زامبی‌ای که باید تا پایان تایمر کشته شود */
    public static final int TIMED_WAR_TARGET_KILLS = 15; // to complete

    /** نبرد زمان‌دار: طول تایمر بر حسب تیک (۱۲۰۰ تیک = ۱۲۰ ثانیه) */
    public static final int TIMED_WAR_DURATION_TICKS = 1200; // to complete

    /** زامبی‌های عمومی + زامبی‌های مخصوص این فصل (Dodo، Hunter، Troglobite) */
    // Allowed zombies PER LEVEL - adjust each level list freely
    private static final List<ZombieType> ALLOWED_ZOMBIES_LEVEL_1 = List.of(
            ZombieType.DEFAULT,
            ZombieType.DEFAULT,
            ZombieType.CONE_HEAD,
            ZombieType.DODO
    );
    private static final List<ZombieType> ALLOWED_ZOMBIES_LEVEL_2 = List.of(
            ZombieType.DEFAULT,
            ZombieType.DEFAULT,
            ZombieType.CONE_HEAD,
            ZombieType.CONE_HEAD,
            ZombieType.BUCKET_HEAD,
            ZombieType.DODO,
            ZombieType.DODO,
            ZombieType.BARREL_ROLLER,
            ZombieType.HUNTER
    );
    private static final List<ZombieType> ALLOWED_ZOMBIES_LEVEL_3 = List.of(
            ZombieType.DEFAULT,
            ZombieType.CONE_HEAD,
            ZombieType.BUCKET_HEAD,
            ZombieType.ARCADE,
            ZombieType.DODO,
            ZombieType.HUNTER,
            ZombieType.TROGLOBITE
    );

    // Allowed plants PER LEVEL - "available plants" in the choose plant menu =
    // (this list) AND (plants the player has unlocked). Adjust freely.
    private static final List<PlantType> ALLOWED_PLANTS_LEVEL_1 = List.of(
            PlantType.SUNFLOWER,
            PlantType.PEASHOOTER,
            PlantType.FIRE_PEASHOOTER,
            PlantType.POTATO_MINE,
            PlantType.HOT_POTATO,
            PlantType.PEPPER_PULT,
            PlantType.ROTOBAGA,
            PlantType.WALL_NUT
    );
    private static final List<PlantType> ALLOWED_PLANTS_LEVEL_2 = List.of(
            PlantType.SUNFLOWER,
            PlantType.PEASHOOTER,
            PlantType.FIRE_PEASHOOTER,
            PlantType.PEPPER_PULT,
            PlantType.BONK_CHOY,
            PlantType.ICEBERG_LETTUCE,
            PlantType.POTATO_MINE,
            PlantType.HOT_POTATO,
            PlantType.PEPPER_PULT,
            PlantType.ROTOBAGA,
            PlantType.WALL_NUT,
            PlantType.CHERRY_BOMB
    );
    private static final List<PlantType> ALLOWED_PLANTS_LEVEL_3 = List.of(
            PlantType.SUNFLOWER,
            PlantType.TWIN_SUNFLOWER,
            PlantType.PEASHOOTER,
            PlantType.REPEATER,
            PlantType.FIRE_PEASHOOTER,
            PlantType.PEPPER_PULT,
            PlantType.BONK_CHOY,
            PlantType.ICEBERG_LETTUCE,
            PlantType.JALAPENO,
            PlantType.MELON_PULT,
            PlantType.POTATO_MINE
    );

    // ==========================================================
    // پیاده‌سازی تنظیمات فصل
    // ==========================================================

    public FrozenCavesChapter() {
        // فصل دوم Adventure؛ با تمام شدن مصر باستان باز می‌شود
        super("Frozen Caves", 2, false);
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
        return GameStrategyType.FROZEN_LAND;
    }

    @Override
    protected void setUpLevelGround(Game game, int level) {
        checkLevelImplemented(level);
        int[][] slipperyTiles = (level == 1) ? SLIPPERY_TILES_LEVEL_1
                : (level == 2) ? SLIPPERY_TILES_LEVEL_2
                : SLIPPERY_TILES_LEVEL_3;

        CurrentGameData gameData = game.getCurrentGameData();
        for (int[] pos : slipperyTiles) {
            int row = pos[0];
            int col = pos[1];
            Direction direction = (pos[2] == 0) ? Direction.UP : Direction.DOWN;

            // هم نقشه پایه Game و هم کپی در حال بازی CurrentGameData هماهنگ می‌شوند
            game.getGameplay()[row][col].setType(TileType.SLIPPERY);
            game.getGameplay()[row][col].setSlipDirection(direction);

            Tile tile = (gameData != null) ? gameData.findTile(row, col) : null;
            if (tile != null) {
                tile.setType(TileType.SLIPPERY);
                tile.setSlipDirection(direction);
            }
        }
        // زامبی‌های یخ‌زدهٔ ابتدای مرحله در FrozenLandStrategy.setUpSurrounding ساخته می‌شوند
    }

    /** 🌟 مرحله ۳ این فصل = مرحله ویژه «نبرد زمان‌دار» (نوع اول: کشتن زامبی در زمان مشخص) */
    @Override
    protected void configureSpecialLevel(Game game, int level) {
        if (level == 3) {
            game.setSpecialLevelType(SpecialLevelType.TIMED_WAR);
            game.setTimedWarTargetKills(TIMED_WAR_TARGET_KILLS);
            game.setTimedWarDurationTicks(TIMED_WAR_DURATION_TICKS);
        }
    }

    /** فقط مرحله ۴ (رئیس) هنوز پیاده نشده است */
    private void checkLevelImplemented(int level) {
        if (level > 3) {
            throw new UnsupportedOperationException(
                    "Frozen Caves level " + level + " (boss) is not implemented yet.");
        }
    }
}
