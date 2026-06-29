package models.gameModels.entities.plants.actions;

import models.gameModels.entities.Sun;
import models.gameModels.entities.plants.Plant;
import models.gameModels.enums.PlantState;
import models.gameModels.enums.SunType;

public class WallNutAction implements PlantAction {

    public enum ReactionType {
        REFLECT_DAMAGE,
        SHIFT_LANE,
        DROP_SUN,
        EXPLODE_ON_DEATH
    }

    private ReactionType type;
    private int effectValue;

    // متغیرهای جدید برای مدیریت زمان در آپدیت
    private int reactionDurationTicks;
    private int currentTick = 0;

    // ذخیره موقت زامبی‌ای که گاز گرفته تا موقع executeAction بتونیم روش تاثیر بذاریم
    private Object lastAttacker;

    public WallNutAction(ReactionType type, int effectValue, int reactionDurationTicks) {
        this.type = type;
        this.effectValue = effectValue;
        this.reactionDurationTicks = reactionDurationTicks;
    }

    // این متد فقط ماشه رو می‌کشه و استیت رو عوض می‌کنه
    public void onTakeDamage(Plant plant, Object attacker, int damageAmount) {
        if (plant.getState() != null && plant.getState().toString().equals("DEAD")) {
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
    public void update(Plant plant) {
        if (plant.getState() != null && plant.getState().toString().equals("DEAD")) {
            return;
        }

        // حالا آپدیت مثل بقیه کلاس‌ها زمان‌بندی رو هندل می‌کنه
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
    }

    @Override
    public void executeAction(Plant plant) {
        switch (type) {
            case REFLECT_DAMAGE:
                if (lastAttacker != null) {
                    System.out.println("Endurian reflected " + effectValue + " damage back!");
                    // ((Zombie) lastAttacker).takeDamage(effectValue);
                }
                break;

            case SHIFT_LANE:
                if (lastAttacker != null) {
                    System.out.println("Garlic forced zombie to change lane!");
                    // ((Zombie) lastAttacker).shiftLane();
                }
                break;

            case DROP_SUN:
                System.out.println("Sun Bean dropped " + effectValue + " suns!");
                for (int i=0; i <5;i++) {
                    new Sun(plant.getTile(), 5.0f, SunType.NORMAL, true);
                }
                break;

            default:
                break;
        }
    }

    public void onDeath(Plant plant) {
        plant.setState(PlantState.DEAD);

        if (type == ReactionType.EXPLODE_ON_DEATH) {
            System.out.println("Explode-o-nut died! Exploding for " + effectValue + " damage!");
            // لاجیک مستقل اعمال دمیج مساحتی
        }
    }
}