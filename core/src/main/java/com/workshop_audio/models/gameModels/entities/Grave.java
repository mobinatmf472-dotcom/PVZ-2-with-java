package com.workshop.models.gameModels.entities;

import com.workshop.models.gameModels.entities.tiles.Tile;
import com.workshop.models.gameModels.enums.IntegrityState;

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

    // با کاهش جان، ظاهر قبر تغییر می‌کند (مثل زره زامبی)؛ ویو بر اساس این استیت اسپرایت را عوض می‌کند
    public IntegrityState getIntegrityState() {
        float ratio = (float) getHp() / (float) getFirstHp();
        if (ratio > 2f / 3f) return com.workshop.models.gameModels.enums.IntegrityState.INTACT;
        if (ratio > 1f / 3f) return com.workshop.models.gameModels.enums.IntegrityState.DAMAGED;
        return com.workshop.models.gameModels.enums.IntegrityState.CRITICALLY_DAMAGED;
    }
}
