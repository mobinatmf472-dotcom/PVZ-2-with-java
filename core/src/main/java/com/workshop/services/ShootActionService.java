package com.workshop.services;

import com.workshop.models.gameModels.entities.plants.Plant;
import com.workshop.models.gameModels.entities.plants.UpgradeSpec;
import com.workshop.models.gameModels.entities.plants.actions.ShootAction;
import com.workshop.models.gameModels.entities.projectile.PlantProjectile;
import com.workshop.models.gameModels.entities.projectile.Projectile;
import com.workshop.models.gameModels.entities.tiles.Tile;
import com.workshop.models.gameModels.entities.zombies.Zombie;
import com.workshop.models.gameModels.enums.PlantProjectileType;
import com.workshop.models.gameModels.enums.PlantState;
import com.badlogic.gdx.math.Vector2;

import java.util.List;
import java.util.Random;

public final class ShootActionService {

    private ShootActionService() {
    }

    public static void update(ShootAction action, Plant plant, float delta) {
        if (plant.getState() != null && plant.getState() == PlantState.DEAD) return;

        initPlantLinkedState(action, plant);

        if (action.getPlantProjectileType() == PlantProjectileType.PEPPER) {
            action.setWarmthSeconds(action.getWarmthSeconds() + delta);
            if (action.getWarmthSeconds() >= 2.0f) {
                action.setWarmthSeconds(0);
                applyWarmth(action, plant);
            }
        }

        if (action.getBulbTier2Type() != null) {
            action.setBulbTier2Timer(action.getBulbTier2Timer() + delta);
        }
        if (action.getBulbTier3Type() != null) {
            action.setBulbTier3Timer(action.getBulbTier3Timer() + delta);
        }

        switch (plant.getState()) {
            case ACTIONING:
                handleActioningState(action, plant, delta);
                break;

            default:
                handleIdleState(action, plant, delta);
                break;
        }
    }

    private static void handleActioningState(ShootAction action, Plant plant, float delta) {
        action.setBurstSecondsTimer(action.getBurstSecondsTimer() + delta);
        action.setActioningElapsedSeconds(action.getActioningElapsedSeconds() + delta);

        float requiredDelaySeconds = (action.getShotsFired() == 0)
                ? action.getFirstShotDelaySeconds() : action.getBurstDelaySeconds();
        if (action.getShotsFired() < action.getBurstCount()
                && action.getBurstSecondsTimer() >= requiredDelaySeconds) {
            action.executeAction(plant);
            action.setShotsFired(action.getShotsFired() + 1);
            action.setBurstSecondsTimer(0);
        }
        float lastShotSeconds = action.getFirstShotDelaySeconds()
                + Math.max(0, action.getBurstCount() - 1) * action.getBurstDelaySeconds();
        float minimumActioningSeconds = Math.max(action.getAnimationDurationSeconds(), lastShotSeconds);
        if (action.getShotsFired() >= action.getBurstCount()
                && action.getActioningElapsedSeconds() >= minimumActioningSeconds) {
            action.setShotsFired(0);
            action.setActioningElapsedSeconds(0);
            action.clearLockedFxTarget();
            plant.setState(PlantState.IDLE);
        }
    }

    private static void handleIdleState(ShootAction action, Plant plant, float delta) {
        if (action.canSeeTarget(plant)) {
            action.setCurrentSeconds(action.getCurrentSeconds() + delta);
            if (action.getCurrentSeconds() >= action.getCoolDownSeconds()) {
                action.setCurrentSeconds(0);
                action.setBurstSecondsTimer(0);
                action.setActioningElapsedSeconds(0);
                plant.setState(PlantState.ACTIONING);
                action.lockBoardHomingFxTarget(plant);
                action.lockSplitPeaDirections(plant);
                rollPendingAltProjectile(action);
                rollPendingBulbOverride(action);
            }
        } else if (action.getCurrentSeconds() < action.getCoolDownSeconds()) {
            action.setCurrentSeconds(action.getCurrentSeconds() + delta);
        }
    }

