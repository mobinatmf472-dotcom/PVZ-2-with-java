package models.gameModels.entities.zombies.zombieStrategies.MovementStrategies;

import models.gameModels.entities.zombies.Zombie;

public class NormalMovement extends MovementStrategy{
    @Override
    public void applyMovement(Zombie zombie) {
        ChangeSpeedTemporary changeSpeedTemporary = new ChangeSpeedTemporary();
        changeSpeedTemporary.applyMovement(zombie);

        FlyingMovement flyingMovement = new FlyingMovement();
        flyingMovement.applyMovement(zombie);

        LaneChangingMovement laneChangingMovement = new LaneChangingMovement();
        laneChangingMovement.applyMovement(zombie);
    }

    public void update (int delta, Zombie zombie) {
         while (delta >=0) {
             applyMovement(zombie);
             zombie.getPosition().setX(zombie.getPosition().getX() + 0.1 * zombie.getSpeed().getX());
             zombie.getPosition().setY(zombie.getPosition().getY() + 0.1 * zombie.getSpeed().getY());

             delta--;
         }
    }
}
