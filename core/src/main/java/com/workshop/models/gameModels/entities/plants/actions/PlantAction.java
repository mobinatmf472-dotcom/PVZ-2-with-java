package com.workshop.models.gameModels.entities.plants.actions;

import com.workshop.models.gameModels.entities.plants.Plant;
import com.workshop.models.gameModels.entities.plants.UpgradeSpec;

public interface PlantAction {

    void executeAction(Plant plant);
    String update(Plant plant);

    default void applyBuff(String buffType) {
    }

    default void onPlantDeath(Plant plant) {
    }

    default void applyLevelUpgrade(Plant plant, UpgradeSpec upgrade) {
    }
}