    private static void rollPendingAltProjectile(ShootAction action) {
        action.setPendingShootAlt(false);
        if (action.getAltProjectileType() != null && action.getAltProbability() > 0) {
            action.setPendingShootAlt(new Random().nextInt(100) < action.getAltProbability());
        }
    }

    private static void rollPendingBulbOverride(ShootAction action) {
        action.setPendingBulbOverrideType(null);
        if (action.getBulbTier3Type() != null
                && action.getBulbTier3Timer() >= action.getBulbTier3IntervalSeconds()) {
            action.setPendingBulbOverrideType(action.getBulbTier3Type());
            action.setPendingBulbOverrideDamage(action.getBulbTier3Damage());
            action.setBulbTier3Timer(0f);
            action.setBulbTier2Timer(0f);
        } else if (action.getBulbTier2Type() != null
                && action.getBulbTier2Timer() >= action.getBulbTier2IntervalSeconds()) {
            action.setPendingBulbOverrideType(action.getBulbTier2Type());
            action.setPendingBulbOverrideDamage(action.getBulbTier2Damage());
            action.setBulbTier2Timer(0f);
        }
    }

    public static void executeAction(ShootAction action, Plant plant) {
        Tile startTile = plant.getTile();
        float baseSpeed = 50f;

        switch (action.getPlantProjectileType()) {
            case SPLIT_PEA:
                executeSplitPea(action, startTile, baseSpeed);
                break;

            case THREE_PEA:
                executeThreePea(action, startTile, baseSpeed);
                break;

            case BULB:
                executeBulb(action, plant, startTile);
                break;

            case STAR:
                executeStar(action, startTile, baseSpeed);
                break;

            case DIAGONAL_PEA:
                executeDiagonalPea(action, startTile, baseSpeed);
                break;

            case LIGHTNING:
                action.executeLightning();
                break;

            case MAGIC:
                action.executeMagic(startTile);
                break;

            default:
                executeDefaultShot(action, plant, startTile);
                break;
        }
    }

    private static void executeThreePea(ShootAction action, Tile startTile, float baseSpeed) {
        spawnProj(action, startTile, new Vector2(baseSpeed, -10f), new Vector2(0f, 42f), PlantProjectileType.THREE_PEA);
        spawnProj(action, startTile, new Vector2(baseSpeed, 10f), new Vector2(0f, -12f), PlantProjectileType.THREE_PEA);
        spawnProj(action, startTile, new Vector2(baseSpeed, 0f), new Vector2(48.0f, 16.0f),
                PlantProjectileType.THREE_PEA);
    }

    private static void executeBulb(ShootAction action, Plant plant, Tile startTile) {
        Vector2 bulbOffset = ShootAction.getMouthOffsetForPlant(plant.getPlantType());
        if (action.getPendingBulbOverrideType() != null) {
            spawnProj(action, startTile, null, bulbOffset, action.getPendingBulbOverrideType(),
                    action.getPendingBulbOverrideDamage());
        } else {
            spawnProj(action, startTile, null, bulbOffset);
        }
    }

    private static void executeStar(ShootAction action, Tile startTile, float baseSpeed) {
        spawnProj(action, startTile, new Vector2(0f, baseSpeed), new Vector2(-10.0f, 40.0f));
        spawnProj(action, startTile, new Vector2(-baseSpeed, 0f), new Vector2(-40.0f, 0f));
        spawnProj(action, startTile, new Vector2(-baseSpeed / 2, -baseSpeed / 2), new Vector2(-8.0f, -40.0f));
        spawnProj(action, startTile, new Vector2(baseSpeed / 2, -baseSpeed / 2), new Vector2(15.0f, -25.0f));
        spawnProj(action, startTile, new Vector2(baseSpeed, 0f), new Vector2(37.0f, 20.0f));
    }

