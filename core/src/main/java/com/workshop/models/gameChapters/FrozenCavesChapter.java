package com.workshop.models.gameChapters;

import com.workshop.models.Game;
import com.workshop.models.gameModels.CurrentGameData;
import com.workshop.models.gameModels.entities.tiles.Tile;
import com.workshop.models.gameModels.enums.Direction;
import com.workshop.models.gameModels.enums.GameStrategyType;
import com.workshop.models.gameModels.enums.SpecialLevelType;
import com.workshop.models.gameModels.enums.PlantType;
import com.workshop.models.gameModels.enums.TileType;
import com.workshop.models.gameModels.enums.ZombieType;

import java.util.List;

public class FrozenCavesChapter extends Chapter {

    private static final int[][] SLIPPERY_TILES_LEVEL_1 = {
            {1, 4, 1},
            {3, 6, 0},
    };
    private static final int[][] SLIPPERY_TILES_LEVEL_2 = {
            {0, 3, 1},
            {2, 5, 0},
            {4, 6, 0},
            {3, 4, 1},
    };
    private static final int[][] SLIPPERY_TILES_LEVEL_3 = {
            {1, 3, 0},
            {3, 5, 1},
            {4, 4, 0},
    };

    public static final int[][] FROZEN_ZOMBIE_POSITIONS_LEVEL_1 = {
            {1, 8},
            {4, 7},
    };
    public static final int[][] FROZEN_ZOMBIE_POSITIONS_LEVEL_2 = {
            {0, 5},
            {2, 6},
            {4, 7},
    };
    public static final int[][] FROZEN_ZOMBIE_POSITIONS_LEVEL_3 = {
            {1, 6},
            {3, 8},
            {4, 5},
    };

    public static int[][] getFrozenZombiePositions(int level) {
        if (level == 1) return FROZEN_ZOMBIE_POSITIONS_LEVEL_1;
        if (level == 2) return FROZEN_ZOMBIE_POSITIONS_LEVEL_2;
        return FROZEN_ZOMBIE_POSITIONS_LEVEL_3;
    }

    public static final float STARTING_ZOMBIE_ICE_DURATION_SECONDS = 20.0f;

    public static final int ICY_WIND_CHANCE_PERCENT = 100;

    public static final int ICY_WIND_MAX_ROWS = 2;

    // سرعتِ حرکتِ موجودیتِ متحرکِ باد یخی (IceWind) از راستِ زمین به چپ؛ واحدش مثلِ LawnMover
    // به‌صورت per-tick است (در IceWind.update با Game.TICKS_PER_SECOND به واحدِ ثانیه تبدیل
    // می‌شود)
    public static final float ICY_WIND_SPEED = 45f;

    public static final float FIRE_MELT_DAMAGE_PER_TICK = 6f;

    private static final int[] WAVE_COSTS_LEVEL_1 = {1100, 1600};
    private static final int[] WAVE_COSTS_LEVEL_2 = {1200, 1700, 2200};
    private static final int[] WAVE_COSTS_LEVEL_3 = {1300, 1800, 2300};

    // تعدادِ زامبیِ هدف برای تکمیلِ ماموریتِ Timed War
    public static final int TIMED_WAR_TARGET_KILLS = 5;

    // اندازه‌ی پنجره‌ی زمانیِ رولینگ (نه یک ددلاینِ یک‌بارِ ثابت از ابتدای بازی): در هر لحظه،
    // تعدادِ زامبی‌هایی که دقیقاً در همین چند ثانیه‌ی اخیر کشته شده‌اند حساب می‌شود
    public static final float TIMED_WAR_DURATION_SECONDS = 10.0f;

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
            PlantType.ROTOBAGA,
            PlantType.WALL_NUT,
            PlantType.CHERRY_BOMB,
            PlantType.JALAPENO,
            PlantType.WASABI_WHIP
    );
    private static final List<PlantType> ALLOWED_PLANTS_LEVEL_3 = List.of(
            PlantType.SUNFLOWER,
            PlantType.TWIN_SUNFLOWER,
            PlantType.PEASHOOTER,
            PlantType.REPEATER,
            PlantType.FIRE_PEASHOOTER,
            PlantType.PEPPER_PULT,
            PlantType.POTATO_MINE,
            PlantType.ICEBERG_LETTUCE,
            PlantType.JALAPENO,
            PlantType.MELON_PULT,
            PlantType.ROTOBAGA,
            PlantType.HOT_POTATO
    );

    public FrozenCavesChapter() {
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
    // زمین لول‌های چپتر غار یخی را آماده می‌کند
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

            game.getGameplay()[row][col].setType(TileType.SLIPPERY);
            game.getGameplay()[row][col].setSlipDirection(direction);

            Tile tile = (gameData != null) ? gameData.findTile(row, col) : null;
            if (tile != null) {
                tile.setType(TileType.SLIPPERY);
                tile.setSlipDirection(direction);
            }
        }
    }

    @Override
    protected void configureSpecialLevel(Game game, int level) {
        if (level == 3) {
            game.setSpecialLevelType(SpecialLevelType.TIMED_WAR);
            game.setTimedWarTargetKills(TIMED_WAR_TARGET_KILLS);
            game.setTimedWarDurationSeconds(TIMED_WAR_DURATION_SECONDS);
        }
    }

    private void checkLevelImplemented(int level) {
        if (level > 3) {
            throw new UnsupportedOperationException(
                    "Frozen Caves level " + level + " (boss) is not implemented yet.");
        }
    }
}
