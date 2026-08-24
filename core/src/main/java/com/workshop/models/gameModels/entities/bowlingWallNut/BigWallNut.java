package com.workshop.models.gameModels.entities.bowlingWallNut;

import com.workshop.models.gameModels.entities.zombies.Zombie;

/**
 * ‫گردوی بزرگ: کاملاً مستقیم حرکت می‌کند (هیچ‌وقت ۴۵ یا ۹۰ درجه نمی‌چرخد) و هر زامبی‌ای
 *  را که لمس کند له می‌کند و حرکت روبه‌جلوی خودش را ادامه می‌دهد.‬
 */
public class BigWallNut extends BowlingWallNut {

    @Override
    protected String onHitZombie(Zombie zombie) {
        zombie.setHp(0);
        hitCount++;
        // ‫هیچ deflectAfterHit-ی صدا زده نمی‌شود: مسیرش تا لبه‌ی صفحه مستقیم می‌ماند.‬
        return "Big Wall-nut crushed a zombie!";
    }

    @Override
    protected boolean continuesAfterHit() {
        return true;
    }
}
