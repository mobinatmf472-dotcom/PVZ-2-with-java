package com.workshop.models.gameModels.entities.plants.foodEffects;

import com.workshop.models.enums.messages.GameMechanismMessages;
import com.workshop.models.gameModels.entities.Sun;
import com.workshop.models.gameModels.entities.plants.Plant;
import com.workshop.models.gameModels.enums.SunType;

public class BurstSunFoodEffect implements PlantFoodEffect {
    private int totalSunsToProduce;
    private int sunsProduced = 0;
    private int ticksBetweenSuns;
    private int currentTick = 0;
    private boolean finished = false;

    @Override
    public void extendDuration(int ticks) {
        this.totalSunsToProduce += Math.max(1, ticks / Math.max(1, ticksBetweenSuns));
    }

    public BurstSunFoodEffect(int totalSunsToProduce, int ticksBetweenSuns) {
        this.totalSunsToProduce = totalSunsToProduce;
        this.ticksBetweenSuns = ticksBetweenSuns;
    }

    @Override
    public String update(Plant plant) {
        if (finished) return "";
        currentTick++;
        if (currentTick >= ticksBetweenSuns) {
            executeEffect(plant);
            currentTick = 0;
            sunsProduced++;
            if (sunsProduced >= totalSunsToProduce) finished = true;
            return GameMechanismMessages.PLANT_PRODUCED_SUN.getFormatted
                    (plant.getPlantType().getPlantName(),1, plant.getColumn(),plant.getRow());
        }
        return "";
    }

    @Override
    public void reset() {
        this.currentTick = 0;
        this.sunsProduced = 0;
        this.finished = false;
    }

    @Override
    public void executeEffect(Plant plant) {
        new Sun(plant.getTile(), 5.0f, SunType.NORMAL, true);
    }

    @Override
    public boolean isFinished() { return finished; }
}
