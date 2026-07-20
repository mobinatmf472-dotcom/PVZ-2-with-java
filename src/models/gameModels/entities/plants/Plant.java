package models.gameModels.entities.plants;

import ObjectDTO.PlantDTO;
import models.enums.messages.GameMechanismMessages;
import models.gameModels.effects.Effect;
import models.gameModels.effects.PlantFrozen;
import models.gameModels.entities.CombatLivings;
import models.gameModels.entities.GridObject;
import models.gameModels.entities.Living;
import models.gameModels.entities.plants.actions.PlantAction;
import models.gameModels.entities.plants.foodEffects.PlantFoodEffect;
import models.gameModels.entities.tiles.Tile;
import models.gameModels.enums.PlantState;
import models.gameModels.enums.PlantTag;
import models.gameModels.enums.PlantType;

import java.util.ArrayList;
import java.util.List;

public class Plant extends CombatLivings implements GridObject {

    private Tile tile;
    private final List<PlantTag> tags;
    private final PlantAction action;
    private final PlantFoodEffect plantFoodEffect;
    private List<Effect> effects = new ArrayList<>(); // مقداردهی اولیه برای جلوگیری از ارور NullPointer
    private PlantState state = PlantState.IDLE; // استیت پیش‌فرض
    private int sunCost;
    private Spect spect;
    private final PlantType plantType;

    // لول فعلی گیاه (ارتقاها به صورت تجمعی از لول ۲ به بعد اعمال می‌شوند)
    private int level = 1;
    // مجموع تغییرات recharge ناشی از ارتقاها (بر حسب ثانیه)
    private double rechargeModifier = 0;
    // طول عمر محدود بر حسب تیک (-1 یعنی نامحدود؛ مثل Puff-shroom / Sea-shroom)
    private int lifespanTicks = -1;
    private int ageTicks = 0;
    // شانس اضافه دراپ Plant Food (ارتقای Mega Gatling Pea)
    private int plantFoodChanceBonus = 0;
    private int savedRow = -1;
    private int savedCol = -1;

    // متغیرهای مدیریت وضعیت دریافت ضربه (Hit)
    private PlantState previousState;
    private int hitDurationTicks = 10;
    private int currentHitTick = 0;
    private int armorPoints = 0; // متغیر جدید برای زره

    public Plant(int firstHp,PlantAction action, PlantType plantType, List<PlantTag> tags) {
        super(firstHp);
        this.action = action;
        this.plantFoodEffect = plantType.createFoodEffect();
        this.plantType = plantType;
        this.tags=tags;
        // 🌟 هزینه کاشت از ستون Cost فایل اکسل (داخل اینام PlantType)
        this.sunCost = plantType.getSunCost();

        // مینت‌ها طول عمر کوتاهی دارند (۵ ثانیه) و بعد از آن خودشان از بین می‌روند
        if (plantType.isMint()) {
            this.lifespanTicks = 50;
        }
    }

    @Override
    public Tile getTile() {
        return tile; // اصلاح شده تا به جای null، تایل خودش رو برگردونه
    }


    public void addArmor(int armorValue) {
        this.armorPoints += armorValue;
        // اینجا می‌تونی بگی که گرافیک گیاه هم به حالت زره‌دار تغییر کنه
    }

