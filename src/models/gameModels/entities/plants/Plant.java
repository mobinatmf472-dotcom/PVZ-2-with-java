package models.gameModels.entities.plants;

import models.gameModels.effects.Effect;
import models.gameModels.entities.CombatLivings;
import models.gameModels.entities.GridObject;
import models.gameModels.entities.Living;
import models.gameModels.entities.plants.actions.PlantAction;
import models.gameModels.entities.plants.foodEffects.PlantFoodEffect;
import models.gameModels.entities.tiles.Tile;
import models.gameModels.enums.PlantState;
import models.gameModels.enums.PlantTag;

import java.util.ArrayList;
import java.util.List;

public class Plant extends CombatLivings implements GridObject {
    private Tile tile;
    private List<PlantTag> tags = new ArrayList<>();
    private final PlantAction action;
    private final PlantFoodEffect plantFoodEffect;
    private List<Effect> effects = new ArrayList<>(); // مقداردهی اولیه برای جلوگیری از ارور NullPointer
    private PlantState state = PlantState.IDLE; // استیت پیش‌فرض
    private int sunCost;
    private Spect spect;
    private final String plantType;

    // اضافه کردن متغیر جان (HP) - مقداردهی اولیه آن را می‌توانید از طریق spect انجام دهید
    private int hitPoints;

    // متغیرهای مدیریت وضعیت دریافت ضربه (Hit)
    private PlantState previousState;
    private int hitDurationTicks = 10;
    private int currentHitTick = 0;

    public Plant(PlantAction action, PlantFoodEffect plantFoodEffect, String plantType) {
        this.action = action;
        this.plantFoodEffect = plantFoodEffect;
        this.plantType = plantType;
    }

    @Override
    public Tile getTile() {
        return tile; // اصلاح شده تا به جای null، تایل خودش رو برگردونه
    }


    public void applyFoodEffect(){
        if (plantFoodEffect != null) {
            plantFoodEffect.applyFoodEffect(this);
        }
    }

    // متد دریافت دمیج
    public void takeDamage(int damage) {
        if (state != null && state == PlantState.DEAD) {
            return;
        }

        this.hitPoints -= damage;

        if (this.hitPoints <= 0) {
            dying();
        } else {
            // اگر از قبل در حال ضربه خوردن نبود، استیت قبلیش رو ذخیره می‌کنیم
            if (this.state != PlantState.HIT) {
                this.previousState = this.state;
            }
            this.state = PlantState.HIT;
            this.currentHitTick = 0; // شروع تایمر انیمیشن ضربه
        }
    }

    // متد مرگ گیاه
    private void dying() {
        this.state = PlantState.DEAD;
        System.out.println(plantType + " died!");
        // لاجیک‌های اضافی مثل پاک شدن از روی تایل رو اینجا می‌تونید بنویسید
    }

    // متد مدیریت زمان‌بندی انیمیشن ضربه
    private void updateHit() {
        if (state == PlantState.HIT) {
            currentHitTick++;

            if (currentHitTick >= hitDurationTicks) {
                // برگشت به استیت قبلی یا استیت پیش‌فرض (IDLE)
                if (previousState != null) {
                    state = previousState;
                } else {
                    state = PlantState.IDLE;
                }
                currentHitTick = 0;
            }
        }
    }

    public void update(){
        // ۱. توقف کامل آپدیت در صورت مرگ گیاه
        if (state != null && state == PlantState.DEAD) {
            return;
        }

        // ۲. آپدیت تایمر انیمیشن ضربه
        updateHit();

        // ۳. فریز کردن عملکرد اکشن‌ها در حین انیمیشن ضربه (اختیاری اما استاندارد)
        if (state == PlantState.HIT) {
            return;
        }

        updateEffects();

        // ۵. اجرای منطق اصلی (اکشنِ) گیاه
        if (action != null) {
            action.update(this);
        }
    }

    public void updateProfile(){
    }

    public List<Effect> getEffects() {
        return effects;
    }

    public PlantState getState() {
        return state;
    }

    public void setState(PlantState state) {
        this.state = state;
    }

    public List<PlantTag> getTags() {
        return tags;
    }

    public int getSunCost() {
        return sunCost;
    }

    public Spect getSpect() {
        return spect;
    }
}