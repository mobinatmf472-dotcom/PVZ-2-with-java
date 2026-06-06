package models.gameModels.entities.plants;

import models.gameModels.entities.GridObject;
import models.gameModels.entities.Living;
import models.gameModels.entities.tiles.Tile;

public class Plant extends Living implements GridObject {
    private Tile tile;

    @Override
    public Tile getTile() {
        return null;
    }
}
