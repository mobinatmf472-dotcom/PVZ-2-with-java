package models.gameStrategies;

import models.gameChapters.AncientEgyptChapter;
import models.Game;
import models.gameModels.entities.zombies.Zombie;

import java.util.concurrent.ThreadLocalRandom;

/**
 * استراتژی فصل مصر باستان.
 *
 * چون مراحل ۱ و ۲ این فصل مراحل عادی هستند، از NormalGame ارث می‌برد و فقط
 * لحظهٔ ورود زامبی به زمین (هوک onZombieEntering) را تغییر می‌دهد:
 *
 * 🌪️ گردباد (طبق داک): فقط در موج آخر، زامبی ممکن است به جای ورود عادی،
 * با گردباد و بین ۱ تا ۴ ستون جلوتر وارد شود.
 *
 * قبرها در AncientEgyptChapter.setUpLevelGround چیده می‌شوند (وظیفهٔ چیدمان زمین با فصل است،
 * وظیفهٔ رفتار حین بازی با استراتژی).
 */
public class AncientEgyptStrategy extends NormalGame {

    /** طبق داک: گردباد زامبی را بین ۱ تا ۴ ستون جلوتر می‌آورد */
    private static final int TORNADO_MIN_TILES = 1;
    private static final int TORNADO_MAX_TILES = 4;

    /** 🎨 سلیقه‌ای: شانس گردبادی بودن هر زامبی موج آخر (درصد) — ثابتش در AncientEgyptChapter.TORNADO_CHANCE_PERCENT است */
    private final int tornadoChancePercent;

    public AncientEgyptStrategy(Game game) {
        super(game);
        this.tornadoChancePercent = AncientEgyptChapter.TORNADO_CHANCE_PERCENT;
    }

    /**
     * درست قبل از ورود زامبی به زمین صدا زده می‌شود (قبل از ثبت در تایل/لیست‌ها)،
     * پس جابجا کردن مختصات در همین لحظه باعث می‌شود تایل درست هم ثبت شود.
     */
    @Override
    protected String onZombieEntering(Zombie zombie) {
        // گردباد فقط در موج آخر (طبق داک)
        if (!isLastWave()) return "";
        if (zombie == null || zombie.getPosition() == null) return "";

        // فقط بعضی وقت‌ها (شانس سلیقه‌ای)
        if (ThreadLocalRandom.current().nextInt(100) >= tornadoChancePercent) return "";

        int tilesAhead = ThreadLocalRandom.current().nextInt(TORNADO_MIN_TILES, TORNADO_MAX_TILES + 1);
        zombie.getPosition().x -= tilesAhead * 100; // هر خانه = ۱۰۰ پیکسل

        return String.format("A tornado carried a %s zombie %d tiles ahead in row %d!%n",
                zombie.getType().getZombieName(), tilesAhead, zombie.getRow());
    }
}
