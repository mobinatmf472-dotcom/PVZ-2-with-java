package com.workshop.models.gameModels.effects;

import com.workshop.models.gameModels.CurrentGameData;
import com.workshop.models.gameModels.entities.CombatLivings;
import com.workshop.models.gameModels.entities.zombies.Zombie;

public class Chilled extends Effect {

    public static final int DEFAULT_DURATION_TICKS = 50;

    private final int gotChilled;
    private final int durationTicks;

    private float originalSpeedX;
    private boolean isApplied = false;
    private boolean forceExpire = false;

    public Chilled(int gotChilled) {
        this(gotChilled, DEFAULT_DURATION_TICKS);
    }

    public Chilled(int gotChilled, int durationTicks) {
        this.gotChilled = gotChilled;
        this.durationTicks = durationTicks;
    }

    public void expireNow() {
        this.forceExpire = true;
    }

    @Override
    public String getInfoLabel(int currentTick) {
        double remainingSeconds = Math.max(0, durationTicks - (currentTick - gotChilled)) / 10.0;
        return "chilled: " + remainingSeconds + "s";
    }

    @Override
    public void update(CombatLivings effected) {
        if (effected instanceof Zombie) {
            Zombie zombie = (Zombie) effected;

            if (!isApplied) {
                if (zombie.getSpeed() != null) {
                    originalSpeedX = zombie.getSpeed().x;
                    zombie.getSpeed().x = originalSpeedX / 2f;
                }
                isApplied = true;
            }

            if (forceExpire || CurrentGameData.getCurrentGameData().getElapsedTick() - gotChilled >= durationTicks) {
                if (zombie.getSpeed() != null) {
                    zombie.getSpeed().x = originalSpeedX;
                }
                effected.removeEffect(this);
            }
        }
    }
}
