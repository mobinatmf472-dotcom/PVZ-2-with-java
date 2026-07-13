package models.gameModels.entities;

import models.gameModels.entities.tiles.Tile;

public class Barrel extends Living implements GridObject{
    private Tile tile;

    protected Barrel(int firstHp) {
        super(firstHp);
    }

    @Override
    public Tile getTile() {
        return tile;
    }

    @Override
    public String update() {
        return "";
    }
}
