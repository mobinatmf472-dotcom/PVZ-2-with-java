package com.workshop.models.gameChapters;

import com.workshop.models.Game;
import com.workshop.models.gameModels.CurrentGameData;
import com.workshop.models.gameModels.entities.Grave;
import com.workshop.models.gameModels.entities.tiles.Tile;
import com.workshop.models.gameModels.enums.SpecialLevelType;
import com.workshop.models.gameModels.enums.GameStrategyType;
import com.workshop.models.gameModels.enums.PlantType;
import com.workshop.models.gameModels.enums.TileType;
import com.workshop.models.gameModels.enums.ZombieType;

import java.util.List;

public class DarkAgesChapter extends Chapter {

    private static final int[][] NECROMANCY_TILES_LEVEL_1 = {
            {1, 4},
            {3, 6},
            {2, 5},
    };
    private static final int[][] NECROMANCY_TILES_LEVEL_2 = {
            {1, 4},
            {3, 6},
    };

    private static final int[][] INITIAL_GRAVE_POSITIONS_LEVEL_1 = {
            {2, 5},
            {0, 6},
    };
    private static final int[][] INITIAL_GRAVE_POSITIONS_LEVEL_2 = {
            {1, 5},
            {3, 6},
            {4, 5},
            {0, 4}
    };

    private static final int[][] NECROMANCY_TILES_LEVEL_3 = {
            {0, 5},
            {2, 6},
            {4, 4},
    };

    private static final int[][] INITIAL_GRAVE_POSITIONS_LEVEL_3 = {
            {2, 6},
            {1, 4},
            {3, 5},
    };

    public static final int MIN_GRAVES_PER_WAVE = 0;
    public static final int MAX_GRAVES_PER_WAVE = 3;

    public static final int GRAVE_SUN_CHANCE_PERCENT = 30;
    public static final int GRAVE_PLANT_FOOD_CHANCE_PERCENT = 15;

    public static Grave.GraveBonus rollGraveBonus() {
        int roll = java.util.concurrent.ThreadLocalRandom.current().nextInt(100);
        if (roll < GRAVE_SUN_CHANCE_PERCENT) return Grave.GraveBonus.SUN_50;
        if (roll < GRAVE_SUN_CHANCE_PERCENT + GRAVE_PLANT_FOOD_CHANCE_PERCENT) return Grave.GraveBonus.PLANT_FOOD;
        return Grave.GraveBonus.NONE;
    }

    private static final int[] WAVE_COSTS_LEVEL_1 = {1300,1700};
    private static final int[] WAVE_COSTS_LEVEL_2 = {1400, 1900, 2400};
    private static final int[] WAVE_COSTS_LEVEL_3 = {1600, 2100, 2700};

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

    public DarkAgesChapter() {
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
    // زمین لول‌های چپتر قرون وسطا را آماده می‌کند
    protected void setUpLevelGround(Game game, int level) {
        checkLevelImplemented(level);
        CurrentGameData gameData = game.getCurrentGameData();

        int[][] necromancyTiles = (level == 1) ? NECROMANCY_TILES_LEVEL_1
            : (level == 2) ? NECROMANCY_TILES_LEVEL_2 : NECROMANCY_TILES_LEVEL_3;
        for (int[] pos : necromancyTiles) {
            int row = pos[0];
            int col = pos[1];

            game.getGameplay()[row][col].setType(TileType.NECROMANCY);
            Tile tile = (gameData != null) ? gameData.findTile(row, col) : null;
            if (tile != null) {
                tile.setType(TileType.NECROMANCY);
            }
        }

        int[][] gravePositions = (level == 1) ? INITIAL_GRAVE_POSITIONS_LEVEL_1
            : (level == 2) ? INITIAL_GRAVE_POSITIONS_LEVEL_2 : INITIAL_GRAVE_POSITIONS_LEVEL_3;
        for (int[] pos : gravePositions) {
            int row = pos[0];
            int col = pos[1];

            Grave.GraveBonus bonus = rollGraveBonus();
            game.getGameplay()[row][col].setGrave(new Grave());
            Tile tile = (gameData != null) ? gameData.findTile(row, col) : null;
            if (tile != null) {
                tile.setGrave(new Grave(bonus));
            }
        }
    }

    private void checkLevelImplemented(int level) {
        if (level > 3) {
            throw new UnsupportedOperationException(
                    "Dark Ages level " + level + " (boss) is not implemented yet.");
        }
    }

    @Override
    protected void configureSpecialLevel(Game game, int level) {
        if (level == 3) {
            game.setSpecialLevelType(SpecialLevelType.LOCKED_PLANTS);
        }
    }
}
