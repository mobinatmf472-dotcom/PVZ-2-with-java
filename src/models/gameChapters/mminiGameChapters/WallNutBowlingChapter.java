package models.gameChapters.mminiGameChapters;

import models.Game;
import models.GeneralApp;
import models.gameModels.Wave;
import models.gameModels.entities.zombies.Zombie;
import models.gameModels.enums.GameStrategyType;
import models.gameModels.enums.PlantType;
import models.gameModels.enums.ZombieType;

import java.util.ArrayList;
import java.util.List;

public class WallNutBowlingChapter extends miniGameChapter {

    // ==========================================================
    // 🎨 تنظیمات سلیقه‌ای مراحل بولینگ گردو
    // ==========================================================

    // کاست موج‌ها (در این بازی تعداد موج‌ها با شماره مرحله برابر است)
    private static final int[] WAVE_COSTS_LEVEL_1 = {10000, 11000, 12000};
    private static final int[] WAVE_COSTS_LEVEL_2 = {10000, 11000, 12000, 13000};
    private static final int[] WAVE_COSTS_LEVEL_3 = {10000, 11000, 12000, 13000, 14000};

    // زامبی‌های مجاز برای هر مرحله
    private static final List<ZombieType> ALLOWED_ZOMBIES_LEVEL_1 = List.of(ZombieType.DEFAULT, ZombieType.ALLSTAR);
    private static final List<ZombieType> ALLOWED_ZOMBIES_LEVEL_2 = List.of(ZombieType.DEFAULT, ZombieType.ALLSTAR);
    private static final List<ZombieType> ALLOWED_ZOMBIES_LEVEL_3 = List.of(ZombieType.DEFAULT, ZombieType.ALLSTAR);

    // تعداد زامبی‌هایی که در هر موج از زمین اسپاون می‌شوند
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
        // در این بازی گیاهان از طریق نوار نقاله داده می‌شوند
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

        // پر کردن موج‌های ساخته شده با زامبی‌ها
        for (Wave wave : game.getWaves()) {
            if (wave.getZombies() == null) {
                wave.setZombies(new ArrayList<>());
            }

            for (int i = 0; i < zombiesPerWave; i++) {
                // شانس ۳۰ درصد AllStar و ۷۰ درصد معمولی
                ZombieType type = (Math.random() > 0.3) ? ZombieType.DEFAULT : ZombieType.ALLSTAR;
                int randomRow = (int) (Math.random() * 5);
                int spawnCol = 9; // خط اسپاون زامبی‌ها

                wave.getZombies().add(new Zombie(type, randomRow, spawnCol));
            }
        }
    }

    private void checkLevelImplemented(int level) {
        if (level > 3) {
            throw new UnsupportedOperationException("Wall-nut Bowling level " + level + " is not implemented yet.");
        }
    }
}