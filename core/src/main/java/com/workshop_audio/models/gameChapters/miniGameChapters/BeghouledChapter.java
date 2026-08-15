package com.workshop.models.gameChapters.miniGameChapters;

import com.workshop.models.Game;
import com.workshop.models.gameModels.enums.GameStrategyType;
import com.workshop.models.gameModels.enums.PlantType;
import com.workshop.models.gameModels.enums.ZombieType;

import java.util.ArrayList;
import java.util.List;

public class BeghouledChapter extends MiniGameChapter {

    public BeghouledChapter() {
        super("Beghouled", 105, true);
    }

    @Override
    protected List<ZombieType> getAllowedZombies(int level) {
        if (level == 1) return List.of(ZombieType.DEFAULT, ZombieType.CONE_HEAD);
        if (level == 2) return List.of(ZombieType.DEFAULT, ZombieType.CONE_HEAD, ZombieType.BUCKET_HEAD);
        return List.of(ZombieType.DEFAULT, ZombieType.CONE_HEAD, ZombieType.BUCKET_HEAD, ZombieType.BRICK_HEAD);
    }

    @Override
    protected List<PlantType> getAllowedPlants(int level) {
        return new ArrayList<>();
    }

    @Override
    protected int[] getWaveCosts(int level) {
        return new int[]{200 + 50 * level, 250 + 50 * level};
    }

    @Override
    protected GameStrategyType getStrategyType(int level) {
        return GameStrategyType.BEGHOULED;
    }

    @Override
    protected void setUpLevelGround(Game game, int level) {
    }
}
