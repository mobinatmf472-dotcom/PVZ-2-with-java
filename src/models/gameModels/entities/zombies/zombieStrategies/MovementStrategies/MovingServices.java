package models.gameModels.entities.zombies.zombieStrategies.MovementStrategies;

import models.gameModels.Vec2;
import models.gameModels.entities.tiles.Tile;
import models.gameModels.entities.zombies.Zombie;

import java.util.Map;
import java.util.Random;


//service for non-logic movements
public class MovingServices {
    public static void normalLaneChanging (Zombie zombie) {
        // old code set speed.y = +/-40 and never reset it, so the zombie drifted
        // vertically forever and its row field was never updated.
        // shiftLane() swaps to a random neighbour row and fixes tile registration too.
        zombie.shiftLane();
    }

    public static void doMoving (Vec2 targetPoint, Zombie zombie) {
        zombie.getSpeed().x= (targetPoint.x - zombie.getPosition().x);
        zombie.getSpeed().y = (targetPoint.y - zombie.getPosition().y);
    }
}
