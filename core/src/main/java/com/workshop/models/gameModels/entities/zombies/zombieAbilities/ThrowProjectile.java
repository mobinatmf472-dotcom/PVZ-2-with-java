package com.workshop.models.gameModels.entities.zombies.zombieAbilities;

import com.workshop.models.GeneralApp;
import com.workshop.models.gameModels.CurrentGameData;
import com.workshop.models.gameModels.entities.plants.Plant;
import com.workshop.models.gameModels.entities.projectile.ZombieProjectile;
import com.workshop.models.gameModels.entities.zombies.Zombie;
import com.workshop.models.gameModels.enums.ZombieType;
import com.workshop.models.gameModels.enums.ZombieProjectileType;

import java.util.ArrayList;

public class ThrowProjectile implements ZombieAbility {

    private static final float COOLDOWN_SECONDS = 5.0f;
    private static final int DAMAGE = 20;
    private static final int RANGE_TILES = 6;

    private final Zombie self;
    private float lastThrowSeconds = -COOLDOWN_SECONDS;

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
        // Hunter یخ پرت می‌کند؛ هر زامبی‌ی دیگری که از همین توانایی (مثلاً Wizard) استفاده کند، اختاپوس پرتاب می‌کند
        ZombieProjectileType type = isHunter() ? ZombieProjectileType.ICE : ZombieProjectileType.OCTOPUS;

        // برای سفارشی‌کردن نقطه‌ی پرتاب این پرتاب خاص، به‌جای DEFAULT_THROW_OFFSET یک Vector2 دلخواه بدهید
        ZombieProjectile projectile = new ZombieProjectile(self, DAMAGE, lobbed, type, ZombieProjectile.DEFAULT_THROW_OFFSET);

        if (lobbed && target.getPosition() != null) {
            projectile.setTargetX(target.getPosition().x);
        }
        com.workshop.models.gameModels.CurrentGameData.postMessage(String.format("zombie"+ self.getClass()+ "shot projectile"));
    }

    @Override
    public void update(float delta) {
        CurrentGameData gameData = CurrentGameData.getCurrentGameData();
        if (gameData == null || self == null) return;

        float currentSeconds = gameData.getElapsedTime();
        if (currentSeconds - lastThrowSeconds < COOLDOWN_SECONDS) return;

        ArrayList<Plant> targets = findTargets();
        if (targets.isEmpty()) return;

        for (Plant target : targets) {
            throwAt(target);
        }
        lastThrowSeconds = currentSeconds;
    }
}
