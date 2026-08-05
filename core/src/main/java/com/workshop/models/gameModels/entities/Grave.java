package com.workshop.models.gameModels.entities;

import com.workshop.models.gameModels.entities.tiles.Tile;

public class Grave extends Living implements GridObject {

    public enum GraveBonus {
        NONE,
        SUN_50,
        PLANT_FOOD
    }

    private final GraveBonus bonus;
    private Tile tile;

    public Grave() {
        this(GraveBonus.NONE);
    }

    public Grave(GraveBonus bonus) {
        super(700);
        this.bonus = (bonus != null) ? bonus : GraveBonus.NONE;
    }

    public GraveBonus getBonus() {
        return bonus;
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
