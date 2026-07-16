package models.gameModels.entities.plants.actions;
import models.gameModels.entities.plants.UpgradeSpec;

import models.gameModels.entities.Sun;
import models.gameModels.entities.plants.Plant;
import models.gameModels.entities.tiles.Tile;
import models.gameModels.entities.zombies.Zombie;
import models.gameModels.enums.PlantState;
import models.gameModels.enums.SunType;
import services.TiledService;

import java.util.List;

public class WallNutAction implements PlantAction {

    public enum ReactionType {
        REFLECT_DAMAGE,
        SHIFT_LANE,
        DROP_SUN,
        EXPLODE_ON_DEATH,
        ATTRACT_ZOMBIES
    }

    private ReactionType type;
    private int effectValue;

    // متغیرهای جدید برای مدیریت زمان در آپدیت
    private int reactionDurationTicks;
    private int currentTick = 0;

    // شمارنده پالس جذب برای Sweet Potato
    private int attractTick = 0;

    // ذخیره موقت زامبی‌ای که گاز گرفته تا موقع executeAction بتونیم روش تاثیر بذاریم
    private Object lastAttacker;

    public WallNutAction(ReactionType type, int effectValue, int reactionDurationTicks) {
        this.type = type;
        this.effectValue = effectValue;
        this.reactionDurationTicks = reactionDurationTicks;
    }

    // این متد فقط ماشه رو می‌کشه و استیت رو عوض می‌کنه
    public void onTakeDamage(Plant plant, Object attacker, int damageAmount) {
        if (plant.getState() != null && plant.getState() == PlantState.DEAD) {
            return;
        }

        // فقط در صورتی واکنش نشون میده که قبلاً در حال انجام واکنش دیگه‌ای نباشه
        if (plant.getState() == PlantState.IDLE) {
            this.lastAttacker = attacker;
            plant.setState(PlantState.ACTIONING);
            this.currentTick = 0;
        }
    }

    @Override
    public String update(Plant plant) {
        if (plant.getState() != null && plant.getState() == PlantState.DEAD) {
            return "";
        }

        // Sweet Potato: جذب دوره‌ای زامبی‌های لاین‌های مجاور به لاین خودش
        if (type == ReactionType.ATTRACT_ZOMBIES) {
            attractTick++;
            if (attractTick >= reactionDurationTicks) {
                attractTick = 0;
                attractZombies(plant);
            }
            return "";
        }

        // Garlic: تشخیص خودکار زامبی‌ای که مشغول گاز زدن گیاه است
        if (type == ReactionType.SHIFT_LANE && plant.getState() == PlantState.IDLE) {
            Zombie eater = findEater(plant);
             if (eater != null) {
                this.lastAttacker = eater;
                plant.setState(PlantState.ACTIONING);
                this.currentTick = 0;
            }
        }

        // آپدیت زمان‌بندی واکنش
        switch (plant.getState()) {
            case ACTIONING:
                currentTick++;
                if (currentTick >= reactionDurationTicks) {
                    // زمان واکنش تموم شد، حالا تاثیرش رو اعمال کن
                    executeAction(plant);

                    // ریست کردن و برگشتن به حالت عادی
                    currentTick = 0;
                    plant.setState(PlantState.IDLE);
                    lastAttacker = null;
                }
                break;

            default:
                break;
        }
        return "";
    }

