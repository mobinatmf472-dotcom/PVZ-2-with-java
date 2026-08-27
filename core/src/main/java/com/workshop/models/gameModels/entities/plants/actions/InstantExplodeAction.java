package com.workshop.models.gameModels.entities.plants.actions;
import com.workshop.models.gameModels.effects.Effect;
import com.workshop.models.gameModels.entities.plants.UpgradeSpec;

import com.workshop.models.gameModels.effects.PlantFrozen;
import com.workshop.models.gameModels.effects.ZombieFrozen;
import com.workshop.models.gameModels.entities.plants.Plant;
import com.workshop.models.gameModels.entities.zombies.Zombie;
import com.workshop.models.gameModels.entities.tiles.Tile;
import com.workshop.models.gameModels.enums.ExplosionPattern;
import com.workshop.models.gameModels.enums.PlantProjectileType;
import com.workshop.models.gameModels.enums.PlantState;
import com.workshop.models.gameModels.enums.PlantType;
import com.workshop.models.gameModels.entities.projectile.PlantProjectile;
import com.workshop.services.TiledService;
import com.badlogic.gdx.math.Vector2;

import java.util.ArrayList;
import java.util.List;

public class InstantExplodeAction implements PlantAction {

    public enum ExplosionSpecial {
        NONE,
        FREEZE_ZOMBIES,
        THAW_PLANTS,
        DESTROY_GRAVE
    }

    private int damage;
    private float animationDurationSeconds;
    private float currentSeconds = 0f; // was currentTick (int); accumulated via delta each frame
    private ExplosionPattern pattern;
    private ExplosionSpecial specialEffect;

    private float freezeDurationSeconds = ZombieFrozen.DEFAULT_DURATION_SECONDS;
    private int bounceCount = 0;
    private boolean explodeOnFinish = false;
    private static final int FINISH_EXPLOSION_DAMAGE = 300;

    // animationDurationTicks arrives in legacy ticks at the call sites; stored as seconds
    public InstantExplodeAction(int damage, int animationDurationTicks, ExplosionPattern pattern,
            ExplosionSpecial specialEffect) {
        this.damage = damage;
        this.animationDurationSeconds = animationDurationTicks / 10f;
        this.pattern = pattern;
        this.specialEffect = specialEffect;
    }

    public InstantExplodeAction(int damage, int animationDurationTicks, ExplosionPattern pattern) {
        this(damage, animationDurationTicks, pattern, ExplosionSpecial.NONE);
    }

    @Override
    // هر فریم (بر اساس delta) زمان انفجار گیاه را بررسی می‌کند
    public void update(Plant plant, float delta) {
        if (plant.getState() != null && plant.getState() == PlantState.DEAD) {
            return;
        }

        switch (plant.getState()) {
            case IDLE:
                plant.setState(PlantState.ACTIONING);
                break;

            case ACTIONING:
                currentSeconds += delta;
                if (currentSeconds >= animationDurationSeconds) {
                    executeAction(plant);
                    plant.dying();
                }
                break;

            default:
                break;
        }
    }

    @Override
    // انفجار فوری گیاه را اجرا می‌کند
    public void executeAction(Plant plant) {
        List<Tile> affectedTiles = getTargetTiles(plant.getTile());

        for (Tile tile : affectedTiles) {
            damageZombiesOnTile(tile);

            if (specialEffect == ExplosionSpecial.THAW_PLANTS) {
                thawTile(tile, plant);
            }

            if (specialEffect == ExplosionSpecial.DESTROY_GRAVE && tile.hasGrave()) {
                String released = tile.destroyGraveAndReleaseBonus();
                com.workshop.models.gameModels.CurrentGameData.postMessage("Grave Buster destroyed the grave at (" +
                        tile.getCol() + ", " + tile.getRow() + ")!" + released);
            }
        }

        if (bounceCount > 0) {
            applyBounces(affectedTiles);
        }

        if (explodeOnFinish) {
            explodeOnFinishBlast(plant);
        }

        if (plant.getPlantType() == PlantType.GRAPESHOT) {
            spawnGrapeShots(plant);
        }
        if (plant.getPlantType() == PlantType.DOOM_SHROOM && plant.getTile() != null) {
            plant.getTile().setCrater(true);
            com.workshop.models.gameModels.CurrentGameData.postMessage(
                    "Doom-shroom left a crater at (" + plant.getTile().getCol() + ", "
                            + plant.getTile().getRow() + ")!");
        }
    }

