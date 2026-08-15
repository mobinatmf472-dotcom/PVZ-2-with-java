package com.workshop.models.gameModels.entities.zombies.zombieStrategies.attackStrategies;

import com.workshop.models.gameModels.entities.CombatLivings;

public interface AttackStrategy {
    // deltaSeconds: real elapsed seconds since the previous frame (drives attack cooldowns)
    void attack(CombatLivings target, float deltaSeconds);

    public default void nullPlant(CombatLivings target){
        target =null;
    }
}
