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
                if (x.getPosition().y == zombie.getPosition().getY()) currentRowPlantCount++;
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
/*
package models.gameModels.entities.zombies.zombieStrategies.MovementStrategies;

import models.gameModels.entities.Entity;
import models.gameModels.entities.plants.Plant;
import models.gameModels.entities.zombies.Zombie;
import models.gameModels.game.GameData;

public class LaneChangingMovement extends MovementStrategy {
    private static final int TOP_ROW = 0;
    private static final int BOTTOM_ROW = 4;
    private static final int LANE_CHANGE_SPEED_Y = 40;
    private static final int NO_TARGET_ROW = -1;

    private int targetRow = NO_TARGET_ROW;
    private boolean changingLane = false;

    @Override
    public void update(Zombie zombie, GameData gameData) {
        int currentRow = zombie.getRow();

        int currentRowPlantCount = countPlantsInRow(gameData, currentRow);
        int upRowPlantCount = currentRow > TOP_ROW
                ? countPlantsInRow(gameData, currentRow - 1)
                : -1;
        int downRowPlantCount = currentRow < BOTTOM_ROW
                ? countPlantsInRow(gameData, currentRow + 1)
                : -1;

        targetRow = decideTargetRow(currentRow, currentRowPlantCount, upRowPlantCount, downRowPlantCount);
        changingLane = targetRow != NO_TARGET_ROW && targetRow != currentRow;
    }

    @Override
    public void applyMovement(Zombie zombie) {
        if (!changingLane) {
            zombie.getSpeed().setY(0);
            return;
        }

        int currentRow = zombie.getRow();

        if (targetRow < currentRow) {
            zombie.getSpeed().setY(-LANE_CHANGE_SPEED_Y);

            if (zombie.getPosition().getY() <= targetRow) {
                zombie.setRow(targetRow);
                zombie.getPosition().setY(targetRow);
                zombie.getSpeed().setY(0);
                changingLane = false;
            }
        } else if (targetRow > currentRow) {
            zombie.getSpeed().setY(LANE_CHANGE_SPEED_Y);

            if (zombie.getPosition().getY() >= targetRow) {
                zombie.setRow(targetRow);
                zombie.getPosition().setY(targetRow);
                zombie.getSpeed().setY(0);
                changingLane = false;
            }
        } else {
            zombie.getSpeed().setY(0);
            changingLane = false;
        }
    }

    private int countPlantsInRow(GameData gameData, int row) {
        int count = 0;

        for (Entity entity : gameData.getCurrentLivingThings()) {
            if (entity instanceof Plant && entity.getPosition().getY() == row) {
                count++;
            }
        }

        return count;
    }

    private int decideTargetRow(int currentRow, int currentCount, int upCount, int downCount) {
        if (currentCount >= upCount && currentCount >= downCount) {
            return NO_TARGET_ROW;
        }

        if (upCount > downCount && currentRow > TOP_ROW) {
            return currentRow - 1;
        }

        if (downCount > upCount && currentRow < BOTTOM_ROW) {
            return currentRow + 1;
        }

        if (upCount == downCount) {
            if (currentRow > TOP_ROW && upCount > currentCount) {
                return currentRow - 1;
            }
            if (currentRow < BOTTOM_ROW && downCount > currentCount) {
                return currentRow + 1;
            }
        }

        return NO_TARGET_ROW;
    }

    public boolean isChangingLane() {
        return changingLane;
    }

    public int getTargetRow() {
        return targetRow;
    }
}

 */
