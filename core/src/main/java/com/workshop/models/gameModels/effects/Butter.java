package models.gameModels.effects;

import models.gameModels.CurrentGameData;
import models.gameModels.entities.CombatLivings;
import models.gameModels.entities.zombies.Zombie;

public class Butter extends Effect {

    private final int gotButteredTick;
    private static final int DURATION_TICKS=20;

    private float originalSpeedX;
    private boolean isApplied = false;

    public Butter(int gotButteredTick) {
        this.gotButteredTick = gotButteredTick;
    }

    @Override
    public String getInfoLabel(int currentTick) {
        double remainingSeconds = Math.max(0, DURATION_TICKS - (currentTick - gotButteredTick)) / 10.0;
        return "butter: " + remainingSeconds + "s";
    }

    @Override
    public void update(CombatLivings effected) {
        if (effected instanceof Zombie) {
            Zombie zombie = (Zombie) effected;

            if (!isApplied) {
                if (zombie.getSpeed() != null) {
                    this.originalSpeedX = zombie.getSpeed().x;
                    zombie.getSpeed().x = 0;
                }
                isApplied = true;
            }

            if (CurrentGameData.getCurrentGameData().getElapsedTick() - gotButteredTick >= DURATION_TICKS) {
                if (zombie.getSpeed() != null) {
                    zombie.getSpeed().x = originalSpeedX;
                }
                effected.removeEffect(this);
            }
        }
    }
}
