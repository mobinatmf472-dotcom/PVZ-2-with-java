package com.workshop.models.gameModels.entities.plants.actions;
import com.workshop.models.gameModels.entities.plants.UpgradeSpec;

import com.workshop.models.gameModels.entities.plants.Plant;
import com.workshop.models.gameModels.entities.projectile.PlantProjectile;
import com.workshop.models.gameModels.entities.projectile.Projectile;
import com.workshop.models.gameModels.entities.tiles.Tile;
import com.workshop.models.gameModels.entities.zombies.Zombie;
import com.workshop.models.gameModels.enums.PlantProjectileType;
import com.workshop.models.gameModels.enums.PlantState;
import com.workshop.models.gameModels.enums.PlantType;
import com.workshop.models.gameModels.enums.ZombieAttackFx;
import com.workshop.models.gameModels.enums.ZombieState;
import com.workshop.services.TiledService;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import com.badlogic.gdx.math.Vector2;

public class ShootAction implements PlantAction {

    public static Vector2 getMouthOffsetForPlant(PlantType plantType) {
        return ShootActionMouthOffsets.getMouthOffsetForPlant(plantType);
    }

    private static final Vector2 SPLIT_PEA_FRONT_MOUTH_OFFSET = new Vector2(65.0f, 13.0f);
    private static final Vector2 SPLIT_PEA_BACK_MOUTH_OFFSET = new Vector2(-60.0f, 23.0f);
    private float coolDownSeconds;
    private float animationDurationSeconds;
    private PlantProjectileType plantProjectileType;
    private int damage;
    private int burstCount;
    private float burstDelaySeconds;
    private float burstSecondsTimer = 0;
    private int shotsFired = 0;
    private float actioningElapsedSeconds = 0;
    private boolean splitPeaFrontActive = false;
    private boolean splitPeaBackActive = false;
    private boolean pendingShootAlt = false;
    private float projectileLaunchDelaySeconds = -1f;
    private PlantProjectileType altProjectileType = null;
    private int altDamage = 0;
    private int altProbability = 0;
    private PlantProjectileType bulbTier2Type = null;
    private int bulbTier2Damage = 0;
    private float bulbTier2IntervalSeconds = 0f;
    private float bulbTier2Timer = 0f;
    private PlantProjectileType bulbTier3Type = null;
    private int bulbTier3Damage = 0;
    private float bulbTier3IntervalSeconds = 0f;
    private float bulbTier3Timer = 0f;
    private PlantProjectileType pendingBulbOverrideType = null;
    private int pendingBulbOverrideDamage = 0;
    private float currentSeconds = 0;
    private int pierceCount = 0;
    private int splashDamage = 0;
    private int rangeInTiles = -1;
    private float chillDurationSeconds = 5.0f;
    private boolean prioritizeStrongestTarget = false;
    private int warmthRadius = 1;
    private float warmthSeconds = 0;
    private float lifespanBonusSeconds = 0;
    private boolean plantLinkedStateInitialized = false;

    private final ShootFxTargeting fxTargeting = new ShootFxTargeting();

    public ShootAction(float coolDownSeconds, float animationDurationSeconds, PlantProjectileType plantProjectileType,
            int damage,
                       int burstCount, float burstDelaySeconds,
                       PlantProjectileType altProjectileType, int altDamage, int altProbability) {
        this.coolDownSeconds = coolDownSeconds / 10f;
        this.animationDurationSeconds = animationDurationSeconds / 10f;
        this.plantProjectileType = plantProjectileType;
        this.damage = damage;
        this.burstCount = burstCount;
        this.burstDelaySeconds = burstDelaySeconds / 10f;
        this.altProjectileType = altProjectileType;
        this.altDamage = altDamage;
        this.altProbability = altProbability;

        if (plantProjectileType == PlantProjectileType.SPIKE) {
            this.pierceCount = 2;
        }
        if (plantProjectileType == PlantProjectileType.SPORE) {
            this.rangeInTiles = 3;
        }
        if (plantProjectileType == PlantProjectileType.FUME) {
            this.rangeInTiles = 4;
        }
        if (plantProjectileType == PlantProjectileType.MAGIC) {
            this.rangeInTiles = 2;
        }
        if (plantProjectileType == PlantProjectileType.MELON
                || plantProjectileType == PlantProjectileType.WINTER_MELON) {
            this.splashDamage = 40;
        }
    }

