package com.workshop.models.gameModels.entities.zombies.zombieStrategies.attackStrategies;

import com.workshop.models.gameModels.entities.CombatLivings;
import com.workshop.models.gameModels.entities.plants.Plant;
import com.workshop.models.gameModels.entities.zombies.Zombie;

public class Kill implements AttackStrategy {
    private float animationSeconds;
    private float elapsedSeconds = 0f;

    // animationTicks arrives in legacy ticks at the call sites; stored as seconds
    public Kill(int animationTicks) {
        this.animationSeconds = animationTicks / 10f;
    }

    @Override
    // حمله‌ای که گیاه را فوری نابود می‌کند اجرا می‌کند (کولداون بر اساس ثانیه و delta)
    public void attack(CombatLivings target, float deltaSeconds) {
        if (target == null || target.getHp() <= 0) {
            elapsedSeconds = 0f;
            return;
        }

        elapsedSeconds += deltaSeconds;

        if (elapsedSeconds >= animationSeconds) {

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

            elapsedSeconds = 0f;
        }
    }

    public float getAnimationSeconds() { return animationSeconds; }
    public void setAnimationSeconds(float animationSeconds) { this.animationSeconds = animationSeconds; }
}
