package models.gameChapters.mminiGameChapters;

import models.Game;
import models.gameModels.enums.GameStrategyType;
import models.gameModels.enums.PlantType;
import models.gameModels.enums.ZombieType;

import java.util.ArrayList;
import java.util.List;

/**
 * فصل مینی‌گیم Beghouled (ترکیب سه‌تایی) — ۳ مرحله مثل بقیه مینی‌گیم‌ها.
 * زامبی‌های هر مرحله کمی سخت‌تر می‌شوند؛ گیاهان تخته را خود استراتژی می‌چیند.
 */
public class BeghouledChapter extends miniGameChapter {

    public BeghouledChapter() {
        super("Beghouled", 105, true);
    }

    @Override
    protected List<ZombieType> getAllowedZombies(int level) {
        // زامبی‌ها فقط زامبی‌های گازگیرنده ساده هستند (خوردن گیاه = چاله، طبق داک)
        if (level == 1) return List.of(ZombieType.DEFAULT, ZombieType.CONE_HEAD);
        if (level == 2) return List.of(ZombieType.DEFAULT, ZombieType.CONE_HEAD, ZombieType.BUCKET_HEAD);
        return List.of(ZombieType.DEFAULT, ZombieType.CONE_HEAD, ZombieType.BUCKET_HEAD, ZombieType.BRICK_HEAD);
    }

    @Override
    protected List<PlantType> getAllowedPlants(int level) {
        // بازیکن گیاهی نمی‌کارد؛ تخته توسط استراتژی Beghouled پر می‌شود
        return new ArrayList<>();
    }

    @Override
    protected int[] getWaveCosts(int level) {
        // موج‌های اولیه؛ استراتژی Beghouled موج‌ها را بی‌پایان ادامه می‌دهد
        return new int[]{200 + 50 * level, 250 + 50 * level};
    }

    @Override
    protected GameStrategyType getStrategyType(int level) {
        return GameStrategyType.BEGHOULED;
    }

    @Override
    protected void setUpLevelGround(Game game, int level) {
        // چیدن گیاهان تخته در Beghouled.setUpSurrounding انجام می‌شود
    }
}
