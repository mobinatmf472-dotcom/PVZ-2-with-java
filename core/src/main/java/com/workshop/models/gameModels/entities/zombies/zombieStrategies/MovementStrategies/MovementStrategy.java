package com.workshop.models.gameModels.entities.zombies.zombieStrategies.MovementStrategies;

import com.workshop.models.gameModels.CurrentGameData;
import com.workshop.models.gameModels.entities.zombies.Zombie;

public abstract class MovementStrategy {
    public void applyMovement(Zombie zombie, float delta){}
    public void update(Zombie zombie,CurrentGameData currentGameData){}
}
