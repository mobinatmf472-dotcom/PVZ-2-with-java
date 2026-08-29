package com.workshop.models.gameChapters.miniGameChapters;

import com.workshop.models.Game;
import com.workshop.models.gameModels.enums.GameStrategyType;
import com.workshop.models.gameModels.enums.PlantType;
import com.workshop.models.gameModels.enums.ZombieType;
import com.workshop.models.gameStrategies.miniGames.IZombieVersus;

import java.util.ArrayList;
import java.util.List;

/**
 * Couch Play Chapter - I,Zombie Versus روی یک دستگاه.
 * P1: گیاهان (ماوس)  |  P2: زامبی (کیبورد)
 */
public class CouchPlayChapter extends MiniGameChapter {

    public CouchPlayChapter() {
        super("Couch Play", 200, true);
    }

    @Override
    protected List<ZombieType> getAllowedZombies(int level) {
        return new ArrayList<>(List.of(
            ZombieType.DEFAULT, ZombieType.BUCKET_HEAD,
            ZombieType.ALLSTAR, ZombieType.KING, ZombieType.DODO));
    }

    @Override
    protected List<PlantType> getAllowedPlants(int level) {
        return new ArrayList<>(IZombieVersus.PLANT_HAND);
    }

    @Override
    protected int[] getWaveCosts(int level) {
        return new int[]{};
    }

    @Override
    protected GameStrategyType getStrategyType(int level) {
        return GameStrategyType.I_ZOMBIE_VERSUS;
    }

    @Override
    protected void setUpLevelGround(Game game, int level) {
        // زمین توسط استراتژی I_ZOMBIE_VERSUS در setUpSurrounding آماده می‌شود
    }
}
