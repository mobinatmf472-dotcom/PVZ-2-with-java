package com.workshop.models.gameModels.effects;

import com.workshop.models.gameModels.CurrentGameData;
import com.workshop.models.gameModels.entities.CombatLivings;
import com.workshop.models.gameModels.entities.zombies.Zombie;

public class Butter extends Effect {

    private final float gotButteredSeconds; // was gotButteredTick
    private static final float DURATION_SECONDS = 10f; // was DURATION_TICKS = 20

    private float originalSpeedX;
    private boolean isApplied = false;

    public Butter(float gotButteredSeconds) {
        this.gotButteredSeconds = gotButteredSeconds;
    }

    @Override
    public String getInfoLabel(float currentTimeSeconds) {
        double remainingSeconds = Math.max(0, DURATION_SECONDS - (currentTimeSeconds - gotButteredSeconds));
        return "butter: " + remainingSeconds + "s";
    }

    @Override
    public void update(CombatLivings effected, float delta) {
        if (effected instanceof Zombie) {
            Zombie zombie = (Zombie) effected;

            if (!isApplied) {
                if (zombie.getSpeed() != null) {
                    this.originalSpeedX = zombie.getSpeed().x;
                    zombie.getSpeed().x = 0;
                }
                isApplied = true;
            }

            if (CurrentGameData.getCurrentGameData().getElapsedTime() - gotButteredSeconds >= DURATION_SECONDS) {
                if (zombie.getSpeed() != null) {
                    zombie.getSpeed().x = originalSpeedX;
                }
                effected.removeEffect(this);
            }
        }
    }
}
