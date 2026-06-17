package models.gameModels.effects;

import models.Game;
import models.gameModels.CurrentGameData;
import models.gameModels.entities.plants.Plant;

public class Chilled implements Effect {
    //not sure
    private final int gotChilled;

    public Chilled(int gotChilled) {
        this.gotChilled = gotChilled;
    }

    @Override
    public void update(Plant effected) {
        if (CurrentGameData.getCurrentGameData().getElapsedTick()-gotChilled >= 50)
            effected.getEffects().remove(this);
    }
}
