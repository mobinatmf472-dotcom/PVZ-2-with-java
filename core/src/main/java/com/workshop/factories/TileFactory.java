package com.workshop.factories;

import com.workshop.models.gameModels.entities.tiles.Tile;
import com.workshop.models.gameModels.enums.TileType;

public class TileFactory {

    public static Tile createRawTile(int row, int col) {
        return new Tile(TileType.NORMAL, row, col);
    }
}
