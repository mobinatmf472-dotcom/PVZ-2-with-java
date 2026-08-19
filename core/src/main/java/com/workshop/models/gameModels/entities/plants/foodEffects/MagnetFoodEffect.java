package com.workshop.models.gameModels.entities.plants.foodEffects;

import com.workshop.models.gameModels.entities.plants.Plant;
import com.workshop.models.gameModels.entities.plants.actions.ShootAction;
import com.workshop.models.gameModels.entities.projectile.PlantProjectile;
import com.workshop.models.gameModels.entities.tiles.Tile;
import com.workshop.models.gameModels.entities.zombies.Zombie;
import com.workshop.models.gameModels.enums.ArmorType;
import com.workshop.models.gameModels.enums.PlantProjectileType;
import com.workshop.models.gameModels.enums.ZombieState;
import com.workshop.services.TiledService;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import com.badlogic.gdx.math.Vector2;

public class MagnetFoodEffect implements PlantFoodEffect {
    private int damagePerMetal;
    private float animationDurationSeconds;
    private float currentSeconds = 0;
    private boolean effectApplied = false;
    private boolean finished = false;

    public MagnetFoodEffect(int damagePerMetal, float animationDurationSeconds) {
        this.damagePerMetal = damagePerMetal;
        this.animationDurationSeconds = animationDurationSeconds;
    }

    @Override
    public void update(Plant plant, float delta) {
        if (finished) return;
        if (!effectApplied) {
            executeEffect(plant);
            effectApplied = true;
        }
        currentSeconds += delta;
        if (currentSeconds >= animationDurationSeconds) finished = true;
    }

    @Override
    // افکت غذای گیاهی مگنت را اجرا می‌کند
    public void executeEffect(Plant plant) {
        List<Zombie> allZombies = getValidEnemies();
        int metalObjectsCollected = 0;

        for (Zombie zombie : allZombies) {
            java.util.List<ArmorType> armors = zombie.getArmors();
            if (armors == null) continue;
            for (int index = armors.size() - 1; index >= 0; index--) {
                if (armors.get(index).isMetallic()) {
                    armors.remove(index);
                    metalObjectsCollected++;
                }
            }
        }

        if (metalObjectsCollected > 0) {
            List<Zombie> targets = getValidEnemies();
            Collections.shuffle(targets);
            Tile startTile = plant.getTile();

            for (int index = 0; index < metalObjectsCollected; index++) {
                if (targets.isEmpty()) break;
                Zombie target = targets.get(index % targets.size());
                Vector2 homingSpeed = calculateHomingSpeed(startTile, target);
                // طبق درخواست کاربر: همان الگوی ShootAction — دقیقاً همان عددهایی که توی شوت عادی هم هستند
                Vector2 mouthOffset = ShootAction.getMouthOffsetForPlant(plant.getPlantType());

                PlantProjectile projectile = new PlantProjectile(startTile, PlantProjectileType.CABBAGE, damagePerMetal,
                        homingSpeed, mouthOffset);
            }
        }
    }

    private Vector2 calculateHomingSpeed(Tile startTile, Zombie target) {
        float dx = 0, dy = 0;
        if (target.getTile() != null && target.getTile().getPosition() != null && startTile.getPosition() != null) {
            dx = target.getTile().getPosition().x - startTile.getPosition().x;
            dy = target.getTile().getPosition().y - startTile.getPosition().y;
        }
        float distance = (float) Math.sqrt(dx * dx + dy * dy);
        float baseSpeed = 15f;
        if (distance > 0) return new Vector2((dx / distance) * baseSpeed, (dy / distance) * baseSpeed);
        return new Vector2(baseSpeed, 0f);
    }

    private List<Zombie> getValidEnemies() {
        List<Zombie> enemies = new ArrayList<>();
        for (Tile tile : TiledService.getInstance().getAllTiles()) {
            for (Zombie zombie : tile.getZombies()) {
                if (!zombie.isDeadOrDying() && !zombie.isHypnotized()) {
                    enemies.add(zombie);
                }
            }
        }
        return enemies;
    }

    @Override
    public void reset() {
        this.currentSeconds = 0;
        this.effectApplied = false;
        this.finished = false;
    }

    @Override
    public boolean isFinished() { return finished; }
}
