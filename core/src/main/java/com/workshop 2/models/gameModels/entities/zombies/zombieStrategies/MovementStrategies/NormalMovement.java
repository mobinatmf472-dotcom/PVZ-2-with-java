package com.workshop.models.gameModels.entities.zombies.zombieStrategies.MovementStrategies;

import com.workshop.models.gameModels.CurrentGameData;
import com.workshop.models.gameModels.entities.zombies.Zombie;
public class NormalMovement extends MovementStrategy {

    private final ChangeSpeedTemporary changeSpeedTemporary = new ChangeSpeedTemporary();
    private final FlyingMovement flyingMovement = new FlyingMovement();

    public FlyingMovement getFlyingMovement() {
        return flyingMovement;
    }

    public void updateStrategies(Zombie zombie, CurrentGameData gameData) {
        changeSpeedTemporary.update(zombie, gameData);
        flyingMovement.update(zombie, gameData);
    }

    @Override
    public void applyMovement(Zombie zombie, float delta) {
        changeSpeedTemporary.applyMovement(zombie, delta);
        flyingMovement.applyMovement(zombie, delta);
    }

    public void update(float delta, Zombie zombie, CurrentGameData gameData) {
        updateStrategies(zombie, gameData);

        applyMovement(zombie, delta);

        if (zombie.getSpeed() != null && zombie.getPosition() != null) {
            zombie.getPosition().x = (float) (zombie.getPosition().x + delta * zombie.getSpeed().x);
            zombie.getPosition().y = (float) (zombie.getPosition().y + delta * zombie.getSpeed().y);
        }
    }
}
