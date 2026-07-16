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
        // Hypno-shroom plant food: summon a hypnotized Gargantuar on the plant's tile
        if ("GARGANTUAR".equals(buffType)) {
            models.gameModels.entities.zombies.Zombie gargantuar =
                    new models.gameModels.entities.zombies.Zombie(
                            models.gameModels.enums.ZombieType.GARGANTUAR,
                            plant.getColumn() * 100f, plant.getRow() * 100f);
            gargantuar.setHypnotized(true);
            models.gameModels.CurrentGameData.getCurrentGameData().spawnZombie(gargantuar);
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