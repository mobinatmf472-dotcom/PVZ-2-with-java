package models.gameModels.entities.plants.foodEffects;

import models.gameModels.entities.plants.Plant;

public class PermanentBuffFoodEffect implements PlantFoodEffect {
    private String buffType;
    private int animationDurationTicks;
    private int currentTick = 0;
    private boolean effectApplied = false;
    private boolean finished = false;

    public PermanentBuffFoodEffect(String buffType, int animationDurationTicks) {
        this.buffType = buffType;
        this.animationDurationTicks = animationDurationTicks;
    }

    @Override
    public String update(Plant plant) {
        if (finished) return "";
        if (!effectApplied) {
            executeEffect(plant);
            effectApplied = true;
        }
        currentTick++;
        if (currentTick >= animationDurationTicks) finished = true;
        return "";
    }

    @Override
    public void executeEffect(Plant plant) {
        // اعمال باف روی اکشنِ خود گیاه (با استفاده از متد default در اینترفیس PlantAction)
        // if (plant.getNormalAction() != null) {
        //     plant.getNormalAction().applyBuff(buffType);
        // }
    }

    @Override
    public void reset() {
        this.currentTick = 0;
        this.effectApplied = false;
        this.finished = false;
    }

    @Override
    public boolean isFinished() { return finished; }
}