    private static void executeDiagonalPea(ShootAction action, Tile startTile, float baseSpeed) {
        spawnProj(action, startTile, new Vector2(baseSpeed, baseSpeed), PlantProjectile.DEFAULT_MOUTH_OFFSET);
        spawnProj(action, startTile, new Vector2(baseSpeed, -baseSpeed), PlantProjectile.DEFAULT_MOUTH_OFFSET);
        spawnProj(action, startTile, new Vector2(-baseSpeed, baseSpeed), PlantProjectile.DEFAULT_MOUTH_OFFSET);
        spawnProj(action, startTile, new Vector2(-baseSpeed, -baseSpeed), PlantProjectile.DEFAULT_MOUTH_OFFSET);
    }

    private static void executeDefaultShot(ShootAction action, Plant plant, Tile startTile) {
        Vector2 defaultCaseOffset = ShootAction.getMouthOffsetForPlant(plant.getPlantType());
        spawnProj(action, startTile, null, defaultCaseOffset);
    }

    private static void executeSplitPea(ShootAction action, Tile startTile, float baseSpeed) {
        if (action.isSplitPeaFrontActive() && action.getShotsFired() == 0) {
            spawnProj(action, startTile, new Vector2(baseSpeed, 0f), ShootAction.getSplitPeaFrontMouthOffset());
        }
        if (action.isSplitPeaBackActive()) {
            spawnProj(action, startTile, new Vector2(-baseSpeed, 0f), ShootAction.getSplitPeaBackMouthOffset());
        }
    }

    private static void spawnProj(ShootAction action, Tile startTile, Vector2 customSpeed, Vector2 mouthOffset) {
        spawnProj(action, startTile, customSpeed, mouthOffset, null);
    }

    private static void spawnProj(ShootAction action, Tile startTile, Vector2 customSpeed, Vector2 mouthOffset,
            PlantProjectileType overrideType) {
        spawnProj(action, startTile, customSpeed, mouthOffset, overrideType, action.getDamage());
    }

    private static void spawnProj(ShootAction action, Tile startTile, Vector2 customSpeed, Vector2 mouthOffset,
            PlantProjectileType overrideType, int overrideDamage) {
        PlantProjectileType typeToShoot = overrideType != null ? overrideType : action.getPlantProjectileType();
        int damageToDeal = overrideType != null ? overrideDamage : action.getDamage();

        if (overrideType == null && action.getAltProjectileType() != null && action.isShootingAltProjectile()) {
            typeToShoot = action.getAltProjectileType();
            damageToDeal = action.getAltDamage();
        }

        Vector2 offsetToUse = mouthOffset != null ? mouthOffset : PlantProjectile.DEFAULT_MOUTH_OFFSET;

        PlantProjectile newProjectile =
                new PlantProjectile(startTile, typeToShoot, damageToDeal, customSpeed, offsetToUse);

        if (action.getPierceCount() > 0) newProjectile.setPierceRemaining(action.getPierceCount());
        if (action.getSplashDamage() > 0) newProjectile.setSplashDamage(action.getSplashDamage());
        if (action.getRangeInTiles() > 0) newProjectile.setMaxTravelTiles(action.getRangeInTiles());
        if (typeToShoot == PlantProjectileType.SNOW_PEA || typeToShoot == PlantProjectileType.WINTER_MELON) {
            newProjectile.setEffectDurationSeconds(action.getChillDurationSeconds());
        }

        if (typeToShoot.isLobbed()) {
            Float lockedTargetX = findLobbedTargetX(startTile);
            if (lockedTargetX != null) {
                newProjectile.setTargetX(lockedTargetX);
            }
        }
    }

    private static Float findLobbedTargetX(Tile startTile) {
        List<Tile> aheadTiles = TiledService.getInstance().getTilesAheadInRow(startTile);

        for (Tile tile : aheadTiles) {
            for (Zombie zombie : tile.getZombies()) {
                if (!zombie.isDeadOrDying() && !zombie.isHypnotized()
                        && !zombie.isIgnoredByForwardProjectiles()) {
                    if (zombie.getPosition() != null) return zombie.getPosition().x;
                    return tile.getCol() * Projectile.TILE_SIZE + Projectile.TILE_SIZE / 2f;
                }
            }
            for (Plant plantOnTile : tile.getPlants()) {
                if (plantOnTile != null && plantOnTile.isOctopused()) {
                    if (plantOnTile.getPosition() != null) return plantOnTile.getPosition().x;
                    return tile.getCol() * Projectile.TILE_SIZE + Projectile.TILE_SIZE / 2f;
                }
            }
        }
        for (Tile tile : aheadTiles) {
            if (tile.hasGrave() || tile.hasBarrel()) {
                return tile.getCol() * Projectile.TILE_SIZE + Projectile.TILE_SIZE / 2f;
            }
        }
        return null;
    }

