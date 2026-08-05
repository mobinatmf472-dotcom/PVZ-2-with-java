package com.workshop.models.gameModels.entities.plants.foodEffects;

import com.workshop.models.gameModels.entities.plants.Plant;

public class ArmorFoodEffect implements PlantFoodEffect {
    private int extraArmorHP;
    private int animationDurationTicks;
    private int currentTick = 0;
    private boolean effectApplied = false;
    private boolean finished = false;

    public ArmorFoodEffect(int extraArmorHP, int animationDurationTicks) {
        this.extraArmorHP = extraArmorHP;
        this.animationDurationTicks = animationDurationTicks;
    }

    @Override
    public String update(Plant plant) {
        if (finished) return "";
        String message = "";
        if (!effectApplied) {
            executeEffect(plant);
            effectApplied = true;
            message = plant.getPlantType().getPlantName() + " armored up";
        }
        currentTick++;
        if (currentTick >= animationDurationTicks) finished = true;
        return message;
    }

    @Override
    public void executeEffect(Plant plant) {
        plant.addArmor(extraArmorHP);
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
