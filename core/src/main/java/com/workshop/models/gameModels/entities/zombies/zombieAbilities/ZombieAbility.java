package com.workshop.models.gameModels.entities.zombies.zombieAbilities;

public interface ZombieAbility {
    void update(float delta);


    default void configureTiming(float actionDurationSeconds, float cooldownSeconds) {
    }


    default String getCurrentAnimClipName() {
        return null;
    }
}
