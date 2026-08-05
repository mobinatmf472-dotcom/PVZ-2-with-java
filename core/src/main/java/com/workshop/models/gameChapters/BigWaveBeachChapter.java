package com.workshop.models.gameChapters;

import com.workshop.models.Game;
import com.workshop.models.gameModels.enums.*;

import java.util.List;

public class BigWaveBeachChapter extends Chapter {

    public static final int INITIAL_WATER_COLUMNS = 3;

    public static final int MAX_WATER_COLUMNS = 5;

    public static final int[][] LOW_BEACH_POSITIONS_LEVEL_1 = {
            {1, 6},
            {4, 8},
    };
    public static final int[][] LOW_BEACH_POSITIONS_LEVEL_2 = {
            {0, 7},
            {2, 6},
            {3, 5},
    };
    public static final int[][] LOW_BEACH_POSITIONS_LEVEL_3 = {
            {1, 5},
            {2, 8},
            {4, 6},
    };

    public static int[][] getLowBeachPositions(int level) {
        if (level == 1) return LOW_BEACH_POSITIONS_LEVEL_1;
        if (level == 2) return LOW_BEACH_POSITIONS_LEVEL_2;
        return LOW_BEACH_POSITIONS_LEVEL_3;
    }

    public static final int MAX_PLANT_LOSSES = 5;

    public static final int LOW_BEACH_ZOMBIE_CHANCE_PERCENT = 30;

    private static final int[] WAVE_COSTS_LEVEL_1 = {1200, 1600};
    private static final int[] WAVE_COSTS_LEVEL_2 = {1300, 1700, 2300};
    private static final int[] WAVE_COSTS_LEVEL_3 = {1500, 1900, 2500};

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

    private static final List<PlantType> ALLOWED_PLANTS_LEVEL_1 = List.of(
            PlantType.SUNFLOWER,
            PlantType.PEASHOOTER,
            PlantType.TANGLE_KELP,
            PlantType.CABBAGE_PULT,
            PlantType.WALL_NUT,
            PlantType.LILY_PAD,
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
            PlantType.SQUASH,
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
            PlantType.POTATO_MINE,
            PlantType.LILY_PAD,
            PlantType.ICEBERG_LETTUCE,
            PlantType.CHOMPER
    );

    public BigWaveBeachChapter() {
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
    }

    @Override
    protected void configureSpecialLevel(Game game, int level) {
        if (level == 3) {
            game.setSpecialLevelType(SpecialLevelType.LOVE_YOUR_PLANTS);
            game.setMaxPlantLosses(MAX_PLANT_LOSSES);
        }
    }

    private void checkLevelImplemented(int level) {
        if (level > 3) {
            throw new UnsupportedOperationException(
                    "Big Wave Beach level " + level + " (boss) is not implemented yet.");
        }
    }
}
