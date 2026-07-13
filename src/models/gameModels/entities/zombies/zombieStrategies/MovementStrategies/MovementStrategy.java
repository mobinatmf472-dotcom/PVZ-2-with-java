package models.gameModels.entities.zombies.zombieStrategies.MovementStrategies;

import models.gameModels.CurrentGameData;
import models.gameModels.entities.zombies.Zombie;

public abstract class MovementStrategy {
    public void applyMovement(Zombie zombie){}
    public void update(Zombie zombie,CurrentGameData currentGameData){}
}
