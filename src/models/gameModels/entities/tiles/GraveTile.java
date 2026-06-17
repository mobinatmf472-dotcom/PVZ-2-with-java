package models.gameModels.entities.tiles;

import models.gameModels.entities.Grave;

public class GraveTile extends Tile{
    private Grave grave;

    public Grave () {
        grave = new Grave();
    }

    public Grave getGrave() {
        return grave;
    }
}
