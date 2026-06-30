package models.gameModels.effects;

import models.Game;
import models.gameModels.CurrentGameData;
import models.gameModels.entities.CombatLivings;
import models.gameModels.entities.plants.Plant;

public class Hypnotized implements Effect{
    //not sure
    private final int gotHipnotized;

    public Hypnotized(int gotHypnotized) {
        this.gotHipnotized = gotHypnotized;
    }

    @Override
    public void update(CombatLivings effected) {
        if (CurrentGameData.getCurrentGameData().getElapsedTick() >= 50)
            effected.removeEffect(this);
    }
}
