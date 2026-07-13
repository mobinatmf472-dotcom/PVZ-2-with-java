package models.gameModels.entities.projectile;

import models.gameModels.Vec2;
import models.gameModels.entities.tiles.Tile;
import models.gameModels.enums.PlantProjectileType;

import java.util.HashSet;
import java.util.Set;

/**
 * پرتابه گیاهان.
 * ثبت/حذف خودکار در CurrentGameData از طریق کلاس پایه Projectile انجام می‌شود؛
 * پس بعد از new شدن نیازی به add دستی نیست و destroy() هم خودش حذف می‌کند.
 */
public class PlantProjectile extends Projectile {

    private PlantProjectileType type;

    // ===== فیلدهای ارتقا (Level Up) =====
    private int pierceRemaining = 0;      // تعداد زامبی‌هایی که تیر می‌تواند از آنها رد شود
    private int splashDamage = 0;         // دمیج ناحیه‌ای اطراف نقطه برخورد
    private int effectDurationTicks = 0;  // مدت افکت (مثلا سرمازدگی) که این تیر اعمال می‌کند
    private final Set<Object> hitTargets = new HashSet<>(); // برای تیرهای چندهدفه (Fume و ...)

    public PlantProjectile(Tile startTile, PlantProjectileType type, int damage, Vec2 customSpeed) {
        super(startTile.getRow(),
                new Vec2(startTile.getCol() * TILE_SIZE, startTile.getRow() * TILE_SIZE),
                damage,
                type.isLobbed());
        this.type = type;
        if (customSpeed != null) {
            setSpeed(customSpeed);
        } else {
            setSpeed(type.isLobbed() ? new Vec2(5f, 0f) : new Vec2(9f, 0f));
        }
    }

    public PlantProjectile(Tile startTile, PlantProjectileType type, int damage) {
        this(startTile, type, damage, null);
    }

    @Override
    public String update() {
        return updatePhysics();
    }

    public PlantProjectileType getType() {
        return type;
    }

    /** برای Torchwood: تبدیل تیر در حال عبور (مثلا نخود به نخود آتشین) */
    public void setType(PlantProjectileType type) {
        this.type = type;
    }

    public void setPierceRemaining(int pierceRemaining) {
        this.pierceRemaining = pierceRemaining;
    }

    public int getPierceRemaining() {
        return pierceRemaining;
    }

    /** یک واحد از قابلیت عبور تیر مصرف می‌شود؛ true یعنی تیر هنوز ادامه می‌دهد */
    public boolean consumePierce() {
        if (pierceRemaining > 0) {
            pierceRemaining--;
            return true;
        }
        return false;
    }

    public void setSplashDamage(int splashDamage) {
        this.splashDamage = splashDamage;
    }

    public int getSplashDamage() {
        return splashDamage;
    }

    public void setEffectDurationTicks(int effectDurationTicks) {
        this.effectDurationTicks = effectDurationTicks;
    }

    public int getEffectDurationTicks() {
        return effectDurationTicks;
    }

    public boolean hasAlreadyHit(Object target) {
        return hitTargets.contains(target);
    }

    public void markHit(Object target) {
        hitTargets.add(target);
    }
}
