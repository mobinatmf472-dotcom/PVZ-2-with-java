package com.workshop.models.gameModels.entities.plants.foodEffects;

import com.workshop.models.enums.messages.GameMechanismMessages;
import com.workshop.models.gameModels.entities.Sun;
import com.workshop.models.gameModels.entities.plants.Plant;
import com.workshop.models.gameModels.enums.SunType;

public class BurstSunFoodEffect implements PlantFoodEffect {
    private int totalSunsToProduce;
    private int sunsProduced = 0;
    private float secondsBetweenSuns;
    private float currentSeconds = 0;
    private boolean finished = false;

    @Override
    public void extendDuration(float seconds) {
        this.totalSunsToProduce += Math.max(1, (int) (seconds / Math.max(0.1f, secondsBetweenSuns)));
    }

    public BurstSunFoodEffect(int totalSunsToProduce, float secondsBetweenSuns) {
        this.totalSunsToProduce = totalSunsToProduce;
        this.secondsBetweenSuns = secondsBetweenSuns;
    }

    @Override
    public String update(Plant plant, float delta) {
        if (finished) return "";
        currentSeconds += delta;
        if (currentSeconds >= secondsBetweenSuns) {
            executeEffect(plant);
            currentSeconds = 0;
            sunsProduced++;
            if (sunsProduced >= totalSunsToProduce) finished = true;
            return GameMechanismMessages.PLANT_PRODUCED_SUN.getFormatted
                    (plant.getPlantType().getPlantName(),1, plant.getColumn(),plant.getRow());
        }
        return "";
    }

    @Override
    public void reset() {
        this.currentSeconds = 0;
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
