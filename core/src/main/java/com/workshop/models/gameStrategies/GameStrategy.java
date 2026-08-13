package com.workshop.models.gameStrategies;

import com.workshop.models.gameModels.entities.plants.Plant;

public interface GameStrategy {

    public void setUpSurrounding();
    public String spawnZombies();
    public boolean checkWining();
    public String sunMaking();
    public void onTick(float delta);
    public void handleSurroundingEffect(float delta);

    default String checkLosing() {
        return null;
    }

    default void onPlantDying(Plant plant) {
    }
    
}
