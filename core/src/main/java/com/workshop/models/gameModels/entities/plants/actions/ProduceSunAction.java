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

    private int coolDownInTicks;
    private int animationDurationTicks;

    private float currentSeconds = 0f; // was currentTick (int); accumulated via delta each frame

    private boolean doubleSunChance = false;
    private int growTimeReductionTicks = 0;

    public ProduceSunAction(int baseSunCount, int coolDownInTicks, int animationDurationTicks, boolean shouldIncrease) {
        this.currentSunCount = baseSunCount;
        this.coolDownInTicks = coolDownInTicks;
        this.animationDurationTicks = animationDurationTicks;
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

                if (currentSeconds >= animationDurationTicks / 10.0f) {
                    executeAction(plant);
                    String msg = GameMechanismMessages.PLANT_PRODUCED_SUN.getFormatted
                            (plant.getPlantType().getPlantName(),currentSunCount/25,
                                    plant.getColumn(),plant.getRow());
                    if (coolDownInTicks == 0) {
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
                int effectiveCoolDown = coolDownInTicks;
                if (shouldIncrease && currentSunCount < maxSunCount) {
                    effectiveCoolDown = Math.max(1, coolDownInTicks - growTimeReductionTicks);
                }
                if (currentSeconds >= Math.max(1, effectiveCoolDown - animationDurationTicks) / 10.0f) {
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
            this.coolDownInTicks = Math.max(1, this.coolDownInTicks + (int) Math.round(upgrade.intervalChg * 10));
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
                this.growTimeReductionTicks += 50;
                break;
        }
    }
}
