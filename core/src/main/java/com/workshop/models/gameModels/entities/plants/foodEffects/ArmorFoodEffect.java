package com.workshop.models.gameModels.entities.plants.foodEffects;

import com.workshop.models.gameModels.entities.plants.Plant;

public class ArmorFoodEffect implements PlantFoodEffect {
    private static final float MIN_PLANTFOOD_SECONDS = 3.03f;

    private int extraArmorHP;
    private float animationDurationSeconds;
    private float currentSeconds = 0;
    private boolean effectApplied = false;
    private boolean finished = false;

    public ArmorFoodEffect(int extraArmorHP, float animationDurationSeconds) {
        this.extraArmorHP = extraArmorHP;
        this.animationDurationSeconds = Math.max(animationDurationSeconds / 10f, MIN_PLANTFOOD_SECONDS);
    }

    @Override
    public void update(Plant plant, float delta) {
        if (finished) return;
        if (!effectApplied) {
            executeEffect(plant);
            effectApplied = true;
        }
        currentSeconds += delta;
        if (currentSeconds >= animationDurationSeconds) {
            finished = true;
        }
    }

    @Override
    public void executeEffect(Plant plant) {
        plant.addArmor(extraArmorHP);
        if (plant.getNormalAction() != null) {
            plant.getNormalAction().applyBuff("REFLECT_UP");
        }
    }

    @Override
    public void extendDuration(float seconds) {
        this.animationDurationSeconds += seconds;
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
