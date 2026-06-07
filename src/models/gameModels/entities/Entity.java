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
}
