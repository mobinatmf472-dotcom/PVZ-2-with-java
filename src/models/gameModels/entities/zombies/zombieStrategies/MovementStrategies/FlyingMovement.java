package models.gameModels.entities.zombies.zombieStrategies.MovementStrategies;

import models.GeneralApp;
import models.gameModels.entities.Entity;
import models.gameModels.entities.plants.Plant;
import models.gameModels.entities.zombies.Zombie;

public class FlyingMovement extends MovementStrategy{

    private boolean isOnGround = false;
    private int spawnTick;
    private boolean isTheDynamitOn;


    @Override
    public void applyMovement(Zombie zombie) {
        switch (zombie.getType()) {
            case "dodoRider" -> {
                for (int i = 0; i < GeneralApp.getCurrentPlayer().getRamApp().getCurrentGame().getCurrentGameData().getCurrentLivingThings().size(); i++) {
                    Entity x = GeneralApp.getCurrentPlayer().getRamApp().getCurrentGame().getCurrentGameData().getCurrentLivingThings().get(i);
                    if (x instanceof Plant && x.getPosition().getY() == zombie.getPosition().getY()) {
                        String type = ((Plant) x).getType();

                        if (type.equals("squash") || type.equals("cherryBomb") || type.equals("grapeShot") || type.equals("IcebergLettuce") ||
                        type.equals("sunBean") || type.equals("Explode-o-nut") || type.equals("Endurian") || type.equals("Wall-nut")) {
                            isOnGround = false;
                        }
                    }
                }
            }
            case "prospectorZombie" -> {
                if (isTheDynamitOn) {
                    if (GeneralApp.getCurrentPlayer().getRamApp().getCurrentGame().getCurrentGameData().getElapsedTick() - spawnTick >= 10) {
                        zombie.getSpeed().setX(200);
                        isOnGround = false;
                        if (zombie.getPosition().getX() <= 0){
                            isOnGround = true;
                            zombie.getSpeed().setX(-50);
                        }
                    }
                }
            }
        }
    }

    public void update() {

    }
}
/*
package models.gameModels.entities.zombies.zombieStrategies.MovementStrategies;

import models.gameModels.entities.Entity;
import models.gameModels.entities.plants.Plant;
import models.gameModels.entities.zombies.Zombie;
import models.gameModels.gameData.GameData;

public class FlyingMovement extends MovementStrategy {

    private boolean onGround = true;
    private boolean dynamiteActive = false;
    private int activationTick = -1;

    private static final int NORMAL_SPEED_X = -50;
    private static final int FLYING_SPEED_X = 200;
    private static final int PROSPECTOR_ACTIVATION_DELAY = 10;

    @Override
    public void update(Zombie zombie, GameData gameData) {
        switch (zombie.getType()) {
            case "dodoRider" -> updateDodoRiderState(zombie, gameData);
            case "prospectorZombie" -> updateProspectorState(gameData);
            default -> onGround = true;
        }
    }

    @Override
    public void applyMovement(Zombie zombie) {
        switch (zombie.getType()) {
            case "dodoRider" -> applyDodoRiderMovement(zombie);
            case "prospectorZombie" -> applyProspectorMovement(zombie);
            default -> zombie.getSpeed().setX(NORMAL_SPEED_X);
        }
    }

    private void updateDodoRiderState(Zombie zombie, GameData gameData) {
        onGround = true;

        for (Entity entity : gameData.getCurrentLivingThings()) {
            if (!(entity instanceof Plant plant)) {
                continue;
            }

            if (plant.getPosition().getY() != zombie.getPosition().getY()) {
                continue;
            }

            if (isTriggerPlant(plant.getType())) {
                onGround = false;
                break;
            }
        }
    }

    private void updateProspectorState(GameData gameData) {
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
            zombie.getSpeed().setX(NORMAL_SPEED_X);
        } else {
            zombie.getSpeed().setX(FLYING_SPEED_X);
        }
    }

    private void applyProspectorMovement(Zombie zombie) {
        if (!dynamiteActive) {
            zombie.getSpeed().setX(NORMAL_SPEED_X);
            return;
        }

        if (!onGround) {
            zombie.getSpeed().setX(FLYING_SPEED_X);

            if (zombie.getPosition().getX() <= 0) {
                onGround = true;
                dynamiteActive = false;
                zombie.getSpeed().setX(NORMAL_SPEED_X);
            }
        } else {
            zombie.getSpeed().setX(NORMAL_SPEED_X);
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

 */

