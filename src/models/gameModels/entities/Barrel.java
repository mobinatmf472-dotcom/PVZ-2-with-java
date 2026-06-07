package models.gameModels.entities;

import models.gameModels.entities.tiles.Tile;

public class Barrel extends Living implements GridObject{
    private Tile tile;
    @Override
    public Tile getTile() {
        return tile;
    }
}