    public ShootAction(float coolDownSeconds, float animationDurationSeconds, PlantProjectileType plantProjectileType,
            int damage, int burstCount, float burstDelaySeconds) {
        this(coolDownSeconds, animationDurationSeconds, plantProjectileType, damage, burstCount,
                burstDelaySeconds, null, 0, 0);
    }

    public ShootAction(float coolDownSeconds, float animationDurationSeconds, PlantProjectileType primaryType,
            int primaryDamage, PlantProjectileType altType, int altDamage, int altProbability) {
        this(coolDownSeconds, animationDurationSeconds, primaryType, primaryDamage, 1, 0, altType, altDamage,
                altProbability);
    }

    public ShootAction(float coolDownSeconds, float animationDurationSeconds, PlantProjectileType plantProjectileType,
            int damage) {
        this(coolDownSeconds, animationDurationSeconds, plantProjectileType, damage, 1, 0, null, 0, 0);
    }

    @Override
    public void applyBuff(String buffType) {
        switch (buffType) {
            case "BLUE_FLAME":
                this.damage *= 3;
                if (this.altProjectileType != null) {
                    this.altDamage *= 3;
                }
                break;
            case "FAST_SHOOTING":
                this.coolDownSeconds = Math.max(0.1f, this.coolDownSeconds / 2);
                break;
            case "PIERCE_UP":
                this.pierceCount += 2;
                break;
            case "BUTTER_PROBABILITY_UP":
                this.altProbability += 5;
                break;
        }
    }
    public ShootAction withProjectileLaunchDelay(float launchDelaySeconds) {
        this.projectileLaunchDelaySeconds = launchDelaySeconds;
        return this;
    }


    public ShootAction withBowlingBulbTiers(PlantProjectileType tier2Type, int tier2Damage,
            float tier2IntervalSeconds, PlantProjectileType tier3Type, int tier3Damage,
            float tier3IntervalSeconds) {
        this.bulbTier2Type = tier2Type;
        this.bulbTier2Damage = tier2Damage;
        this.bulbTier2IntervalSeconds = tier2IntervalSeconds;
        this.bulbTier3Type = tier3Type;
        this.bulbTier3Damage = tier3Damage;
        this.bulbTier3IntervalSeconds = tier3IntervalSeconds;
        return this;
    }


    public PlantProjectileType getPendingBulbOverrideType() {
        return pendingBulbOverrideType;
    }

    private float getFirstShotDelaySeconds() {
        return projectileLaunchDelaySeconds >= 0f ? projectileLaunchDelaySeconds : animationDurationSeconds;
    }

    public boolean isSplitPeaFrontActive() {
        return splitPeaFrontActive;
    }

    public boolean isSplitPeaBackActive() {
        return splitPeaBackActive;
    }

    public boolean isShootingAltProjectile() {
        return pendingShootAlt;
    }

    @Override
    // هر فریم آماده‌بودن شلیک گیاه را بررسی می‌کند و در صورت وجود هدف شلیک می‌کند
    public void update(Plant plant, float delta) {
        if (plant.getState() != null && plant.getState() == PlantState.DEAD) return;

        initPlantLinkedState(plant);

        if (plantProjectileType == PlantProjectileType.PEPPER) {
            warmthSeconds += delta;
            if (warmthSeconds >= 2.0f) {
                warmthSeconds = 0;
                applyWarmth(plant);
            }
        }

        if (bulbTier2Type != null) {
            bulbTier2Timer += delta;
        }
        if (bulbTier3Type != null) {
            bulbTier3Timer += delta;
        }

        switch (plant.getState()) {
            case ACTIONING:
                handleActioningState(plant, delta);
                break;

            default:
                handleIdleState(plant, delta);
                break;
        }
    }

