package com.workshop.models.gameModels.entities;

import com.workshop.models.gameModels.CurrentGameData;
import com.badlogic.gdx.math.Vector2;

public abstract class Entity {
    protected Vector2 position;

    protected Entity() {
    }

    public  void changePosition(Vector2 distance) {
        if (position == null || distance == null) return;
        position.x+= distance.x;
        position.y += distance.y;
    }

    public Vector2 getPosition() {
        return position;
    }

    public int getRow(){
        return (int)(position.y/100);
    }

    public int getColumn(){
        return (int)(position.x/100);
    }

    /**
     * Advances this entity's state by {@code delta} seconds. This replaces the old
     * once-per-tick update model: instead of assuming a fixed step, every caller
     * (ultimately libGDX's ApplicationListener#render(float)) passes the real
     * elapsed time since the previous frame.
     */
    public abstract void update(float delta);

    public void removeFromGame() {
        CurrentGameData gameData = CurrentGameData.getCurrentGameData();
        if (gameData != null) {
            gameData.unregisterEntity(this);
        }
    }

    public void setPosition(Vector2 position) {
        this.position = position;
    }
}