    // آپدیت کردن متد دریافت دمیج
    public void takeDamage(int damage) {
        if (state != null && state == PlantState.DEAD) {
            return;
        }

        // ۱. اول دمیج رو از زره کم می‌کنیم
        if (this.armorPoints > 0) {
            if (damage >= this.armorPoints) {
                damage -= this.armorPoints; // باقی‌مانده دمیج بعد از شکستن زره
                this.armorPoints = 0;
                // اینجا می‌تونی گرافیک رو به حالت بدون زره برگردونی
            } else {
                this.armorPoints -= damage;
                damage = 0; // زره همه دمیج رو جذب کرد
            }
        }

        // ۲. اگر هنوز دمیجی باقی مونده بود، از جان اصلی کم می‌کنیم
        if (damage > 0) {
            this.hp -= damage;
        }

        // ۳. بررسی مرگ و اجرای انیمیشن ضربه
        if (this.hp <= 0) {
            return;
        } else {
            if (this.state != PlantState.HIT) {
                this.previousState = this.state;
            }
            this.state = PlantState.HIT;
            this.currentHitTick = 0;
        }
    }
    // متد مرگ گیاه
    public void dying() {
        die();
        this.state = PlantState.DEAD;

        // شمارش گیاهان از دست رفته (برای مرحله ویژه «از دست نده»)
        // هر نوع از بین رفتن (خورده شدن، غرق شدن، پایان عمر شروم‌ها) حساب می‌شود // to complete
        if (models.gameModels.CurrentGameData.getCurrentGameData() != null) {
            models.gameModels.CurrentGameData.getCurrentGameData().increasePlantsLost();
        }

        // خبر دادن به اکشن گیاه (Explode-o-nut / Torchwood AoE on Death)
        if (action != null) {
            action.onPlantDeath(this);
        }
        // لاجیک‌های اضافی مثل پاک شدن از روی تایل رو اینجا می‌تونید بنویسید

        // 🌟 هوک استراتژی: خبر دادن مرگ گیاه به استراتژی مرحله (مثلا Beghouled برای ساخت چاله)
        if (models.gameModels.CurrentGameData.getCurrentGameData() != null
                && models.gameModels.CurrentGameData.getCurrentGameData().getCurrGame() != null
                && models.gameModels.CurrentGameData.getCurrentGameData().getCurrGame().getGameStrategy() != null) {
            models.gameModels.CurrentGameData.getCurrentGameData().getCurrGame().getGameStrategy().onPlantDying(this);
        }
    }

    /**
     * فعال کردن پلنت فود روی این گیاه؛ ادامه کار را حلقه update انجام می‌دهد
     * (مثل AreaDamageFoodEffect که خود update در پایان انیمیشن executeEffect را صدا می‌زند).
     */
    /** Whether this plant has a plant food effect (prevents wasting food on feed). */
    public boolean hasFoodEffect() { return plantFoodEffect != null; }

    public void activateFoodEffect(int bonusDurationTicks) {
        if (state == PlantState.DEAD || plantFoodEffect == null) return;
        plantFoodEffect.reset();
        if (bonusDurationTicks > 0) {
            plantFoodEffect.extendDuration(bonusDurationTicks); // لول ۲ مینت: Duration +1s
        }
        this.state = PlantState.FOOD_EFFECTING;
        postFoodEffectActivatedMessage();
    }

    /** Doc: when a plant food effect activates, the player is informed (string system, no println). */
    private void postFoodEffectActivatedMessage() {
        String where = (tile != null) ? " at (" + tile.getCol() + ", " + tile.getRow() + ")" : "";
        models.gameModels.CurrentGameData.postMessage(
                "The food effect of " + plantType.getPlantName() + where + " was activated!");
    }

    /**
     * اثر مینت: اعمال پلنت فود روی تمام گیاهان هم‌خانواده (ستون Category فایل اکسل) در زمین.
     */
    /**
     * هوک لحظه کاشته شدن؛ مینت: اعمال پلنت فود روی خانواده + آپگرید لول ۲ و ۴.
     */
    public void onPlanted() {
        if (plantType == null || !plantType.isMint()) return;

        // لول ۲ مینت: Duration +1s (۱۰ تیک)
        int bonusTicks = (level >= 2) ? 10 : 0;
        applyMintEffectToFamily(bonusTicks);

        // لول ۴ مینت: ریست کول‌داون کارت همه گیاهان هم‌خانواده
        if (level >= 4) {
            models.gameModels.CurrentGameData data = models.gameModels.CurrentGameData.getCurrentGameData();
            if (data != null) {
                for (PlantType t : PlantType.values()) {
                    if (!t.isMint() && t.getFamily() == plantType.getFamily()) {
                        data.getLastPlantingTicks().remove(t.getPlantName());
                    }
                }
            }
        }
    }

