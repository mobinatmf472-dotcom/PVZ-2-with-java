package com.workshop.models.gameModels.entities.projectile;

import com.workshop.models.gameModels.CurrentGameData;
import com.workshop.models.gameModels.entities.Entity;
import com.workshop.models.gameModels.entities.Moveable;
import com.workshop.models.gameModels.enums.ProjectileState;
import com.badlogic.gdx.math.Vector2;

public abstract class Projectile extends Entity implements Moveable {

    public interface ProjectileSoundListener {
        void onProjectileLaunched(Projectile projectile);
        void onProjectileHit(Projectile projectile);
    }

    private static final java.util.List<ProjectileSoundListener> SOUND_LISTENERS = new java.util.ArrayList<>();

    public static void addSoundListener(ProjectileSoundListener listener) {
        if (listener != null && !SOUND_LISTENERS.contains(listener)) {
            SOUND_LISTENERS.add(listener);
        }
    }

    public static void removeSoundListener(ProjectileSoundListener listener) {
        SOUND_LISTENERS.remove(listener);
    }

    private static void notifyLaunched(Projectile projectile) {
        for (ProjectileSoundListener listener : SOUND_LISTENERS) {
            listener.onProjectileLaunched(projectile);
        }
    }

    private static void notifyHit(Projectile projectile) {
        for (ProjectileSoundListener listener : SOUND_LISTENERS) {
            listener.onProjectileHit(projectile);
        }
    }

    public static final int TILE_SIZE = 100;
    public static final float Z_GROUND = 100f;
    protected static final float GRAVITY = 6.0f;

    protected int damage;
    protected Vector2 speed = new Vector2(0, 0);
    protected int row;
    protected boolean isDestroyed = false;
    protected boolean lobbed = false;

    protected float z = Z_GROUND;
    protected float speedZ = 0f;

    protected ProjectileState projectileState = ProjectileState.FLYING;
    private float impactSecondsLeft = 0f;
    private static final float IMPACT_ANIM_SECONDS = 0.5f;

    protected float getImpactAnimSeconds() {
        return IMPACT_ANIM_SECONDS;
    }

    protected int maxTravelTiles = -1;
    protected float startX;

    private static final java.util.concurrent.atomic.AtomicInteger NET_ID_COUNTER =
            new java.util.concurrent.atomic.AtomicInteger(1);
    private int netId = NET_ID_COUNTER.getAndIncrement();

    public int getNetId() {
        return netId;
    }

    public void setNetId(int netId) {
        this.netId = netId;
    }

    protected Projectile(int row, Vector2 startPosition, int damage, boolean lobbed) {
        super();
        this.row = row;
        this.damage = damage;
        this.lobbed = lobbed;
        this.position = new Vector2(startPosition != null ? startPosition.x : 0,
                startPosition != null ? startPosition.y : 0);
        this.startX = this.position.x;
        initHeight();

        CurrentGameData gameData = CurrentGameData.getCurrentGameData();
        if (gameData != null) {
            gameData.addProjectile(this);
        }
        notifyLaunched(this);
    }

    protected void initHeight() {
        if (lobbed) {
            this.z = Z_GROUND - 20f;
            this.speedZ = -40f;
        } else {
            this.z = Z_GROUND - 15f;
            this.speedZ = 0f;
        }
    }

    public static final float BOARD_MODEL_START_X = 0f;
    public static final float BOARD_MODEL_START_Y = 0f;

    public static float boardModelEndX() {
        return (float) com.workshop.models.Game.PLAYABLE_COLS * TILE_SIZE;
    }

    public static float boardModelEndY() {
        return (float) com.workshop.models.Game.ROWS * TILE_SIZE;
    }

    // آیا تیر به انتهایِ آبجکتِ مستطیلیِ زمین رسیده است؟ تیرِ گیاهان به راست می‌رود
    // (لبهٔ راستِ مستطیل) و تیرِ زامبی‌ها به چپ (لبهٔ چپِ مستطیل)
    protected boolean hasReachedBoardEnd() {
        if (position == null) return false;
        boolean movingLeft = speed != null && speed.x < 0;
        if (movingLeft) return position.x <= BOARD_MODEL_START_X;
        return position.x >= boardModelEndX();
    }


    protected void clampInsideBoardEdge() {
        if (position == null) return;
        if (position.x > boardModelEndX()) position.x = boardModelEndX();
        if (position.x < BOARD_MODEL_START_X) position.x = BOARD_MODEL_START_X;
        float maxY = boardModelEndY() - 1f;
        if (position.y > maxY) position.y = maxY;
        if (position.y < BOARD_MODEL_START_Y) position.y = BOARD_MODEL_START_Y;
    }


