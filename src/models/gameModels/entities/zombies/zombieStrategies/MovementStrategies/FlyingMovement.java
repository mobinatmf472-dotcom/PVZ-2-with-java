package models.gameModels.entities.zombies.zombieStrategies.MovementStrategies;

import models.gameModels.CurrentGameData;
import models.gameModels.entities.Entity;
import models.gameModels.entities.plants.Plant;
import models.gameModels.entities.zombies.Zombie;
import models.gameModels.enums.ZombieType;


public class FlyingMovement extends MovementStrategy {

    private boolean onGround = true;
    private boolean dynamiteActive = false;
    private int activationTick = -1;

    private static final int NORMAL_SPEED_X = -50;
    private static final int FLYING_SPEED_X = 200;
    private static final int PROSPECTOR_ACTIVATION_DELAY = 10;

    @Override
    public void update(Zombie zombie, CurrentGameData gameData) {
        switch (zombie.getType()) {
            case ZombieType.DODO -> updateDodoRiderState(zombie,gameData );
            case ZombieType.PROSPECTOR -> updateProspectorState(gameData);
            default -> onGround = true;
        }
    }

    @Override
    public void applyMovement(Zombie zombie) {
        switch (zombie.getType()) {
            case ZombieType.DODO -> applyDodoRiderMovement(zombie);
            case ZombieType.PROSPECTOR -> applyProspectorMovement(zombie);
            default -> zombie.getSpeed().x= (NORMAL_SPEED_X);
        }
    }

    private void updateDodoRiderState(Zombie zombie, CurrentGameData gameData) {
        onGround = true;

        for (Entity entity : gameData.getCurrentLivingThings()) {
            if (!(entity instanceof Plant plant)) {
                continue;
            }

            if (plant.getPosition().y != zombie.getPosition().y) {
                continue;
            }

            if (isTriggerPlant(plant.getSpect().getName())) {
                onGround = false;
                break;
            }
        }
    }

    private void updateProspectorState(CurrentGameData gameData) {
        if (!dynamiteActive) {
            onGround = true;
            return;
        }

        int currentTick = gameData.getElapsedTick();

        if (activationTick != -1 && currentTick - activationTick >= PROSPECTOR_ACTIVATION_DELAY) {
            onGround = false;
        }
    }

    private void applyDodoRiderMovement(Zombie zombie) {
        if (onGround) {
            zombie.getSpeed().x= (NORMAL_SPEED_X);
        } else {
            zombie.getSpeed().x= (FLYING_SPEED_X);
        }
    }

    private void applyProspectorMovement(Zombie zombie) {
        if (!dynamiteActive) {
            zombie.getSpeed().x=(NORMAL_SPEED_X);
            return;
        }

        if (!onGround) {
            zombie.getSpeed().x= (FLYING_SPEED_X);

            if (zombie.getPosition().x <= 0) {
                onGround = true;
                dynamiteActive = false;
                zombie.getSpeed().x = (NORMAL_SPEED_X);
            }
        } else {
            zombie.getSpeed().x= (NORMAL_SPEED_X);
        }
    }

    private boolean isTriggerPlant(String type) {
        return type.equals("squash")
                || type.equals("cherryBomb")
                || type.equals("grapeShot")
                || type.equals("IcebergLettuce")
                || type.equals("sunBean")
                || type.equals("Explode-o-nut")
                || type.equals("Endurian")
                || type.equals("Wall-nut");
    }

    public void activateDynamite(int currentTick) {
        this.dynamiteActive = true;
        this.activationTick = currentTick;
    }

    public boolean isOnGround() {
        return onGround;
    }

    public boolean isDynamiteActive() {
        return dynamiteActive;
    }

    public int getActivationTick() {
        return activationTick;
    }
}
