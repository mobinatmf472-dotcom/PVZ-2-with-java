package com.workshop.models.gameModels.effects;

import com.workshop.models.gameModels.CurrentGameData;
import com.workshop.models.gameModels.entities.CombatLivings;
import com.workshop.models.gameModels.entities.zombies.Zombie;

public class Poisoned extends Effect {

    private final float gotPoisonedSeconds; // was gotPoisonedTick
    private final float durationSeconds = 6f; // was durationTicks=60
    private final int damageAmount;
    private final float damageIntervalSeconds = 1f; // was damageIntervalTicks=10

    private float lastDamageSeconds; // was lastDamageTick

    public Poisoned(float gotPoisonedSeconds, int damageAmount) {
        this.gotPoisonedSeconds = gotPoisonedSeconds;
        this.damageAmount = damageAmount;
        this.lastDamageSeconds = gotPoisonedSeconds;
    }

    @Override
    public String getInfoLabel(float currentTimeSeconds) {
        double remainingSeconds = Math.max(0, durationSeconds - (currentTimeSeconds - gotPoisonedSeconds));
        return "poisoned: " + remainingSeconds + "s";
    }

    @Override
    public void update(CombatLivings effected, float delta) {
        if (effected instanceof Zombie) {
            Zombie zombie = (Zombie) effected;
            float currentTimeSeconds = CurrentGameData.getCurrentGameData().getElapsedTime();

            if (currentTimeSeconds - lastDamageSeconds >= damageIntervalSeconds) {
                zombie.takeDamage(damageAmount);
                lastDamageSeconds = currentTimeSeconds;
            }

            if (currentTimeSeconds - gotPoisonedSeconds >= durationSeconds) {
                effected.removeEffect(this);
            }
        }
    }
}
