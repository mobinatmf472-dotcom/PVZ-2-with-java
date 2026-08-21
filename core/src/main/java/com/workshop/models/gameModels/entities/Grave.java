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
    public void update(float delta) {
    }

    // با کاهش جان، ظاهر قبر تغییر می‌کند (مثل زره زامبی)؛ ویو بر اساس این استیت اسپرایت را عوض می‌کند
    public IntegrityState getIntegrityState() {
        float ratio = (float) getHp() / (float) getFirstHp();
        if (ratio > 2f / 3f) return com.workshop.models.gameModels.enums.IntegrityState.INTACT;
        if (ratio > 1f / 3f) return com.workshop.models.gameModels.enums.IntegrityState.DAMAGED;
        return com.workshop.models.gameModels.enums.IntegrityState.CRITICALLY_DAMAGED;
    }

    // زیبایی: مدتِ روشن‌شدنِ لحظه‌ای قبر پس از دریافتِ ضربه (مثلِ HIT_FLASH_TINT برای زامبی/گیاه)
    private static final float HIT_FLASH_DURATION_SECONDS = 0.15f;
    private float hitFlashSecondsRemaining = 0f;

    @Override
    public void decreaseHP(int decreasing) {
        super.decreaseHP(decreasing);
        hitFlashSecondsRemaining = HIT_FLASH_DURATION_SECONDS;
    }

    // قبر در حلقه‌ی اصلیِ بازی آپدیت نمی‌شود (update(delta) بالا خالی است)؛ GameView قبل از رسمِ هر
    // فریم این متد را صدا می‌زند تا شمارشِ معکوسِ فلشِ آسیب جلو برود
    public void updateHitFlash(float delta) {
        if (hitFlashSecondsRemaining > 0f) {
            hitFlashSecondsRemaining = Math.max(0f, hitFlashSecondsRemaining - delta);
        }
    }

    // آیا همین الان در حالِ فلشِ روشنِ ضربه‌خوردن است؟ — ObstacleAnimator با این رنگش را روشن می‌کند
    public boolean isHit() {
        return hitFlashSecondsRemaining > 0f;
    }
}
