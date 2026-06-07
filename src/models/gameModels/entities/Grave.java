package model.gameModels.entities;

import model.gameModels.entities.tiles.Tile;

public class Grave extends Entity implements GridObject{
    private Tile tile;
    @Override

    public Tile getTile() {
        return tile;
    }
}
