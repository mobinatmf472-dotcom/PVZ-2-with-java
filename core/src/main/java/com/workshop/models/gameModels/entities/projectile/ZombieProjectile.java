package com.workshop.models.gameModels.entities.projectile;

import com.workshop.ObjectDTO.ProjectileDTO;
import com.workshop.models.gameModels.CurrentGameData;
import com.workshop.models.gameModels.entities.plants.Plant;
import com.workshop.models.gameModels.entities.zombies.Zombie;
import com.workshop.models.gameModels.enums.ZombieProjectileType;
import com.badlogic.gdx.math.Vector2;

public class ZombieProjectile extends Projectile {

    private static final float STRAIGHT_SPEED = -8.0f;
    private static final float ICE_STRAIGHT_SPEED = -40.0f;
    private static final float LOBBED_SPEED = -5f;

    private final Zombie thrower;
    private float targetX = -1;
    private float targetY = -1;
    private final int lockedRow;
    private Plant pendingOctopusPlant;

    private ZombieProjectileType type;

    public static final Vector2 DEFAULT_THROW_OFFSET = new Vector2(0f, 0f);

    public ZombieProjectile(
            Zombie thrower, int damage, boolean lobbed, ZombieProjectileType type, Vector2 throwOffset) {
        super(thrower != null ? thrower.getRow() : 0,
                applyThrowOffset(
                        thrower != null && thrower.getPosition() != null
                                ? thrower.getPosition()
                                : new Vector2(8 * TILE_SIZE, thrower != null ? thrower.getRow() * TILE_SIZE : 0),
                        throwOffset,
                        lobbed),
                damage,
                lobbed);
        this.thrower = thrower;
        this.type = type;
        this.lockedRow = thrower != null ? thrower.getRow() : 0;
        this.row = this.lockedRow;
        applyVisualLaunchHeight(throwOffset);
        setSpeed(new Vector2(lobbed ? LOBBED_SPEED : straightSpeedFor(type), 0));
    }

    public ZombieProjectile(Zombie thrower, int damage, boolean lobbed, ZombieProjectileType type) {
        this(thrower, damage, lobbed, type, null);
    }

    public ZombieProjectile(Zombie thrower, int damage, boolean lobbed) {
        this(thrower, damage, lobbed, null, null);
    }

    public ZombieProjectile(int row, Vector2 startPosition, int damage, boolean lobbed, ZombieProjectileType type,
            Vector2 throwOffset) {
        super(row, applyThrowOffset(startPosition != null ? startPosition : new Vector2(8 * TILE_SIZE, row * TILE_SIZE),
                throwOffset, lobbed), damage, lobbed);
        this.thrower = null;
        this.type = type;
        this.lockedRow = row;
        this.row = row;
        applyVisualLaunchHeight(throwOffset);
        setSpeed(new Vector2(lobbed ? LOBBED_SPEED : straightSpeedFor(type), 0));
    }

    private static float straightSpeedFor(ZombieProjectileType type) {
        return type == ZombieProjectileType.ICE ? ICE_STRAIGHT_SPEED : STRAIGHT_SPEED;
    }

    public ZombieProjectile(int row, Vector2 startPosition, int damage, boolean lobbed, ZombieProjectileType type) {
        this(row, startPosition, damage, lobbed, type, null);
    }

    public ZombieProjectile(int row, Vector2 startPosition, int damage, boolean lobbed) {
        this(row, startPosition, damage, lobbed, null, null);
    }

    // Hunter (مستقیم): آفست X و Y هر دو روی مختصات مدل می‌مانند؛ تغییر Y در حد همان تایل است.
    // Octopus (lobbed): فقط X روی مدل؛ Y ارتفاع بصری (z) را بالا می‌برد تا ردیف عوض نشود.
    private static Vector2 applyThrowOffset(Vector2 basePosition, Vector2 throwOffset, boolean lobbed) {
        if (throwOffset == null || basePosition == null) return basePosition;
        float y = lobbed ? basePosition.y : basePosition.y + throwOffset.y;
        return new Vector2(basePosition.x + throwOffset.x, y);
    }

    private static Vector2 applyThrowOffset(Vector2 basePosition, Vector2 throwOffset) {
        return applyThrowOffset(basePosition, throwOffset, true);
    }

