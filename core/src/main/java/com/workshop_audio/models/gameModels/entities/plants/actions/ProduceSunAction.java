package com.workshop.models.gameModels.entities.plants.actions;
import com.workshop.models.gameModels.entities.plants.UpgradeSpec;

import com.workshop.models.enums.messages.GameMechanismMessages;
import com.workshop.models.gameModels.entities.Sun;
import com.workshop.models.gameModels.entities.plants.Plant;
import com.workshop.models.gameModels.enums.PlantState;
import com.workshop.models.gameModels.enums.SunType;

public class ProduceSunAction implements PlantAction {

    private boolean shouldIncrease;

    private int currentSunCount;
    private final int maxSunCount = 75;

    private float cooldownSeconds;
    private float animationSeconds;

    private float currentSeconds = 0f; // was currentTick (int); accumulated via delta each frame

    private boolean doubleSunChance = false;
    private float growTimeReductionSeconds = 0f;

    // cooldown/animation arrive in legacy ticks; stored as seconds
    public ProduceSunAction(int baseSunCount, int coolDownInTicks, int animationDurationTicks, boolean shouldIncrease) {
        this.currentSunCount = baseSunCount;
        this.cooldownSeconds = coolDownInTicks / 10f;
        this.animationSeconds = animationDurationTicks / 10f;
        this.shouldIncrease = shouldIncrease;
    }

    @Override
    // هر فریم (بر اساس delta) زمان تولید خورشید گیاه را بررسی و در صورت رسیدن، خورشید می‌سازد
    public String update(Plant plant, float delta) {

        if (plant.getState() != null && plant.getState().toString().equals("DEAD")) {
            return "";
        }

        switch (plant.getState()) {

            case ACTIONING:
                currentSeconds += delta;

                if (currentSeconds >= animationSeconds) {
                    executeAction(plant);
                    String msg = GameMechanismMessages.PLANT_PRODUCED_SUN.getFormatted
                            (plant.getPlantType().getPlantName(),currentSunCount/25,
                                    plant.getColumn(),plant.getRow());
                    if (cooldownSeconds <= 0f) {
                        plant.dying();
                    } else {
                        currentSeconds = 0f;
                        plant.setState(PlantState.IDLE);
                    }
                    return msg;
                }
                break;

            default:
                currentSeconds += delta;
                float effectiveCooldownSeconds = cooldownSeconds;
                if (shouldIncrease && currentSunCount < maxSunCount) {
                    effectiveCooldownSeconds = Math.max(0.1f, cooldownSeconds - growTimeReductionSeconds);
                }
                if (currentSeconds >= Math.max(0.1f, effectiveCooldownSeconds - animationSeconds)) {
                    currentSeconds = 0f;
                    plant.setState(PlantState.ACTIONING);
                }
                break;

        }
        return  "";
    }

    @Override
    public void applyBuff(String buffType) {
        if (buffType.equals("MAX_GROWTH")) {
            this.currentSunCount = 75;
            this.shouldIncrease = false;
        }
    }

    @Override
    public void executeAction(Plant plant) {
        int sunUnits = currentSunCount / 25;
        if (doubleSunChance && new java.util.Random().nextInt(100) < 50) {
            sunUnits *= 2;
        }
        spawnSun(plant, sunUnits);

        if (shouldIncrease && currentSunCount < maxSunCount) {
            currentSunCount += 25;
        }
    }

    private void spawnSun(Plant plant, int amount) {
        for (int index=0; index <amount;index++) {
            new Sun(plant.getTile(), 5.0f, SunType.NORMAL, true);
        }
    }

    @Override
    public void applyLevelUpgrade(Plant plant, UpgradeSpec upgrade) {
        if (upgrade.intervalChg != 0) {
            this.cooldownSeconds = Math.max(0.1f, this.cooldownSeconds + (float) upgrade.intervalChg);
        }

        if (upgrade.specialModifier == null) return;
        switch (upgrade.specialModifier) {
            case "Sun +50":
                this.currentSunCount += 50;
                break;
            case "Double Sun Chance":
                this.doubleSunChance = true;
                break;
            case "Grow Time -5s":
                this.growTimeReductionSeconds += 5f;
                break;
        }
    }
}
