package models.gameModels.entities;

import models.gameModels.Vec2;

public abstract class Entity {
    private final int id;
    private static int nextId=1;
    protected Vec2 position;

    protected Entity(int id) {
        this.id = id;
    }

    public  void changePosition(Vec2 distance) {
        position.x+= distance.x;
        position.y += distance.y;
    }

    public static int getNextId() {
        return nextId;
    }

    public Vec2 getPosition() {
        return position;
    }


    public int getRow(){
        return (int)(position.y);
    }

    public int getColumn(){
        return (int)(position.x);
    }

}
