package com.workshop.models.gameModels.effects;

import com.workshop.models.gameModels.CurrentGameData;
import com.workshop.models.gameModels.entities.CombatLivings;
import com.workshop.models.gameModels.entities.zombies.Zombie;

public class Chilled extends Effect {

    public static final float DEFAULT_DURATION_SECONDS = 5f; // was DEFAULT_DURATION_TICKS = 50

    private final float gotChilledSeconds; // was gotChilled
    private final float durationSeconds; // was durationTicks

    private float originalSpeedX;
    private boolean isApplied = false;
    private boolean forceExpire = false;

    public Chilled(float gotChilledSeconds) {
        this(gotChilledSeconds, DEFAULT_DURATION_SECONDS);
    }

    public Chilled(float gotChilledSeconds, float durationSeconds) {
        this.gotChilledSeconds = gotChilledSeconds;
        this.durationSeconds = durationSeconds;
    }

    public void expireNow() {
        this.forceExpire = true;
    }

    @Override
    public String getInfoLabel(float currentTimeSeconds) {
        double remainingSeconds = Math.max(0, durationSeconds - (currentTimeSeconds - gotChilledSeconds));
        return "chilled: " + remainingSeconds + "s";
    }

    @Override
    public void update(CombatLivings effected, float delta) {
        if (effected instanceof Zombie) {
            Zombie zombie = (Zombie) effected;

            if (!isApplied) {
                if (zombie.getSpeed() != null) {
                    originalSpeedX = zombie.getSpeed().x;
                    zombie.getSpeed().x = originalSpeedX / 2f;
                }
                isApplied = true;
            }

            if (forceExpire || CurrentGameData.getCurrentGameData().getElapsedTime() - gotChilledSeconds >= durationSeconds) {
                if (zombie.getSpeed() != null) {
                    zombie.getSpeed().x = originalSpeedX;
                }
                effected.removeEffect(this);
            }
        }
    }
}
