package com.workshop.models.gameModels.entities.plants.foodEffects;

import com.workshop.models.gameModels.entities.plants.Plant;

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
        String message = "";
        if (!effectApplied) {
            executeEffect(plant);
            effectApplied = true;
            message = plant.getPlantType().getPlantName() + " buffed";
        }
        currentTick++;
        if (currentTick >= animationDurationTicks) finished = true;
        return message;
    }

    @Override
    public void executeEffect(Plant plant) {
        if ("GARGANTUAR".equals(buffType)) {
            com.workshop.models.gameModels.entities.zombies.Zombie gargantuar =
                    new com.workshop.models.gameModels.entities.zombies.Zombie(
                            com.workshop.models.gameModels.enums.ZombieType.GARGANTUAR,
                            plant.getColumn() * 100f, plant.getRow() * 100f);
            gargantuar.setHypnotized(true);
            com.workshop.models.gameModels.CurrentGameData.getCurrentGameData().spawnZombie(gargantuar);
            return;
        }
        if (plant.getNormalAction() != null) {
            plant.getNormalAction().applyBuff(buffType);
        }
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
