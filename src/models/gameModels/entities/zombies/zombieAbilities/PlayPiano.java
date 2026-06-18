package models.gameModels.entities.zombies.zombieAbilities;

import models.gameModels.CurrentGameData;
import models.gameModels.entities.Entity;
import models.gameModels.entities.zombies.Zombie;
import models.gameModels.entities.zombies.zombieStrategies.MovementStrategies.MovingServices;

import java.util.Currency;

public class PlayPiano implements ZombieAbility{
    private int coolDown;//final
    //خودش هم عوض میشه؟

    private void changeRowsOfZombies(){
        for (int i = 0; i < CurrentGameData.getCurrentGameData().getCurrentLivingThings().size(); i++) {
            Entity x = CurrentGameData.getCurrentGameData().getCurrentLivingThings().get(i);

            if (x instanceof Zombie) {
                MovingServices.normalLaneChanging((Zombie) x);
            }
        }
    }

    @Override
    public void update() {

    }
}
