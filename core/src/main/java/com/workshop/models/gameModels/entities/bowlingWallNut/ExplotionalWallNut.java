package com.workshop.models.gameModels.entities.bowlingWallNut;

import com.workshop.models.gameModels.CurrentGameData;
import com.workshop.models.gameModels.entities.zombies.Zombie;

import java.util.ArrayList;

/**
 * ‫گردوی انفجاری (Explode-O-Nut): در مسیری مستقیم می‌غلتد و با اولین برخورد، در محدوده‌ی
 *  ۳ در ۳ کاشی منفجر می‌شود و به اندازه‌ی بمب گیلاسی صدمه می‌زند - یعنی هیچ‌وقت مسیرش
 *  نمی‌شکند (deflect ندارد) و بعد از انفجار از بازی حذف می‌شود.‬
 */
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

        // ‫قبلاً فقط unregisterEntity صدا زده می‌شد و گردو از لیستِ تایل پاک نمی‌شد؛ نتیجه‌اش
        //  یک گردوی «روحی» بود که تا آخر مرحله روی همان خانه رسم می‌ماند.‬
        kill();

        return "Explode-O-Nut detonated on a zombie!";
    }
}
