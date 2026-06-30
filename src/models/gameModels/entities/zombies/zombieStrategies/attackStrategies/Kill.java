package models.gameModels.entities.zombies.zombieStrategies.attackStrategies;

import models.gameModels.entities.plants.Plant;
import models.gameModels.entities.zombies.Zombie;

public class Kill implements AttackStrategy {
    private int animationTicks;
    private int tickCounter = 0;

    public Kill( int animationTicks) {
        this.animationTicks = animationTicks;
    }

    @Override
    public void attack(Plant target) {
        if (target == null || target.getHp() <= 0) {
            tickCounter = 0;
            return;
        }

        tickCounter++;
        if (tickCounter >= animationTicks) {
            target.die();
            nullPlant(target);
            tickCounter = 0;
        }
    }

    public int getAnimationTicks() { return animationTicks; }
    public void setAnimationTicks(int animationTicks) { this.animationTicks = animationTicks; }
}