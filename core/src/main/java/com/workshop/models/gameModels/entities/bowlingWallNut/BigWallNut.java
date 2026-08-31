package com.workshop.models.gameModels.entities.bowlingWallNut;

import com.workshop.models.gameModels.entities.zombies.Zombie;

public class BigWallNut extends BowlingWallNut {

    @Override
    protected String onHitZombie(Zombie zombie) {
        zombie.setHp(0);
        hitCount++;
        return "Big Wall-nut crushed a zombie!";
    }

    @Override
    protected boolean continuesAfterHit() {
        return true;
    }
}
