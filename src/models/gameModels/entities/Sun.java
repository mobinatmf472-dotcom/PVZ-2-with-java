package models.gameModels.entities;

import models.gameModels.Vec2;
import models.gameModels.entities.tiles.Tile;

public class Sun extends Entity implements Moveable,GridObject{
    private double speed;

    public void setTile(Tile tile) {
        this.tile = tile;
    }

    private Tile tile;

    public void setValue(int value) {
        this.value = value;
    }

    private int value;
    private double remainingLifeTime;

    public void setRadioactive(boolean radioactive) {
        isRadioactive = radioactive;
    }

    private boolean isRadioactive = false;

    public boolean isGrounded() {
        return isGrounded;
    }

    public void setGrounded(boolean grounded) {
        isGrounded = grounded;
    }

    private boolean isGrounded = false;

    @Override
    public void changePosition(Vec2 distance) {

    }

    @Override
    public Tile getTile() {
        return tile;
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
