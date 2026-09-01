package com.workshop.models.gameModels.entities;

import com.badlogic.gdx.math.Vector2;
import com.workshop.models.gameModels.CurrentGameData;

public abstract class Entity {
    protected Vector2 position;

    protected Entity() {
    }

    public void changePosition(Vector2 distance) {
        if (position == null || distance == null) return;
        position.x += distance.x;
        position.y += distance.y;
    }

    public Vector2 getPosition() {
        return position;
    }

    public int getRow() {
        return (int) (position.y / 100);
    }

    public int getColumn() {
        return (int) (position.x / 100);
    }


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
