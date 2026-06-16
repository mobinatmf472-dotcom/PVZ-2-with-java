package models.gameModels.entities.projectile;

import models.gameModels.Vec2;
import models.gameModels.entities.Entity;
import models.gameModels.entities.Moveable;

public interface Projectile extends Entity implements Moveable {
    @Override
    default void changePosition (Vec2 distance) {
        //.......
    }
}
