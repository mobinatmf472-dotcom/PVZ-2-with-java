package com.workshop.models.gameModels.effects;

import com.workshop.models.gameModels.entities.CombatLivings;
import com.workshop.models.gameModels.entities.zombies.Zombie;

public class ZombieFrozen extends Effect {

    public static final int DEFAULT_DURATION_TICKS = 40;

    private final int durationTicks;
    private int elapsedTicks = 0;

    private float originalSpeedX;
    private boolean isApplied = false;

    public ZombieFrozen() {
        this(DEFAULT_DURATION_TICKS);
    }

    public ZombieFrozen(int durationTicks) {
        this.durationTicks = durationTicks;
    }

    public void expireNow() {
        this.elapsedTicks = durationTicks;
    }

    @Override
    public String getInfoLabel(int currentTick) {
        double remainingSeconds = Math.max(0, durationTicks - elapsedTicks) / 10.0;
        return "frozen: " + remainingSeconds + "s";
    }

    @Override
    // هر تیک مدت یخ‌زدگی زامبی را کم می‌کند
    public void update(CombatLivings effected) {
        if (!(effected instanceof Zombie)) return;
        Zombie zombie = (Zombie) effected;

        if (!isApplied) {
            if (zombie.getSpeed() != null) {
                originalSpeedX = zombie.getSpeed().x;
                zombie.getSpeed().x = 0;
            }
            isApplied = true;
        }

        elapsedTicks++;
        if (elapsedTicks >= durationTicks) {
            if (zombie.getSpeed() != null) {
                zombie.getSpeed().x = originalSpeedX;
            }
            com.workshop.models.gameModels.CurrentGameData.postMessage("The ice around the "
                    + zombie.getType().getZombieName() + " zombie at ("
                    + zombie.getColumn() + ", " + zombie.getRow() + ") melted; it can move again!");
            effected.removeEffect(this);
        }
    }
}
