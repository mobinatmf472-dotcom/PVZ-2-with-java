package models.gameModels.entities.zombies.zombieStrategies.MovementStrategies;

import models.gameModels.entities.zombies.Zombie;
import models.gameModels.entities.zombies.zombieAbilities.DefenceSpin;

public class ChangeSpeedTemporary extends MovementStrategy{
    private int coolDown;

    @Override
    public void applyMovement(Zombie zombie) {
        switch (zombie.getType()) {
            case "allStar" -> {
                if (!zombie.isHasEatenPlant()) {
                    zombie.getSpeed().setX(200);//its max speed magnitude
                    return;
                }
                zombie.getSpeed().setX(50);
            }

            case "oldZombie" -> {
                if (zombie.getArmor() != null) {
                    zombie.getSpeed().setX(50);
                    coolDown = 10;
                    return;
                }
                coolDown--;
                if (coolDown <= 0) zombie.getSpeed().setX(150);
            }

            case "juggler" -> {
                if (!zombie.getAbilities().getFirst().getIsComing()) {
                    zombie.getSpeed().setX(50);
                    return;
                }
            }
        }
    }

    public void update() {

    }
}
