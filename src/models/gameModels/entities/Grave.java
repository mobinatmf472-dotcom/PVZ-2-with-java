package models.gameModels.entities;

import models.gameModels.entities.tiles.Tile;

/**
 * سنگ قبر — یک ویژگی روی تایل است (نه نوع تایل).
 * بعضی قبرها در عصر تاریکی جایزه دارند.
 */
public class Grave extends Living implements GridObject {

    /** نوع جایزه‌ای که با نابود شدن قبر به بازیکن می‌رسد */
    public enum GraveBonus {
        NONE,
        SUN_50,
        PLANT_FOOD
    }

    private final GraveBonus bonus;
    private Tile tile;

    /** قبر معمولی بدون جایزه (مصر باستان) */
    public Grave() {
        this(GraveBonus.NONE);
    }

    /** قبر با جایزه (عصر تاریکی) */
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
    public String update() {
        return "";
    }
}