    private static void initPlantLinkedState(ShootAction action, Plant plant) {
        if (action.isPlantLinkedStateInitialized()) return;
        action.setPlantLinkedStateInitialized(true);
        if (action.getPlantProjectileType() == PlantProjectileType.SPORE) {
            plant.setLifespanSeconds(60.0f + action.getLifespanBonusSeconds());
        }
    }

    private static void applyWarmth(ShootAction action, Plant plant) {
        if (plant.getTile() == null) return;
        for (Tile tile : TiledService.getInstance().getTilesInRadius(plant.getTile(), action.getWarmthRadius())) {
            for (Plant plant2 : tile.getPlants()) {
                com.workshop.models.gameModels.effects.PlantFrozen frozenEffect = plant2.getFrozenEffect();
                if (frozenEffect != null) {
                    frozenEffect.melt(plant2);
                }
            }
        }
    }

    public static void applyLevelUpgrade(ShootAction action, Plant plant, UpgradeSpec upgrade) {
        action.setDamage(action.getDamage() + upgrade.dmgChg);

        if (upgrade.intervalChg != 0) {
            action.setCoolDownSeconds((float) Math.max(0.1f, action.getCoolDownSeconds() + upgrade.intervalChg));
        }
        if (upgrade.specialModifier == null) return;
        applySpecialModifier(action, plant, upgrade.specialModifier);
    }

    private static boolean applyAttackSpeedModifier(ShootAction action, String specialModifier) {
        switch (specialModifier) {
            case "Atk Speed +10%":
                action.setCoolDownSeconds(Math.max(1, (int) Math.round(action.getCoolDownSeconds() * 0.9)));
                return true;
            case "Atk Speed +15%":
                action.setCoolDownSeconds(Math.max(1, (int) Math.round(action.getCoolDownSeconds() * 0.85)));
                return true;
            case "Charge Time -1s":
            case "Regen -1s":
                action.setCoolDownSeconds(Math.max(1, action.getCoolDownSeconds() - 10));
                return true;
            default:
                return false;
        }
    }

    private static void applySpecialModifier(ShootAction action, Plant plant, String specialModifier) {
        if (applyAttackSpeedModifier(action, specialModifier)) return;
        switch (specialModifier) {
            case "Butter +5%":
                action.setAltProbability(action.getAltProbability() + 5);
                break;
            case "Dmg/Tick +5":
                action.setDamage(action.getDamage() + 5);
                break;
            case "Pierce +1":
                action.setPierceCount(action.getPierceCount() + 1);
                break;
            case "Range +1 Tile":
                if (action.getRangeInTiles() > 0) {
                    action.setRangeInTiles(action.getRangeInTiles() + 1);
                }
                break;
            case "Chill Time +2s":
                action.setChillDurationSeconds(action.getChillDurationSeconds() + 20);
                break;
            case "AoE Dmg +15":
                action.setSplashDamage(action.getSplashDamage() + 15);
                break;
            case "Lifespan +10s":
                if (plant.getLifespanSeconds() > 0) {
                    plant.addLifespanSeconds(100);
                } else {
                    action.setLifespanBonusSeconds(action.getLifespanBonusSeconds() + 100);
                }
                break;
            case "Target Priority Up":
                action.setPrioritizeStrongestTarget(true);
                break;
            case "Warmth Radius +1":
                action.setWarmthRadius(action.getWarmthRadius() + 1);
                break;
            case "Plant Food Chance +5%":
                plant.addPlantFoodChanceBonus(5);
                break;
        }
    }
}
