package com.workshop.models.gameModels.entities.zombies.zombieAbilities;

import com.workshop.models.gameModels.CurrentGameData;
import com.workshop.models.gameModels.entities.plants.Plant;
import com.workshop.models.gameModels.entities.zombies.Zombie;

public class CatCurse implements ZombieAbility {

    private static final float COOLDOWN_SECONDS = 5.0f;
    private static final float ANIMATION_DURATION_SECONDS = 1.5f;

    private float lastTimeOfDoingIt = -COOLDOWN_SECONDS;
    private float animationStartSeconds = -1;

    private boolean isCasting = false;

    private final Zombie self;
    private Plant target;

    public CatCurse(Zombie self) {
        this.self = self;
    }

    private void startCasting() {
        chooseTarget();

        if (target == null) return;

        isCasting = true;
        animationStartSeconds = CurrentGameData.getCurrentGameData().getElapsedTime();
    }

    private void applyCurse() {
        if (target == null) return;

        target.getEffects().add(new com.workshop.models.gameModels.effects.CatCurse(self));
        lastTimeOfDoingIt = CurrentGameData.getCurrentGameData().getElapsedTime();
        isCasting = false;
        animationStartSeconds = -1;
        int col= target.getColumn();
        int row= target.getRow();
        com.workshop.models.gameModels.CurrentGameData.postMessage(
                String.format("wizard cat cursed plant on ("+col+","+row+")"));
    }

    private void chooseTarget() {
        target = null;
        java.util.List<Plant> plants = CurrentGameData.getCurrentGameData().getPlants();
        if (plants == null || plants.isEmpty()) return;

        java.util.List<Plant> candidates = new java.util.ArrayList<>();
        for (Plant plant : plants) {
            if (plant != null && !plant.isCatCursed()) candidates.add(plant);
        }
        if (candidates.isEmpty()) return;

        target = candidates.get((int) (Math.random() * candidates.size()));
    }

    private boolean canStartCasting() {
        float currentSeconds = CurrentGameData.getCurrentGameData().getElapsedTime();
        return currentSeconds - lastTimeOfDoingIt >= COOLDOWN_SECONDS;
    }

    private boolean isTouchingTarget() {
        if (target == null || self == null) return false;
        if (self.getPosition() == null || target.getPosition() == null) return false;
        return self.getRow() == target.getRow() && self.getColumn() == target.getColumn();
    }

    @Override
    // هر فریم روند طلسم گربه را مدیریت می‌کند
    public void update(float delta) {
        if (self == null) return;
        if (CurrentGameData.getCurrentGameData() == null) return;

        float currentSeconds = CurrentGameData.getCurrentGameData().getElapsedTime();

        if (target != null && !target.isCatCursed() && isTouchingTarget()) {
            target.getEffects().add(new com.workshop.models.gameModels.effects.CatCurse(self));
            lastTimeOfDoingIt = currentSeconds;
            isCasting = false;
            animationStartSeconds = -1;
            return;
        }

        if (!isCasting) {
            if (canStartCasting()) {
                startCasting();
            }
            return;
        }

        if (target == null) {
            isCasting = false;
            animationStartSeconds = -1;
            return;
        }

        if (currentSeconds - animationStartSeconds >= ANIMATION_DURATION_SECONDS) {
            applyCurse();
        }
    }
}
