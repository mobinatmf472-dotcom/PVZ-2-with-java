package com.workshop.models.gameModels.entities;

import com.workshop.models.gameModels.entities.tiles.Tile;

public class Barrel extends Living implements GridObject {

    private Tile tile;

    public Barrel() {
        super(700);
    }

    @Override
    public Tile getTile() {
        return tile;
    }

    public void setTile(Tile tile) {
        this.tile = tile;
    }

    @Override
    public String update(float delta) {
        return "";
    }
}
