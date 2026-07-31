package models.gameModels.entities.plants.actions;
import models.gameModels.entities.plants.UpgradeSpec;

import models.enums.messages.GameMechanismMessages;
import models.gameModels.entities.Sun;
import models.gameModels.entities.plants.Plant;
import models.gameModels.enums.PlantState;
import models.gameModels.enums.SunType;

public class ProduceSunAction implements PlantAction {

    private boolean shouldIncrease;

    private int currentSunCount;
    private final int MAX_SUN_COUNT = 75;

    private int coolDownInTicks;
    private int animationDurationTicks;

    private int currentTick = 0;

    private boolean doubleSunChance = false;
    private int growTimeReductionTicks = 0;

    public ProduceSunAction(int baseSunCount, int coolDownInTicks, int animationDurationTicks, boolean shouldIncrease) {
        this.currentSunCount = baseSunCount;
        this.coolDownInTicks = coolDownInTicks;
        this.animationDurationTicks = animationDurationTicks;
        this.shouldIncrease = shouldIncrease;
    }

    @Override
    // هر تیک زمان تولید خورشید گیاه را بررسی و در صورت رسیدن، خورشید می‌سازد
    public String update(Plant plant) {

        if (plant.getState() != null && plant.getState().toString().equals("DEAD")) {
            return "";
        }

        switch (plant.getState()) {

            case ACTIONING:
                currentTick++;

                if (currentTick >= animationDurationTicks) {
                    executeAction(plant);
                    String msg = GameMechanismMessages.PLANT_PRODUCED_SUN.getFormatted
                            (plant.getPlantType().getPlantName(),currentSunCount/25,
                                    plant.getColumn(),plant.getRow());
                    if (coolDownInTicks == 0) {
                        plant.dying();
                    } else {
                        currentTick = 0;
                        plant.setState(PlantState.IDLE);
                    }
                    return msg;
                }
                break;

            default:
                currentTick++;
                int effectiveCoolDown = coolDownInTicks;
                if (shouldIncrease && currentSunCount < MAX_SUN_COUNT) {
                    effectiveCoolDown = Math.max(1, coolDownInTicks - growTimeReductionTicks);
                }
                if (currentTick >= Math.max(1, effectiveCoolDown - animationDurationTicks)) {
                    currentTick = 0;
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

        if (shouldIncrease && currentSunCount < MAX_SUN_COUNT) {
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
        if (upgrade.interval_chg != 0) {
            this.coolDownInTicks = Math.max(1, this.coolDownInTicks + (int) Math.round(upgrade.interval_chg * 10));
        }

        if (upgrade.special_modifier == null) return;
        switch (upgrade.special_modifier) {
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
