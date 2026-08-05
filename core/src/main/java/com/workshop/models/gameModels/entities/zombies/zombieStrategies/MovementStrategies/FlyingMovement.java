package com.workshop.models.gameModels.entities.zombies.zombieStrategies.MovementStrategies;

import com.workshop.models.gameModels.CurrentGameData;
import com.workshop.models.gameModels.entities.Entity;
import com.workshop.models.gameModels.entities.plants.Plant;
import com.workshop.models.gameModels.entities.zombies.Zombie;
import com.workshop.models.gameModels.enums.ZombieType;

public class FlyingMovement extends MovementStrategy {

    private boolean onGround = true;
    private boolean dynamiteActive = false;
    private float activationSeconds = -1;

    private static final float PROSPECTOR_ACTIVATION_DELAY_SECONDS = 1.0f;

    private boolean dodoWasFlying = false;

    @Override
    public void update(Zombie zombie, CurrentGameData gameData) {
        switch (zombie.getType()) {
            case ZombieType.DODO -> updateDodoRiderState(zombie,gameData );
            case ZombieType.PROSPECTOR -> updateProspectorState(gameData);
            default -> onGround = true;
        }
    }

    @Override
    public void applyMovement(Zombie zombie, float delta) {
        switch (zombie.getType()) {
            case ZombieType.DODO -> applyDodoRiderMovement(zombie);
            case ZombieType.PROSPECTOR -> applyProspectorMovement(zombie);
            default -> { }
        }
    }

    // وضعیت پرواز و فرود زامبی دودوسوار را به‌روز می‌کند
    private void updateDodoRiderState(Zombie zombie, CurrentGameData gameData) {
        onGround = true;

        for (Entity entity : gameData.getCurrentLivingThings()) {
            if (!(entity instanceof Plant plant)) {
                continue;
            }

            if (plant.getRow() != zombie.getRow()) {
                continue;
            }

            if (plant.getPosition() == null || zombie.getPosition() == null) {
                continue;
            }

            float dx = zombie.getPosition().x - plant.getPosition().x;
            if (dx < 0 || dx > 150) {
                continue;
            }

            if (isTriggerPlant(plant)) {
                onGround = false;
                break;
            }
        }

        if (!onGround && !dodoWasFlying) {
            dodoWasFlying = true;
            CurrentGameData
                    .postMessage("Dodo took off and is flying over an obstacle in lane " + zombie.getRow() + "!");
        } else if (onGround && dodoWasFlying) {
            dodoWasFlying = false;
            CurrentGameData.postMessage("Dodo passed the obstacle and landed in lane " + zombie.getRow() + ".");
        }
    }

    private void updateProspectorState(CurrentGameData gameData) {
        if (!dynamiteActive) {
            onGround = true;
            return;
        }

        float currentSeconds = gameData.getElapsedTime();

        if (activationSeconds != -1 && currentSeconds - activationSeconds >= PROSPECTOR_ACTIVATION_DELAY_SECONDS) {
            onGround = false;
        }
    }

    private void applyDodoRiderMovement(Zombie zombie) {
        float base = (float) (Math.abs(zombie.getType().getSpeedPerTick()) * com.workshop.models.GeneralApp
            .difficultyIncreaseFactor());
        if (onGround) {
            zombie.getSpeed().x = -base;
        } else {
            zombie.getSpeed().x = -base * 4;
        }
    }

    private void applyProspectorMovement(Zombie zombie) {
        float base = (float) (Math.abs(zombie.getType().getSpeedPerTick()) * com.workshop.models.GeneralApp
            .difficultyIncreaseFactor());
        if (!dynamiteActive) {
            zombie.getSpeed().x = -base;
            return;
        }

        if (!onGround) {
            zombie.getSpeed().x = -base * 8;

            if (zombie.getPosition().x <= 0) {
                onGround = true;
                dynamiteActive = false;
                zombie.getSpeed().x = -base;
            }
        } else {
            zombie.getSpeed().x = -base;
        }
    }

    private boolean isTriggerPlant(Plant plant) {
        return switch (plant.getPlantType()) {
            case WALL_NUT, EXPLODE_O_NUT, ENDURIAN, SUN_BEAN,
                 POTATO_MINE, PRIMAL_POTATO_MINE, CHERRY_BOMB,
                 SQUASH, GRAPESHOT, ICEBERG_LETTUCE -> true;
            default -> false;
        };
    }

    public boolean isOnGround() {
        return onGround;
    }
}
