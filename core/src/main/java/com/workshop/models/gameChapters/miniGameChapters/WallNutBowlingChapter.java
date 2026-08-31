package com.workshop.models.gameChapters.miniGameChapters;

import com.workshop.models.Game;
import com.workshop.models.GeneralApp;
import com.workshop.models.gameModels.Wave;
import com.workshop.models.gameModels.entities.zombies.Zombie;
import com.workshop.models.gameModels.enums.GameStrategyType;
import com.workshop.models.gameModels.enums.PlantType;
import com.workshop.models.gameModels.enums.ZombieType;

import java.util.ArrayList;
import java.util.List;

public class WallNutBowlingChapter extends MiniGameChapter {

    private static final int[] WAVE_COSTS_LEVEL_1 = {10000, 11000, 12000};
    private static final int[] WAVE_COSTS_LEVEL_2 = {10000, 11000, 12000, 13000};
    private static final int[] WAVE_COSTS_LEVEL_3 = {10000, 11000, 12000, 13000, 14000};


    private static final int ZOMBIES_PER_WAVE_LEVEL_1 = 20;
    private static final int ZOMBIES_PER_WAVE_LEVEL_2 = 25;
    private static final int ZOMBIES_PER_WAVE_LEVEL_3 = 30;

    public WallNutBowlingChapter() {
        super("Wall-nut Bowling", 102, true);
    }

    @Override
    protected List<ZombieType> getAllowedZombies(int level) {
        checkLevelImplemented(level);
        return GeneralApp.getCurrentPlayer().getOpenedZombies();
    }

    @Override
    protected List<PlantType> getAllowedPlants(int level) {
        return new ArrayList<>();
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
        return GameStrategyType.WALL_NUT_BOWLING;
    }

    @Override
    protected void setUpLevelGround(Game game, int level) {
        checkLevelImplemented(level);
        int zombiesPerWave = (level == 1) ? ZOMBIES_PER_WAVE_LEVEL_1
                : (level == 2) ? ZOMBIES_PER_WAVE_LEVEL_2
                : ZOMBIES_PER_WAVE_LEVEL_3;

        for (Wave wave : game.getWaves()) {
            if (wave.getZombies() == null) {
                wave.setZombies(new ArrayList<>());
            }

            for (int index = 0; index < zombiesPerWave; index++) {
                ZombieType type = (Math.random() > 0.3) ? ZombieType.DEFAULT : ZombieType.ALLSTAR;
                int randomRow = (int) (Math.random() * Game.ROWS);
                int spawnCol = 9;

                // مهم: سازنده‌ی Zombie مختصاتِ پیکسلی (x, y) می‌گیرد، نه (row, col).
                // قبلاً randomRow به‌عنوان x و spawnCol به‌عنوان y پاس داده می‌شد؛ نتیجه این بود که
                // زامبی با x≈0..4 (یعنی همان لبه‌ی خانه/خط پایان) و y=9 (یعنی همیشه ردیف صفر)
                // ساخته می‌شد و درنتیجه اصلاً روی زمین دیده نمی‌شد و فقط دم خط پایان ظاهر می‌شد.
                Zombie zombie = new Zombie(type, spawnCol * 100f + 50f, randomRow * 100f + 50f);
                zombie.setRow(randomRow);
                wave.getZombies().add(zombie);
            }
        }
    }

    private void checkLevelImplemented(int level) {
        if (level > 3) {
            throw new UnsupportedOperationException("Wall-nut Bowling level " + level + " is not implemented yet.");
        }
    }
}
