package controllers;

import models.Game;
import models.GeneralApp;
import models.gameModels.entities.Entity;
import models.gameModels.entities.plants.Plant;
import models.gameModels.entities.tiles.Tile;
import models.gameModels.entities.zombies.Zombie;

public class GameServices {

    public static boolean isColliding(Entity objOne,Entity objTwo){
        return  false;
    }

    public static boolean timeToSpawn(Game game){
        return false;
    }

    public static boolean zombieReachsAPlant (Zombie zombie, Plant plant) {
        Tile[][] tiles = GeneralApp.getCurrentGame().getGameplay();

        if (tiles[zombie.getColumn()][zombie.getRow()].getPlant() != null){
            plant = tiles[zombie.getColumn()][zombie.getRow()].getPlant();
            return true;
        }
        else if (zombie.getColumn() > 0 && tiles[zombie.getColumn() - 1][zombie.getRow()].getPlant() != null){
            plant = tiles[zombie.getColumn() - 1][zombie.getRow()].getPlant();
            return true;
        }
        plant = null;
        return false;
    }

}
