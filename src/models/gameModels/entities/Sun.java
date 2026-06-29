package models.gameModels.entities;

import models.gameModels.Vec2;
import models.gameModels.entities.tiles.Tile;
import models.gameModels.enums.SunType;

public class Sun extends Entity implements Moveable,GridObject{
    private float ComingFromSkySpeed=100.0f;
    private float speed;
    private Tile tile;
    private float remainingLifeTime;

    private final SunType sunType;
    private  Vec2 position;
    private  boolean isOnGround;

    private int sunCount;

    public Sun(Tile tile, float remainingLifeTime , SunType sunType, boolean isOnGround) {
        //position in constructor
        this.tile = tile;
        this.remainingLifeTime = remainingLifeTime;
        this.sunType = sunType;
        this.isOnGround= isOnGround;
        if(isOnGround)
            speed= ComingFromSkySpeed;
        else
            speed=0;
    }

    public void update(){
        if (getRow()== tile.getRow()) {
            speed = 0;
            isOnGround=true;
            sunCount= sunType.getSunCountOnGround();
        }
        else
            sunCount= sunType.getSunCountOnAir();
    }

    @Override
    public void changePosition(Vec2 distance) {

    }

    @Override
    public Tile getTile() {
        return null;
    }


    public double getRemainingLifeTime() {
        return remainingLifeTime;
    }


    private void checkDestination(){

    }
}
