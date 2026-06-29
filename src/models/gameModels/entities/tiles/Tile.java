package models.gameModels.entities.tiles;

import models.gameModels.entities.Entity;
import models.gameModels.entities.Sun;
import models.gameModels.entities.plants.Plant;
import models.gameModels.entities.zombies.Zombie;

public abstract class Tile extends Entity {
    protected int row;//final
    protected int col;//final
    private Plant plant;
    private Zombie zombie;
    private Sun sun;
    private boolean isFull;

    public Plant getPlant() {
        return plant;
    }

    public void setPlant(Plant plant) {
        this.plant = plant;
    }

    public Zombie getZombie() {
        return zombie;
    }

    public void setZombie(Zombie zombie) {
        this.zombie = zombie;
    }

    public Sun getSun() {
        return sun;
    }

    public void setSun(Sun sun) {
        this.sun = sun;
    }

    private boolean canPlant(){
        return false;
    }

    public int getRow() {
        return row;
    }

    public int getCol() {
        return col;
    }

    public boolean isFull() {
        return isFull;
    }

    public void setFull(boolean full) {
        isFull = full;
    }

    public boolean isEmpty(){
        return true;
    }
}
