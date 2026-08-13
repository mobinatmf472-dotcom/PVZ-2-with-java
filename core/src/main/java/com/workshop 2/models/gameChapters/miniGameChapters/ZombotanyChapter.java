package com.workshop.models.gameChapters.miniGameChapters;

import com.workshop.models.Game;
import com.workshop.models.gameModels.enums.GameStrategyType;
import com.workshop.models.gameModels.enums.PlantType;
import com.workshop.models.gameModels.enums.ZombieType;

import java.util.Arrays;
import java.util.List;

public class ZombotanyChapter extends MiniGameChapter {

    private static final int[] WAVE_COSTS_LEVEL_1 = {300, 500, 800};
    private static final int[] WAVE_COSTS_LEVEL_2 = {400, 700, 1000, 1200};
    private static final int[] WAVE_COSTS_LEVEL_3 = {500, 800, 1200, 1500, 2000};

    private static final List<ZombieType> ALLOWED_ZOMBIES_LEVEL_1 = List.of(
            ZombieType.values());

    private static final List<ZombieType> ALLOWED_ZOMBIES_LEVEL_2 = List.of(
            ZombieType.values());

    private static final List<ZombieType> ALLOWED_ZOMBIES_LEVEL_3 = List.of(
            ZombieType.values());

    public ZombotanyChapter() {
        super("Zombotany", 104, true);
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
        return Arrays.asList(PlantType.values());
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
        return GameStrategyType.ZOMBOTANY;
    }

    @Override
    protected void setUpLevelGround(Game game, int level) {
        checkLevelImplemented(level);
    }

    private void checkLevelImplemented(int level) {
        if (level > 3) {
            throw new UnsupportedOperationException("Zombotany level " + level + " is not implemented yet.");
        }
    }
}
