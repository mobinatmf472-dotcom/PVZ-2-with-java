package com.workshop.models.gameModels.effects;

import com.workshop.models.gameModels.entities.CombatLivings;
import com.workshop.models.gameModels.entities.zombies.Zombie;

public class ZombieFrozen extends Effect {

    public static final float DEFAULT_DURATION_SECONDS = 8f; // was DEFAULT_DURATION_TICKS = 40

    private final float durationSeconds; // was durationTicks
    private float elapsedSeconds = 0f; // was elapsedTicks

    private float originalSpeedX;
    private boolean isApplied = false;

    public ZombieFrozen() {
        this(DEFAULT_DURATION_SECONDS);
    }

    public ZombieFrozen(float durationSeconds) {
        this.durationSeconds = durationSeconds;
    }

    public void expireNow() {
        this.elapsedSeconds = durationSeconds;
    }

    @Override
    public String getInfoLabel(float currentTimeSeconds) {
        double remainingSeconds = Math.max(0, durationSeconds - elapsedSeconds);
        return "frozen: " + remainingSeconds + "s";
    }

    @Override
    // هر فریم مدت یخ‌زدگی زامبی را بر اساس delta کم می‌کند
    public void update(CombatLivings effected, float delta) {
        if (!(effected instanceof Zombie)) return;
        Zombie zombie = (Zombie) effected;

        if (!isApplied) {
            if (zombie.getSpeed() != null) {
                originalSpeedX = zombie.getSpeed().x;
                zombie.getSpeed().x = 0;
            }
            isApplied = true;
        }

        elapsedSeconds += delta;
        if (elapsedSeconds >= durationSeconds) {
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
