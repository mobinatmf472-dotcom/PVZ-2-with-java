package models.gameModels.entities.plants.actions;
import models.gameModels.entities.plants.UpgradeSpec;

import models.gameModels.effects.Hypnotized;
import models.gameModels.effects.ZombieFrozen;
import models.gameModels.entities.plants.Plant;
import models.gameModels.entities.tiles.Tile;
import models.gameModels.entities.zombies.Zombie;
import models.gameModels.enums.ExplosionPattern;
import models.gameModels.enums.PlantState;
import models.gameModels.enums.ZombieState;
import services.TiledService;

import java.util.ArrayList;
import java.util.List;

public class TrapExplodeAction implements PlantAction {

    // اینام جدید برای مدیریت افکت‌های ویژه تله‌ها
    public enum TrapSpecial {
        NONE,
        FREEZE_ZOMBIE,
        HYPNOTIZE
    }

    private int damage;
    private int armingDurationTicks;
    private int animationDurationTicks;
    private ExplosionPattern pattern;
    private TrapSpecial specialEffect;

    private int currentTick = 0;
    private boolean isArmed = false;
    private Tile lockedTargetTile = null;

    // ===== فیلدهای ارتقا (Level Up) =====
    private int freezeDurationTicks = ZombieFrozen.DEFAULT_DURATION_TICKS; // Freeze Time +2s
    private int maxTargets = Integer.MAX_VALUE; // حداکثر زامبی‌هایی که تله روی‌شان اثر می‌کند (Tangle Kelp: ۱)
    private int remainingUses = 1;              // Squash با Can crush 2x دو بار له می‌کند

    // سازنده اصلی با پشتیبانی از افکت ویژه
    public TrapExplodeAction(int damage, int armingDurationTicks, int animationDurationTicks, ExplosionPattern pattern, TrapSpecial specialEffect) {
        this.damage = damage;
        this.armingDurationTicks = armingDurationTicks;
        this.animationDurationTicks = animationDurationTicks;
        this.pattern = pattern;
        this.specialEffect = specialEffect;

        // اگر زمان مسلح شدن صفر یا کمتر باشد، گیاه از همان لحظه کاشت آماده کار است
        if (this.armingDurationTicks <= 0) {
            this.isArmed = true;
        }
    }

    // سازنده دوم (Overload) برای تله‌های معمولی که فقط دمیج می‌دهند (مثل Potato Mine)
    public TrapExplodeAction(int damage, int armingDurationTicks, int animationDurationTicks, ExplosionPattern pattern) {
        this(damage, armingDurationTicks, animationDurationTicks, pattern, TrapSpecial.NONE);
    }

    // سازنده سوم: تله‌هایی که فقط روی تعداد محدودی زامبی اثر می‌کنند (مثل Tangle Kelp)
    public TrapExplodeAction(int damage, int armingDurationTicks, int animationDurationTicks, ExplosionPattern pattern, int maxTargets) {
        this(damage, armingDurationTicks, animationDurationTicks, pattern, TrapSpecial.NONE);
        this.maxTargets = maxTargets;
    }

    @Override
    public String update(Plant plant) {
        if (plant.getState() != null && plant.getState() == PlantState.DEAD) {
            return "";
        }

        PlantState effectiveState = plant.getState();
        if (effectiveState == PlantState.HIT) {
            // (Potato Mine fix) being bitten must not freeze the trap logic
            effectiveState = (lockedTargetTile != null) ? PlantState.ACTIONING : PlantState.IDLE;
        }
        switch (effectiveState) {
            case IDLE:
                // فاز اول: مسلح شدن
                if (!isArmed) {
                    currentTick++;
                    if (currentTick >= armingDurationTicks) {
                        isArmed = true;
                        models.gameModels.CurrentGameData.postMessage(plant.getPlantType().getPlantName() + " is now armed and ready!");
                        currentTick = 0; // ریست کردن تایمر برای استفاده در فاز بعدی
                    }
                }
                // فاز دوم: در انتظار طعمه
                else {
                    Tile trigger = findTriggerTile(plant.getTile());
                    if (trigger != null) {
                        this.lockedTargetTile = trigger; // قفل کردن روی خانه‌ای که زامبی در آن دیده شده
                        plant.setState(PlantState.ACTIONING); // شروع انیمیشن پرش یا بیرون آمدن از خاک
                        currentTick = 0;
                    }
                }
                break;

            case ACTIONING:
                currentTick++;
                if (currentTick >= animationDurationTicks) {
                    executeAction(plant);
                    remainingUses--;
                    if (remainingUses > 0) {
                        // Can crush 2x: تله به جای نابودی، دوباره آماده می‌شود
                        currentTick = 0;
                        lockedTargetTile = null;
                        isArmed = true;
                        plant.setState(PlantState.IDLE);
                    } else {
                        plant.dying();
                    } // نابودی تله پس از اعمال اثر
                }
                break;

            default:
                break;
        }
        return "";
    }

