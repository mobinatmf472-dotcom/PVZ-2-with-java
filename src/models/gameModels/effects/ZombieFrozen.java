package models.gameModels.effects;

import models.Game;
import models.gameModels.CurrentGameData;
import models.gameModels.entities.CombatLivings;
import models.gameModels.entities.plants.Plant;

public class ZombieFrozen implements Effect{
    private final int gotFrozen;

    public ZombieFrozen(int gotFrozen) {
        this.gotFrozen = gotFrozen;
    }

    @Override
    public void update(CombatLivings effected) {

        if (CurrentGameData.getCurrentGameData().getElapsedTick() >= 50)
            effected.removeEffect(this);
    }
}
