package com.workshop.models.gameModels.entities.zombies.zombieStrategies.attackStrategies;

import com.workshop.models.gameModels.entities.CombatLivings;

public interface AttackStrategy {
    void attack(CombatLivings target, float deltaSeconds);

    default String getCurrentAnimClipName() {
        return null;
    }
}
