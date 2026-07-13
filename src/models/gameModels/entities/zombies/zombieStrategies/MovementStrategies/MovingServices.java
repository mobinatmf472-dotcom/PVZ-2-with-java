package models.gameModels.entities.zombies.zombieStrategies.MovementStrategies;

import models.gameModels.Vec2;
import models.gameModels.entities.tiles.Tile;
import models.gameModels.entities.zombies.Zombie;

import java.util.Map;
import java.util.Random;


//service for non-logic movements
public class MovingServices {
    public static void normalLaneChanging (Zombie zombie) {
        if (zombie.getSpeed().y != 0) return;

        int x = (int)(Math.random() * 10) % 2;
        if (x == 0 && zombie.getRow() > 0){
            zombie.getSpeed().y = (-40);
        }
        else if (x == 1 && zombie.getRow() < 4) {
            zombie.getSpeed().y = (40);
        }
        else if (zombie.getRow() == 4) {
            zombie.getSpeed().y = (-40);
        }
        else if (zombie.getRow() == 0) {
            zombie.getSpeed().y =(40);
        }
    }

    public static void doMoving (Vec2 targetPoint, Zombie zombie) {
        zombie.getSpeed().x= (targetPoint.x - zombie.getPosition().x);
        zombie.getSpeed().y = (targetPoint.y - zombie.getPosition().y);
    }
}
