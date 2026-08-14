package com.workshop.models.gameModels.entities.projectile;

import com.workshop.ObjectDTO.ProjectileDTO;
import com.workshop.models.gameModels.Vec2;
import com.workshop.models.gameModels.entities.tiles.Tile;
import com.workshop.models.gameModels.enums.PlantProjectileType;

import java.util.HashSet;
import java.util.Set;

public class PlantProjectile extends Projectile {

    private PlantProjectileType type;

    private int pierceRemaining = 0;
    private int splashDamage = 0;
    private float effectDurationSeconds = 0;
    private final Set<Object> hitTargets = new HashSet<>();

    public PlantProjectile(Tile startTile, PlantProjectileType type, int damage, Vec2 customSpeed) {
        super(startTile.getRow(),
                // قرارداد مرکز تایل (+50) هم‌راستا با گیاه و زامبی: تیر از مرکز تایلِ گیاه
                // خارج می‌شود، نه از گوشه‌ی پایین-چپ آن
                new Vec2(startTile.getCol() * TILE_SIZE + TILE_SIZE / 2f,
                        startTile.getRow() * TILE_SIZE + TILE_SIZE / 2f),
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
    public String update(float delta) {
        return updatePhysics(delta);
    }

    public PlantProjectileType getType() {
        return type;
    }

    public void setType(PlantProjectileType type) {
        this.type = type;
    }

    public void setPierceRemaining(int pierceRemaining) {
        this.pierceRemaining = pierceRemaining;
    }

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

    public void setEffectDurationSeconds(float effectDurationSeconds) {
        this.effectDurationSeconds = effectDurationSeconds;
    }

    public float getEffectDurationSeconds() {
        return effectDurationSeconds;
    }

    public boolean hasAlreadyHit(Object target) {
        return hitTargets.contains(target);
    }

    public void markHit(Object target) {
        hitTargets.add(target);
    }

    // وضعیت گلوله‌ی گیاه را برای ذخیره‌سازی به DTO تبدیل می‌کند
    public ProjectileDTO toDTO() {
        ProjectileDTO dto = new ProjectileDTO();
        dto.isPlantProjectile = true;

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

        dto.plantProjectileType = this.type;
        dto.pierceRemaining = this.pierceRemaining;
        dto.splashDamage = this.splashDamage;
        dto.effectDurationSeconds = this.effectDurationSeconds;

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

        this.type = dto.plantProjectileType;
        this.pierceRemaining = dto.pierceRemaining;
        this.splashDamage = dto.splashDamage;
        this.effectDurationSeconds = dto.effectDurationSeconds;
    }
}
