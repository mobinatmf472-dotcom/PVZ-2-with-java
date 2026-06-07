package model.gameModels.entities;

import model.gameModels.Vec2;
import model.gameModels.entities.tiles.Tile;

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
}
