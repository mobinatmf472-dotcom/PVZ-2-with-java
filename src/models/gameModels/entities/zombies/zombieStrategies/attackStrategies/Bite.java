package models.gameModels.entities.zombies.zombieStrategies.attackStrategies;

import models.gameModels.entities.CombatLivings;
import models.gameModels.entities.plants.Plant;
import models.gameModels.entities.zombies.Zombie;

public class Bite implements AttackStrategy {
    private int coolDown;
    private int damagePerBite;
    private int tickCounter = 0;

    public Bite(int coolDown, int damagePerBite) {
        this.coolDown = coolDown;
        this.damagePerBite = damagePerBite;
    }

    @Override
    public void attack(CombatLivings target) {

        if (target == null || target.getHp() <= 0) {
            tickCounter = 0;
            return;
        }

        tickCounter++;

        if (tickCounter >= coolDown) {

            // اگر هدف زامبی باشد (مثل زمانی که زامبی هیپنوتیزم شده است)
            if (target instanceof Zombie) {
                ((Zombie) target).takeDamage(damagePerBite);
            }
            // اگر هدف گیاه باشد
            else if (target instanceof Plant) {
                Plant plant = (Plant) target;
                plant.takeDamage(damagePerBite); // respects plant armor + hit state; death handled by Plant.update()
                models.gameModels.CurrentGameData.postMessage("A zombie bit "
                        + plant.getPlantType().getPlantName()
                        + " at (" + plant.getColumn() + ", " + plant.getRow() + ")! (-" + damagePerBite + " HP)");
            }

            tickCounter = 0;
        }
    }

    public int getCoolDown() { return coolDown; }
    public void setCoolDown(int coolDown) { this.coolDown = coolDown; }

    public int getDamagePerBite() { return damagePerBite; }
    public void setDamagePerBite(int damagePerBite) { this.damagePerBite = damagePerBite; }
}