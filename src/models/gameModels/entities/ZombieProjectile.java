package models.gameModels.entities;

import models.gameModels.Vec2;

public class ZombieProjectile extends Entity implements Moveable{
    private Vec2 speed;
    private double damage;

    public double getDamage() {
        return damage;
    }

    @Override
    public void changePosition(Vec2 distance) {

    }
}
