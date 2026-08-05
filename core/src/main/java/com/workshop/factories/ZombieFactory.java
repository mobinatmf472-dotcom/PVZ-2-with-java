package com.workshop.factories;

import com.workshop.models.gameModels.entities.tiles.Tile;
import com.workshop.models.gameModels.entities.zombies.Zombie;
import com.workshop.models.gameModels.enums.ZombieType;

public class ZombieFactory {

    public Zombie createZombie(String name) { return null; }


     // متد پیش‌فرض : ساخت زامبی در مرکز یک تایل مشخص در بازی عادی.

    public static Zombie createNewZombie(ZombieType zombieType, Tile tile) {
        return new Zombie(zombieType, tile.getCol() * 100f, tile.getRow() * 100f);
    }


     //  ساخت یک زامبی خام با موقعیت صفر پیکسلی.
     // موقعیت واقعی زامبی بلافاصله توسط restoreFromDTO بازنویسی خواهد شد.

    public static Zombie createNewZombieForLoad(ZombieType zombieType) {
        return new Zombie(zombieType, 0f, 0f);
    }
}
