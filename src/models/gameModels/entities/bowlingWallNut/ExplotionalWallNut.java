package models.gameModels.entities.bowlingWallNut;

import models.gameModels.CurrentGameData;
import models.gameModels.entities.zombies.Zombie;
import java.util.ArrayList;

public class ExplotionalWallNut extends BowlingWallNut {
    private final int EXPLOSION_DAMAGE = 1800;

    @Override
    protected String onHitZombie(Zombie hitZombie) {
        CurrentGameData gameData = CurrentGameData.getCurrentGameData();
        int myRow = this.getRow();
        int myCol = this.getColumn();

        ArrayList<Zombie> allZombies = gameData.getZombies();
        for (Zombie zombie : allZombies) {
            if (Math.abs(zombie.getRow() - myRow) <= 1 && Math.abs(zombie.getColumn() - myCol) <= 1) {
                zombie.setHp(zombie.getHp() - EXPLOSION_DAMAGE);
            }
        }

        gameData.unregisterEntity(this);

        return "Explode-O-Nut detonated on a zombie!";
    }
}