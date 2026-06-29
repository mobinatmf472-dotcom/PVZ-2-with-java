package models.gameModels.entities.plants.actions;

import models.gameModels.entities.Sun;
import models.gameModels.entities.plants.Plant;
import models.gameModels.enums.PlantState;
import models.gameModels.enums.SunType;

public class ProduceSunAction implements PlantAction {


    private boolean shouldIncrease;

    private int currentSunCount;
    private final int MAX_SUN_COUNT = 75;

    private int coolDownInTicks;
    private int animationDurationTicks;

    private int currentTick = 0;

    public ProduceSunAction(int baseSunCount, int coolDownInTicks, int animationDurationTicks, boolean shouldIncrease) {
        this.currentSunCount = baseSunCount;
        this.coolDownInTicks = coolDownInTicks;
        this.animationDurationTicks = animationDurationTicks;
        this.shouldIncrease = shouldIncrease;
    }

    @Override
    public void update(Plant plant) {

        if (plant.getState() != null && plant.getState().toString().equals("DEAD")) {
            return;
        }

        switch (plant.getState()) {

            case ACTIONING:
                currentTick++;

                if (currentTick >= animationDurationTicks) {
                    executeAction(plant);
                    currentTick = 0;
                    plant.setState(PlantState.IDLE);
                }
                break;

            default:
                currentTick++;
                if (currentTick >= coolDownInTicks) {
                    currentTick = 0;
                    plant.setState(PlantState.ACTIONING);
                }
                break;

        }
    }


    @Override
    public void executeAction(Plant plant) {
        spawnSun(plant, currentSunCount/25);

        if (shouldIncrease && currentSunCount < MAX_SUN_COUNT) {
            currentSunCount += 25;
        }
    }

    private void spawnSun(Plant plant, int amount) {
        for (int i=0; i <amount;i++) {
            new Sun(plant.getTile(), 5.0f, SunType.NORMAL, true);
        }
    }
}