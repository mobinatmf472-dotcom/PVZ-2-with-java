package com.workshop.models.gameModels.entities.plants.actions;
import com.workshop.models.gameModels.entities.plants.UpgradeSpec;

import com.workshop.models.gameModels.Vec2;
import com.workshop.models.gameModels.entities.plants.Plant;
import com.workshop.models.gameModels.entities.projectile.PlantProjectile;
import com.workshop.models.gameModels.entities.tiles.Tile;
import com.workshop.models.gameModels.entities.zombies.Zombie;
import com.workshop.models.gameModels.enums.ArmorType;
import com.workshop.models.gameModels.enums.PlantProjectileType;
import com.workshop.models.gameModels.enums.PlantState;
import com.workshop.models.gameModels.enums.ZombieState;
import com.workshop.services.TiledService;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class ShootAction implements PlantAction {

    private float coolDownSeconds;
    private float animationDurationSeconds;
    private PlantProjectileType plantProjectileType;
    private int damage;

    private int burstCount;
    private float burstDelaySeconds;
    private float burstSecondsTimer = 0;
    private int shotsFired = 0;

    private PlantProjectileType altProjectileType = null;
    private int altDamage = 0;
    private int altProbability = 0;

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

    public ShootAction(float coolDownSeconds, float animationDurationSeconds, PlantProjectileType plantProjectileType,
            int damage,
                       int burstCount, float burstDelaySeconds,
                       PlantProjectileType altProjectileType, int altDamage, int altProbability) {
        this.coolDownSeconds = coolDownSeconds;
        this.animationDurationSeconds = animationDurationSeconds;
        this.plantProjectileType = plantProjectileType;
        this.damage = damage;
        this.burstCount = burstCount;
        this.burstDelaySeconds = burstDelaySeconds;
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
        this(coolDownSeconds, animationDurationSeconds, plantProjectileType, damage, burstCount, burstDelaySeconds, null, 0,
                0);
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

    @Override
    // هر فریم آماده‌بودن شلیک گیاه را بررسی می‌کند و در صورت وجود هدف شلیک می‌کند
    public String update(Plant plant, float delta) {
        if (plant.getState() != null && plant.getState() == PlantState.DEAD) return "";

        initPlantLinkedState(plant);

        if (plantProjectileType == PlantProjectileType.PEPPER) {
            warmthSeconds += delta;
            if (warmthSeconds >= 2.0f) {
                warmthSeconds = 0;
                applyWarmth(plant);
            }
        }

        switch (plant.getState()) {
            case ACTIONING:
                burstSecondsTimer += delta;

                if (burstSecondsTimer >= burstDelaySeconds) {
                    executeAction(plant);
                    shotsFired++;
                    burstSecondsTimer = 0;

                    if (shotsFired >= burstCount) {
                        shotsFired = 0;
                        plant.setState(PlantState.IDLE);
                    }
                }
                break;

            default:
                if (canSeeTarget(plant)) {
                    currentSeconds += delta;
                    if (currentSeconds >= coolDownSeconds) {
                        currentSeconds = 0;
                        burstSecondsTimer = burstDelaySeconds;
                        plant.setState(PlantState.ACTIONING);
                        return plant.getPlantType().getPlantName() + " has shooted";
                    }
                } else {
                    currentSeconds = 0;
                }
                break;
        }
        return "";
    }

    @Override
    // بر اساس نوع گیاه، نوع شلیک مناسب را اجرا می‌کند
    public void executeAction(Plant plant) {
        Tile startTile = plant.getTile();
        float baseSpeed = 9f;

        switch (plantProjectileType) {
            case SPLIT_PEA:
                executeSplitPea(startTile, baseSpeed);
                break;

            case THREE_PEA:
                spawnProj(startTile, new Vec2(baseSpeed, 0f));
                spawnProj(startTile, new Vec2(baseSpeed, 3f));
                spawnProj(startTile, new Vec2(baseSpeed, -3f));
                break;

            case STAR:
                spawnProj(startTile, new Vec2(0f, baseSpeed));
                spawnProj(startTile, new Vec2(0f, -baseSpeed));
                spawnProj(startTile, new Vec2(-baseSpeed, 0f));
                spawnProj(startTile, new Vec2(baseSpeed, 4f));
                spawnProj(startTile, new Vec2(baseSpeed, -4f));
                break;

            case DIAGONAL_PEA:
                spawnProj(startTile, new Vec2(baseSpeed, baseSpeed));
                spawnProj(startTile, new Vec2(baseSpeed, -baseSpeed));
                spawnProj(startTile, new Vec2(-baseSpeed, baseSpeed));
                spawnProj(startTile, new Vec2(-baseSpeed, -baseSpeed));
                break;

            case LIGHTNING:
                executeLightning();
                break;

            case MAGIC:
                executeMagic(startTile);
                break;

            default:
                spawnProj(startTile, null);
                break;
        }
    }

    private void executeSplitPea(Tile startTile, float baseSpeed) {
        boolean zombieAhead = hasEnemyInTiles(TiledService.getInstance().getTilesAheadInRow(startTile));
        boolean zombieBehind = hasEnemyInTiles(TiledService.getInstance().getTilesBehindInRow(startTile));

        if (zombieAhead && shotsFired == 0) {
            spawnProj(startTile, new Vec2(baseSpeed, 0f));
        }
        if (zombieBehind) {
            spawnProj(startTile, new Vec2(-baseSpeed, 0f));
        }
    }

    private void executeLightning() {
        List<Zombie> allEnemies = getAllEnemiesOnBoard();
        if (allEnemies.isEmpty()) return;

        Zombie target;
        if (prioritizeStrongestTarget) {
            target = allEnemies.get(0);
            for (Zombie zombie : allEnemies) {
                if (zombie.getHp() > target.getHp()) target = zombie;
            }
        } else {
            target = allEnemies.get(new Random().nextInt(allEnemies.size()));
        }
        target.takeDamage(damage);
    }

    private void executeMagic(Tile startTile) {
        if (damage > 0) {
            List<Zombie> magicEnemies = getAllEnemiesOnBoard();
            Zombie hypnoTarget = null;
            for (Zombie zombie : magicEnemies) {
                if (zombie.isHypnotized() || zombie.getZombieState() == ZombieState.DEAD) continue;
                if (hypnoTarget == null || zombie.getHp() > hypnoTarget.getHp()) hypnoTarget = zombie;
            }
            if (hypnoTarget != null) {
                hypnoTarget.setHypnotized(true);
                com.workshop.models.gameModels.CurrentGameData
                        .postMessage("Caulipower hypnotized a " + hypnoTarget.getType().getZombieName() + "!");
            }
            return;
        }
        Zombie armoredTarget = findMetalArmoredZombieNearTile(startTile);
        if (armoredTarget != null) {
            removeOneMetalArmor(armoredTarget);
            com.workshop.models.gameModels.CurrentGameData.postMessage("Magnet-shroom disarmed a zombie (metal armor removed)!");
        }
    }

    // گلوله‌ی جدید می‌سازد و به سمت هدف پرتاب می‌کند
    private void spawnProj(Tile startTile, Vec2 customSpeed) {
        PlantProjectileType typeToShoot = this.plantProjectileType;
        int damageToDeal = this.damage;

        if (this.altProjectileType != null) {
            int rand = new Random().nextInt(100);
            if (rand < this.altProbability) {
                typeToShoot = this.altProjectileType;
                damageToDeal = this.altDamage;
            }
        }

        PlantProjectile newProjectile = new PlantProjectile(startTile, typeToShoot, damageToDeal, customSpeed);

        if (pierceCount > 0) newProjectile.setPierceRemaining(pierceCount);
        if (splashDamage > 0) newProjectile.setSplashDamage(splashDamage);
        if (rangeInTiles > 0) newProjectile.setMaxTravelTiles(rangeInTiles);
        if (typeToShoot == PlantProjectileType.SNOW_PEA || typeToShoot == PlantProjectileType.WINTER_MELON) {
            newProjectile.setEffectDurationSeconds(chillDurationSeconds);
        }
    }

    // بررسی می‌کند گیاه، هدف را در مسیر شلیکش می‌بیند یا نه
    private boolean canSeeTarget(Plant plant) {
        Tile centerTile = plant.getTile();
        TiledService service = TiledService.getInstance();
        List<Tile> combinedSight = new ArrayList<>();

        switch (plantProjectileType) {
            case LIGHTNING:
            case HOMING_SPIKE:
                return hasEnemyInTiles(service.getAllTiles());

            case MAGIC:
                if (damage > 0) return hasEnemyInTiles(service.getAllTiles());
                return findMetalArmoredZombieNearTile(centerTile) != null;

            case SPLIT_PEA:
                return hasEnemyInTiles(service.getTilesAheadInRow(centerTile)) ||
                        hasEnemyInTiles(service.getTilesBehindInRow(centerTile));

            case THREE_PEA:
                combinedSight.addAll(service.getThreeRowsTiles(centerTile));
                return hasEnemyInTiles(combinedSight);

            case STAR:
                combinedSight.addAll(service.getStarPatternTiles(centerTile));
                return hasEnemyInTiles(combinedSight);

            case DIAGONAL_PEA:
                combinedSight.addAll(service.getDiagonalTiles(centerTile));
                return hasEnemyInTiles(combinedSight);

            default:
                List<Tile> aheadTiles = service.getTilesAheadInRow(centerTile);
                if (rangeInTiles > 0 && aheadTiles.size() > rangeInTiles) {
                    aheadTiles = aheadTiles.subList(0, rangeInTiles);
                }
                if (hasEnemyInTiles(aheadTiles)) return true;
                if (plant.getPlantType().getFamily() == com.workshop.models.gameModels.enums.PlantCategory.SHOOTER) {
                    for (Tile t : aheadTiles) {
                        if (t.hasGrave()) return true;
                    }
                }
                return false;
        }
    }

    private boolean hasEnemyInTiles(List<Tile> tiles) {
        for (Tile tile : tiles) {
            for (Zombie zombie : tile.getZombies()) {
                if (zombie.getZombieState() != ZombieState.DEAD && !zombie.isHypnotized()) {
                    return true;
                }
            }
        }
        return false;
    }

    private List<Zombie> getAllEnemiesOnBoard() {
        List<Zombie> enemies = new ArrayList<>();
        List<Tile> allTiles = TiledService.getInstance().getAllTiles();
        for (Tile tile : allTiles) {
            for (Zombie zombie : tile.getZombies()) {
                if (!zombie.isHypnotized() && zombie.getZombieState() != ZombieState.DEAD) {
                    enemies.add(zombie);
                }
            }
        }
        return enemies;
    }
    private Zombie findMetalArmoredZombieNearTile(Tile centerTile) {
        if (centerTile == null) return null;
        for (Tile tile : TiledService.getInstance().getTilesInRadius(centerTile, Math.max(1, rangeInTiles))) {
            for (Zombie zombie : tile.getZombies()) {
                if (zombie.isHypnotized() || zombie.getZombieState() == ZombieState.DEAD) continue;

                for (ArmorType armorType : zombie.getArmors()) {
                    if (armorType.isMetallic()) return zombie;
                }
            }
        }
        return null;
    }

    private void removeOneMetalArmor(Zombie zombie) {
        if (zombie.getArmors() == null) return;

        for (ArmorType armorType : zombie.getArmors()) {
            if (armorType.isMetallic()) {
                zombie.getArmors().remove(armorType);
                return;
            }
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
                    com.workshop.models.gameModels.CurrentGameData.postMessage("Pepper-pult's warmth is melting the ice on "
                            + plant2.getPlantType()
                                    .getPlantName() + " at (" + plant2.getColumn() + ", " + plant2.getRow() + ")!");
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
