package models.gameModels.entities.zombies.zombieAbilities;

import models.gameModels.entities.zombies.Zombie;

public abstract class StealSun implements ZombieAbility {

    protected Zombie stealer;
    protected int sunCount;

    protected StealSun() {
    }

    /** کانستراکتور اصلی: زامبیِ صاحب ability موقع ساخت پاس داده می‌شود */
    protected StealSun(Zombie stealer) {
        this.stealer = stealer;
    }

    protected void stealSun() {
    }

    /** موقع مرگ زامبی صدا زده می‌شود تا خورشیدهای دزدیده‌شده برگردند */
    public abstract void returnSuns();

    protected void increaseSunCount(int increasingAmount) {
        sunCount += increasingAmount;
    }

    @Override
    public abstract void update();
}
