package models.gameModels.entities.zombies.zombieStrategies.attackStrategies;

import models.gameModels.entities.CombatLivings;

public interface AttackStrategy {
    void attack(CombatLivings target);

    public default void nullPlant(CombatLivings target){
        target =null;
    }
}