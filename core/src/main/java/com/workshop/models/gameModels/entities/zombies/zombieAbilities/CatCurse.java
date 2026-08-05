package com.workshop.models.gameModels.entities.zombies.zombieAbilities;

import com.workshop.models.gameModels.CurrentGameData;
import com.workshop.models.gameModels.entities.plants.Plant;
import com.workshop.models.gameModels.entities.zombies.Zombie;

public class CatCurse implements ZombieAbility {

    private static final int COOLDOWN_TICKS = 50;
    private static final int ANIMATION_DURATION_TICKS = 15;

    private int lastTickOfDoingIt = -COOLDOWN_TICKS;
    private int animationStartTick = -1;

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
        animationStartTick = CurrentGameData.getCurrentGameData().getElapsedTick();
    }

    private void applyCurse() {
        if (target == null) return;

        target.getEffects().add(new com.workshop.models.gameModels.effects.CatCurse(self));
        lastTickOfDoingIt = CurrentGameData.getCurrentGameData().getElapsedTick();
        isCasting = false;
        animationStartTick = -1;
        int col= target.getColumn();
        int row= target.getRow();
        com.workshop.models.gameModels.CurrentGameData.postMessage(String.format("wizard cat cursed plant on ("+col+","+row+")"));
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
        int currentTick = CurrentGameData.getCurrentGameData().getElapsedTick();
        return currentTick - lastTickOfDoingIt >= COOLDOWN_TICKS;
    }

    private boolean isTouchingTarget() {
        if (target == null || self == null) return false;
        if (self.getPosition() == null || target.getPosition() == null) return false;
        return self.getRow() == target.getRow() && self.getColumn() == target.getColumn();
    }

    @Override
    // هر تیک روند طلسم گربه را مدیریت می‌کند
    public void update() {
        if (self == null) return;
        if (CurrentGameData.getCurrentGameData() == null) return;

        int currentTick = CurrentGameData.getCurrentGameData().getElapsedTick();

        if (target != null && !target.isCatCursed() && isTouchingTarget()) {
            target.getEffects().add(new com.workshop.models.gameModels.effects.CatCurse(self));
            lastTickOfDoingIt = currentTick;
            isCasting = false;
            animationStartTick = -1;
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
            animationStartTick = -1;
            return;
        }

        if (currentTick - animationStartTick >= ANIMATION_DURATION_TICKS) {
            applyCurse();
        }
    }
}
