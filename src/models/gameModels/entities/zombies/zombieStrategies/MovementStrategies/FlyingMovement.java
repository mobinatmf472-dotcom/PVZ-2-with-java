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

    // one message per takeoff/landing (string-return message system, no printing)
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
    public void applyMovement(Zombie zombie) {
        switch (zombie.getType()) {
            case ZombieType.DODO -> applyDodoRiderMovement(zombie);
            case ZombieType.PROSPECTOR -> applyProspectorMovement(zombie);
            default -> { } // ordinary zombies keep their own speed
        }
    }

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

            // only obstacles just AHEAD of the Dodo matter (it walks to the left):
            // it takes off shortly before the obstacle and lands right after passing over it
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
            CurrentGameData.postMessage("Dodo took off and is flying over an obstacle in lane " + zombie.getRow() + "!");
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

        int currentTick = gameData.getElapsedTick();

        if (activationTick != -1 && currentTick - activationTick >= PROSPECTOR_ACTIVATION_DELAY) {
            onGround = false;
        }
    }

    private void applyDodoRiderMovement(Zombie zombie) {
        float base = (float) Math.abs(zombie.getType().getSpeedPerTick());
        if (onGround) {
            zombie.getSpeed().x = -base;
        } else {
            zombie.getSpeed().x = -base * 4; // flying: 4x its own base speed
        }
    }

    private void applyProspectorMovement(Zombie zombie) {
        float base = (float) Math.abs(zombie.getType().getSpeedPerTick());
        if (!dynamiteActive) {
            zombie.getSpeed().x = -base;
            return;
        }

        if (!onGround) {
            zombie.getSpeed().x = -base * 8; // launched: flies fast toward the left end

            if (zombie.getPosition().x <= 0) {
                onGround = true;
                dynamiteActive = false;
                zombie.getSpeed().x = -base;
            }
        } else {
            zombie.getSpeed().x = -base;
        }
    }

    /**
     * doc: obstacles for the Dodo = high-HP plants (e.g. Wall-nut), plants that move
     * zombies to another row, and dangerous plants such as mines.
     * It does NOT fly over Tall-nut.
     * (the old version compared misspelled name strings, so the Dodo never flew;
     * now the PlantType enum is checked directly)
     */
    private boolean isTriggerPlant(models.gameModels.entities.plants.Plant plant) {
        return switch (plant.getPlantType()) {
            case WALL_NUT, EXPLODE_O_NUT, ENDURIAN, SUN_BEAN,
                 POTATO_MINE, PRIMAL_POTATO_MINE, CHERRY_BOMB,
                 SQUASH, GRAPESHOT, ICEBERG_LETTUCE -> true;
            default -> false;
        };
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
