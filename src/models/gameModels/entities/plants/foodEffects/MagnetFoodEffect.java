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

public class MagnetFoodEffect implements PlantFoodEffect {
    private int damagePerMetal;
    private int animationDurationTicks;
    private int currentTick = 0;
    private boolean effectApplied = false;
    private boolean finished = false;

    public MagnetFoodEffect(int damagePerMetal, int animationDurationTicks) {
        this.damagePerMetal = damagePerMetal;
        this.animationDurationTicks = animationDurationTicks;
    }

    @Override
    public String update(Plant plant) {
        if (finished) return "";
        if (!effectApplied) {
            executeEffect(plant);
            effectApplied = true;
        }
        currentTick++;
        if (currentTick >= animationDurationTicks) finished = true;
        return "";
    }

    @Override
    public void executeEffect(Plant plant) {
        List<Zombie> allZombies = getValidEnemies();
        int metalObjectsCollected = 0;

        for (Zombie zombie : allZombies) {
            java.util.List<models.gameModels.enums.ArmorType> armors = zombie.getArmors();
            if (armors == null) continue;
            for (int i = armors.size() - 1; i >= 0; i--) {
                if (armors.get(i).isMetallic()) {
                    armors.remove(i);
                    metalObjectsCollected++;
                }
            }
        }

        if (metalObjectsCollected > 0) {
            List<Zombie> targets = getValidEnemies();
            Collections.shuffle(targets);
            Tile startTile = plant.getTile();

            for (int i = 0; i < metalObjectsCollected; i++) {
                if (targets.isEmpty()) break;
                Zombie target = targets.get(i % targets.size());
                Vec2 homingSpeed = calculateHomingSpeed(startTile, target);

                // شلیک کلاه‌های جمع آوری شده (می‌توانید METAL_TRASH به Enum اضافه کنید)
                PlantProjectile projectile = new PlantProjectile(startTile, PlantProjectileType.CABBAGE, damagePerMetal, homingSpeed);
                // models.Game.getCurrentGameData().getProjectiles().add(projectile);
            }
        }
    }

    private Vec2 calculateHomingSpeed(Tile startTile, Zombie target) {
        float dx = 0, dy = 0;
        if (target.getTile() != null && target.getTile().getPosition() != null && startTile.getPosition() != null) {
            dx = target.getTile().getPosition().x - startTile.getPosition().x;
            dy = target.getTile().getPosition().y - startTile.getPosition().y;
        }
        float distance = (float) Math.sqrt(dx * dx + dy * dy);
        float baseSpeed = 15f;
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
        this.effectApplied = false;
        this.finished = false;
    }

    @Override
    public boolean isFinished() { return finished; }
}