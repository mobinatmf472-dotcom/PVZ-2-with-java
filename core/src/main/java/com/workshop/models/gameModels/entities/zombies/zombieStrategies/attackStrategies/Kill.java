package com.workshop.models.gameModels.entities.zombies.zombieStrategies.attackStrategies;

import com.workshop.models.gameModels.entities.CombatLivings;
import com.workshop.models.gameModels.entities.plants.Plant;
import com.workshop.models.gameModels.entities.zombies.Zombie;

public class Kill implements AttackStrategy {
    private int animationTicks;
    private int tickCounter = 0;

    public Kill(int animationTicks) {
        this.animationTicks = animationTicks;
    }

    @Override
    // حمله‌ای که گیاه را فوری نابود می‌کند اجرا می‌کند
    public void attack(CombatLivings target) {
        if (target == null || target.getHp() <= 0) {
            tickCounter = 0;
            return;
        }

        tickCounter++;

        if (tickCounter >= animationTicks) {

            if (target instanceof Zombie) {
                ((Zombie) target).takeDamage(target.getHp());
            }
            else if (target instanceof Plant) {
                Plant plant = (Plant) target;
                com.workshop.models.gameModels.CurrentGameData.postMessage("A zombie killed "
                        + plant.getPlantType().getPlantName()
                        + " at (" + plant.getColumn() + ", " + plant.getRow() + ")!");
                plant.die();
            }

            tickCounter = 0;
        }
    }

    public int getAnimationTicks() { return animationTicks; }
    public void setAnimationTicks(int animationTicks) { this.animationTicks = animationTicks; }
}