    @Override
    public void executeAction(Plant plant) {
        // اطمینان از اینکه مهاجم حتماً زامبی است و هیپنوتیزم نشده است
        boolean isEnemyZombie = (lastAttacker instanceof Zombie) && !((Zombie) lastAttacker).isHypnotized();

        switch (type) {
            case REFLECT_DAMAGE:
                if (isEnemyZombie) {
                    models.gameModels.CurrentGameData.postMessage("Endurian reflected " + effectValue + " damage back!");
                    ((Zombie) lastAttacker).takeDamage(effectValue);
                }
                break;

            case SHIFT_LANE:
                if (isEnemyZombie) {
                    models.gameModels.CurrentGameData.postMessage("Garlic forced zombie to change lane!");
                    // اگر متد تغییر لاین در کلاس زامبی آماده است، آن را از کامنت خارج کنید:
                    ((Zombie) lastAttacker).shiftLane();
                }
                break;

            case DROP_SUN:
                models.gameModels.CurrentGameData.postMessage("Sun Bean dropped " + effectValue + " suns!");
                for (int i = 0; i < 5; i++) {
                    new Sun(plant.getTile(), 5.0f, SunType.NORMAL, true);
                }
                break;

            default:
                break;
        }
    }

    // متدی که در لحظه صفر شدن جان گیاه، از کلاس Plant باید صدا زده شود
    // پیدا کردن زامبی‌ای که مشغول خوردن این گیاه است (برای Garlic)
    private Zombie findEater(Plant plant) {
        if (plant.getTile() == null) return null;
        for (Zombie zombie : plant.getTile().getZombies()) {
            if (zombie.isHypnotized()) continue;
            if (zombie.getZombieState() == models.gameModels.enums.ZombieState.DEAD) continue;
            if (zombie.getTarget() == plant) return zombie;
        }
        return null;
    }

    // Sweet Potato: کشیدن زامبی‌های لاین‌های دیگر به لاین خودش
    private void attractZombies(Plant plant) {
        if (plant.getTile() == null) return;
        int myRow = plant.getTile().getRow();
        for (Tile tile : TiledService.getInstance().getTilesInRadius(plant.getTile(), Math.max(1, effectValue))) {
            if (tile.getRow() == myRow) continue;
            for (Zombie zombie : new java.util.ArrayList<>(tile.getZombies())) {
                if (zombie.isHypnotized()) continue;
                if (zombie.getZombieState() == models.gameModels.enums.ZombieState.DEAD) continue;
                zombie.moveToRow(myRow);
                models.gameModels.CurrentGameData.postMessage("Sweet Potato pulled a zombie into its lane!");
            }
        }
    }

    // اتصال به هوک مرگ گیاه (Explode-o-nut از اینجا منفجر می‌شود)
    @Override
    public void onPlantDeath(Plant plant) {
        onDeath(plant);
    }

    public void onDeath(Plant plant) {
        // تغییر استیت به مرده
        plant.setState(PlantState.DEAD);

        // اگر نوع گیاه انفجاری است، به اطراف دمیج بزن
        if (type == ReactionType.EXPLODE_ON_DEATH) {
            models.gameModels.CurrentGameData.postMessage("Explode-o-nut died! Exploding for " + effectValue + " damage!");

            // استخراج خانه‌های ۳x۳ اطراف گیاه
            List<Tile> affectedTiles = TiledService.getInstance().getTilesIn3x3Area(plant.getTile());

            for (Tile tile : affectedTiles) {
                // انفجار باید به «همه» زامبی‌های روی هر خانه دمیج بزند نه فقط اولین زامبی
                for (Zombie zombie : new java.util.ArrayList<>(tile.getZombies())) {

                    // اعمال دمیج فقط به زامبی‌های دشمن (فیلتر کردن یار خودی)
                    if (!zombie.isHypnotized()) {
                        zombie.takeDamage(effectValue);
                    }
                }
            }
        }
    }

    // اعمال ارتقای لول روی فیلدهای واکنش دیوار دفاعی
    @Override
    public void applyLevelUpgrade(Plant plant, UpgradeSpec upgrade) {
        // Reflect Dmg +5 (Endurian) و Explode Dmg +200 (Explode-o-nut) در dmg_chg ذخیره شده‌اند
        this.effectValue += upgrade.dmg_chg;

        if ("Sun Drop +5".equals(upgrade.special_modifier)) { // Sun Bean
            this.effectValue += 5;
        }
        // hp_chg ها (HP +1000 و ...) در خود Plant اعمال می‌شوند
    }
}