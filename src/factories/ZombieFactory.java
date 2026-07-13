package factories;

import models.gameModels.entities.plants.Plant;
import models.gameModels.entities.tiles.Tile;
import models.gameModels.entities.zombies.Zombie;
import models.gameModels.enums.PlantType;
import models.gameModels.enums.ZombieType;

public class ZombieFactory {
    public Zombie createZombie(String name){return null;}

    public static Zombie createNewZombie(ZombieType zombieType, Tile tile){
        // موقعیت پیکسلی از مرکز تایل (col*100, row*100) به کانستراکتور داده می‌شود
        return new Zombie(zombieType, tile.getCol() * 100f, tile.getRow() * 100f);
    }
}
