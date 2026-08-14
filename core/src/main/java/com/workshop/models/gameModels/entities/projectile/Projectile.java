package com.workshop.models.gameModels.entities.projectile;

import com.workshop.models.gameModels.CurrentGameData;
import com.workshop.models.gameModels.Vec2;
import com.workshop.models.gameModels.entities.Entity;
import com.workshop.models.gameModels.entities.Moveable;
import com.workshop.models.gameModels.enums.ProjectileState;

public abstract class Projectile extends Entity implements Moveable {

    protected static final int TILE_SIZE = 100;
    public static final float Z_GROUND = 100f;
    protected static final float GRAVITY = 0.6f;

    protected int damage;
    protected Vec2 speed = new Vec2(0, 0);
    protected int row;
    protected boolean isDestroyed = false;
    protected boolean lobbed = false;

    protected float z = Z_GROUND;
    protected float speedZ = 0f;

    // visual state: FLYING plays the travel animation; on impact a short hit
    // animation plays (IMPACT) and then the projectile is destroyed.
    protected ProjectileState projectileState = ProjectileState.FLYING;
    private float impactSecondsLeft = 0f;
    // وقتی پرتابه برخورد می‌کند، حدود یک ثانیه در حالتِ IMPACT می‌ماند و انیمیشنِ برخورد پخش می‌شود
    private static final float IMPACT_ANIM_SECONDS = 1.0f;

    protected int maxTravelTiles = -1;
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

        CurrentGameData gameData = CurrentGameData.getCurrentGameData();
        if (gameData != null) {
            gameData.addProjectile(this);
        }
    }

    protected void initHeight() {
        if (lobbed) {
            this.z = Z_GROUND - 20f;
            this.speedZ = -12f;
        } else {
            this.z = Z_GROUND - 15f;
            this.speedZ = 0f;
        }
    }

    // هر فریم حرکت فیزیکی گلوله و برخوردش را بر اساس delta محاسبه می‌کند.
    // `speed`/`GRAVITY`/`speedZ` نگه‌دارنده‌ی معنای "به‌ازای هر تیک" قدیمی هستند؛
    // با ضرب در delta * TICKS_PER_SECOND به حرکتی پیوسته و هماهنگ با فریم‌ریت تبدیل می‌شوند.
    protected String updatePhysics(float delta) {
        if (isDestroyed) return "";
        if (projectileState == ProjectileState.IMPACT) {
            impactSecondsLeft -= delta;
            if (impactSecondsLeft <= 0f) destroy();
            return "";
        }

        float ticksElapsed = delta * com.workshop.models.Game.TICKS_PER_SECOND;

        changePosition(new Vec2(speed.x * ticksElapsed, speed.y * ticksElapsed));

        if (speed.y != 0) {
            if (position.y < 0 || position.y >= (float) com.workshop.models.Game.ROWS * TILE_SIZE) {
                destroy();
                return "";
            }
            this.row = (int) (position.y / TILE_SIZE);
        }

        if (maxTravelTiles > 0 && Math.abs(position.x - startX) > (float) maxTravelTiles * TILE_SIZE) {
            destroy();
            return "";
        }

        if (lobbed) {
            speedZ += GRAVITY * ticksElapsed;
            z += speedZ * ticksElapsed;
            if (z >= Z_GROUND) {
                z = Z_GROUND;
                speedZ = 0f;
            }
        }

        if (position.x > 2000 || position.x < -100 || position.y > 1500 || position.y < -100) {
            destroy();
        }
        return "";
    }

    public boolean hasLanded() {
        return z >= Z_GROUND;
    }

    public void destroy() {
        if (isDestroyed) return;
        isDestroyed = true;
        CurrentGameData gameData = CurrentGameData.getCurrentGameData();
        if (gameData != null) {
            gameData.removeProjectile(this);
        }
    }

    // پس از برخورد با یک موجودیت صدا می‌شود: انیمیشن کوتاه برخورد پخش و سپس نابود می‌شود
    public void onHit() {
        if (isDestroyed || projectileState == ProjectileState.IMPACT) return;
        projectileState = ProjectileState.IMPACT;
        impactSecondsLeft = IMPACT_ANIM_SECONDS;
        speed = new Vec2(0, 0);
        speedZ = 0f;
    }

    public boolean isImpacting() {
        return projectileState == ProjectileState.IMPACT;
    }

    public ProjectileState getProjectileState() {
        return projectileState;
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
