package model.gameModels.entities.tiles;

import model.gameModels.entities.Entity;
import model.gameModels.entities.Sun;
import model.gameModels.entities.plants.Plant;
import model.gameModels.entities.zombies.Zombie;

public abstract class Tile extends Entity {
    protected final int row;
    protected final int col;
    private Plant plant;
    private Zombie zombie;
    private Sun sun;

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
}
