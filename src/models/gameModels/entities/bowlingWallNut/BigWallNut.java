package models.gameModels.entities.bowlingWallNut;

import models.gameModels.entities.zombies.Zombie;

public class BigWallNut extends BowlingWallNut {

    @Override
    protected String onHitZombie(Zombie zombie) {
        // گردوی بزرگ زامبی را له می‌کند (کشتن درجا) و کمانه هم نمی‌کند
        zombie.setHp(0);
        // به حرکت مستقیم خود ادامه می‌دهد (تغییری در velocityX و velocityY ایجاد نمی‌شود)
        return "Big WallNut crushed a zombie!";
    }
}