    private void handleActioningState(Plant plant, float delta) {
        burstSecondsTimer += delta;
        actioningElapsedSeconds += delta;

        float requiredDelaySeconds = (shotsFired == 0) ? getFirstShotDelaySeconds() : burstDelaySeconds;
        if (shotsFired < burstCount && burstSecondsTimer >= requiredDelaySeconds) {
            executeAction(plant);
            shotsFired++;
            burstSecondsTimer = 0;
        }
        float lastShotSeconds = getFirstShotDelaySeconds()
                + Math.max(0, burstCount - 1) * burstDelaySeconds;
        float minimumActioningSeconds = Math.max(animationDurationSeconds, lastShotSeconds);
        if (shotsFired >= burstCount && actioningElapsedSeconds >= minimumActioningSeconds) {
            shotsFired = 0;
            actioningElapsedSeconds = 0;
            clearLockedFxTarget();
            plant.setState(PlantState.IDLE);
        }
    }

    private void handleIdleState(Plant plant, float delta) {
        if (canSeeTarget(plant)) {
            currentSeconds += delta;
            if (currentSeconds >= coolDownSeconds) {
                currentSeconds = 0;
                burstSecondsTimer = 0;
                actioningElapsedSeconds = 0;
                plant.setState(PlantState.ACTIONING);
                lockBoardHomingFxTarget(plant);
                lockSplitPeaDirections(plant);
                rollPendingAltProjectile();
                rollPendingBulbOverride();
            }
        } else if (currentSeconds < coolDownSeconds) {
            currentSeconds += delta;
        }
    }

    private void lockSplitPeaDirections(Plant plant) {
        if (plantProjectileType != PlantProjectileType.SPLIT_PEA) return;
        Tile centerTile = plant.getTile();
        TiledService tiledService = TiledService.getInstance();
        splitPeaFrontActive = ShootTileScanUtils.hasShootTargetInTiles(
                tiledService.getTilesAheadInRow(centerTile), false);
        splitPeaBackActive = ShootTileScanUtils.hasShootTargetInTiles(
                tiledService.getTilesBehindInRow(centerTile), true);
    }

    private void rollPendingAltProjectile() {
        pendingShootAlt = false;
        if (this.altProjectileType != null && this.altProbability > 0) {
            pendingShootAlt = new Random().nextInt(100) < this.altProbability;
        }
    }

    private void rollPendingBulbOverride() {
        pendingBulbOverrideType = null;
        if (bulbTier3Type != null && bulbTier3Timer >= bulbTier3IntervalSeconds) {
            pendingBulbOverrideType = bulbTier3Type;
            pendingBulbOverrideDamage = bulbTier3Damage;
            bulbTier3Timer = 0f;
            bulbTier2Timer = 0f;
        } else if (bulbTier2Type != null && bulbTier2Timer >= bulbTier2IntervalSeconds) {
            pendingBulbOverrideType = bulbTier2Type;
            pendingBulbOverrideDamage = bulbTier2Damage;
            bulbTier2Timer = 0f;
        }
    }

    @Override
    // بر اساس نوع گیاه، نوع شلیک مناسب را اجرا می‌کند
    public void executeAction(Plant plant) {
        Tile startTile = plant.getTile();
        float baseSpeed = 50f;

        switch (plantProjectileType) {
            case SPLIT_PEA:
                executeSplitPea(startTile, baseSpeed);
                break;

            case THREE_PEA:
                executeThreePea(startTile, baseSpeed);
                break;

            case BULB:
                executeBulb(plant, startTile);
                break;

            case STAR:
                executeStar(startTile, baseSpeed);
                break;

            case DIAGONAL_PEA:
                executeDiagonalPea(startTile, baseSpeed);
                break;

            case LIGHTNING:
                executeLightning();
                break;

            case MAGIC:
                executeMagic(startTile);
                break;

            default:
                executeDefaultShot(plant, startTile);
                break;
        }
    }

