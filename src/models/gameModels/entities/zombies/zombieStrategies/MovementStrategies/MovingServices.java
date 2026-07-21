package models.gameModels.entities.zombies.zombieStrategies.MovementStrategies;

import models.gameModels.Vec2;
import models.gameModels.entities.tiles.Tile;
import models.gameModels.entities.zombies.Zombie;

import java.util.Map;
import java.util.Random;

public class MovingServices {
    public static void normalLaneChanging (Zombie zombie) {
        zombie.shiftLane();
    }

    public static void doMoving (Vec2 targetPoint, Zombie zombie) {
        zombie.getSpeed().x= (targetPoint.x - zombie.getPosition().x);
        zombie.getSpeed().y = (targetPoint.y - zombie.getPosition().y);
    }
}
