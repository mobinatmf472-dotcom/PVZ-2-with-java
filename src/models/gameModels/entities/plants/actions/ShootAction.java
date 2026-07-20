package models.gameModels.entities.plants.actions;
import models.gameModels.entities.plants.UpgradeSpec;

import models.gameModels.Vec2;
import models.gameModels.entities.plants.Plant;
import models.gameModels.entities.projectile.PlantProjectile;
import models.gameModels.entities.tiles.Tile;
import models.gameModels.entities.zombies.Zombie;
import models.gameModels.enums.ArmorType;
import models.gameModels.enums.PlantProjectileType;
import models.gameModels.enums.PlantState;
import models.gameModels.enums.ZombieState;
import services.TiledService;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class ShootAction implements PlantAction {

    // ویژگی‌های اصلی
    private int coolDownInTicks;
    private int animationDurationTicks;
    private PlantProjectileType plantProjectileType;
    private int damage;

    // ویژگی‌های سیستم رگبار (Burst Fire)
    private int burstCount;
    private int burstDelayTicks;
    private int burstTickTimer = 0;
    private int shotsFired = 0;

    // ویژگی‌های سیستم پرتابه جایگزین (شانس‌دار)
    private PlantProjectileType altProjectileType = null;
    private int altDamage = 0;
    private int altProbability = 0;

    private int currentTick = 0;

    // ===== فیلدهای ارتقا (Level Up) =====
    private int pierceCount = 0;            // تعداد زامبی‌های اضافه که تیر از آنها عبور می‌کند (Cactus)
    private int splashDamage = 0;           // آسیب مساحتی (Melon-pult / Winter Melon)
    private int rangeInTiles = -1;          // برد بر حسب خانه (-1 یعنی نامحدود)
    private int chillDurationTicks = 50;    // مدت کند شدن زامبی (Snow Pea / Winter Melon)
    private boolean prioritizeStrongestTarget = false; // Electric Blueberry لول ۳
    private int warmthRadius = 1;           // شعاع گرمای Pepper-pult
    private int warmthTick = 0;
    private int lifespanBonusTicks = 0;     // Lifespan +10s شروم‌ها
    private boolean plantLinkedStateInitialized = false;

    // ۱. سازنده کامل (دارای رگبار + پرتابه جایگزین)
    public ShootAction(int coolDownInTicks, int animationDurationTicks, PlantProjectileType plantProjectileType, int damage,
                       int burstCount, int burstDelayTicks,
                       PlantProjectileType altProjectileType, int altDamage, int altProbability) {
        this.coolDownInTicks = coolDownInTicks;
        this.animationDurationTicks = animationDurationTicks;
        this.plantProjectileType = plantProjectileType;
        this.damage = damage;
        this.burstCount = burstCount;
        this.burstDelayTicks = burstDelayTicks;
        this.altProjectileType = altProjectileType;
        this.altDamage = altDamage;
        this.altProbability = altProbability;

        // مقداردهی خودکار بر اساس نوع پرتابه
        if (plantProjectileType == PlantProjectileType.SPIKE) {
            this.pierceCount = 2; // کاکتوس: عبور از ۳ زامبی (۱ اصابت + ۲ عبور)
        }
        if (plantProjectileType == PlantProjectileType.SPORE) {
            this.rangeInTiles = 3; // برد کوتاه Puff-shroom / Sea-shroom
        }
        if (plantProjectileType == PlantProjectileType.FUME) {
            this.rangeInTiles = 4; // برد مه Fume-shroom
        }
        if (plantProjectileType == PlantProjectileType.MAGIC) {
            this.rangeInTiles = 2; // شعاع کار آهن‌ربا
        }
        if (plantProjectileType == PlantProjectileType.MELON || plantProjectileType == PlantProjectileType.WINTER_MELON) {
            this.splashDamage = 40; // آسیب مساحتی پایه هندوانه
        }
    }

    // ۲. سازنده مخصوص رگبار (بدون پرتابه جایگزین) - مثلا Repeater
    public ShootAction(int coolDownInTicks, int animationDurationTicks, PlantProjectileType plantProjectileType, int damage, int burstCount, int burstDelayTicks) {
        this(coolDownInTicks, animationDurationTicks, plantProjectileType, damage, burstCount, burstDelayTicks, null, 0, 0);
    }

    // ۳. سازنده مخصوص پرتابه جایگزین (بدون رگبار) - مثلا Kernel-pult
    public ShootAction(int coolDownInTicks, int animationDurationTicks, PlantProjectileType primaryType, int primaryDamage, PlantProjectileType altType, int altDamage, int altProbability) {
        this(coolDownInTicks, animationDurationTicks, primaryType, primaryDamage, 1, 0, altType, altDamage, altProbability);
    }

    // ۴. سازنده معمولی (تک شلیک ساده) - مثلا Peashooter
    public ShootAction(int coolDownInTicks, int animationDurationTicks, PlantProjectileType plantProjectileType, int damage) {
        this(coolDownInTicks, animationDurationTicks, plantProjectileType, damage, 1, 0, null, 0, 0);
    }

    // اعمال تغییرات و ارتقاهای دائمی روی گیاه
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
                this.coolDownInTicks = Math.max(1, this.coolDownInTicks / 2);
                break;
            case "PIERCE_UP":
                this.pierceCount += 2; // Cactus plant food: shots pierce through 2 extra zombies
                break;
            case "BUTTER_PROBABILITY_UP":
                this.altProbability += 5; // ارتقای لول آپ برای Kernel-pult
                break;
            // میتوانید باف‌های دیگری هم اینجا اضافه کنید
        }
    }

    @Override
    public String update(Plant plant) {
        if (plant.getState() != null && plant.getState() == PlantState.DEAD) return "";

        // مقداردهی طول عمر محدود شروم‌ها (فقط یک بار)
        initPlantLinkedState(plant);

        // گرمای Pepper-pult: هر ۲ ثانیه یخ گیاهان اطراف را آب می‌کند
        if (plantProjectileType == PlantProjectileType.PEPPER) {
            warmthTick++;
            if (warmthTick >= 20) {
                warmthTick = 0;
                applyWarmth(plant);
            }
        }

        switch (plant.getState()) {
            case ACTIONING:
                burstTickTimer++;

                if (burstTickTimer >= burstDelayTicks) {
                    executeAction(plant);
                    shotsFired++;
                    burstTickTimer = 0;

                    if (shotsFired >= burstCount) {
                        shotsFired = 0;
                        plant.setState(PlantState.IDLE);
                    }
                }
                break;

            default:
                if (canSeeTarget(plant)) {
                    currentTick++;
                    if (currentTick >= coolDownInTicks) {
                        currentTick = 0;
                        burstTickTimer = burstDelayTicks;
                        plant.setState(PlantState.ACTIONING);
                        // to debug
                        return plant.getPlantType().getPlantName() + " has shooted";
                    }
                } else {
                    currentTick = 0;
                }
                break;
        }
        return "";
    }

    @Override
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

    /** Split Pea: forward shot only as the first shot, backward shot whenever a zombie is behind */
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

    /** Lightning: hits a random zombie (or the strongest one with Target Priority Up) anywhere on the board */
    private void executeLightning() {
        List<Zombie> allEnemies = getAllEnemiesOnBoard();
        if (allEnemies.isEmpty()) return;

        Zombie target;
        if (prioritizeStrongestTarget) {
            // Target Priority Up: the strongest zombie becomes the target
            target = allEnemies.get(0);
            for (Zombie z : allEnemies) {
                if (z.getHp() > target.getHp()) target = z;
            }
        } else {
            target = allEnemies.get(new Random().nextInt(allEnemies.size()));
        }
        target.takeDamage(damage);
    }

    /** Magic: Caulipower hypnotizes the strongest zombie; Magnet-shroom removes metal armor */
    private void executeMagic(Tile startTile) {
        if (damage > 0) {
            // Caulipower: its magic hypnotizes the strongest zombie on the board (no projectile)
            List<Zombie> magicEnemies = getAllEnemiesOnBoard();
            Zombie hypnoTarget = null;
            for (Zombie z : magicEnemies) {
                if (z.isHypnotized() || z.getZombieState() == ZombieState.DEAD) continue;
                if (hypnoTarget == null || z.getHp() > hypnoTarget.getHp()) hypnoTarget = z;
            }
            if (hypnoTarget != null) {
                hypnoTarget.setHypnotized(true);
                models.gameModels.CurrentGameData.postMessage("Caulipower hypnotized a " + hypnoTarget.getType().getZombieName() + "!");
            }
            return;
        }
        // Magnet-shroom: detach metal armor (bucket/helmet/chainmail) from a zombie
        Zombie armoredTarget = findMetalArmoredZombieNearTile(startTile);
        if (armoredTarget != null) {
            removeOneMetalArmor(armoredTarget);
            models.gameModels.CurrentGameData.postMessage("Magnet-shroom disarmed a zombie (metal armor removed)!");
        }
    }

    private void spawnProj(Tile startTile, Vec2 customSpeed) {
        PlantProjectileType typeToShoot = this.plantProjectileType;
        int damageToDeal = this.damage;

        // سیستم شانس برای پرتابه جایگزین
        if (this.altProjectileType != null) {
            int rand = new Random().nextInt(100);
            if (rand < this.altProbability) {
                typeToShoot = this.altProjectileType;
                damageToDeal = this.altDamage;
            }
        }

        PlantProjectile newProjectile = new PlantProjectile(startTile, typeToShoot, damageToDeal, customSpeed);

        // اعمال تنظیمات ارتقاها روی پرتابه
        if (pierceCount > 0) newProjectile.setPierceRemaining(pierceCount);
        if (splashDamage > 0) newProjectile.setSplashDamage(splashDamage);
        if (rangeInTiles > 0) newProjectile.setMaxTravelTiles(rangeInTiles);
        if (typeToShoot == PlantProjectileType.SNOW_PEA || typeToShoot == PlantProjectileType.WINTER_MELON) {
            newProjectile.setEffectDurationTicks(chillDurationTicks);
        }
        // models.Game.getCurrentGameData().getProjectiles().add(newProjectile);
    }

    private boolean canSeeTarget(Plant plant) {
        Tile centerTile = plant.getTile();
        TiledService service = TiledService.getInstance();
        List<Tile> combinedSight = new ArrayList<>();

        switch (plantProjectileType) {
            case LIGHTNING:
            case HOMING_SPIKE:
                return hasEnemyInTiles(service.getAllTiles());

            case MAGIC:
                // آهن‌ربا فقط وقتی زامبی با زره فلزی در بردش باشد فعال می‌شود
                if (damage > 0) return hasEnemyInTiles(service.getAllTiles()); // Caulipower: any zombie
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
                // برد محدود (Range): فقط چند خانه اول جلو دیده می‌شود
                if (rangeInTiles > 0 && aheadTiles.size() > rangeInTiles) {
                    aheadTiles = aheadTiles.subList(0, rangeInTiles);
                }
                return hasEnemyInTiles(aheadTiles);
        }
    }

    private boolean hasEnemyInTiles(List<Tile> tiles) {
        for (Tile tile : tiles) {
            // باید «همه» زامبی‌های خانه چک شوند نه فقط اولین زامبی (ممکن است اولی هیپنوتیزم باشد)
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
            // همه زامبی‌های هر خانه (ممکن است چند زامبی روی یک خانه باشند)
            for (Zombie zombie : tile.getZombies()) {
                if (!zombie.isHypnotized() && zombie.getZombieState() != ZombieState.DEAD) {
                    enemies.add(zombie);
                }
            }
        }
        return enemies;
    }

    // اعمال ارتقای لول روی فیلدهای این اکشن (هر ثانیه = ۱۰ تیک)

    // مقداردهی اولیه وابسته به خود گیاه (فقط یک بار، اولین آپدیت بعد از کاشت)
    // ===== Magnet-shroom (خلع سلاح) =====

    private boolean isMetalArmor(ArmorType armorType) {
        return armorType == ArmorType.HELMET || armorType == ArmorType.BUCKET || armorType == ArmorType.CHAIN_MAIL;
    }
    private Zombie findMetalArmoredZombieNearTile(Tile centerTile) {
        if (centerTile == null) return null;
        for (Tile tile : TiledService.getInstance().getTilesInRadius(centerTile, Math.max(1, rangeInTiles))) {
            for (Zombie zombie : tile.getZombies()) {
                if (zombie.isHypnotized() || zombie.getZombieState() == ZombieState.DEAD) continue;

                // از آرمورهای زامبی استفاده می‌کنیم
                for (ArmorType armorType : zombie.getArmors()) {
                    // 🌟 جادوی Enum: الان خیلی تمیز شد!
                    if (armorType.isMetallic()) return zombie;
                }
            }
        }
        return null;
    }

    private void removeOneMetalArmor(Zombie zombie) {
        if (zombie.getArmors() == null) return;

        // پیدا کردن اولین زره فلزی برای حذف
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
            plant.setLifespanTicks(600 + lifespanBonusTicks); // طول عمر ۶۰ ثانیه شروم‌ها
        }
    }

    // گرمای Pepper-pult: آب کردن یخِ گیاهانِ خانه‌های اطراف
    private void applyWarmth(Plant plant) {
        if (plant.getTile() == null) return;
        for (Tile tile : TiledService.getInstance().getTilesInRadius(plant.getTile(), warmthRadius)) {
            for (Plant p : tile.getPlants()) {
                models.gameModels.effects.PlantFrozen frozenEffect = p.getFrozenEffect();
                if (frozenEffect != null) {
                    models.gameModels.CurrentGameData.postMessage("Pepper-pult's warmth is melting the ice on "
                            + p.getPlantType().getPlantName() + " at (" + p.getColumn() + ", " + p.getRow() + ")!");
                    frozenEffect.melt(p); // melt() also posts the ice-melted detail message
                }
            }
        }
    }

    @Override
    public void applyLevelUpgrade(Plant plant, UpgradeSpec upgrade) {
        // Dmg +X
        this.damage += upgrade.dmg_chg;

        // interval_chg is in seconds; every second = 10 ticks
        if (upgrade.interval_chg != 0) {
            this.coolDownInTicks = Math.max(1, this.coolDownInTicks + (int) Math.round(upgrade.interval_chg * 10));
        }

        if (upgrade.special_modifier == null) return;
        applySpecialModifier(plant, upgrade.special_modifier);
    }

    /** cooldown / attack-speed related special modifiers; returns true when handled */
    private boolean applyAttackSpeedModifier(String specialModifier) {
        switch (specialModifier) {
            case "Atk Speed +10%": // Starfruit / Phat Beet
                this.coolDownInTicks = Math.max(1, (int) Math.round(this.coolDownInTicks * 0.9));
                return true;
            case "Atk Speed +15%": // Cabbage-pult
                this.coolDownInTicks = Math.max(1, (int) Math.round(this.coolDownInTicks * 0.85));
                return true;
            case "Charge Time -1s": // Citron
            case "Regen -1s": // Bowling Bulb
                this.coolDownInTicks = Math.max(1, this.coolDownInTicks - 10);
                return true;
            default:
                return false;
        }
    }

    /** the rest of the per-plant special upgrade modifiers */
    private void applySpecialModifier(Plant plant, String specialModifier) {
        if (applyAttackSpeedModifier(specialModifier)) return;
        switch (specialModifier) {
            case "Butter +5%": // Kernel-pult
                this.altProbability += 5;
                break;
            case "Dmg/Tick +5": // Goo Peashooter
                this.damage += 5;
                break;
            case "Pierce +1": // Cactus: pierces one more zombie
                this.pierceCount++;
                break;
            case "Range +1 Tile": // Sea-shroom / Puff-shroom / Fume-shroom
                if (this.rangeInTiles > 0) {
                    this.rangeInTiles++;
                }
                break;
            case "Chill Time +2s": // Snow Pea
                this.chillDurationTicks += 20;
                break;
            case "AoE Dmg +15": // Melon-pult / Winter Melon
                this.splashDamage += 15;
                break;
            case "Lifespan +10s": // Sea-shroom / Puff-shroom
                if (plant.getLifespanTicks() > 0) {
                    plant.addLifespanTicks(100);
                } else {
                    this.lifespanBonusTicks += 100;
                }
                break;
            case "Target Priority Up": // Electric Blueberry
                this.prioritizeStrongestTarget = true;
                break;
            case "Warmth Radius +1": // Pepper-pult
                this.warmthRadius++;
                break;
            case "Plant Food Chance +5%": // Mega Gatling Pea
                plant.addPlantFoodChanceBonus(5);
                break;
        }
    }
}
