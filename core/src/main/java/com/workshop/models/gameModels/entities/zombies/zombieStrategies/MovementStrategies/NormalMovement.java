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
    public void applyMovement(Zombie zombie) {
        changeSpeedTemporary.applyMovement(zombie);
        flyingMovement.applyMovement(zombie);
    }

    public void update(int delta, Zombie zombie, CurrentGameData gameData) {
        updateStrategies(zombie, gameData);

        applyMovement(zombie);

        if (zombie.getSpeed() != null && zombie.getPosition() != null) {
            zombie.getPosition().x = (float) (zombie.getPosition().x + 0.1 * zombie.getSpeed().x);
            zombie.getPosition().y = (float) (zombie.getPosition().y + 0.1 * zombie.getSpeed().y);
        }
    }
}
