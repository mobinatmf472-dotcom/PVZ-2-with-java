package models.gameModels.entities.bowlingWallNut;

import models.gameModels.CurrentGameData;
import models.gameModels.entities.zombies.Zombie;
import java.util.ArrayList;

public class ExplotionalWallNut extends BowlingWallNut {
    private final int EXPLOSION_DAMAGE = 1800; // دمیج معادل Cherry Bomb

    @Override
    protected String onHitZombie(Zombie hitZombie) {
        CurrentGameData gameData = CurrentGameData.getCurrentGameData();
        int myRow = this.getRow();
        int myCol = this.getColumn();

        // آسیب رسیدن به تمام زامبی‌های در محدوده ۳ در ۳
        ArrayList<Zombie> allZombies = gameData.getZombies();
        for (Zombie z : allZombies) {
            if (Math.abs(z.getRow() - myRow) <= 1 && Math.abs(z.getColumn() - myCol) <= 1) {
                z.setHp(z.getHp() - EXPLOSION_DAMAGE);
            }
        }

        // حذف شدن گردوی انفجاری پس از برخورد اول
        gameData.unregisterEntity(this);

        return "Explode-O-Nut detonated on a zombie!";
    }
}