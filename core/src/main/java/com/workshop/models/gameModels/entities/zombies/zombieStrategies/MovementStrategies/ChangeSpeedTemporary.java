package com.workshop.models.gameModels.entities.zombies.zombieStrategies.MovementStrategies;

import com.workshop.models.gameModels.CurrentGameData;
import com.workshop.models.gameModels.entities.zombies.Zombie;
import com.workshop.models.gameModels.enums.ZombieType;

public class ChangeSpeedTemporary extends MovementStrategy {

    private float coolDownSeconds = 0;

    private double speedMultiplier = 1.0;
    private float effectDurationSeconds = 0;
    private float currentSeconds = 0;

    private double appliedFactor = 1.0;
    private float unscaledSpeedX = 0f;

    @Override
    public void update(Zombie zombie, CurrentGameData gameData) {
        // NOTE: this legacy per-tick update is superseded by the delta-based applyMovement path.
    }

    public void updateDelta(Zombie zombie, float delta) {
        if (effectDurationSeconds > 0) {
            currentSeconds += delta;
            if (currentSeconds >= effectDurationSeconds) {
                resetModifier();
            }
        }

        if (zombie.getType() == ZombieType.NEWS_PAPER) {
            if (zombie.getArmors() != null && !zombie.getArmors().isEmpty()) {
                coolDownSeconds = 1.0f;
            } else if (coolDownSeconds > 0) {
                coolDownSeconds = Math.max(0f, coolDownSeconds - delta);
            }
        }
    }

    @Override
    // حرکت زامبی با تغییر سرعت موقت را اعمال می‌کند
    public void applyMovement(Zombie zombie, float delta) {
        updateDelta(zombie, delta);
        if (zombie.getSpeed() == null) return;

        double typeFactor = 1.0;
        switch (zombie.getType()) {
            case ZombieType.ALLSTAR -> {
                if (!zombie.isHasEatenPlant()) typeFactor = 4.0;
            }
            case ZombieType.NEWS_PAPER -> {
                if ((zombie.getArmors() == null || zombie.getArmors().isEmpty()) && coolDownSeconds <= 0) {
                    typeFactor = 3.0;
                }
            }
            default -> { }
        }

        double factor = typeFactor * speedMultiplier;

        if (appliedFactor == 1.0) {
            unscaledSpeedX = zombie.getSpeed().x;
        }
        if (factor != appliedFactor) {
            zombie.getSpeed().x = (float) (unscaledSpeedX * factor);
            appliedFactor = factor;
        }
    }

    private void resetModifier() {
        this.speedMultiplier = 1.0;
        this.effectDurationSeconds = 0;
        this.currentSeconds = 0;
    }
}
