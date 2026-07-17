package models.gameChapters.mminiGameChapters;

import models.Game;
import models.gameModels.enums.GameStrategyType;
import models.gameModels.enums.PlantType;
import models.gameModels.enums.ZombieType;

import java.util.Arrays;
import java.util.List;

public class ZombotanyChapter extends miniGameChapter {

    // ==========================================================
    // 🎨 تنظیمات مراحل مینی‌گیم Zombotany (زامبی‌های گیاهی)
    // ==========================================================

    // تنظیم هزینه‌های موج (Wave Costs) برای اسپاون زامبی‌ها
    private static final int[] WAVE_COSTS_LEVEL_1 = {300, 500, 800};
    private static final int[] WAVE_COSTS_LEVEL_2 = {400, 700, 1000, 1200};
    private static final int[] WAVE_COSTS_LEVEL_3 = {500, 800, 1200, 1500, 2000};

    // 🌟 تعیین زامبی‌های مجاز برای هر مرحله به صورت تصاعدی
    private static final List<ZombieType> ALLOWED_ZOMBIES_LEVEL_1 = List.of(
            ZombieType.values());

    private static final List<ZombieType> ALLOWED_ZOMBIES_LEVEL_2 = List.of(
            ZombieType.values());

    private static final List<ZombieType> ALLOWED_ZOMBIES_LEVEL_3 = List.of(
            ZombieType.values());


    public ZombotanyChapter() {
        // شماره 104 برای جلوگیری از تداخل با سایر مینی‌گیم‌ها و مراحل داستانی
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
        // در صورت نیاز به انتخاب گیاه توسط بازیکن، لیست تمام گیاهان یا گیاهان پیش‌فرض را بدهید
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
        // این مینی‌گیم بر خلاف IZombie، سبک بازی عادی (روز/حیاط) دارد
        // اگر در اینام خود DAY_YARD یا NORMAL دارید، آن را اینجا قرار دهید
        return GameStrategyType.ZOMBOTANY; // یا DAY
    }

    @Override
    protected void setUpLevelGround(Game game, int level) {
        checkLevelImplemented(level);
        // اگر می‌خواهید در ابتدای بازی موانعی روی زمین باشد اینجا اضافه کنید (معمولاً خالی است)
    }

    private void checkLevelImplemented(int level) {
        if (level > 3) {
            throw new UnsupportedOperationException("Zombotany level " + level + " is not implemented yet.");
        }
    }
}