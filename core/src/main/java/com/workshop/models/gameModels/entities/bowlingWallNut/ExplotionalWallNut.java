package com.workshop.models.gameModels.entities.bowlingWallNut;

import com.workshop.models.gameModels.CurrentGameData;
import com.workshop.models.gameModels.entities.zombies.Zombie;

import java.util.ArrayList;


public class ExplotionalWallNut extends BowlingWallNut {
    private final int explosionDamage = 1800;

    @Override
    protected String onHitZombie(Zombie hitZombie) {
        if (removed) return "";

        CurrentGameData gameData = CurrentGameData.getCurrentGameData();
        if (gameData == null) {
            kill();
            return "";
        }

        int myRow = this.getRow();
        int myCol = this.getColumn();
        hitCount++;

        ArrayList<Zombie> allZombies = new ArrayList<>(gameData.getZombies());
        for (Zombie zombie : allZombies) {
            if (zombie == null) continue;
            if (Math.abs(zombie.getRow() - myRow) <= 1 && Math.abs(zombie.getColumn() - myCol) <= 1) {
                zombie.setHp(zombie.getHp() - explosionDamage);
            }
        }

        kill();

        return "Explode-O-Nut detonated on a zombie!";
    }
}
