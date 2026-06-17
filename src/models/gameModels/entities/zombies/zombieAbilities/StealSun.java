package models.gameModels.entities.zombies.zombieAbilities;

import models.GeneralApp;
import models.gameModels.CurrentGameData;
import models.gameModels.entities.zombies.Zombie;

public abstract class StealSun implements ZombieAbility{

    protected Zombie stealer;//final
    protected int sunCount;//final

    protected void stealSun(){}

    public abstract void returnSuns();

    protected void increaseSunCount(int increasingAmount){
        sunCount += increasingAmount;
    }

    @Override
    public abstract void update();

}
