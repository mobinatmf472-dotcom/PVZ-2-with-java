package com.workshop.models.gameModels.entities.zombies.zombieAbilities;

import com.workshop.models.gameModels.entities.zombies.Zombie;

public abstract class StealSun implements ZombieAbility {

    protected Zombie stealer;
    protected int sunCount;

    protected StealSun() {
    }

    protected StealSun(Zombie stealer) {
        this.stealer = stealer;
    }

    protected void stealSun() {
    }

    public abstract void returnSuns();

    protected void increaseSunCount(int increasingAmount) {
        sunCount += increasingAmount;
    }

    @Override
    public abstract void update(float delta);
}
