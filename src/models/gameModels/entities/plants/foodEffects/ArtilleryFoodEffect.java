package models.gameModels.entities.plants.foodEffects;

import models.gameModels.Vec2;
import models.gameModels.entities.plants.Plant;
import models.gameModels.entities.projectile.PlantProjectile;
import models.gameModels.entities.tiles.Tile;
import models.gameModels.entities.zombies.Zombie;
import models.gameModels.enums.PlantProjectileType;
import models.gameModels.enums.ZombieState;
import services.TiledService;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class ArtilleryFoodEffect implements PlantFoodEffect {
    private int targetsCount;
    private PlantProjectileType projectileType;
    private int damage;
    private int delayInTicks;
    private int currentTick = 0;
    private boolean finished = false;

    public ArtilleryFoodEffect(int targetsCount, PlantProjectileType projectileType, int damage, int delayInTicks) {
        this.targetsCount = targetsCount;
        this.projectileType = projectileType;
        this.damage = damage;
        this.delayInTicks = delayInTicks;
    }

    @Override
    public String update(Plant plant) {
        if (finished) return "";
        currentTick++;
        if (currentTick >= delayInTicks) {
            executeEffect(plant);
            finished = true;
        }
        return "";
    }

    @Override
    public void executeEffect(Plant plant) {
        List<Zombie> validTargets = getValidEnemies();
        Collections.shuffle(validTargets);
        int targetsToHit = Math.min(targetsCount, validTargets.size());
        Tile startTile = plant.getTile();

        for (int i = 0; i < targetsToHit; i++) {
            Zombie target = validTargets.get(i);
            Vec2 homingSpeed = calculateHomingSpeed(startTile, target);
            PlantProjectile newProjectile = new PlantProjectile(startTile, projectileType, damage, homingSpeed);
            // models.Game.getCurrentGameData().getProjectiles().add(newProjectile);
        }
    }

    private Vec2 calculateHomingSpeed(Tile startTile, Zombie target) {
        float dx = 0, dy = 0;
        if (target.getTile() != null && target.getTile().getPosition() != null && startTile.getPosition() != null) {
            dx = target.getTile().getPosition().x - startTile.getPosition().x;
            dy = target.getTile().getPosition().y - startTile.getPosition().y;
        }
        float distance = (float) Math.sqrt(dx * dx + dy * dy);
        float baseSpeed = 12f;
        if (distance > 0) return new Vec2((dx / distance) * baseSpeed, (dy / distance) * baseSpeed);
        return new Vec2(baseSpeed, 0f);
    }

    private List<Zombie> getValidEnemies() {
        List<Zombie> enemies = new ArrayList<>();
        for (Tile tile : TiledService.getInstance().getAllTiles()) {
            // همه زامبی‌های هر خانه بررسی می‌شوند نه فقط اولین زامبی
            for (Zombie zombie : tile.getZombies()) {
                if (zombie.getZombieState() != ZombieState.DEAD && !zombie.isHypnotized()) {
                    enemies.add(zombie);
                }
            }
        }
        return enemies;
    }

    @Override
    public void reset() {
        this.currentTick = 0;
        this.finished = false;
    }

    @Override
    public boolean isFinished() { return finished; }
}