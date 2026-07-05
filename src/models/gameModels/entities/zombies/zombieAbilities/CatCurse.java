package models.gameModels.entities.zombies.zombieAbilities;

import controllers.GameServices;
import models.gameModels.CurrentGameData;
import models.gameModels.entities.plants.Plant;
import models.gameModels.entities.zombies.Zombie;
import models.gameModels.entities.zombies.zombieAbilities.ZombieAbility;

public class CatCurse implements ZombieAbility {
    private int lastTickOfDoingIt;
    private int coolDown;
    private Zombie self;
    private Plant target;

    private void catCurse () {
        if (CurrentGameData.getCurrentGameData().getElapsedTick() - lastTickOfDoingIt >= 50) {
            chooseTarget();
            lastTickOfDoingIt = CurrentGameData.getCurrentGameData().getElapsedTick();
            target.getEffects().add(new models.gameModels.effects.CatCurse(self));
        }

        if (GameServices.ZombieReachsAPlant(self, target)) {
            target.getEffects().add(new models.gameModels.effects.CatCurse(self));
        }
    }

    private void chooseTarget(){
        int index = (int) (Math.random() * 100) % CurrentGameData.getCurrentGameData().getPlants().size();

        target = CurrentGameData.getCurrentGameData().getPlants().get(index);
    }

    @Override
    public void update() {

    }
}
