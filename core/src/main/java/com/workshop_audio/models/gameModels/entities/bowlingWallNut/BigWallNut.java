package com.workshop.models.gameModels.entities.bowlingWallNut;

import com.workshop.models.gameModels.entities.zombies.Zombie;

public class BigWallNut extends BowlingWallNut {

    @Override
    protected String onHitZombie(Zombie zombie) {
        zombie.setHp(0);
        return "Big WallNut crushed a zombie!";
    }
}
