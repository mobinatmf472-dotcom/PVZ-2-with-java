package model.gameModels.entities;

import model.gameModels.Vec2;

public class ZombieProjectile implements Moveable{
    private Vec2 speed;
    private double damage;

    public double getDamage() {
        return damage;
    }

    @Override
    public void changePosition(Vec2 distance) {

    }
}
