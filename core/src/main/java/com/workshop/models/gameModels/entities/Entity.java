package com.workshop.models.gameModels.entities;

import com.workshop.models.gameModels.CurrentGameData;
import com.workshop.models.gameModels.Vec2;

public abstract class Entity {
    protected Vec2 position;

    protected Entity() {
    }

    public  void changePosition(Vec2 distance) {
        if (position == null || distance == null) return;
        position.x+= distance.x;
        position.y += distance.y;
    }

    public Vec2 getPosition() {
        return position;
    }

    public int getRow(){
        return (int)(position.y/100);
    }

    public int getColumn(){
        return (int)(position.x/100);
    }

    public abstract String update();

    public void removeFromGame() {
        CurrentGameData gameData = CurrentGameData.getCurrentGameData();
        if (gameData != null) {
            gameData.unregisterEntity(this);
        }
    }

    public void setPosition(Vec2 position) {
        this.position = position;
    }
}
