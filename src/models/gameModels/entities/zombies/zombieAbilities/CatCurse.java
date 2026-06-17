package models.gameModels.entities.zombies.zombieAbilities;

import controllers.GameServices;
import models.gameModels.CurrentGameData;
import models.gameModels.entities.plants.Plant;
import models.gameModels.entities.zombies.Zombie;
import models.gameModels.entities.zombies.zombieAbilities.ZombieAbility;

public class CatCurse implements ZombieAbility {
    private int lastTickOfDoingIt;
    private Zombie self;
    private Plant target;
    //has problem

    private void catCurse () {
        if (CurrentGameData.getCurrentGameData().getElapsedTick() - lastTickOfDoingIt >= 50) {
            target.getEffects().add(new models.gameModels.effects.CatCurse(self));
            //bool to tell that stunned???
        }

        if (GameServices.isColiding(self, target)) {
            target.getEffects().add(new models.gameModels.effects.CatCurse(self));
            //bool to tell that stunned
        }
    }

    private void chooseTarget(){


    }

    @Override
    public void update() {

    }
}