    protected void updatePhysics(float delta) {
        if (isDestroyed) return;
        if (projectileState == ProjectileState.IMPACT) {
            impactSecondsLeft -= delta;
            if (impactSecondsLeft <= 0f) destroy();
            return;
        }

        float ticksElapsed = delta * com.workshop.models.Game.TICKS_PER_SECOND;

        changePosition(new Vector2(speed.x * ticksElapsed, speed.y * ticksElapsed));

        if (speed.y != 0 && updateVerticalRowTracking()) {
            return;
        }

        if (maxTravelTiles > 0 && Math.abs(position.x - startX) > (float) maxTravelTiles * TILE_SIZE) {
            destroy();
            return;
        }

        updateLobbedHeight(ticksElapsed);

        if (hasReachedBoardEnd() && handleBoardEndCollision()) {
            return;
        }

        if (position.x > 2000 || position.x < -100 || position.y > 1500 || position.y < -100) {
            destroy();
        }
    }

    private boolean updateVerticalRowTracking() {
        boolean outOfVerticalBounds = position.y < BOARD_MODEL_START_Y || position.y >= boardModelEndY();
        if (outOfVerticalBounds && !shouldPassThroughBoardEdge()) {
            clampInsideBoardEdge();
            if (shouldBounceOnBoardEdge()) bounceOnBoardEdge();
            else onHit();
            return true;
        }
        if (!outOfVerticalBounds) {
            this.row = (int) (position.y / TILE_SIZE);
        }
        return false;
    }

    private void updateLobbedHeight(float ticksElapsed) {
        if (!lobbed) return;
        speedZ += GRAVITY * ticksElapsed;
        z += speedZ * ticksElapsed;
        if (z >= Z_GROUND) {
            z = Z_GROUND;
            speedZ = 0f;
        }
    }

    private boolean handleBoardEndCollision() {
        if (shouldPassThroughBoardEdge()) {
            return false;
        }
        clampInsideBoardEdge();
        if (shouldBounceOnBoardEdge()) bounceOnBoardEdge();
        else onHit();
        return true;
    }

    public boolean hasLanded() {
        return z >= Z_GROUND;
    }

    public float getHeightAboveGround() {
        return lobbed ? Math.max(0f, Z_GROUND - z) : 0f;
    }

    // زمان باقی‌مانده تا فرود طبیعی ارتفاع (z) بر حسب تیک — همان معادله‌ای که lobberهای گیاه استفاده می‌کنند
    protected float remainingFlightTicks() {
        float a = 0.5f * GRAVITY;
        float b = speedZ;
        float c = z - Z_GROUND;
        float discriminant = b * b - 4f * a * c;
        if (discriminant < 0f || a <= 0f) return -1f;
        return (-b + (float) Math.sqrt(discriminant)) / (2f * a);
    }

    protected void aimHorizontalSpeedAtTarget(float targetX) {
        if (getPosition() == null || speed == null) return;
        float remainingTicks = remainingFlightTicks();
        if (remainingTicks <= 0.01f) {
            if (Z_GROUND - z <= 8f) {
                getPosition().x = targetX;
                speed.x = 0f;
            }
            return;
        }
        speed.x = (targetX - getPosition().x) / remainingTicks;
    }

    protected void aimVerticalSpeedAtTarget(float targetY) {
        if (getPosition() == null || speed == null) return;
        if (targetY < 0f) {
            speed.y = 0f;
            return;
        }
        float remainingTicks = remainingFlightTicks();
        if (remainingTicks <= 0.01f) {
            getPosition().y = targetY;
            speed.y = 0f;
            return;
        }
        speed.y = (targetY - getPosition().y) / remainingTicks;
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
        impactSecondsLeft = getImpactAnimSeconds();
        speed = new Vector2(0, 0);
        speedZ = 0f;
        if (lobbed) z = Z_GROUND;
        notifyHit(this);
    }

    public boolean isImpacting() {
        return projectileState == ProjectileState.IMPACT;
    }

    public ProjectileState getProjectileState() {
        return projectileState;
    }

    @Override
    public void changePosition(Vector2 velocity) {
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

    public Vector2 getSpeed() {
        return speed;
    }

    public void setSpeed(Vector2 speed) {
        this.speed = speed;
    }

    @Override
    public int getRow() {
        return row;
    }

    public void setRow(int row) {
        this.row = row;
    }

    public void setMaxTravelTiles(int maxTravelTiles) {
        this.maxTravelTiles = maxTravelTiles;
    }

    protected boolean shouldBounceOnBoardEdge() {
        return false;
    }

    protected boolean shouldPassThroughBoardEdge() {
        return false;
    }

    protected void bounceOnBoardEdge() {
        if (position == null || speed == null) return;
        if (position.x <= BOARD_MODEL_START_X) {
            position.x = BOARD_MODEL_START_X;
            speed.x = Math.abs(speed.x);
        }
        if (position.x >= boardModelEndX()) {
            position.x = boardModelEndX();
            speed.x = -Math.abs(speed.x);
        }
        float maxY = boardModelEndY() - 1f;
        if (position.y <= BOARD_MODEL_START_Y) {
            position.y = BOARD_MODEL_START_Y;
            speed.y = Math.abs(speed.y);
        }
        if (position.y >= maxY) {
            position.y = maxY;
            speed.y = -Math.abs(speed.y);
        }
        this.row = (int) (position.y / TILE_SIZE);
    }
}
