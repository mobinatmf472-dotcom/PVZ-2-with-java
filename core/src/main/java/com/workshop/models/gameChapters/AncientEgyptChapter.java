package com.workshop.models.gameChapters;

import com.workshop.models.Game;
import com.workshop.models.gameModels.CurrentGameData;
import com.workshop.models.gameModels.entities.Grave;
import com.workshop.models.gameModels.enums.*;

import java.util.List;

public class AncientEgyptChapter extends Chapter {

    private static final int[][] GRAVE_POSITIONS_LEVEL_1 = {
            {1, 5},
            {3, 6},
            {4, 7},
    };

    private static final int[][] GRAVE_POSITIONS_LEVEL_2 = {
            {0, 5},
            {2, 4},
            {4, 6},
            {3, 7},
    };

    private static final int[] WAVE_COSTS_LEVEL_1 = {1000, 1500};

    private static final int[] WAVE_COSTS_LEVEL_2 = {1100, 1600, 2100};

    private static final int[] WAVE_COSTS_LEVEL_3 = {1500, 2000, 2600};

    private static final int[][] GRAVE_POSITIONS_LEVEL_3 = {
            {1, 4},
            {3, 6},
            {2, 6},
            {4, 5}
    };

    public static final int TORNADO_CHANCE_PERCENT = 30;

    // مدت‌زمانِ تاخیرِ حرکتِ زامبی بعد از این‌که گردباد او را جلوتر می‌اندازد، تا انیمیشنِ گردباد
    // رویش پخش شود و بعد شروع به حرکت کند (بر حسب ثانیه)
    public static final float TORNADO_DELAY_SECONDS = 0.6f;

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

    private static final List<PlantType> ALLOWED_PLANTS_LEVEL_1 = List.of(
            PlantType.CAULIPOWER,
            PlantType.ELECTRIC_BLUEBERRY,
            PlantType.HYPNO_SHROOM,
            PlantType.CAT_TAIL,
            PlantType.IMITATER,
            PlantType.CAULIPOWER,
            PlantType.ELECTRIC_BLUEBERRY,
            PlantType.MAGNET_SHROOM,
            PlantType.TORCHWOOD,
            PlantType.CHOMPER,
            PlantType.KIWIBEAST,
            PlantType.PEASHOOTER,
            PlantType.WALL_NUT
    );
    private static final List<PlantType> ALLOWED_PLANTS_LEVEL_2 = List.of(
            PlantType.ICEBERG_LETTUCE,
            PlantType.ICE_SHROOM,
            PlantType.HOT_POTATO,
            PlantType.GRAVE_BUSTER,
            PlantType.CABBAGE_PULT,
            PlantType.ICEBERG_LETTUCE,
            PlantType.REPEATER,
            PlantType.TWIN_SUNFLOWER,
            PlantType.GRAVE_BUSTER,
            PlantType.BONK_CHOY,
            PlantType.ENCHANT_MINT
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

    public AncientEgyptChapter() {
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

            game.getGameplay()[row][col].setGrave(new Grave());
            if (gameData != null && gameData.findTile(row, col) != null) {
                gameData.findTile(row, col).setGrave(new Grave());
            }
        }
    }

    @Override
    protected void configureSpecialLevel(Game game, int level) {
        if (level == 3) {
            game.setSpecialLevelType(SpecialLevelType.NIGHT_OPS);
        }
    }

    private void checkLevelImplemented(int level) {
        if (level > 3) {
            throw new UnsupportedOperationException(
                    "Ancient Egypt level " + level + " (boss) is not implemented yet.");
        }
    }
}
