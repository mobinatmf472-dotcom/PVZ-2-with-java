package models.gameModels.entities.zombies.zombieStrategies.attackStrategies;

import models.gameModels.entities.plants.Plant;

public interface AttackStrategy {
    void attack(Plant target);

    public default void nullPlant(Plant target){
        target=null;
    }
}

