package models.gameModels.effects;

import models.Game;
import models.gameModels.CurrentGameData;
import models.gameModels.entities.CombatLivings;
import models.gameModels.entities.plants.Plant;

public class Chilled implements Effect {
    //not sure
    private final int gotChilled;

    public Chilled(int gotChilled) {
        this.gotChilled = gotChilled;
    }

    @Override
    public void update(CombatLivings effected) {
        if (CurrentGameData.getCurrentGameData().getElapsedTick()-gotChilled >= 50)
            effected.removeEffect(this);
    }
}
