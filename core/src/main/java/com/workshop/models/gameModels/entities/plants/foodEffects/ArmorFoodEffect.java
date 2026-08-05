package com.workshop.models.gameModels.entities.plants.foodEffects;

import com.workshop.models.gameModels.entities.plants.Plant;

public class ArmorFoodEffect implements PlantFoodEffect {
    private int extraArmorHP;
    private float animationDurationSeconds;
    private float currentSeconds = 0;
    private boolean effectApplied = false;
    private boolean finished = false;

    public ArmorFoodEffect(int extraArmorHP, float animationDurationSeconds) {
        this.extraArmorHP = extraArmorHP;
        this.animationDurationSeconds = animationDurationSeconds;
    }

    @Override
    public String update(Plant plant, float delta) {
        if (finished) return "";
        String message = "";
        if (!effectApplied) {
            executeEffect(plant);
            effectApplied = true;
            message = plant.getPlantType().getPlantName() + " armored up";
        }
        currentSeconds += delta;
        if (currentSeconds >= animationDurationSeconds) finished = true;
        return message;
    }

    @Override
    public void executeEffect(Plant plant) {
        plant.addArmor(extraArmorHP);
    }

    @Override
    public void reset() {
        this.currentSeconds = 0;
        this.effectApplied = false;
        this.finished = false;
    }

    @Override
    public boolean isFinished() { return finished; }
}
