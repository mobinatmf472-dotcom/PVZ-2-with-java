package com.workshop.models.gameStrategies;

import com.workshop.models.gameChapters.AncientEgyptChapter;
import com.workshop.models.Game;
import com.workshop.models.gameModels.entities.zombies.Zombie;

import java.util.concurrent.ThreadLocalRandom;

public class AncientEgyptStrategy extends NormalGame {

    private static final int TORNADO_MIN_TILES = 1;
    private static final int TORNADO_MAX_TILES = 4;

    private final int tornadoChancePercent;

    public AncientEgyptStrategy(Game game) {
        super(game);
        this.tornadoChancePercent = AncientEgyptChapter.TORNADO_CHANCE_PERCENT;
    }

    @Override
    protected void onZombieEntering(Zombie zombie) {
        if (!isLastWave()) return;
        if (zombie == null || zombie.getPosition() == null) return;

        if (ThreadLocalRandom.current().nextInt(100) >= tornadoChancePercent) return;

        int tilesAhead = ThreadLocalRandom.current().nextInt(TORNADO_MIN_TILES, TORNADO_MAX_TILES + 1);
        zombie.getPosition().x -= tilesAhead * 100;

        // زامبی تا این مدت تکان نمی‌خورد تا انیمیشنِ گردباد رویش پخش شود، بعد شروع به حرکت می‌کند
        zombie.startTornadoDelay(AncientEgyptChapter.TORNADO_DELAY_SECONDS);
    }
}
