package com.workshop.models.gameModels.entities.plants.actions;
import com.workshop.models.gameModels.entities.plants.UpgradeSpec;

import com.workshop.models.gameModels.entities.plants.Plant;
import com.workshop.models.gameModels.entities.tiles.Tile;
import com.workshop.models.gameModels.entities.zombies.Zombie;
import com.workshop.models.gameModels.enums.PlantProjectileType;
import com.workshop.models.gameModels.enums.PlantType;
import com.workshop.services.ShootActionService;
import com.workshop.services.TiledService;

import java.util.ArrayList;
import java.util.List;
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

    public void setPendingBulbOverrideType(PlantProjectileType type) { this.pendingBulbOverrideType = type; }
    public int getPendingBulbOverrideDamage() { return pendingBulbOverrideDamage; }
    public void setPendingBulbOverrideDamage(int damage) { this.pendingBulbOverrideDamage = damage; }

    public float getFirstShotDelaySeconds() {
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

    public void setPendingShootAlt(boolean value) { this.pendingShootAlt = value; }

    @Override
    // هر فریم آماده‌بودن شلیک گیاه را بررسی می‌کند و در صورت وجود هدف شلیک می‌کند
    public void update(Plant plant, float delta) {
        ShootActionService.update(this, plant, delta);
    }

    public boolean canSeeTarget(Plant plant) {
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

    @Override
    // بر اساس نوع گیاه، نوع شلیک مناسب را اجرا می‌کند
    public void executeAction(Plant plant) {
        ShootActionService.executeAction(this, plant);
    }

    public void executeLightning() {
        Zombie target = fxTargeting.getLockedTarget();
        if (!ShootBoardHomingTargets.isEligibleBoardHomingTarget(target)) {
            target = ShootBoardHomingTargets.pickLightningTarget(prioritizeStrongestTarget);
        }
        if (target == null) return;
        target.takeDamage(damage);
    }

    public void executeMagic(Tile startTile) {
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

    public void lockBoardHomingFxTarget(Plant plant) {
        fxTargeting.lock(plant, plantProjectileType, damage, prioritizeStrongestTarget, rangeInTiles);
    }

    public void clearLockedFxTarget() {
        fxTargeting.clear();
    }

    public void lockSplitPeaDirections(Plant plant) {
        if (plantProjectileType != PlantProjectileType.SPLIT_PEA) return;
        Tile centerTile = plant.getTile();
        TiledService tiledService = TiledService.getInstance();
        splitPeaFrontActive = ShootTileScanUtils.hasShootTargetInTiles(
                tiledService.getTilesAheadInRow(centerTile), false);
        splitPeaBackActive = ShootTileScanUtils.hasShootTargetInTiles(
                tiledService.getTilesBehindInRow(centerTile), true);
    }

    @Override
    public void applyLevelUpgrade(Plant plant, UpgradeSpec upgrade) {
        ShootActionService.applyLevelUpgrade(this, plant, upgrade);
    }

    public static Vector2 getSplitPeaFrontMouthOffset() { return SPLIT_PEA_FRONT_MOUTH_OFFSET; }
    public static Vector2 getSplitPeaBackMouthOffset() { return SPLIT_PEA_BACK_MOUTH_OFFSET; }

    public float getCoolDownSeconds() { return coolDownSeconds; }
    public void setCoolDownSeconds(float coolDownSeconds) { this.coolDownSeconds = coolDownSeconds; }
    public float getAnimationDurationSeconds() { return animationDurationSeconds; }
    public PlantProjectileType getPlantProjectileType() { return plantProjectileType; }
    public int getDamage() { return damage; }
    public void setDamage(int damage) { this.damage = damage; }
    public int getBurstCount() { return burstCount; }
    public float getBurstDelaySeconds() { return burstDelaySeconds; }
    public float getBurstSecondsTimer() { return burstSecondsTimer; }
    public void setBurstSecondsTimer(float burstSecondsTimer) { this.burstSecondsTimer = burstSecondsTimer; }
    public int getShotsFired() { return shotsFired; }
    public void setShotsFired(int shotsFired) { this.shotsFired = shotsFired; }
    public float getActioningElapsedSeconds() { return actioningElapsedSeconds; }
    public void setActioningElapsedSeconds(float seconds) { this.actioningElapsedSeconds = seconds; }
    public PlantProjectileType getAltProjectileType() { return altProjectileType; }
    public int getAltDamage() { return altDamage; }
    public int getAltProbability() { return altProbability; }
    public void setAltProbability(int altProbability) { this.altProbability = altProbability; }
    public PlantProjectileType getBulbTier2Type() { return bulbTier2Type; }
    public int getBulbTier2Damage() { return bulbTier2Damage; }
    public float getBulbTier2IntervalSeconds() { return bulbTier2IntervalSeconds; }
    public float getBulbTier2Timer() { return bulbTier2Timer; }
    public void setBulbTier2Timer(float bulbTier2Timer) { this.bulbTier2Timer = bulbTier2Timer; }
    public PlantProjectileType getBulbTier3Type() { return bulbTier3Type; }
    public int getBulbTier3Damage() { return bulbTier3Damage; }
    public float getBulbTier3IntervalSeconds() { return bulbTier3IntervalSeconds; }
    public float getBulbTier3Timer() { return bulbTier3Timer; }
    public void setBulbTier3Timer(float bulbTier3Timer) { this.bulbTier3Timer = bulbTier3Timer; }
    public float getCurrentSeconds() { return currentSeconds; }
    public void setCurrentSeconds(float currentSeconds) { this.currentSeconds = currentSeconds; }
    public int getPierceCount() { return pierceCount; }
    public void setPierceCount(int pierceCount) { this.pierceCount = pierceCount; }
    public int getSplashDamage() { return splashDamage; }
    public void setSplashDamage(int splashDamage) { this.splashDamage = splashDamage; }
    public int getRangeInTiles() { return rangeInTiles; }
    public void setRangeInTiles(int rangeInTiles) { this.rangeInTiles = rangeInTiles; }
    public float getChillDurationSeconds() { return chillDurationSeconds; }
    public void setChillDurationSeconds(float chillDurationSeconds) {
        this.chillDurationSeconds = chillDurationSeconds;
    }
    public void setPrioritizeStrongestTarget(boolean value) { this.prioritizeStrongestTarget = value; }
    public int getWarmthRadius() { return warmthRadius; }
    public void setWarmthRadius(int warmthRadius) { this.warmthRadius = warmthRadius; }
    public float getWarmthSeconds() { return warmthSeconds; }
    public void setWarmthSeconds(float warmthSeconds) { this.warmthSeconds = warmthSeconds; }
    public float getLifespanBonusSeconds() { return lifespanBonusSeconds; }
    public void setLifespanBonusSeconds(float seconds) { this.lifespanBonusSeconds = seconds; }
    public boolean isPlantLinkedStateInitialized() { return plantLinkedStateInitialized; }
    public void setPlantLinkedStateInitialized(boolean value) { this.plantLinkedStateInitialized = value; }
}
