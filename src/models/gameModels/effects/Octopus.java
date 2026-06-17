package models.gameModels.effects;

import models.Game;
import models.gameModels.CurrentGameData;
import models.gameModels.entities.plants.Plant;

public class Octopus implements Effect{
    private final int gotOctopused;

    public Octopus(int gotOctopused) {
        this.gotOctopused = gotOctopused;
    }

    @Override
    public void update(Plant effected) {
         if (CurrentGameData.getCurrentGameData().getElapsedTick() >= 50)
             effected.getEffects().remove(this);
    }
}
