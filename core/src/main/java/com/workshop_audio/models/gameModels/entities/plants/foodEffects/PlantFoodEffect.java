package com.workshop.models.gameModels.entities.plants.foodEffects;

import com.workshop.models.gameModels.entities.plants.Plant;

public interface PlantFoodEffect {
    void executeEffect(Plant plant);
    // delta: seconds elapsed since the previous frame (replaces the old per-tick call).
    String  update(Plant plant, float delta);
    boolean isFinished();
    void reset();

    default void extendDuration(float seconds) {}
}
