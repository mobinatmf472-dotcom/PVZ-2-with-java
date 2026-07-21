package models.gameModels.entities.zombies.zombieStrategies.MovementStrategies;

import models.gameModels.CurrentGameData;
import models.gameModels.entities.Entity;
import models.gameModels.entities.plants.Plant;
import models.gameModels.entities.zombies.Zombie;

public class LaneChangingMovement extends MovementStrategy {
    private static final int TOP_ROW = 0;
    private static final int BOTTOM_ROW = 4;
    private static final int LANE_CHANGE_SPEED_Y = 40;
    private static final int NO_TARGET_ROW = -1;

    private int targetRow = NO_TARGET_ROW;
    private boolean changingLane = false;

    @Override
    public void update(Zombie zombie, CurrentGameData gameData) {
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
    // حرکت زامبی با قابلیت تغییر خط را اعمال می‌کند
    public void applyMovement(Zombie zombie) {
        if (!changingLane) {
            zombie.getSpeed().y = (0);
            return;
        }

        int currentRow = zombie.getRow();

        if (targetRow < currentRow) {
            zombie.getSpeed().y = (-LANE_CHANGE_SPEED_Y);

            if (zombie.getPosition().y <= targetRow) {
                zombie.setRow(targetRow);
                zombie.getPosition().y = (targetRow);
                zombie.getSpeed().y = 0;
                changingLane = false;
            }
        } else if (targetRow > currentRow) {
            zombie.getSpeed().y = (LANE_CHANGE_SPEED_Y);

            if (zombie.getPosition().y >= targetRow) {
                zombie.setRow(targetRow);
                zombie.getPosition().y = (targetRow);
                zombie.getSpeed().y = (0);
                changingLane = false;
            }
        } else {
            zombie.getSpeed().y = (0);
            changingLane = false;
        }
    }

    private int countPlantsInRow(CurrentGameData gameData, int row) {
        int count = 0;

        for (Entity entity : gameData.getCurrentLivingThings()) {
            if (entity instanceof Plant && entity.getPosition().y == row) {
                count++;
            }
        }

        return count;
    }

    // ردیف مقصد زامبی برای تغییر خط را انتخاب می‌کند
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
