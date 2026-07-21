package models.gameModels.entities.zombies.zombieStrategies.MovementStrategies;

import models.gameModels.CurrentGameData;
import models.gameModels.entities.zombies.Zombie;
import models.gameModels.enums.ZombieType;

public class ChangeSpeedTemporary extends MovementStrategy {

    private int coolDown = 0;

    private double speedMultiplier = 1.0;
    private int effectDurationTicks = 0;
    private int currentTick = 0;

    private double appliedFactor = 1.0;
    private float unscaledSpeedX = 0f;

    @Override
    public void update(Zombie zombie, CurrentGameData gameData) {
        if (effectDurationTicks > 0) {
            currentTick++;
            if (currentTick >= effectDurationTicks) {
                resetModifier();
            }
        }

        if (zombie.getType() == ZombieType.NEWS_PAPER) {
            if (zombie.getArmors() != null && !zombie.getArmors().isEmpty()) {
                coolDown = 10;
            } else if (coolDown > 0) {
                coolDown--;
            }
        }
    }

    @Override
    // حرکت زامبی با تغییر سرعت موقت را اعمال می‌کند
    public void applyMovement(Zombie zombie) {
        if (zombie.getSpeed() == null) return;

        double typeFactor = 1.0;
        switch (zombie.getType()) {
            case ZombieType.ALLSTAR -> {
                if (!zombie.isHasEatenPlant()) typeFactor = 4.0;
            }
            case ZombieType.NEWS_PAPER -> {
                if ((zombie.getArmors() == null || zombie.getArmors().isEmpty()) && coolDown <= 0) typeFactor = 3.0;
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
