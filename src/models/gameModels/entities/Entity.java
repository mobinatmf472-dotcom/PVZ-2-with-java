package model.gameModels.entities;

import model.gameModels.Vec2;

public abstract class Entity {
    private final int id;
    private static int nextId=1;
    private Vec2 position;

    public static int getNextId() {
        return nextId;
    }

    public Vec2 getPosition() {
        return position;
    }
}
