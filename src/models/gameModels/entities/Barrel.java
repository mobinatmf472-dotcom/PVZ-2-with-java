package models.gameModels.entities;

import models.gameModels.entities.tiles.Tile;

/**
 * Barrel of the Barrel Roller Zombie - a tile feature just like Grave (NOT a zombie).
 * Straight plant projectiles cannot pass through it (they hit it), but zombies walk through it.
 * When it is destroyed, two imps come out of it (handled in CollisionService).
 */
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
    public String update() {
        return "";
    }
}
