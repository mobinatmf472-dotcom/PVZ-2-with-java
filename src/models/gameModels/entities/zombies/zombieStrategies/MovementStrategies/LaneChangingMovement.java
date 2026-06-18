package models.gameModels.entities.zombies.zombieStrategies.MovementStrategies;

import models.GeneralApp;
import models.gameModels.entities.Entity;
import models.gameModels.entities.plants.Plant;
import models.gameModels.entities.zombies.Zombie;

public class LaneChangingMovement extends MovementStrategy{
    @Override
    public void applyMovement(Zombie zombie) {
        int currentRowPlantCount = 0;
        int upRowPlantCount = 0;
        int downRowPlantCount = 0;
        for(int i = 0; i < GeneralApp.getCurrentPlayer().getRamApp().getCurrentGame().getCurrentGameData().getCurrentLivingThings().size(); i++) {
            Entity x = GeneralApp.getCurrentPlayer().getRamApp().getCurrentGame().getCurrentGameData().getCurrentLivingThings().get(i);
            if (x instanceof Plant) {
                if (x.getPosition().getY() == zombie.getPosition().getY()) currentRowPlantCount++;
                else if (x.getPosition().getY() > 0 && (x.getPosition().getY() + 1 == zombie.getPosition().getY())) upRowPlantCount++;
                else if (x.getPosition().getY() < 4 && (x.getPosition().getY() - 1 == zombie.getPosition().getY())) downRowPlantCount++;
            }
        }

        if (currentRowPlantCount <= upRowPlantCount && currentRowPlantCount <= downRowPlantCount) return;
        else if (zombie.getPosition().getY() > 0 &&
                (upRowPlantCount >= currentRowPlantCount &&
                        !(zombie.getPosition().getY() < 4 && upRowPlantCount <= downRowPlantCount))) {
            zombie.getSpeed().setY(-40);
            if (zombie.getPosition().getY() == zombie.getRow() - 1) {
                zombie.setRow(zombie.getRow() - 1);
                zombie.getSpeed().setY(0);
            }
        }
        else if (zombie.getPosition().getY() < 4 &&
                (downRowPlantCount >= currentRowPlantCount &&
                        !(zombie.getPosition().getY() > 0 && upRowPlantCount >= downRowPlantCount))) {
            zombie.getSpeed().setY(40);
            if (zombie.getPosition().getY() == zombie.getRow() + 1) {
                zombie.setRow(zombie.getRow() + 1);
                zombie.getSpeed().setY(0);
            }
        }
    }

    public void update() {

    }
}
