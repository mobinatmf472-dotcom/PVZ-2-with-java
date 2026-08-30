package com.workshop.models.gameModels.entities.zombies.zombieStrategies.MovementStrategies;

import com.workshop.models.gameModels.CurrentGameData;
import com.workshop.models.gameModels.entities.Entity;
import com.workshop.models.gameModels.entities.plants.Plant;
import com.workshop.models.gameModels.entities.zombies.Zombie;
import com.workshop.models.gameModels.enums.ZombieType;

public class FlyingMovement extends MovementStrategy {

    private boolean onGround = true;
    private boolean dodoWasFlying = false;

    @Override
    public void update(Zombie zombie, CurrentGameData gameData) {
        switch (zombie.getType()) {
            case ZombieType.DODO -> updateDodoRiderState(zombie,gameData );
            case ZombieType.PROSPECTOR -> updateProspectorState(gameData);
            default -> onGround = true;
        }
    }

    @Override
    public void applyMovement(Zombie zombie, float delta) {
        switch (zombie.getType()) {
            case ZombieType.DODO -> applyDodoRiderMovement(zombie);
            case ZombieType.PROSPECTOR -> applyProspectorMovement(zombie);
            default -> { }
        }
    }

    // دودو برای رد شدن از مانع جلوهٔ پرواز نمی‌گیرد؛ فقط در CollisionService از خوردن مانع صرف‌نظر می‌شود
    private void updateDodoRiderState(Zombie zombie, CurrentGameData gameData) {
        onGround = true;
        dodoWasFlying = false;
    }

    private void updateProspectorState(CurrentGameData gameData) {
        onGround = true;
    }

    private void applyDodoRiderMovement(Zombie zombie) {
        float base = (float) (Math.abs(zombie.getType().getSpeedPerTick()) * com.workshop.models.GeneralApp
            .difficultyIncreaseFactor());
        zombie.getSpeed().x = -base;
    }

    private void applyProspectorMovement(Zombie zombie) {
        if (zombie.getSpeed() == null) return;
        float base = (float) (Math.abs(zombie.getType().getSpeedPerTick()) * com.workshop.models.GeneralApp
            .difficultyIncreaseFactor());
        zombie.getSpeed().x = zombie.isComingFromBehind() ? base : -base;
    }

    public static boolean isDodoObstacle(Plant plant) {
        if (plant == null || plant.getPlantType() == null) return false;
        com.workshop.models.gameModels.enums.PlantType plantType = plant.getPlantType();
        if (plantType == com.workshop.models.gameModels.enums.PlantType.TALL_NUT) return false;
        com.workshop.models.gameModels.enums.PlantCategory category = plantType.getFamily();
        return category == com.workshop.models.gameModels.enums.PlantCategory.WALL_NUT
                || category == com.workshop.models.gameModels.enums.PlantCategory.EXPLOSIVE;
    }

    public boolean isOnGround() {
        return onGround;
    }
}
