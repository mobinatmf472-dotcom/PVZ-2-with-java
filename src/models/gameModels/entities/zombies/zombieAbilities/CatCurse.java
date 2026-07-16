package models.gameModels.entities.zombies.zombieAbilities;

import models.gameModels.CurrentGameData;
import models.gameModels.entities.plants.Plant;
import models.gameModels.entities.zombies.Zombie;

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

        target.getEffects().add(new models.gameModels.effects.CatCurse(self));
        lastTickOfDoingIt = CurrentGameData.getCurrentGameData().getElapsedTick();
        isCasting = false;
        animationStartTick = -1;
    }

    private void chooseTarget() {
        target = null;
        java.util.List<Plant> plants = CurrentGameData.getCurrentGameData().getPlants();
        if (plants == null || plants.isEmpty()) return;

        // only plants that are not already cats can be cursed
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

    /** آیا زامبی به گیاه هدف رسیده است؟ (هم‌خانه بودن) */
    private boolean isTouchingTarget() {
        if (target == null || self == null) return false;
        if (self.getPosition() == null || target.getPosition() == null) return false;
        return self.getRow() == target.getRow() && self.getColumn() == target.getColumn();
    }

    @Override
    public void update() {
        if (self == null) return;
        if (CurrentGameData.getCurrentGameData() == null) return;

        int currentTick = CurrentGameData.getCurrentGameData().getElapsedTick();

        // اگر زامبی به گیاه هدف رسیده باشد، curse فوری روی همان target اعمال شود
        if (target != null && !target.isCatCursed() && isTouchingTarget()) {
            target.getEffects().add(new models.gameModels.effects.CatCurse(self));
            lastTickOfDoingIt = currentTick;
            isCasting = false;
            animationStartTick = -1;
            return;
        }

        // اگر در حال cast نیست و cooldown تمام شده، cast را شروع کن
        if (!isCasting) {
            if (canStartCasting()) {
                startCasting();
            }
            return;
        }

        // اگر cast شروع شده ولی target از بین رفته/null شده، cast کنسل شود
        if (target == null) {
            isCasting = false;
            animationStartTick = -1;
            return;
        }

        // اگر مدت انیمیشن تمام شد، curse اعمال شود
        if (currentTick - animationStartTick >= ANIMATION_DURATION_TICKS) {
            applyCurse();
        }
    }
}
