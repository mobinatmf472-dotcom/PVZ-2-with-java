package models.gameModels.entities.zombies.zombieStrategies.attackStrategies;

import models.gameModels.entities.CombatLivings;
import models.gameModels.entities.plants.Plant;
import models.gameModels.entities.zombies.Zombie;

public class Kill implements AttackStrategy {
    private int animationTicks;
    private int tickCounter = 0;

    public Kill(int animationTicks) {
        this.animationTicks = animationTicks;
    }

    @Override
    public void attack(CombatLivings target) {
        if (target == null || target.getHp() <= 0) {
            tickCounter = 0;
            return;
        }

        tickCounter++;

        if (tickCounter >= animationTicks) {

            // اگر هدف زامبی باشد
            if (target instanceof Zombie) {
                ((Zombie) target).takeDamage(target.getHp()); // با اندازه کل جانش به او دمیج می‌زنیم
            }
            // اگر هدف گیاه باشد
            else if (target instanceof Plant) {
                Plant plant = (Plant) target;
                models.gameModels.CurrentGameData.postMessage("A zombie killed "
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