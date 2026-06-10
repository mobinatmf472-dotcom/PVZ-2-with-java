package models.gameModels.entities;

import models.gameModels.Vec2;

public class LawnMover extends Entity implements Moveable{

    private int line;
    private double speed;
    private boolean isActive=false;

    @Override
    public void changePosition(Vec2 distance) {

    }

    public void setActive() {
        isActive = true;
    }

    public void damageZombies(){}
}
