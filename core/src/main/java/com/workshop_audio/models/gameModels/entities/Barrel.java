package com.workshop.models.gameModels.entities;

import com.workshop.models.gameModels.entities.tiles.Tile;
import com.workshop.models.gameModels.enums.IntegrityState;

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

    // با کاهش جان، ظاهر بشکه تغییر می‌کند؛ ویو بر اساس این استیت اسپرایت را عوض می‌کند
    public IntegrityState getIntegrityState() {
        float ratio = (float) getHp() / (float) getFirstHp();
        if (ratio > 2f / 3f) return IntegrityState.INTACT;
        if (ratio > 1f / 3f) return IntegrityState.DAMAGED;
        return IntegrityState.CRITICALLY_DAMAGED;
    }
}
