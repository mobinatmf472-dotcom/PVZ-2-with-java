package com.workshop.models.gameModels.entities.zombies.zombieStrategies.attackStrategies;

import com.workshop.models.gameModels.entities.CombatLivings;

public interface AttackStrategy {
    void attack(CombatLivings target);

    public default void nullPlant(CombatLivings target){
        target =null;
    }
}
