package com.workshop.models.gameModels.entities.zombies.zombieAbilities;

import com.workshop.models.GeneralApp;
import com.workshop.models.gameModels.CurrentGameData;
import com.workshop.models.gameModels.entities.plants.Plant;
import com.workshop.models.gameModels.entities.projectile.ZombieProjectile;
import com.workshop.models.gameModels.entities.zombies.Zombie;
import com.workshop.models.gameModels.enums.ZombieType;

import java.util.ArrayList;

public class ThrowProjectile implements ZombieAbility {

    private static final int COOLDOWN_TICKS = 50;
    private static final int DAMAGE = 20;
    private static final int RANGE_TILES = 6;

    private final Zombie self;
    private int lastThrowTick = -COOLDOWN_TICKS;

    public ThrowProjectile(Zombie self) {
        this.self = self;
    }

    private boolean isHunter() {
        return self != null && self.getType() == ZombieType.HUNTER;
    }

    // هدف‌های پرتاب گلوله‌ی زامبی را پیدا می‌کند
    private ArrayList<Plant> findTargets() {
        ArrayList<Plant> targets = new ArrayList<>();
        CurrentGameData gameData = GeneralApp.getCurrentGameData();
        if (gameData == null || gameData.getPlants() == null || self == null) return targets;

        boolean nearestOnly = isHunter();
        Plant nearest = null;

        for (Plant plant : gameData.getPlants()) {
            if (plant.getRow() != self.getRow()) continue;
            if (plant.getPosition() == null || self.getPosition() == null) continue;

            float dx = self.getPosition().x - plant.getPosition().x;
            if (dx < 0 || dx > RANGE_TILES * 100) continue;

            if (nearestOnly) {
                if (nearest == null || plant.getPosition().x > nearest.getPosition().x) {
                    nearest = plant;
                }
            } else {
                targets.add(plant);
            }
        }

        if (nearestOnly && nearest != null) targets.add(nearest);
        return targets;
    }

    private void throwAt(Plant target) {
        boolean lobbed = !isHunter();

        ZombieProjectile projectile = new ZombieProjectile(self, DAMAGE, lobbed);

        if (lobbed && target.getPosition() != null) {
            projectile.setTargetX(target.getPosition().x);
        }
        com.workshop.models.gameModels.CurrentGameData.postMessage(String.format("zombie"+ self.getClass()+ "shot projectile"));
    }

    @Override
    public void update() {
        CurrentGameData gameData = CurrentGameData.getCurrentGameData();
        if (gameData == null || self == null) return;

        int currentTick = gameData.getElapsedTick();
        if (currentTick - lastThrowTick < COOLDOWN_TICKS) return;

        ArrayList<Plant> targets = findTargets();
        if (targets.isEmpty()) return;

        for (Plant target : targets) {
            throwAt(target);
        }
        lastThrowTick = currentTick;
    }
}
