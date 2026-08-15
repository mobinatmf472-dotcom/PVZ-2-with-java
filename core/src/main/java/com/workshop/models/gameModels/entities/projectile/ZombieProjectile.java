package com.workshop.models.gameModels.entities.projectile;

import com.workshop.ObjectDTO.ProjectileDTO;
import com.workshop.models.gameModels.Vec2;
import com.workshop.models.gameModels.entities.zombies.Zombie;
import com.workshop.models.gameModels.enums.ZombieProjectileType;

public class ZombieProjectile extends Projectile {

    private static final float STRAIGHT_SPEED = -8f;
    private static final float LOBBED_SPEED = -5f;

    private final Zombie thrower;
    private float targetX = -1;

    // نوع پرتابهِ زامبی (ICE برای Hunter، OCTOPUS برای Wizard). ممکن است null باشد
    // (مثلاً برای پرتابه‌های عمومی/قدیمی مانند نخودِ PeashooterZombieAbility)؛ آنیمیتور
    // برای نوع null از رسمِ فالبک استفاده می‌کند.
    private ZombieProjectileType type;

    public ZombieProjectile(Zombie thrower, int damage, boolean lobbed, ZombieProjectileType type) {
        super(thrower != null ? thrower.getRow() : 0,
                thrower != null && thrower.getPosition() != null
                        ? thrower.getPosition()
                        : new Vec2(8 * TILE_SIZE, thrower != null ? thrower.getRow() * TILE_SIZE : 0),
                damage,
                lobbed);
        this.thrower = thrower;
        this.type = type;
        setSpeed(new Vec2(lobbed ? LOBBED_SPEED : STRAIGHT_SPEED, 0));
    }

    // سازگاری با فراخوانی‌های قدیمی: بدون نوعِ مشخص (پرتابه‌ی عمومی، بدون انیمیشن اختصاصیی یخ/اختاپوس)
    public ZombieProjectile(Zombie thrower, int damage, boolean lobbed) {
        this(thrower, damage, lobbed, null);
    }

    public ZombieProjectile(int row, Vec2 startPosition, int damage, boolean lobbed, ZombieProjectileType type) {
        super(row, startPosition != null ? startPosition : new Vec2(8 * TILE_SIZE, row * TILE_SIZE), damage, lobbed);
        this.thrower = null;
        this.type = type;
        setSpeed(new Vec2(lobbed ? LOBBED_SPEED : STRAIGHT_SPEED, 0));
    }

    public ZombieProjectile(int row, Vec2 startPosition, int damage, boolean lobbed) {
        this(row, startPosition, damage, lobbed, null);
    }

    public void setTargetX(float targetX) {
        this.targetX = targetX;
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

    @Override
    public String update(float delta) {
        String output = updatePhysics(delta);

        if (!isDestroyed() && isLobbed() && targetX >= 0
                && getPosition() != null && getPosition().x <= targetX) {
            getPosition().x = targetX;
            z = Z_GROUND;
            speedZ = 0f;
        }
        return output;
    }

    public ProjectileDTO toDTO() {
        ProjectileDTO dto = new ProjectileDTO();
        dto.isPlantProjectile = false;

        dto.row = this.row;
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
        this.type = dto.zombieProjectileType;
    }
}
