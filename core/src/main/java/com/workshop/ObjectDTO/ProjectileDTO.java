package com.workshop.ObjectDTO;

import com.workshop.models.gameModels.enums.PlantProjectileType;
import com.workshop.models.gameModels.enums.ZombieProjectileType;

public class ProjectileDTO {

    public boolean isPlantProjectile;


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


    public PlantProjectileType plantProjectileType;
    public int pierceRemaining;
    public int splashDamage;
    public float effectDurationSeconds;


    public float targetX;
    public float targetY;
    public ZombieProjectileType zombieProjectileType;
}
