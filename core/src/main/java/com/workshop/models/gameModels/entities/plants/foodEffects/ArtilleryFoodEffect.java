package com.workshop.models.gameModels.entities.plants.foodEffects;

import com.workshop.models.Game;
import com.workshop.models.gameModels.entities.plants.Plant;
import com.workshop.models.gameModels.entities.plants.actions.ShootAction;
import com.workshop.models.gameModels.entities.projectile.PlantProjectile;
import com.workshop.models.gameModels.entities.projectile.Projectile;
import com.workshop.models.gameModels.entities.tiles.Tile;
import com.workshop.models.gameModels.entities.zombies.Zombie;
import com.workshop.models.gameModels.enums.PlantProjectileType;
import com.workshop.models.gameModels.enums.ZombieAttackFx;
import com.workshop.services.TiledService;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;
import com.badlogic.gdx.math.Vector2;

public class ArtilleryFoodEffect implements PlantFoodEffect {
    public enum Targeting {
        FIXED,
        RANDOM_4_OR_5,
        ALL
    }

    private Targeting targeting = Targeting.FIXED;
    private int targetsCount;
    private PlantProjectileType projectileType;
    private int damage;
    private PlantProjectileType altProjectileType = null;
    private int altDamage = 0;
    private int altProbability = 0;
    private float delaySeconds;
    private float currentSeconds = 0;
    private boolean launched = false;
    private boolean finished = false;
    private final Random random = new Random();

    public ArtilleryFoodEffect(int targetsCount, PlantProjectileType projectileType, int damage, float delaySeconds) {
        this.targetsCount = targetsCount;
        this.projectileType = projectileType;
        this.damage = damage;
        this.targeting = Targeting.FIXED;
        this.delaySeconds = delaySeconds / 10f;
    }

    public static ArtilleryFoodEffect randomFourOrFive(PlantProjectileType projectileType, int damage,
            float delaySeconds) {
        ArtilleryFoodEffect effect = new ArtilleryFoodEffect(5, projectileType, damage, delaySeconds);
        effect.targeting = Targeting.RANDOM_4_OR_5;
        return effect;
    }

    public static ArtilleryFoodEffect allZombies(PlantProjectileType projectileType, int damage, float delaySeconds) {
        ArtilleryFoodEffect effect = new ArtilleryFoodEffect(Integer.MAX_VALUE, projectileType, damage, delaySeconds);
        effect.targeting = Targeting.ALL;
        return effect;
    }

    public ArtilleryFoodEffect withAlt(PlantProjectileType altType, int altDamage, int altProbability) {
        this.altProjectileType = altType;
        this.altDamage = altDamage;
        this.altProbability = altProbability;
        return this;
    }

    @Override
    public void update(Plant plant, float delta) {
        if (finished) return;
        currentSeconds += delta;
        if (!launched && currentSeconds >= delaySeconds) {
            executeEffect(plant);
            launched = true;
        }
        if (launched && currentSeconds >= Math.max(delaySeconds, 1.0f)) {
            finished = true;
        }
    }

    @Override
    public void executeEffect(Plant plant) {
        Tile startTile = plant.getTile();
        if (startTile == null) return;

        List<Zombie> validTargets = getValidEnemies();
        if (validTargets.isEmpty()) return;

        int shotCount = resolveShotCount(validTargets.size());
        if (shotCount <= 0) return;

        Collections.shuffle(validTargets);
        Vector2 mouthOffset = ShootAction.getMouthOffsetForPlant(plant.getPlantType());
        // فقط آفست افقی دهن؛ y بزرگِ lobberها (۹۳ تا ۱۴۳) تیر را چند ردیف بالاتر از زمین می‌سازد
        Vector2 spawnOffset = new Vector2(mouthOffset != null ? mouthOffset.x : 0f, 0f);
        for (int index = 0; index < shotCount; index++) {
            Zombie target = validTargets.get(index);
            if (applyInstantHomingFx(target)) continue;
            spawnArtilleryProjectile(startTile, spawnOffset, target);
        }
    }

    private int resolveShotCount(int zombieCount) {
        if (zombieCount <= 0) return 0;
        switch (targeting) {
            case ALL:
                return zombieCount;
            case RANDOM_4_OR_5:
                if (zombieCount >= 5) return random.nextBoolean() ? 5 : 4;
                return zombieCount;
            case FIXED:
            default:
                return Math.min(targetsCount, zombieCount);
        }
    }

    private boolean applyInstantHomingFx(Zombie target) {
        if (target == null) return false;
        if (projectileType == PlantProjectileType.LIGHTNING) {
            target.setAttackFx(ZombieAttackFx.THUNDER_CLOUD);
            target.takeDamage(damage);
            return true;
        }
        if (projectileType == PlantProjectileType.MAGIC) {
            target.setAttackFx(ZombieAttackFx.CAULIPOWER_FRONT);
            if (damage > 0) target.setHypnotized(true);
            return true;
        }
        if (projectileType == PlantProjectileType.CHOMPER_BITE) {
            // بلعیدنِ آنیِ Chomper: برخلافِ MAGIC، زامبی هیپنوتیزم نمی‌شود، همان‌جا کشته می‌شود
            // (دقیقاً مثلِ حمله‌ی نرمالِ Chomper که با دمیج ۹۹۹۹ زامبی را نابود می‌کند)
            target.takeDamage(damage);
            return true;
        }
        return false;
    }

    private void spawnArtilleryProjectile(Tile startTile, Vector2 mouthOffset, Zombie target) {
        PlantProjectileType typeToShoot = this.projectileType;
        int damageToDeal = this.damage;
        if (altProjectileType != null && altProbability > 0 && random.nextInt(100) < altProbability) {
            typeToShoot = altProjectileType;
            damageToDeal = altDamage;
        }

        PlantProjectile projectile = new PlantProjectile(startTile, typeToShoot, damageToDeal, null, mouthOffset);
        if (typeToShoot == PlantProjectileType.MELON
                || typeToShoot == PlantProjectileType.WINTER_MELON) {
            projectile.setSplashDamage(40);
        }
        if (typeToShoot == PlantProjectileType.SNOW_PEA
                || typeToShoot == PlantProjectileType.WINTER_MELON) {
            projectile.setEffectDurationSeconds(5.0f);
        }
        if (typeToShoot.isLobbed()) {
            projectile.setTargetPoint(targetXForZombie(target), targetYForZombie(target));
        }
    }

    private float targetXForZombie(Zombie target) {
        if (target.getPosition() != null) return target.getPosition().x;
        if (target.getTile() != null) {
            return target.getTile().getCol() * Projectile.TILE_SIZE + Projectile.TILE_SIZE / 2f;
        }
        return Game.PLAYABLE_COLS * Projectile.TILE_SIZE - Projectile.TILE_SIZE / 2f;
    }

    private float targetYForZombie(Zombie target) {
        // y مدل همان مرکز تایل/لنگر زامبی است؛ بالا بردنِ بصریِ سر در GameView انجام می‌شود
        // تا فیزیک برخورد روی پای زامبی قفل نشود
        if (target.getPosition() != null) return target.getPosition().y;
        if (target.getTile() != null) {
            return target.getTile().getRow() * Projectile.TILE_SIZE + Projectile.TILE_SIZE / 2f;
        }
        if (target.getRow() >= 0) {
            return target.getRow() * Projectile.TILE_SIZE + Projectile.TILE_SIZE / 2f;
        }
        return Projectile.TILE_SIZE / 2f;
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
        this.launched = false;
        this.finished = false;
    }

    @Override
    public boolean isFinished() { return finished; }
}
