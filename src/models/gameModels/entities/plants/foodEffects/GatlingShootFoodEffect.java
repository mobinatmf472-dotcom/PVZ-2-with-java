package models.gameModels.entities.plants.foodEffects;

import models.gameModels.Vec2;
import models.gameModels.entities.plants.Plant;
import models.gameModels.entities.projectile.PlantProjectile;
import models.gameModels.enums.PlantProjectileType;

public class GatlingShootFoodEffect implements PlantFoodEffect {
    private int totalProjectilesToShoot;
    private int projectilesShot = 0;
    private int ticksBetweenShots;
    private int currentTick = 0;

    private PlantProjectileType projectileType;
    private int damage;
    private Vec2 customSpeed;
    private boolean finished = false;

    @Override
    public void extendDuration(int ticks) {
        // Duration +1s ← شلیک گلوله‌های بیشتر در زمان اضافه
        this.totalProjectilesToShoot += Math.max(1, ticks / Math.max(1, ticksBetweenShots));
    }

    public GatlingShootFoodEffect(int totalProjectilesToShoot, int ticksBetweenShots, PlantProjectileType type, int damage, Vec2 customSpeed) {
        this.totalProjectilesToShoot = totalProjectilesToShoot;
        this.ticksBetweenShots = ticksBetweenShots;
        this.projectileType = type;
        this.damage = damage;
        this.customSpeed = customSpeed;
    }

    @Override
    public String update(Plant plant) {
        if (finished) return "";
        currentTick++;
        if (currentTick >= ticksBetweenShots) {
            executeEffect(plant);
            currentTick = 0;
            projectilesShot++;
            if (projectilesShot >= totalProjectilesToShoot) finished = true;
        }
        return "";
    }

    @Override
    public void executeEffect(Plant plant) {
        PlantProjectile newProjectile = new PlantProjectile(plant.getTile(), projectileType, damage, customSpeed);
        // models.Game.getCurrentGameData().getProjectiles().add(newProjectile);
    }

    @Override
    public void reset() {
        this.currentTick = 0;
        this.projectilesShot = 0;
        this.finished = false;
    }

    @Override
    public boolean isFinished() { return finished; }
}