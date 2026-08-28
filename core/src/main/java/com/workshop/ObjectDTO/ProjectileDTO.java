package com.workshop.ObjectDTO;

import com.workshop.models.gameModels.enums.PlantProjectileType;
import com.workshop.models.gameModels.enums.ZombieProjectileType;

public class ProjectileDTO {
    // هویت و نوع کلاس
    public boolean isPlantProjectile;

    // مقادیر مشترک (کلاس پدر Projectile)
    public int row;
    public float x;
    public float y;
    public float z;
    public float speedZ;
    public float speedX;
    public float speedY;
    public int damage;
    public boolean lobbed;
    public float startX;
    public int maxTravelTiles;

    // ==========================================
    // مقادیر مخصوص PlantProjectile
    // ==========================================
    public PlantProjectileType plantProjectileType;
    public int pierceRemaining;
    public int splashDamage;
    public float effectDurationSeconds;

    // ==========================================
    // مقادیر مخصوص ZombieProjectile
    // ==========================================
    public float targetX; // فقط برای پرتابه‌های منجنیقی زامبی
    public float targetY;
    public ZombieProjectileType zombieProjectileType;
}
