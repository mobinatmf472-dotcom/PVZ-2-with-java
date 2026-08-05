package com.workshop.models.gameModels.entities.projectile;

import com.workshop.models.gameModels.CurrentGameData;
import com.workshop.models.gameModels.Vec2;
import com.workshop.models.gameModels.entities.Entity;
import com.workshop.models.gameModels.entities.Moveable;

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
