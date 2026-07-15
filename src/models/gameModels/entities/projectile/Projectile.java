package models.gameModels.entities.projectile;

import models.gameModels.CurrentGameData;
import models.gameModels.Vec2;
import models.gameModels.entities.Entity;
import models.gameModels.entities.Moveable;

/**
 * کلاس پایه همه پرتابه‌ها (گیاه و زامبی).
 *
 * 🌟 چرخه حیات خودکار:
 * - با ساخته شدن (new)، خودش را از طریق CurrentGameData.addProjectile ثبت می‌کند.
 * - با destroy()، خودش را از طریق CurrentGameData.removeProjectile حذف می‌کند.
 * پس هیچ جای دیگری از کد نیازی به add/remove دستی پرتابه‌ها نیست.
 *
 * محور z: مبدا مختصات بالا-چپ است؛ یعنی z با پایین رفتن «زیاد» می‌شود
 * و سطح زمین Z_GROUND = 100 است. (z کوچکتر = بالاتر در هوا)
 */
public abstract class Projectile extends Entity implements Moveable {

    protected static final int TILE_SIZE = 100;
    public static final float Z_GROUND = 100f;
    protected static final float GRAVITY = 0.6f; // جاذبه در دستگاه بالا-چپ z را زیاد می‌کند

    protected int damage;
    protected Vec2 speed = new Vec2(0, 0);
    protected int row;
    protected boolean isDestroyed = false;
    protected boolean lobbed = false;

    protected float z = Z_GROUND;
    protected float speedZ = 0f;

    protected int maxTravelTiles = -1; // -1 یعنی بدون محدودیت برد
    protected float startX;

    protected Projectile(int row, Vec2 startPosition, int damage, boolean lobbed) {
        super();
        this.row = row;
        this.damage = damage;
        this.lobbed = lobbed;
        this.position = new Vec2(startPosition != null ? startPosition.x : 0,
                startPosition != null ? startPosition.y : 0);
        this.startX = this.position.x;
        initHeight();

        // 🌟 ثبت خودکار در بازی: هر جا پرتابه‌ای ساخته شود، خودش اضافه می‌شود
        CurrentGameData gameData = CurrentGameData.getCurrentGameData();
        if (gameData != null) {
            gameData.addProjectile(this);
        }
    }

    /** ارتفاع اولیه بر اساس نوع پرتابه (مبدا بالا-چپ: z کوچکتر یعنی بالاتر) */
    protected void initHeight() {
        if (lobbed) {
            this.z = Z_GROUND - 20f;
            this.speedZ = -12f; // پرتاب به سمت بالا یعنی کم شدن z
        } else {
            this.z = Z_GROUND - 15f;
            this.speedZ = 0f;
        }
    }

    /** فیزیک مشترک همه پرتابه‌ها. مثل بقیه Entity ها String برمی‌گرداند. */
    protected String updatePhysics() {
        if (isDestroyed) return "";

        changePosition(speed);

        // diagonal projectiles (e.g. Rotobaga): keep the row in sync with the real y position,
        // otherwise they can never hit zombies in other rows; destroy them once off the board
        if (speed.y != 0) {
            if (position.y < 0 || position.y >= (float) models.Game.ROWS * TILE_SIZE) {
                destroy();
                return "";
            }
            this.row = (int) (position.y / TILE_SIZE);
        }

        // محدودیت برد بر حسب خانه
        if (maxTravelTiles > 0 && Math.abs(position.x - startX) > (float) maxTravelTiles * TILE_SIZE) {
            destroy();
            return "";
        }

        // فیزیک عمودی برای پرتابه‌های منجنیقی
        if (lobbed) {
            speedZ += GRAVITY;
            z += speedZ;
            if (z >= Z_GROUND) {
                z = Z_GROUND;
                speedZ = 0f;
            }
        }

        // خروج از محدوده بازی => نابودی (و حذف خودکار از لیست‌ها)
        if (position.x > 2000 || position.x < -100 || position.y > 1500 || position.y < -100) {
            destroy();
        }
        return "";
    }

    /** آیا پرتابه منجنیقی فرود آمده؟ (در دستگاه بالا-چپ یعنی z به Z_GROUND رسیده) */
    public boolean hasLanded() {
        return z >= Z_GROUND;
    }

    /** نابودی پرتابه + حذف خودکار از CurrentGameData */
    public void destroy() {
        if (isDestroyed) return;
        isDestroyed = true;
        CurrentGameData gameData = CurrentGameData.getCurrentGameData();
        if (gameData != null) {
            gameData.removeProjectile(this);
        }
    }

    @Override
    public void changePosition(Vec2 velocity) {
        if (position != null && velocity != null) {
            position.x += velocity.x;
            position.y += velocity.y;
        }
    }

    public boolean isDestroyed() {
        return isDestroyed;
    }

    public boolean isLobbed() {
        return lobbed;
    }

    public float getZ() {
        return z;
    }

    public int getDamage() {
        return damage;
    }

    public void setDamage(int damage) {
        this.damage = damage;
    }

    public Vec2 getSpeed() {
        return speed;
    }

    public void setSpeed(Vec2 speed) {
        this.speed = speed;
    }

    @Override
    public int getRow() {
        return row;
    }

    public void setMaxTravelTiles(int maxTravelTiles) {
        this.maxTravelTiles = maxTravelTiles;
    }
}