    private void applyMintEffectToFamily(int bonusDurationTicks) {
        models.gameModels.CurrentGameData data = models.gameModels.CurrentGameData.getCurrentGameData();
        if (data == null) return;
        for (Plant p : new ArrayList<>(data.getPlants())) {
            if (p == this || p.getPlantType() == null) continue;
            if (p.getPlantType().isMint()) continue;
            if (p.getState() == PlantState.DEAD) continue;
            if (p.getPlantType().getFamily() == this.plantType.getFamily()) {
                p.activateFoodEffect(bonusDurationTicks);
            }
        }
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

    public String update() {
        // aging of the plant and death at the end of its lifespan (shrooms)
        ageTicks++;
        if (lifespanTicks > 0 && ageTicks >= lifespanTicks && state != PlantState.DEAD) {
            dying();
            return "";
        }

        StringBuilder stringBuilder= new StringBuilder();
        if (state != null && state == PlantState.DEAD) return null;

        updateHit();
        updateEffects();
        if (hp <=0){
            dying();
            stringBuilder.append(GameMechanismMessages.PLANT_DESTROYED.
                    getFormatted(plantType.getPlantName(), tile.getCol(), tile.getRow()));
        }

        // fully frozen / cat-cursed / octopused plants cannot act at all
        if (isActionBlocked()) {
            return stringBuilder.toString();
        }

        updateStateAction(stringBuilder);
        return  stringBuilder.toString();
    }

    /** Icy Caves full freeze, Dark Ages cat curse and Big Wave Beach octopus all block the plant */
    private boolean isActionBlocked() {
        return isFullyFrozen() || isCatCursed() || isOctopused();
    }

    /** runs the plant-food effect, the HIT-animation exception or the normal action */
    private void updateStateAction(StringBuilder stringBuilder) {
        // 1. while in plant-food state only the food effect is updated
        if (this.state == PlantState.FOOD_EFFECTING && plantFoodEffect != null) {
            String effectOutput=plantFoodEffect.update(this);
            if (effectOutput != null)
                stringBuilder.append(effectOutput);

            // end of the food effect and back to the normal state
            if (plantFoodEffect.isFinished()) {
                this.state = PlantState.IDLE;
                plantFoodEffect.reset();
            }
        }
        // 2. normal actions are frozen during the hit animation
        else if (this.state == PlantState.HIT) {
            // (Potato Mine fix) traps must keep arming/triggering while being bitten,
            // otherwise repeated bites lock the plant in HIT and it never explodes
            if (action instanceof models.gameModels.entities.plants.actions.TrapExplodeAction) {
                String actionOutput = action.update(this);
                if (actionOutput != null) stringBuilder.append(actionOutput);
            }
        }
        // 3. running the normal action
        else if (action != null) {
            String actionOutput=action.update(this);
            if (actionOutput != null)
                stringBuilder.append(actionOutput);
        }
    }

    public void updateProfile(){
    }

    public List<Effect> getEffects() {
        return effects;
    }

    // ==================== یخ‌زدگی گیاه (فصل غارهای یخی) ====================

    /** افکت یخ‌زدگی فعلی گیاه (null یعنی اصلا یخ‌زدگی ندارد) */
    public PlantFrozen getFrozenEffect() {
        for (Effect effect : effects) {
            if (effect instanceof PlantFrozen) return (PlantFrozen) effect;
        }
        return null;
    }

    /** آیا گیاه کاملا یخ زده است؟ (سطح ۳ یخ‌زدگی) */
    /** Dark Ages: is this plant currently turned into a cat by a Wizard zombie? */
    public boolean isCatCursed() {
        for (Effect effect : getEffects()) {
            if (effect instanceof models.gameModels.effects.CatCurse) return true;
        }
        return false;
    }

    /** Big Wave Beach: does this plant currently have an octopus stuck on its head? */
    public boolean isOctopused() {
        for (Effect effect : getEffects()) {
            if (effect instanceof models.gameModels.effects.Octopus) return true;
        }
        return false;
    }

    public boolean isFullyFrozen() {
        PlantFrozen frozen = getFrozenEffect();
        return frozen != null && frozen.isFullyFrozen();
    }

    /** باد یخی / زامبی شکارچی: یک سطح به یخ‌زدگی اضافه می‌کند (گیاهان آتشین یخ نمی‌زنند) */
    public void increaseFreezeLevel() {
        if (hasTag(PlantTag.FIRE)) return;
        PlantFrozen frozen = getFrozenEffect();
        if (frozen == null) {
            frozen = new PlantFrozen();
            effects.add(frozen);
        }
        frozen.increaseLevel();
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

    public boolean hasTag(PlantTag plantTag){
        return  tags.contains(plantTag);
    }

    public void setTile(Tile tile) {
        this.tile = tile;
        // 🌟 همگام‌سازی مختصات با تایل تا getRow/getColumn گیاه درست کار کند
        if (tile != null) {
            this.position = new models.gameModels.Vec2(tile.getCol() * 100, tile.getRow() * 100);
        }
    }

    public PlantAction getNormalAction() {
        return action;
    }

    public void activatePlantFood() {
        if (this.state != null && this.state == PlantState.DEAD) {
            return;
        }

        if (this.plantFoodEffect != null) {
            this.state = PlantState.FOOD_EFFECTING;
            postFoodEffectActivatedMessage();
        }
    }

    public PlantType getPlantType() {
        return plantType;
    }

    // ================== منطق لول و ارتقا (Upgrades) ==================

    public int getLevel() {
        return level;
    }

    /**
     * یک لول بالا بردن گیاه.
     */
    public void levelUp() {
        setLevel(level + 1);
    }

    /**
     * ست کردن لول گیاه و اعمال تجمعی همه ارتقاهای بین لول فعلی تا لول جدید.
     * چون هر Plant نمونه اکشن مخصوص خودش را دارد، باید روی هر نمونه کاشته‌شده صدا زده شود.
     */
    public void setLevel(int newLevel) {
        if (newLevel <= this.level) {
            this.level = Math.max(1, newLevel);
            return;
        }
        for (int lv = this.level + 1; lv <= newLevel; lv++) {
            UpgradeSpec upgrade = (spect != null) ? spect.getUpgradeForLevel(lv) : defaultUpgradeSpec(lv);
            if (upgrade != null) {
                applyUpgradeSpec(upgrade);
            }
        }
        this.level = newLevel;
    }

    /**
     * وقتی Spect (دیتای JSON ارتقاها) لود نشده باشد، از این ارتقای پیش‌فرض استفاده می‌شود:
     * هر لول: جان +۵۰٪ جان پایه و دمیج +۱۰.
     * (طبق داک، جزئیات عددی ارتقا به عهده خودمان است؛ در صورت نیاز همین‌جا تغییر بدهید.)
     */
    private UpgradeSpec defaultUpgradeSpec(int targetLevel) {
        // آپگرید مینت‌ها جداگانه هندل می‌شود (onPlanted / effectiveRechargeTicks)
        if (plantType != null && plantType.isMint()) return null;
        UpgradeSpec spec = new UpgradeSpec();
        spec.level = targetLevel;
        spec.hp_chg = Math.max(25, plantType.getFirstHp() / 2);
        spec.dmg_chg = 10;
        return spec;
    }

    /**
     * اعمال تغییرات یک لول روی فیلدهای خود گیاه؛
     * ��غییرات مربوط به اکشن (dmg/interval/special) به خود اکشن پاس داده می‌شود.
     */
    private void applyUpgradeSpec(UpgradeSpec upgrade) {
        // جان بیشتر (HP +X)
        if (upgrade.hp_chg != 0) {
            this.hp += upgrade.hp_chg;
        }
        // هزینه کاشت (Cost -X)
        if (upgrade.cost_chg != 0) {
            this.sunCost = Math.max(0, this.sunCost + upgrade.cost_chg);
        }
        // ریچارج کارت (Cooldown -Xs)
        if (upgrade.recharge_chg != 0) {
            this.rechargeModifier += upgrade.recharge_chg;
        }
        // dmg_chg / interval_chg / special_modifier مربوط به فیلدهای اکشن هستند
        if (this.action != null) {
            this.action.applyLevelUpgrade(this, upgrade);
        }
    }

    /**
     * ریچارج موثر کارت با احتساب ارتقاها؛
     * به جای plant.getSpect().getRecharge() از این استفاده شود.
     */
    public double getEffectiveRecharge() {
        double base = (spect != null) ? spect.getRecharge() : 0;
        return Math.max(0, base + rechargeModifier);
    }

    // ================== طول عمر محدود و شانس Plant Food ==================

    public int getLifespanTicks() {
        return lifespanTicks;
    }

    public void setLifespanTicks(int lifespanTicks) {
        this.lifespanTicks = lifespanTicks;
    }

    // فقط وقتی طول عمر محدود فعال باشد اثر دارد (Lifespan +10s)
    public void addLifespanTicks(int bonusTicks) {
        if (this.lifespanTicks > 0) {
            this.lifespanTicks += bonusTicks;
        }
    }

    public void addPlantFoodChanceBonus(int percent) {
        this.plantFoodChanceBonus += percent;
    }

    // هنگام کشتن زامبی، شانس دراپ Plant Food باید با این مقدار جمع شود
    public int getPlantFoodChanceBonus() {
        return plantFoodChanceBonus;
    }

    /**
     * تبدیل وضعیت فعلی گیاه به یک شیء سبک DTO برای ذخیره در فایل JSON.
     * @return ساختار داده‌ای تفکیک شده گیاه
     */
    public PlantDTO toDTO() {
        PlantDTO dto = new PlantDTO();

        dto.plantType = this.plantType;
        // ذخیره موقعیت سطر و ستون از روی تایلی که گیاه روی آن قرار دارد
        dto.row = (this.tile != null) ? this.tile.getRow() : -1;
        dto.col = (this.tile != null) ? this.tile.getCol() : -1;

        // ذخیره متغیرهای وضعیت عددی و انام‌ها
        dto.hp = this.getHp(); // گرفتن اچ پی فعلی (نه لزوماً maxHp اولیه)
        dto.level = this.level;
        dto.state = this.state;
        dto.sunCost = this.sunCost;

        // ذخیره متغیرهای زمانی و مودیفایرها
        dto.ageTicks = this.ageTicks;
        dto.lifespanTicks = this.lifespanTicks;
        dto.rechargeModifier = this.rechargeModifier;
        dto.plantFoodChanceBonus = this.plantFoodChanceBonus;

        return dto;
    }

    public PlantAction getAction() {
        return action;
    }

    public int getSavedRow() {
        return savedRow;
    }

    public int getSavedCol() {
        return savedCol;
    }

    /**
     * بازگردانی ویژگی‌های گیاه لود شده از روی اطلاعات DTO.
     * @param dto اطلاعات لود شده از JSON
     */
    public void restoreFromDTO(PlantDTO dto) {
        this.savedRow = dto.row;
        this.savedCol = dto.col;
        this.state = dto.state;
        this.sunCost = dto.sunCost;
        this.ageTicks = dto.ageTicks;
        this.lifespanTicks = dto.lifespanTicks;
        this.rechargeModifier = dto.rechargeModifier;
        this.plantFoodChanceBonus = dto.plantFoodChanceBonus;

        /* ابتدا لول گیاه را اعمال می‌کنیم تا اگر اکشن‌ها نیاز به آپدیت بر اساس لول دارند انجام شود.
         این کار باعث می‌شود متد setLevel داخلی شما اجرا شده و مودیفایرهای اکشن ست شوند.
        */
        if (dto.level > 1) {
            this.setLevel(dto.level);
        }

        /*
         در نهایت مقدار دقیق hp زمان سیو را ست می‌کنیم.
         چون متد setLevel ممکن است مقدار hp را افزایش تجمعی داده باشد،
         با این خط مطمئن می‌شویم گیاه دقیقاً با همان میزان جانی که موقع سیو داشته لود می‌شود.
        */
        this.setHp(dto.hp);
    }
}
