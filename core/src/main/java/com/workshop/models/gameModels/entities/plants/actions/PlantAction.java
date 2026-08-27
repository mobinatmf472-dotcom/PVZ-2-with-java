package com.workshop.models.gameModels.entities.plants.actions;

import com.workshop.models.gameModels.entities.plants.Plant;
import com.workshop.models.gameModels.entities.plants.UpgradeSpec;

public interface PlantAction {

    void executeAction(Plant plant);
    // delta: seconds elapsed since the previous frame (replaces the old per-tick call).
    void update(Plant plant, float delta);

    default void applyBuff(String buffType) {
    }

    default void onPlantDeath(Plant plant) {
    }

    default void onBitten(Plant plant, com.workshop.models.gameModels.entities.zombies.Zombie attacker) {
    }

    default void onArmorBroken(Plant plant, com.workshop.models.gameModels.entities.zombies.Zombie attacker) {
    }

    default void applyLevelUpgrade(Plant plant, UpgradeSpec upgrade) {
    }
}
