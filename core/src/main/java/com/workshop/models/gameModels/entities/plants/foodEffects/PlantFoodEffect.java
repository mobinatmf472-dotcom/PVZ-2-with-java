package com.workshop.models.gameModels.entities.plants.foodEffects;

import com.workshop.models.gameModels.entities.plants.Plant;

public interface PlantFoodEffect {
    void executeEffect(Plant plant);
    String  update(Plant plant);
    boolean isFinished();
    void reset();

    default void extendDuration(int ticks) {}
}
