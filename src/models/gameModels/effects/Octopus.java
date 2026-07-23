package models.gameModels.effects;

import models.gameModels.CurrentGameData;
import models.gameModels.entities.CombatLivings;

public class Octopus extends Effect{
    private final int gotOctopused;

    public Octopus(int gotOctopused) {
        this.gotOctopused = gotOctopused;
    }

    @Override
    public void update(CombatLivings effected) {
         if (CurrentGameData.getCurrentGameData().getElapsedTick() - gotOctopused >= 50)
             effected.removeEffect(this);
    }
}
