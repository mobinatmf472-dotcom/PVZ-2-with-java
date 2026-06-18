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