    private void spawnGrapeShots(Plant plant) {
        if (plant.getTile() == null) return;
        float speed = 40f;
        Vector2[] directions = {
                new Vector2(speed, 0f),
                new Vector2(-speed, 0f),
                new Vector2(0f, speed),
                new Vector2(0f, -speed)
        };
        for (Vector2 direction : directions) {
            PlantProjectile grape = new PlantProjectile(plant.getTile(), PlantProjectileType.GRAPE, damage, direction);
            grape.enableBoardBounce(5f);
        }
    }

    private void damageZombiesOnTile(Tile tile) {
        for (Zombie zombie : new ArrayList<>(tile.getZombies())) {
            if (zombie.isHypnotized()) {
                continue;
            }

            if (damage > 0) {
                zombie.takeExplosionDamage(damage);
            }

            if (specialEffect == ExplosionSpecial.FREEZE_ZOMBIES) {
                zombie.addEffect(new ZombieFrozen(freezeDurationSeconds));
            }
        }
    }

    // یخ تایل را باز می‌کند
    private void thawTile(Tile tile, Plant plant) {
        for (Plant targetPlant : tile.getPlants()) {
            if (targetPlant == plant) continue;
            boolean hadIce = targetPlant.getEffects().removeIf(effect -> effect instanceof PlantFrozen);
            if (hadIce) {
                com.workshop.models.gameModels.CurrentGameData.postMessage("Hot Potato melted the ice of "
                        + targetPlant.getPlantType().getPlantName()
                        + " at (" + tile.getCol() + ", " + tile.getRow() + ")!");
            }
        }
        for (Zombie zombie : new ArrayList<>(tile.getZombies())) {
            for (Effect effect : new ArrayList<>(zombie.getEffects())) {
                if (effect instanceof ZombieFrozen frozenZombieEffect) {
                    frozenZombieEffect.expireNow();
                    com.workshop.models.gameModels.CurrentGameData.postMessage("Hot Potato melted the ice of the "
                            + zombie.getType().getZombieName()
                            + " zombie at (" + tile.getCol() + ", " + tile.getRow() + ")!");
                }
            }
        }
    }

    private void explodeOnFinishBlast(Plant plant) {
        for (Tile tile : TiledService.getInstance().getTilesIn3x3Area(plant.getTile())) {
            for (Zombie zombie : new ArrayList<>(tile.getZombies())) {
                if (!zombie.isHypnotized()) {
                    zombie.takeExplosionDamage(FINISH_EXPLOSION_DAMAGE);
                }
            }
        }
    }

    private void applyBounces(List<Tile> alreadyHitTiles) {
        List<Zombie> candidates = new ArrayList<>();
        for (Tile tile : TiledService.getInstance().getAllTiles()) {
            if (alreadyHitTiles.contains(tile)) continue;
            for (Zombie zombie : tile.getZombies()) {
                if (!zombie.isHypnotized()) {
                    candidates.add(zombie);
                }
            }
        }
        for (int index = 0; index < bounceCount && index < candidates.size(); index++) {
            candidates.get(index).takeExplosionDamage(damage);
        }
    }

    // تایل‌های محدوده‌ی انفجار را برمی‌گرداند
    private List<Tile> getTargetTiles(Tile centerTile) {
        TiledService service = TiledService.getInstance();
        List<Tile> targets = new ArrayList<>();

        if (centerTile == null) return targets;

        switch (pattern) {
            case SINGLE_TILE:
                targets.add(centerTile);
                break;

            case AREA_3X3:
                targets = service.getTilesIn3x3Area(centerTile);
                break;

            case ROW:
                targets = service.getRowTiles(centerTile);
                break;

            case WHOLE_BOARD:
                targets = service.getAllTiles();
                break;
        }

        return targets;
    }

    @Override
    // ارتقای سطح را روی انفجار اعمال می‌کند
    public void applyLevelUpgrade(Plant plant, UpgradeSpec upgrade) {
        this.damage += upgrade.dmgChg;

        if (upgrade.specialModifier == null) return;
        switch (upgrade.specialModifier) {
            case "Freeze Time +2s":
                this.freezeDurationSeconds += 2f;
                break;
            case "Bounces +1":
                this.bounceCount++;
                break;
            case "Melt Area 3x3":
                this.pattern = ExplosionPattern.AREA_3X3;
                break;
            case "Explode on Finish":
                this.explodeOnFinish = true;
                break;
            case "Eat Time -1s":
                this.animationDurationSeconds = Math.max(0.1f, this.animationDurationSeconds - 1f);
                break;
        }
    }
}