    @Override
    public void executeAction(Plant plant) {
        List<Tile> affectedTiles = new ArrayList<>();

        // تعیین خانه‌هایی که باید اثر ببینند بر اساس الگوی انفجار
        if (pattern == ExplosionPattern.DYNAMIC_ADJACENT && lockedTargetTile != null) {
            affectedTiles.add(lockedTargetTile);
        } else {
            affectedTiles = getTargetTiles(plant.getTile());
        }

        // اعمال دمیج یا افکت به «همه» زامبی‌های حاضر در خانه‌های هدف
        // (چند زامبی می‌توانند همزمان روی یک خانه باشند)
        int affectedCount = 0;
        for (Tile tile : affectedTiles) {
            for (Zombie zombie : new ArrayList<>(tile.getZombies())) {

                // تله روی زامبی خودی یا زامبی مرده اثر ندارد
                if (!isValidTrigger(zombie)) continue;

                // محدودیت تعداد هدف (Tangle Kelp: ۱ زامبی، با Targets +1: ۲ زامبی)
                if (affectedCount >= maxTargets) return;
                affectedCount++;

                // ۱. اعمال دمیج
                if (damage > 0) {
                    models.gameModels.CurrentGameData.postMessage(plant.getPlantType().getPlantName() + " triggered and dealt " + damage + " damage!");
                    zombie.takeDamage(damage);
                }

                // ۲. اعمال یخ‌زدگی
                if (specialEffect == TrapSpecial.FREEZE_ZOMBIE) {
                    zombie.addEffect(new ZombieFrozen(freezeDurationTicks));
                    models.gameModels.CurrentGameData.postMessage(plant.getPlantType().getPlantName() + " froze the zombie!");
                }

                // ۳. اعمال هیپنوتیزم
                if (specialEffect == TrapSpecial.HYPNOTIZE) {
                    zombie.setHypnotized(true);
                    models.gameModels.CurrentGameData.postMessage(plant.getPlantType().getPlantName() + " hypnotized the zombie!");
                }
            }
        }
    }

    // متد جستجوی ماشه: بررسی می‌کند که آیا زامبی وارد محدوده خطر شده است یا خیر
    private Tile findTriggerTile(Tile centerTile) {
        if (centerTile == null) return null;

        if (pattern == ExplosionPattern.DYNAMIC_ADJACENT) {
            // اولویت اول: چک کردن خانه خود گیاه
            if (hasValidTrigger(centerTile)) {
                return centerTile;
            }

            // اولویت دوم: چک کردن خانه‌های مجاور
            List<Tile> searchArea = TiledService.getInstance().getAdjacentFrontAndBackTiles(centerTile);
            for (Tile tile : searchArea) {
                if (hasValidTrigger(tile)) {
                    return tile;
                }
            }
        } else {
            // برای الگوهای دیگر
            if (hasValidTrigger(centerTile)) {
                return centerTile;
            }
        }

        return null;
    }

    // چک می‌کند آیا «حداقل یکی» از زامبی‌های خانه ماشه معتبر است
    // (قبلا فقط اولین زامبی چک می‌شد که با چند زامبی روی یک خانه غلط بود)
    private boolean hasValidTrigger(Tile tile) {
        if (tile == null) return false;
        for (Zombie zombie : tile.getZombies()) {
            if (isValidTrigger(zombie)) return true;
        }
        return false;
    }

    // متد کمکی برای بررسی اینکه آیا زامبیِ روی این خانه قابل هدف‌گیری هست یا نه
    private boolean isValidTrigger(Zombie zombie) {
        // ۱. زامبی نباید مرده باشد
        if (zombie.getZombieState() != null && zombie.getZombieState() == ZombieState.DEAD) {
            return false;
        }

        // ۲. زامبی‌های پرنده نباید توی تله‌های زمینی یا آبی بیفتند
        if (zombie.getZombieState() == ZombieState.FLYING) {
            return false;
        }

        // ۳. تله با زامبی خودی (هیپنوتیزم‌شده) فعال نمی‌شود
        if (zombie.isHypnotized()) {
            return false;
        }

        return true;
    }

    // استخراج خانه‌های هدف برای تله‌هایی که الگوی ثابت دارند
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

            default:
                targets.add(centerTile);
                break;
        }

        return targets;
    }

    @Override
    public void applyBuff(String buffType) {
        if (buffType.equals("INSTANT_ARM")) {
            this.isArmed = true;
            this.currentTick = this.armingDurationTicks; // برای اطمینان از رد شدن تایمر
        }
    }

    // اعمال ارتقای لول روی فیلدهای تله

    @Override
    public void applyLevelUpgrade(Plant plant, UpgradeSpec upgrade) {
        this.damage += upgrade.dmg_chg;

        if (upgrade.special_modifier == null) return;
        switch (upgrade.special_modifier) {
            case "Arm Time -1s": // Primal Potato Mine
                this.armingDurationTicks = Math.max(0, this.armingDurationTicks - 10);
                break;
            case "Arm Time -3s": // Potato Mine
                this.armingDurationTicks = Math.max(0, this.armingDurationTicks - 30);
                break;
            case "Freeze Time +2s": // Iceberg Lettuce
                this.freezeDurationTicks += 20;
                break;
            case "Can crush 2x": // Squash لول ۴
                this.remainingUses = 2;
                break;
            case "Targets +1": // Tangle Kelp لول ۳
                if (this.maxTargets != Integer.MAX_VALUE) {
                    this.maxTargets++;
                }
                break;
        }
    }
}
