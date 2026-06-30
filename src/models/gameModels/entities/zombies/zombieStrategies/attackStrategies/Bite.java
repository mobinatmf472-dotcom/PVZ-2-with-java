package models.gameModels.entities.zombies.zombieStrategies.attackStrategies;

import models.gameModels.entities.plants.Plant;
import models.gameModels.entities.zombies.Zombie;

public class Bite implements AttackStrategy {
    private int coolDown;
    private int damagePerBite;
    private int tickCounter = 0;

    public Bite( int coolDown, int damagePerBite) {
        this.coolDown = coolDown;
        this.damagePerBite = damagePerBite;
    }

    @Override
    public void attack(Plant target) {

        if (target == null || target.getHp() <= 0) {
            tickCounter = 0;
            return;
        }

        tickCounter++;

        if (tickCounter >= coolDown) {
            target.decreaseHP(damagePerBite);
            nullPlant(target);
            tickCounter = 0;
        }
    }

    public int getCoolDown() { return coolDown; }
    public void setCoolDown(int coolDown) { this.coolDown = coolDown; }

    public int getDamagePerBite() { return damagePerBite; }
    public void setDamagePerBite(int damagePerBite) { this.damagePerBite = damagePerBite; }
}