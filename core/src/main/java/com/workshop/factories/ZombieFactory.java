package com.workshop.factories;

import com.workshop.models.gameModels.entities.tiles.Tile;
import com.workshop.models.gameModels.entities.zombies.Zombie;
import com.workshop.models.gameModels.enums.ZombieType;

public class ZombieFactory {

    public Zombie createZombie(String name) { return null; }


    public static Zombie createNewZombie(ZombieType zombieType, Tile tile) {

        return new Zombie(zombieType, tile.getCol() * 100f + 50f, tile.getRow() * 100f + 50f);
    }


    public static Zombie createNewZombieForLoad(ZombieType zombieType) {
        return new Zombie(zombieType, 0f, 0f);
    }
}
