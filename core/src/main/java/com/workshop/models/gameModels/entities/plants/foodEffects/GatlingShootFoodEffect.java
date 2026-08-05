package com.workshop.models.gameModels.entities.plants.foodEffects;

import com.workshop.models.gameModels.Vec2;
import com.workshop.models.gameModels.entities.plants.Plant;
import com.workshop.models.gameModels.entities.projectile.PlantProjectile;
import com.workshop.models.gameModels.enums.PlantProjectileType;

public class GatlingShootFoodEffect implements PlantFoodEffect {
    private int totalProjectilesToShoot;
    private int projectilesShot = 0;
    private float secondsBetweenShots;
    private float currentSeconds = 0;

    private PlantProjectileType projectileType;
    private int damage;
    private Vec2 customSpeed;
    private boolean finished = false;

    @Override
    public void extendDuration(float seconds) {
        this.totalProjectilesToShoot += Math.max(1, (int) (seconds / Math.max(0.1f, secondsBetweenShots)));
    }

    public GatlingShootFoodEffect(int totalProjectilesToShoot, float secondsBetweenShots, PlantProjectileType type,
            int damage, Vec2 customSpeed) {
        this.totalProjectilesToShoot = totalProjectilesToShoot;
        this.secondsBetweenShots = secondsBetweenShots;
        this.projectileType = type;
        this.damage = damage;
        this.customSpeed = customSpeed;
    }

    @Override
    public String update(Plant plant, float delta) {
        if (finished) return "";
        currentSeconds += delta;
        if (currentSeconds >= secondsBetweenShots) {
            executeEffect(plant);
            currentSeconds = 0;
            projectilesShot++;
            if (projectilesShot >= totalProjectilesToShoot) finished = true;
            return plant.getPlantType().getPlantName() + " has shooted";
        }
        return "";
    }

    @Override
    public void executeEffect(Plant plant) {
        PlantProjectile newProjectile = new PlantProjectile(plant.getTile(), projectileType, damage, customSpeed);
    }

    @Override
    public void reset() {
        this.currentSeconds = 0;
        this.projectilesShot = 0;
        this.finished = false;
    }

    @Override
    public boolean isFinished() { return finished; }
}
