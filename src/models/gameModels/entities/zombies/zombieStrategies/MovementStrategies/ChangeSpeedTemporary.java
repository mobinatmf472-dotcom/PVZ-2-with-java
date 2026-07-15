package models.gameModels.entities.zombies.zombieStrategies.MovementStrategies;

import models.gameModels.CurrentGameData;
import models.gameModels.entities.zombies.Zombie;
import models.gameModels.enums.ZombieType;


public class ChangeSpeedTemporary extends MovementStrategy {

    // internal zombie timers (e.g. newspaper zombie rage delay)
    private int coolDown = 0;

    // external modifiers (applied via applyModifier, e.g. temporary slows)
    private double speedMultiplier = 1.0;
    private int effectDurationTicks = 0;
    private int currentTick = 0;

    // factor currently applied on top of the zombie's own base speed
    private double appliedFactor = 1.0;
    private float unscaledSpeedX = 0f;

    @Override
    public void update(Zombie zombie, CurrentGameData gameData) {
        // 1. external modifier timer (undo the slow after its duration)
        if (effectDurationTicks > 0) {
            currentTick++;
            if (currentTick >= effectDurationTicks) {
                resetModifier();
            }
        }

        // 2. newspaper zombie: while it still has its newspaper the rage delay stays armed
        //    (old code compared the enum with the string "oldZombie", which was always false)
        if (zombie.getType() == ZombieType.NEWS_PAPER) {
            if (zombie.getArmors() != null && !zombie.getArmors().isEmpty()) {
                coolDown = 10;
            } else if (coolDown > 0) {
                coolDown--;
            }
        }
    }

    @Override
    public void applyMovement(Zombie zombie) {
        if (zombie.getSpeed() == null) return;

        // type-specific factor (1.0 for ordinary zombies, so their speed is untouched)
        double typeFactor = 1.0;
        switch (zombie.getType()) {
            case ZombieType.ALLSTAR -> {
                if (!zombie.isHasEatenPlant()) typeFactor = 4.0; // sprints until it eats a plant
            }
            case ZombieType.NEWS_PAPER -> {
                if ((zombie.getArmors() == null || zombie.getArmors().isEmpty()) && coolDown <= 0) typeFactor = 3.0; // enraged
            }
            default -> { }
        }

        // NOTE: freezing is handled by the ZombieFrozen effect itself (it zeroes the
        // speed and restores it when it expires), so no frozen factor is needed here.
        double factor = typeFactor * speedMultiplier;

        // while no factor is applied, keep tracking the zombie's real base speed
        // (this keeps effects like Chilled, which edit the speed directly, intact)
        if (appliedFactor == 1.0) {
            unscaledSpeedX = zombie.getSpeed().x;
        }
        if (factor != appliedFactor) {
            zombie.getSpeed().x = (float) (unscaledSpeedX * factor);
            appliedFactor = factor;
        }
    }

    // called from outside (e.g. projectiles) to slow the zombie temporarily
    public void applyModifier(double multiplier, int durationTicks) {
        this.speedMultiplier = multiplier;
        this.effectDurationTicks = durationTicks;
        this.currentTick = 0;
    }

    private void resetModifier() {
        this.speedMultiplier = 1.0;
        this.effectDurationTicks = 0;
        this.currentTick = 0;
    }

    public double getSpeedMultiplier() {
        return speedMultiplier;
    }
}
