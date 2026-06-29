package models.gameModels.entities;

import models.gameModels.Vec2;
import models.gameModels.entities.tiles.Tile;

public class Sun extends Entity implements Moveable,GridObject{
    private double speed;
    private Tile tile;
    private int value;
    private double remainingLifeTime;
    private boolean isRadioactive;

    @Override
    public void changePosition(Vec2 distance) {

    }

    @Override
    public Tile getTile() {
        return null;
    }

    public int getValue() {
        return value;
    }

    public double getRemainingLifeTime() {
        return remainingLifeTime;
    }

    public boolean isRadioactive() {
        return isRadioactive;
    }

    private void update(){}
}
