package models.gameModels.entities;

import models.gameModels.Vec2;

public abstract class Entity {
    private int id;//final
    private static int nextId=1;
    private Vec2 position;

    public static int getNextId() {
        return nextId;
    }

    public Vec2 getPosition() {
        return position;
    }

// should be devided o pixel counts

    public int getRow(){
        return (int)(position.getY());
    }

    public int getColumn(){
        return (int)(position.getX());
    }
}