    private void executeThreePea(Tile startTile, float baseSpeed) {

        spawnProj(startTile, new Vector2(baseSpeed, 10f), new Vector2(0f,42f), PlantProjectileType.THREE_PEA);
        spawnProj(startTile, new Vector2(baseSpeed, -10f), new Vector2(0f,12f), PlantProjectileType.THREE_PEA);
        spawnProj(
                startTile, new Vector2(baseSpeed, 0f), new Vector2(48.0f, 16.0f), PlantProjectileType.THREE_PEA);
    }

    private void executeBulb(Plant plant, Tile startTile) {

        Vector2 bulbOffset = getMouthOffsetForPlant(plant.getPlantType());
        if (pendingBulbOverrideType != null) {
            spawnProj(startTile, null, bulbOffset, pendingBulbOverrideType, pendingBulbOverrideDamage);
        } else {
            spawnProj(startTile, null, bulbOffset);
        }
    }

    private void executeStar(Tile startTile, float baseSpeed) {
        spawnProj(startTile, new Vector2(0f, baseSpeed), new Vector2(-10.0f,40.0f));
        spawnProj(startTile, new Vector2(-baseSpeed, 0f), new Vector2(-40.0f,0f));
        spawnProj(startTile, new Vector2(-baseSpeed/2, -baseSpeed/2), new Vector2(-8.0f,-40.0f));
        spawnProj(startTile, new Vector2(baseSpeed/2, -baseSpeed/2), new Vector2(15.0f,-25.0f));
        spawnProj(startTile, new Vector2(baseSpeed, 0f), new Vector2(37.0f,20.0f));
    }

    private void executeDiagonalPea(Tile startTile, float baseSpeed) {
        spawnProj(startTile, new Vector2(baseSpeed, baseSpeed), PlantProjectile.DEFAULT_MOUTH_OFFSET);
        spawnProj(startTile, new Vector2(baseSpeed, -baseSpeed), PlantProjectile.DEFAULT_MOUTH_OFFSET);
        spawnProj(startTile, new Vector2(-baseSpeed, baseSpeed), PlantProjectile.DEFAULT_MOUTH_OFFSET);
        spawnProj(startTile, new Vector2(-baseSpeed, -baseSpeed), PlantProjectile.DEFAULT_MOUTH_OFFSET);
    }

    private void executeDefaultShot(Plant plant, Tile startTile) {
        Vector2 defaultCaseOffset = getMouthOffsetForPlant(plant.getPlantType());
        spawnProj(startTile, null, defaultCaseOffset);
    }

    private void executeSplitPea(Tile startTile, float baseSpeed) {
        if (splitPeaFrontActive && shotsFired == 0) {
            spawnProj(startTile, new Vector2(baseSpeed, 0f), SPLIT_PEA_FRONT_MOUTH_OFFSET);
        }
        if (splitPeaBackActive) {
            spawnProj(startTile, new Vector2(-baseSpeed, 0f), SPLIT_PEA_BACK_MOUTH_OFFSET);
        }
    }

    private void executeLightning() {
        Zombie target = fxTargeting.getLockedTarget();
        if (!ShootBoardHomingTargets.isEligibleBoardHomingTarget(target)) {
            target = ShootBoardHomingTargets.pickLightningTarget(prioritizeStrongestTarget);
        }
        if (target == null) return;
        target.takeDamage(damage);
    }

