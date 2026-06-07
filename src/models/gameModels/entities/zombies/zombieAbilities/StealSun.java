package models.gameModels.entities.zombies.zombieAbilities;

import models.gameModels.entities.zombies.Zombie;

public abstract class StealSun implements ZombieAbility{

    private Zombie stealer;//final
    protected int sunCount;//final

    protected void stealSun(){}

    public abstract void returnSuns();

    private void increaseSunCount(){}

    @Override
    public abstract void update();

}
