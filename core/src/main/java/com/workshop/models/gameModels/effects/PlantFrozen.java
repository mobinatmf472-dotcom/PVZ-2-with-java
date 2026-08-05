package com.workshop.models.gameModels.effects;

import com.workshop.models.gameModels.entities.CombatLivings;
import com.workshop.models.gameModels.entities.plants.Plant;

public class PlantFrozen extends Effect {

    public static final int FULL_FREEZE_LEVEL = 3;

    public static final int ICE_HP = 600;

    private int level = 0;

    private int iceHp = 0;

    public int getLevel() {
        return level;
    }

    public boolean isFullyFrozen() {
        return level >= FULL_FREEZE_LEVEL;
    }

    public void increaseLevel() {
        if (isFullyFrozen()) return;
        level++;
        if (level >= FULL_FREEZE_LEVEL) {
            iceHp = ICE_HP;
        }
    }

    public void damageIce(Plant effected, int damage) {
        if (!isFullyFrozen()) return;
        iceHp -= damage;
        if (iceHp <= 0) {
            melt(effected);
        }
    }

    public void melt(Plant effected) {
        level = 0;
        iceHp = 0;
        effected.getEffects().remove(this);
        com.workshop.models.gameModels.CurrentGameData.postMessage("The ice on "
                + effected.getPlantType().getPlantName() + " at ("
                + effected.getColumn() + ", " + effected.getRow() + ") melted; the plant is active again!");
    }

    @Override
    public void update(CombatLivings effected, float delta) {
    }
}
