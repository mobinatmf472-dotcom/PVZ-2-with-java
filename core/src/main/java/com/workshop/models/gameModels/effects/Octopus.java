package com.workshop.models.gameModels.effects;

import com.workshop.models.gameModels.entities.CombatLivings;
import com.workshop.models.gameModels.entities.plants.Plant;

public class Octopus extends Effect {

    public static final int OCTOPUS_HP = 150;

    private int hp = OCTOPUS_HP;

    public Octopus() {
    }

    public Octopus(float unusedGotOctopusedSeconds) {
        this();
    }

    public int getHp() {
        return hp;
    }

    public void damage(Plant effected, int amount) {
        if (effected == null || amount <= 0 || hp <= 0) return;
        hp -= amount;
        if (hp <= 0) {
            removeFrom(effected);
        }
    }

    public void removeFrom(Plant effected) {
        hp = 0;
        if (effected == null) return;
        effected.getEffects().remove(this);
        com.workshop.models.gameModels.CurrentGameData.postMessage("The octopus on "
                + effected.getPlantType().getPlantName() + " at ("
                + effected.getColumn() + ", " + effected.getRow() + ") was destroyed!");
    }

    @Override
    public void update(CombatLivings effected, float delta) {
        if (hp <= 0 && effected != null) {
            effected.removeEffect(this);
        }
    }
}
