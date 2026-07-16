package models.gameChapters.mminiGameChapters;

import models.Game;
import models.gameModels.enums.GameStrategyType;
import models.gameModels.enums.PlantType;
import models.gameModels.enums.ZombieType;

import java.util.ArrayList;
import java.util.List;

public class IZombieChapter extends miniGameChapter {

    // ==========================================================
    // 🎨 تنظیمات سلیقه‌ای مراحل من زامبی
    // ==========================================================

    // من زامبی موج کلاسیک ندارد (بازیکن خودش زامبی می‌کارد)
    private static final int[] WAVE_COSTS_LEVEL_1 = {};
    private static final int[] WAVE_COSTS_LEVEL_2 = {};
    private static final int[] WAVE_COSTS_LEVEL_3 = {};

    // 🌟 ۵ زامبی ثابت که در تمامی مراحل این مینی‌گیم یکسان هستند
    private static final List<ZombieType> ALLOWED_ZOMBIES_LEVEL_1 = List.of(
            ZombieType.ALLSTAR, ZombieType.DEFAULT, ZombieType.KING, ZombieType.BUCKET_HEAD, ZombieType.DODO);

    private static final List<ZombieType> ALLOWED_ZOMBIES_LEVEL_2 = List.of(
            ZombieType.ALLSTAR, ZombieType.DEFAULT, ZombieType.KING, ZombieType.BUCKET_HEAD, ZombieType.DODO);

    private static final List<ZombieType> ALLOWED_ZOMBIES_LEVEL_3 = List.of(
            ZombieType.ALLSTAR, ZombieType.DEFAULT, ZombieType.KING, ZombieType.BUCKET_HEAD, ZombieType.DODO);


    public IZombieChapter() {
        super("I, Zombie", 103, true);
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
        // در این حالت، گیاهی توسط بازیکن انتخاب نمی‌شود (ماسک‌های مقوایی پیش‌فرض روی زمین هستند)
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
        return GameStrategyType.I_ZOMBIE;
    }

    @Override
    protected void setUpLevelGround(Game game, int level) {
        checkLevelImplemented(level);
        // چینش گیاهان مقوایی و مغزها روی زمین بسته به مرحله (در استراتژی IZombie پیاده می‌شود)
    }

    private void checkLevelImplemented(int level) {
        if (level > 3) {
            throw new UnsupportedOperationException("I, Zombie level " + level + " is not implemented yet.");
        }
    }
}