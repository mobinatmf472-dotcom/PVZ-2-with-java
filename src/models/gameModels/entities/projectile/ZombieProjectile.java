package models.gameModels.entities.projectile;

import models.gameModels.Vec2;
import models.gameModels.entities.Moveable;

public class ZombieProjectile implements Projectile {
    private double damage;

    public double getDamage() {
        return damage;
    }

    public Vec2 getSpeed() {
        return speed;
    }

    private Vec2 speed;
}
