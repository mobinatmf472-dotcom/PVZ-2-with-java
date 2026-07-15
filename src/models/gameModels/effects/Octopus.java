package models.gameModels.effects;

import models.Game;
import models.gameModels.CurrentGameData;
import models.gameModels.entities.CombatLivings;
import models.gameModels.entities.Entity;
import models.gameModels.entities.plants.Plant;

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
