package com.workshop.factories;

import com.workshop.models.gameModels.entities.tiles.Tile;
import com.workshop.models.gameModels.entities.zombies.Zombie;
import com.workshop.models.gameModels.enums.ZombieType;

public class ZombieFactory {

    public Zombie createZombie(String name) { return null; }


     // متد پیش‌فرض : ساخت زامبی در مرکز یک تایل مشخص در بازی عادی.

    public static Zombie createNewZombie(ZombieType zombieType, Tile tile) {
        // قرارداد مرکز تایل (هم‌راستا با Wave.placeZombieAtSpawn و موقعیت‌دهی گیاه): زامبی
        // دقیقاً وسط تایل/ستون فرضی اسپاون می‌شود، نه گوشه‌ی آن. تقسیم صحیح بر ۱۰۰ در
        // getRow/getColumn همچنان همان سطر/ستون را برمی‌گرداند، پس منطق بازی دست‌نخورده می‌ماند.
        return new Zombie(zombieType, tile.getCol() * 100f + 50f, tile.getRow() * 100f + 50f);
    }


     //  ساخت یک زامبی خام با موقعیت صفر پیکسلی.
     // موقعیت واقعی زامبی بلافاصله توسط restoreFromDTO بازنویسی خواهد شد.

    public static Zombie createNewZombieForLoad(ZombieType zombieType) {
        return new Zombie(zombieType, 0f, 0f);
    }
}