    private void executeMagic(Tile startTile) {
        if (damage > 0) {
            Zombie hypnoTarget = fxTargeting.getLockedTarget();
            if (!ShootBoardHomingTargets.isEligibleBoardHomingTarget(hypnoTarget)) {
                hypnoTarget = ShootBoardHomingTargets.pickHypnoTarget();
            }
            if (hypnoTarget != null) {
                hypnoTarget.setHypnotized(true);
            }
            return;
        }
        Zombie armoredTarget = fxTargeting.getLockedTarget();
        if (armoredTarget == null || armoredTarget.isDeadOrDying() || !armoredTarget.hasMetallicArmor()) {
            armoredTarget = ShootBoardHomingTargets.findMetalArmoredZombieNearTile(startTile, rangeInTiles);
        }
        if (armoredTarget != null && armoredTarget.stealOneMetallicArmor()) {
            com.workshop.models.gameModels.CurrentGameData.postMessage(
                    "Magnet-shroom stole metal from " + armoredTarget.getType() + "!");
        }
    }

    private void lockBoardHomingFxTarget(Plant plant) {
        fxTargeting.lock(plant, plantProjectileType, damage, prioritizeStrongestTarget, rangeInTiles);
    }

    private void clearLockedFxTarget() {
        fxTargeting.clear();
    }


    private void spawnProj(Tile startTile, Vector2 customSpeed, Vector2 mouthOffset) {
        spawnProj(startTile, customSpeed, mouthOffset, null);
    }

    private void spawnProj(Tile startTile, Vector2 customSpeed, Vector2 mouthOffset, PlantProjectileType overrideType) {
        spawnProj(startTile, customSpeed, mouthOffset, overrideType, this.damage);
    }

    private void spawnProj(Tile startTile, Vector2 customSpeed, Vector2 mouthOffset, PlantProjectileType overrideType,
            int overrideDamage) {
        PlantProjectileType typeToShoot = overrideType != null ? overrideType : this.plantProjectileType;
        int damageToDeal = overrideType != null ? overrideDamage : this.damage;

        if (overrideType == null && this.altProjectileType != null && pendingShootAlt) {
            typeToShoot = this.altProjectileType;
            damageToDeal = this.altDamage;
        }

        Vector2 offsetToUse = mouthOffset != null ? mouthOffset : PlantProjectile.DEFAULT_MOUTH_OFFSET;

        PlantProjectile newProjectile =
                new PlantProjectile(startTile, typeToShoot, damageToDeal, customSpeed, offsetToUse);

        if (pierceCount > 0) newProjectile.setPierceRemaining(pierceCount);
        if (splashDamage > 0) newProjectile.setSplashDamage(splashDamage);
        if (rangeInTiles > 0) newProjectile.setMaxTravelTiles(rangeInTiles);
        if (typeToShoot == PlantProjectileType.SNOW_PEA || typeToShoot == PlantProjectileType.WINTER_MELON) {
            newProjectile.setEffectDurationSeconds(chillDurationSeconds);
        }

        if (typeToShoot.isLobbed()) {
            Float lockedTargetX = findLobbedTargetX(startTile);
            if (lockedTargetX != null) {
                newProjectile.setTargetX(lockedTargetX);
            }
        }
    }


