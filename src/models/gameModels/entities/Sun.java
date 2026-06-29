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
/*
package models.gameModels.entities;

import models.gameModels.Vec2;
import models.gameModels.entities.tiles.Tile;

public class Sun extends Entity implements Moveable, GridObject {
    private final Tile targetTile;
    private int value;
    private double remainingLifeTime;
    private boolean isRadioactive;
    private boolean hasReachedGround;

    public Sun(int value, boolean isRadioactive, Tile targetTile) {
        this.value = value;
        this.isRadioactive = isRadioactive;
        this.targetTile = targetTile;
        this.remainingLifeTime = 5.0;
        this.hasReachedGround = false;
    }

    @Override
    public void changePosition(Vec2 distance) {
        // منطق جابجایی گرافیکی فریم به فریم
    }

    @Override
    public Tile getTile() {
        return this.targetTile;
    }

    public int getValue() {
        return value;
    }

    public void setValue(int value) {
        this.value = value;
    }

    public double getRemainingLifeTime() {
        return remainingLifeTime;
    }

    public void decreaseLifeTime(double deltaTime) {
        this.remainingLifeTime -= deltaTime;
    }

    public boolean isRadioactive() {
        return isRadioactive;
    }

    public void setRadioactive(boolean radioactive) {
        this.isRadioactive = radioactive;
    }

    public boolean isHasReachedGround() {
        return hasReachedGround;
    }

    public void setHasReachedGround(boolean hasReachedGround) {
        this.hasReachedGround = hasReachedGround;
    }
}
 */
