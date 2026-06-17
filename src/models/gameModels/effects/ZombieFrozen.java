package models.gameModels.effects;

import models.Game;
import models.gameModels.CurrentGameData;
import models.gameModels.entities.plants.Plant;

public class ZombieFrozen implements Effect{
    private final int gotFrozen;

    public ZombieFrozen(int gotFrozen) {
        this.gotFrozen = gotFrozen;
    }

    @Override
    public void update(Plant effected) {

        if (CurrentGameData.getCurrentGameData().getElapsedTick() >= 50)
            effected.getEffects().remove(this);
    }
}
