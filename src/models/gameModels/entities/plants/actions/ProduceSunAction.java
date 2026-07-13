package models.gameModels.entities.plants.actions;
import models.gameModels.entities.plants.UpgradeSpec;

import models.enums.messages.GameMechanismMessages;
import models.gameModels.entities.Sun;
import models.gameModels.entities.plants.Plant;
import models.gameModels.enums.PlantState;
import models.gameModels.enums.SunType;

public class ProduceSunAction implements PlantAction {

    //come
    private boolean shouldIncrease;

    private int currentSunCount;
    private final int MAX_SUN_COUNT = 75;

    private int coolDownInTicks;
    private int animationDurationTicks;

    private int currentTick = 0;

    // ارتقای لول ۴ (Double Sun Chance): شانس ۵۰٪ تولید دوبرابر
    private boolean doubleSunChance = false;
    // ارتقای Grow Time -5s (Sun-shroom): در فاز رشد، چرخه تولید کوتاه‌تر می‌شود
    private int growTimeReductionTicks = 0;

    public ProduceSunAction(int baseSunCount, int coolDownInTicks, int animationDurationTicks, boolean shouldIncrease) {
        this.currentSunCount = baseSunCount;
        this.coolDownInTicks = coolDownInTicks;
        this.animationDurationTicks = animationDurationTicks;
        this.shouldIncrease = shouldIncrease;
    }

    @Override
    public String update(Plant plant) {

        if (plant.getState() != null && plant.getState().toString().equals("DEAD")) {
            return "";
        }

        switch (plant.getState()) {

            case ACTIONING:
                currentTick++;

                if (currentTick >= animationDurationTicks) {
                    executeAction(plant);
                    currentTick = 0;
                    plant.setState(PlantState.IDLE);
                    return GameMechanismMessages.PLANT_PRODUCED_SUN.getFormatted
                            (plant.getPlantType().getPlantName(),currentSunCount/25,
                                    plant.getColumn(),plant.getRow());
                }
                break;

            default:
                currentTick++;
                // در فاز رشد، Grow Time -5s چرخه را کوتاه‌تر می‌کند
                int effectiveCoolDown = coolDownInTicks;
                if (shouldIncrease && currentSunCount < MAX_SUN_COUNT) {
                    effectiveCoolDown = Math.max(1, coolDownInTicks - growTimeReductionTicks);
                }
                if (currentTick >= effectiveCoolDown) {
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
            // باف مخصوص Sun-shroom: تولید خورشید به سایز نهایی (۷۵) می‌رسد
            this.currentSunCount = 75;
            this.shouldIncrease = false; // دیگر نیازی به رشد تدریجی ندارد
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
        for (int i=0; i <amount;i++) {
            new Sun(plant.getTile(), 5.0f, SunType.NORMAL, true);
        }
    }

    // اعمال ارتقای لول روی فیلدهای تولید خورشید

    @Override
    public void applyLevelUpgrade(Plant plant, UpgradeSpec upgrade) {
        // Prod. Time -Xs (interval_chg بر حسب ثانیه، هر ثانیه = ۱۰ تیک)
        if (upgrade.interval_chg != 0) {
            this.coolDownInTicks = Math.max(1, this.coolDownInTicks + (int) Math.round(upgrade.interval_chg * 10));
        }

        if (upgrade.special_modifier == null) return;
        switch (upgrade.special_modifier) {
            case "Sun +50": // Gold Bloom
                this.currentSunCount += 50;
                break;
            case "Double Sun Chance": // Sunflower / Sun-shroom لول ۴
                this.doubleSunChance = true;
                break;
            case "Grow Time -5s": // Sun-shroom: ۵ ثانیه زودتر به سایز نهایی می‌رسد
                this.growTimeReductionTicks += 50;
                break;
        }
    }
}