    private void applyVisualLaunchHeight(Vector2 throwOffset) {
        if (!isLobbed() || throwOffset == null || throwOffset.y == 0f) return;
        this.z -= throwOffset.y;
        if (this.speedZ < 0f) this.speedZ = 0f;
    }

    public void setTargetX(float targetX) {
        this.targetX = targetX;
    }

    public void setTargetY(float targetY) {
        this.targetY = targetY;
    }

    public float getTargetX() {
        return targetX;
    }

    public float getTargetY() {
        return targetY;
    }

    public Zombie getThrower() {
        return thrower;
    }

    public ZombieProjectileType getType() {
        return type;
    }

    public void setType(ZombieProjectileType type) {
        this.type = type;
    }

    public void setPendingOctopusPlant(Plant plant) {
        this.pendingOctopusPlant = plant;
    }

    @Override
    protected float getImpactAnimSeconds() {
        if (type == ZombieProjectileType.OCTOPUS) return 0f;
        return super.getImpactAnimSeconds();
    }

    @Override
    public void onHit() {
        super.onHit();
        if (type == ZombieProjectileType.OCTOPUS && !isDestroyed()) {
            destroy();
        }
    }

    private void applyPendingOctopus() {
        if (pendingOctopusPlant == null) return;
        Plant plant = pendingOctopusPlant;
        pendingOctopusPlant = null;
        if (plant.getHp() <= 0 || plant.isOctopused()) return;
        plant.addEffect(new com.workshop.models.gameModels.effects.Octopus());
    }

    @Override
    public void destroy() {
        applyPendingOctopus();
        super.destroy();
    }

    @Override
    public int getRow() {
        return lockedRow;
    }

    @Override
    public void update(float delta) {
        this.row = lockedRow;
        if (isLobbed() && getPosition() != null) {
            getPosition().y = lockedRow * TILE_SIZE + TILE_SIZE / 2f;
        }

        if (isLobbed() && !isDestroyed() && targetX >= 0 && getPosition() != null) {
            if (!hasLanded()) {
                aimHorizontalSpeedAtTarget(targetX);
                if (speed != null) speed.y = 0f;
            } else {
                snapToTarget();
            }
        }

        updatePhysics(delta);
        this.row = lockedRow;
        if (isLobbed() && getPosition() != null) {
            getPosition().y = lockedRow * TILE_SIZE + TILE_SIZE / 2f;
        }

        if (isLobbed() && hasLanded() && getPosition() != null && targetX >= 0f) {
            snapToTarget();
        }
    }

    private void snapToTarget() {
        if (getPosition() == null) return;
        getPosition().x = targetX;
        getPosition().y = lockedRow * TILE_SIZE + TILE_SIZE / 2f;
        if (speed != null) {
            speed.x = 0f;
            speed.y = 0f;
        }
        this.row = lockedRow;
    }

    public ProjectileDTO toDTO() {
        ProjectileDTO dto = new ProjectileDTO();
        dto.isPlantProjectile = false;

        dto.row = this.lockedRow;
        dto.x = this.position.x;
        dto.y = this.position.y;
        dto.z = this.z;
        dto.speedZ = this.speedZ;
        dto.speedX = this.speed.x;
        dto.speedY = this.speed.y;
        dto.damage = this.damage;
        dto.lobbed = this.lobbed;
        dto.startX = this.startX;
        dto.maxTravelTiles = this.maxTravelTiles;

        dto.targetX = this.targetX;
        dto.targetY = this.targetY;
        dto.zombieProjectileType = this.type;

        return dto;
    }

    public void restoreFromDTO(ProjectileDTO dto) {
        this.row = dto.row;
        this.position.x = dto.x;
        this.position.y = dto.y;
        this.z = dto.z;
        this.speedZ = dto.speedZ;
        this.speed.x = dto.speedX;
        this.speed.y = dto.speedY;
        this.damage = dto.damage;
        this.lobbed = dto.lobbed;
        this.startX = dto.startX;
        this.maxTravelTiles = dto.maxTravelTiles;

        this.targetX = dto.targetX;
        this.targetY = dto.targetY;
        this.type = dto.zombieProjectileType;
    }
}
