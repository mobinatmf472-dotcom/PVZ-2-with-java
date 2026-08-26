package com.workshop.models.gameModels.entities.zombies.zombieStrategies.attackStrategies;

import com.workshop.models.gameModels.entities.CombatLivings;
import com.workshop.models.gameModels.entities.plants.Plant;
import com.workshop.models.gameModels.entities.zombies.Zombie;

public class Bite implements AttackStrategy {
    private float cooldownSeconds;
    private int damagePerBite;
    private float elapsedSeconds = 0f;

    // coolDown arrives in legacy ticks at the call sites; stored as seconds
    public Bite(int coolDown, int damagePerBite) {
        this.cooldownSeconds = coolDown / 10f;
        this.damagePerBite = damagePerBite;
    }

    @Override
    // حمله‌ی گازگرفتن زامبی به گیاه را اجرا می‌کند (کولداون بر اساس ثانیه و delta)
    public void attack(CombatLivings target, float deltaSeconds) {

        if (target == null || target.getHp() <= 0) {
            elapsedSeconds = 0f;
            return;
        }

        elapsedSeconds += deltaSeconds;

        if (elapsedSeconds >= cooldownSeconds) {

            if (target instanceof Zombie) {
                ((Zombie) target).takeDamage(damagePerBite);
            }
            else if (target instanceof Plant) {
                Plant plant = (Plant) target;
                plant.takeDamage(damagePerBite);
                com.workshop.models.gameModels.CurrentGameData.postMessage("A zombie bit "
                        + plant.getPlantType().getPlantName()
                        + " at (" + plant.getColumn() + ", " + plant.getRow() + ")! (-" + damagePerBite + " HP)");
                com.workshop.models.gameModels.entities.plants.actions.PlantAction action = plant.getNormalAction();
                if (action != null) {
                    action.onBitten(plant, findAttacker(plant));
                }
            }

            elapsedSeconds = 0f;
        }
    }

    private Zombie findAttacker(Plant plant) {
        if (plant.getTile() == null) return null;
        for (Zombie zombie : plant.getTile().getZombies()) {
            if (zombie.isHypnotized() || zombie.isDeadOrDying()) continue;
            if (zombie.getTarget() == plant) return zombie;
        }
        return null;
    }

    public float getCooldownSeconds() { return cooldownSeconds; }
    public void setCooldownSeconds(float cooldownSeconds) { this.cooldownSeconds = cooldownSeconds; }

    public int getDamagePerBite() { return damagePerBite; }
    public void setDamagePerBite(int damagePerBite) { this.damagePerBite = damagePerBite; }
}
