package models.gameChapters.miniGameChapters;

import models.Game;
import models.GeneralApp;
import models.gameModels.enums.GameStrategyType;
import models.gameModels.enums.PlantType;
import models.gameModels.enums.ZombieType;

import java.util.List;

public class VaseBreakerChapter extends MiniGameChapter {

    public VaseBreakerChapter() {
        super("Vase Breaker", 101, true);
    }

    @Override
    protected List<ZombieType> getAllowedZombies(int level) {
        if (level == 1) return List.of(ZombieType.DEFAULT, ZombieType.CONE_HEAD, ZombieType.GARGANTUAR);
        if (level == 2) return List.of(ZombieType.DEFAULT, ZombieType.BUCKET_HEAD, ZombieType.GARGANTUAR);
        return List.of(ZombieType.DEFAULT, ZombieType.GARGANTUAR, ZombieType.JUGGLER);
    }

    @Override
    protected List<PlantType> getAllowedPlants(int level) {
        return GeneralApp.getInstance().getAllPlants();
    }

    @Override
    protected int[] getWaveCosts(int level) {
        return new int[0];
    }

    @Override
    protected GameStrategyType getStrategyType(int level) {
        return GameStrategyType.VASE_BREAKER;
    }

    @Override
    protected void setUpLevelGround(Game game, int level) {
    }
}