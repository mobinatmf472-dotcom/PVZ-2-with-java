package com.workshop.models.gameModels.entities.plants.foodEffects;

import com.workshop.models.gameModels.entities.plants.Plant;
import com.workshop.models.gameModels.entities.plants.actions.ShootAction;
import com.workshop.models.gameModels.entities.projectile.PlantProjectile;
import com.workshop.models.gameModels.entities.tiles.Tile;
import com.workshop.models.gameModels.entities.zombies.Zombie;
import com.workshop.models.gameModels.enums.PlantProjectileType;
import com.workshop.models.gameModels.enums.ZombieState;
import com.workshop.services.TiledService;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import com.badlogic.gdx.math.Vector2;

public class ArtilleryFoodEffect implements PlantFoodEffect {
    private int targetsCount;
    private PlantProjectileType projectileType;
    private int damage;
    private float delaySeconds;
    private float currentSeconds = 0;
    private boolean finished = false;

    public ArtilleryFoodEffect(int targetsCount, PlantProjectileType projectileType, int damage, float delaySeconds) {
        this.targetsCount = targetsCount;
        this.projectileType = projectileType;
        this.damage = damage;
        this.delaySeconds = delaySeconds;
    }

    @Override
    public void update(Plant plant, float delta) {
        if (finished) return;
        currentSeconds += delta;
        if (currentSeconds >= delaySeconds) {
            executeEffect(plant);
            finished = true;
        }
    }

    @Override
    public void executeEffect(Plant plant) {
        List<Zombie> validTargets = getValidEnemies();
        Collections.shuffle(validTargets);
        int targetsToHit = Math.min(targetsCount, validTargets.size());
        Tile startTile = plant.getTile();

        for (int index = 0; index < targetsToHit; index++) {
            Zombie target = validTargets.get(index);
            Vector2 homingSpeed = calculateHomingSpeed(startTile, target);
            // طبق درخواست کاربر: همان الگوی ShootAction — دقیقاً همان عددهایی که توی شوت عادی هم هستند
            Vector2 mouthOffset = ShootAction.getMouthOffsetForPlant(plant.getPlantType());
            PlantProjectile newProjectile = new PlantProjectile(startTile, projectileType, damage, homingSpeed, mouthOffset);
        }
    }

    private Vector2 calculateHomingSpeed(Tile startTile, Zombie target) {
        float dx = 0, dy = 0;
        if (target.getTile() != null && target.getTile().getPosition() != null && startTile.getPosition() != null) {
            dx = target.getTile().getPosition().x - startTile.getPosition().x;
            dy = target.getTile().getPosition().y - startTile.getPosition().y;
        }
        float distance = (float) Math.sqrt(dx * dx + dy * dy);
        float baseSpeed = 12f;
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
        this.finished = false;
    }

    @Override
    public boolean isFinished() { return finished; }
}
