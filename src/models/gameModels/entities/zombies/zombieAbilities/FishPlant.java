package models.gameModels.entities.zombies.zombieAbilities;

import models.gameModels.entities.plants.Plant;
import models.gameModels.entities.zombies.Zombie;

public class FishPlant implements ZombieAbility{
    private int coolDown;//final
    private Zombie self;//final

    private void fishPlant(){}
    private Plant chooseTarget(){return null;}

    @Override
    public void update() {

    }
}