    private Float findLobbedTargetX(Tile startTile) {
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

    private boolean canSeeTarget(Plant plant) {
        Tile centerTile = plant.getTile();
        TiledService service = TiledService.getInstance();
        List<Tile> combinedSight = new ArrayList<>();

        switch (plantProjectileType) {
            case LIGHTNING:
                return ShootBoardHomingTargets.hasEligibleBoardHomingTarget();

            case HOMING_SPIKE:
                return ShootTileScanUtils.hasShootTargetInTiles(service.getAllTiles(), false);

            case MAGIC:
                if (damage > 0) return ShootBoardHomingTargets.hasEligibleBoardHomingTarget();
                return ShootBoardHomingTargets.findMetalArmoredZombieNearTile(centerTile, rangeInTiles) != null;

            case SPLIT_PEA:
                return ShootTileScanUtils.hasShootTargetInTiles(service.getTilesAheadInRow(centerTile), false) ||
                        ShootTileScanUtils.hasShootTargetInTiles(service.getTilesBehindInRow(centerTile), true);

            case THREE_PEA:
                combinedSight.addAll(service.getThreeRowsTiles(centerTile));
                return ShootTileScanUtils.hasShootTargetInTiles(combinedSight, false);

            case STAR:
                combinedSight.addAll(service.getStarPatternTiles(centerTile));
                return ShootTileScanUtils.hasShootTargetInTiles(combinedSight, false);

            case DIAGONAL_PEA:
                combinedSight.addAll(service.getDiagonalTiles(centerTile));
                return ShootTileScanUtils.hasShootTargetInTiles(combinedSight, false);

            default:
                List<Tile> aheadTiles = service.getTilesAheadInRow(centerTile);
                if (rangeInTiles > 0 && aheadTiles.size() > rangeInTiles) {
                    aheadTiles = aheadTiles.subList(0, rangeInTiles);
                }
                return ShootTileScanUtils.hasShootTargetInTiles(aheadTiles, false);
        }
    }


    private void initPlantLinkedState(Plant plant) {
        if (plantLinkedStateInitialized) return;
        plantLinkedStateInitialized = true;
        if (plantProjectileType == PlantProjectileType.SPORE) {
            plant.setLifespanSeconds(60.0f + lifespanBonusSeconds);
        }
    }

    private void applyWarmth(Plant plant) {
        if (plant.getTile() == null) return;
        for (Tile tile : TiledService.getInstance().getTilesInRadius(plant.getTile(), warmthRadius)) {
            for (Plant plant2 : tile.getPlants()) {
                com.workshop.models.gameModels.effects.PlantFrozen frozenEffect = plant2.getFrozenEffect();
                if (frozenEffect != null) {
                    frozenEffect.melt(plant2);
                }
            }
        }
    }

    @Override
    public void applyLevelUpgrade(Plant plant, UpgradeSpec upgrade) {
        this.damage += upgrade.dmgChg;

        if (upgrade.intervalChg != 0) {
            this.coolDownSeconds = (float) Math.max(0.1f, this.coolDownSeconds + upgrade.intervalChg);
        }
        if (upgrade.specialModifier == null) return;
        applySpecialModifier(plant, upgrade.specialModifier);
    }

    private boolean applyAttackSpeedModifier(String specialModifier) {
        switch (specialModifier) {
            case "Atk Speed +10%":
                this.coolDownSeconds = Math.max(1, (int) Math.round(this.coolDownSeconds* 0.9));
                return true;
            case "Atk Speed +15%":
                this.coolDownSeconds = Math.max(1, (int) Math.round(this.coolDownSeconds * 0.85));
                return true;
            case "Charge Time -1s":
            case "Regen -1s":
                this.coolDownSeconds = Math.max(1, this.coolDownSeconds - 10);
                return true;
            default:
                return false;
        }
    }

    // افکت‌های ویژه‌ی گلوله مثل یخ و آتش را روی شلیک اعمال می‌کند
    private void applySpecialModifier(Plant plant, String specialModifier) {
        if (applyAttackSpeedModifier(specialModifier)) return;
        switch (specialModifier) {
            case "Butter +5%":
                this.altProbability += 5;
                break;
            case "Dmg/Tick +5":
                this.damage += 5;
                break;
            case "Pierce +1":
                this.pierceCount++;
                break;
            case "Range +1 Tile":
                if (this.rangeInTiles > 0) {
                    this.rangeInTiles++;
                }
                break;
            case "Chill Time +2s":
                this.chillDurationSeconds += 20;
                break;
            case "AoE Dmg +15":
                this.splashDamage += 15;
                break;
            case "Lifespan +10s":
                if (plant.getLifespanSeconds() > 0) {
                    plant.addLifespanSeconds(100);
                } else {
                    this.lifespanBonusSeconds += 100;
                }
                break;
            case "Target Priority Up":
                this.prioritizeStrongestTarget = true;
                break;
            case "Warmth Radius +1":
                this.warmthRadius++;
                break;
            case "Plant Food Chance +5%":
                plant.addPlantFoodChanceBonus(5);
                break;
        }
    }
}
