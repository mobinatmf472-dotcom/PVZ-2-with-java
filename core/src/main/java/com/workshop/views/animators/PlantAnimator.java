package com.workshop.views.animators;

import com.workshop.models.gameModels.effects.PlantFrozen;
import com.workshop.models.gameModels.entities.plants.Plant;
import com.workshop.models.gameModels.enums.PlantState;
import com.workshop.models.gameModels.enums.PlantType;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.g2d.Batch;
import pvz.libpvz.pam.ClipRef;
import pvz.libpvz.pam.PamPlayer;

import java.util.HashMap;
import java.util.Map;

public class PlantAnimator {

    private static final String CLIP_IDLE = "idle";             // بخش اجباری: حالت بیکار برای همه‌ی گیاهان
    private static final String CLIP_SHOOT = "shoot";           // زیبایی: انیمیشن شلیک
    private static final String CLIP_ATTACK = "attack";         // زیبایی: انیمیشن ضربه برای گیاهان تن‌به‌تن
    private static final String CLIP_EXPLODE = "explode";       // زیبایی: جلوه انفجار برای گیاهان انفجاری
    private static final String CLIP_PLANT_FOOD = "plantfood";  // اجباری: انیمیشن غذای گیاه که خود گیاه اجرا می‌کند


    // سطح ۱ و ۲ = لایه‌های یخ روی گیاه | سطح ۳ = گیاه کاملاً داخل بلوک یخ
    //to do
    private static final String[] FROZEN_PARTS = {"plant_frozen_1", "plant_frozen_2", "plant_frozen_3"};
    // اجباری: اختاپوسی که روی گیاه قرار گرفته (مثل یخ روی گیاهان یخ‌زده نمایش داده می‌شود)
    //to do
    private static final String OCTOPUS_PART = "plant_octopus";


    // تینت آبی تدریجی برای سه سطح یخ‌زدگی — حتی قبل از وصل‌کردن نام اجزا، سطح یخ‌زدگی مشخص باشد
    private static final Color[] FROZEN_TINTS = {
            new Color(0.75f, 0.85f, 1f, 1f),  // سطح ۱
            new Color(0.6f, 0.75f, 1f, 1f),   // سطح ۲
            new Color(0.45f, 0.65f, 1f, 1f),  // سطح ۳ (یخ‌زدگی کامل)
    };
    private static final Color HIT_FLASH_TINT = new Color(1.6f, 1.6f, 1.6f, 1f); // زیبایی: روشن‌شدن لحظه‌ی آسیب

    // مپ اصلی
    private final Map<PlantType, Map<String, ClipRef>> plantAnimations = new HashMap<>();

    private final PamPlayer pamPlayer;

    public PlantAnimator(PamPlayer pamPlayer) {
        this.pamPlayer = pamPlayer;
        loadAllPlantAnimations();
    }

    // بارگذاری اولیه تمام انیمیشن‌ها در ابتدای بازی (ایده‌آل برای جلوگیری از افت فریم در حین بازی)
    private void loadAllPlantAnimations() {
        for (PlantType type : PlantType.values()) {
            Map<String, ClipRef> clips = new HashMap<>();

            String pamPath = getPamPathForPlant(type);

            if (pamPath != null) {
                pamPlayer.loadSync(pamPath);

                // گرفتن کلیپ حالت بیکار (Idle)
                ClipRef idleClip = pamPlayer.getClip(pamPath, CLIP_IDLE);
                if (idleClip != null) clips.put(CLIP_IDLE, idleClip);

                // کلیپ انیمیشن غذای گیاه
                ClipRef plantFoodClip = pamPlayer.getClip(pamPath, CLIP_PLANT_FOOD);
                if (plantFoodClip != null) clips.put(CLIP_PLANT_FOOD, plantFoodClip);

                // کلیپ‌های زیبایی: شلیک / ضربه‌ی تن‌به‌تن / انفجار — هرکدام که در PAM بود اضافه می‌شود
                ClipRef shootClip = pamPlayer.getClip(pamPath, CLIP_SHOOT);
                if (shootClip != null) clips.put(CLIP_SHOOT, shootClip);

                ClipRef attackClip = pamPlayer.getClip(pamPath, CLIP_ATTACK);
                if (attackClip != null) clips.put(CLIP_ATTACK, attackClip);

                ClipRef explodeClip = pamPlayer.getClip(pamPath, CLIP_EXPLODE);
                if (explodeClip != null) clips.put(CLIP_EXPLODE, explodeClip);

                plantAnimations.put(type, clips);
            }
        }
    }


    //  نسخه‌ی ساده (همان کلیات سمپل): بدون یخ‌زدگی، اختاپوس و جلوه آسیب
    public void drawPlant(Batch batch, PlantType type, String state, float stateTime, float x, float y) {
        drawPlantInternal(batch, type, state, stateTime, x, y, 0, false, null);
    }

    //  نسخه‌ی کامل: همه‌ی جزئیات بصری از روی موجودیت گیاه استخراج می‌شود
    //  (سطح یخ‌زدگی، اختاپوس، جلوه‌ی آسیب، انیمیشن غذای گیاه)
    public void drawPlant(Batch batch, Plant plant, float stateTime, float x, float y) {
        drawPlant(batch, plant, resolveState(plant), stateTime, x, y);
    }

    // نسخه‌ی کامل با حالت دلخواه: اگر خواستید حالت انیمیشن را دستی بدهید ولی
    // جزئیات بصری (یخ‌زدگی، اختاپوس، رنگ) همچنان خودکار از روی موجودیت حساب شود
    public void drawPlant(Batch batch, Plant plant, String state, float stateTime, float x, float y) {
        // اجباری: سطح یخ‌زدگی گیاه (۰ تا ۳ طبق فاز یک)
        int frozenLevel = 0;
        PlantFrozen frozenEffect = plant.getFrozenEffect();
        if (frozenEffect != null) {
            frozenLevel = frozenEffect.getLevel();
        }

        // اولویت رنگ: یخ‌زدگی (وضعیت ماندگارِ اجباری) > فلش آسیب (جلوه‌ی لحظه‌ایِ زیبایی)
        Color tint = null;
        if (frozenLevel > 0) {
            tint = FROZEN_TINTS[Math.min(frozenLevel, FROZEN_TINTS.length) - 1];
        } else if (plant.getState() == PlantState.HIT) {
            tint = HIT_FLASH_TINT;
        }

        drawPlantInternal(batch, plant.getPlantType(), state, stateTime, x, y,
                frozenLevel, plant.isOctopused(), tint);
    }

    // نگاشت وضعیت منطقی گیاه به نام کلیپ انیمیشن
    private String resolveState(Plant plant) {
        switch (plant.getState()) {
            case FOOD_EFFECTING:
                // اجباری: انیمیشن غذای گیاه که خود گیاه اجرا می‌کند
                return CLIP_PLANT_FOOD;
            case ACTIONING:
                // هر گیاه با اولین کلیپ اکشنی که دارد اجرا می‌شود:
                // تیراندازها "shoot"، تن‌به‌تن‌ها "attack"، انفجاری‌ها "explode"
                Map<String, ClipRef> clips = plantAnimations.get(plant.getPlantType());
                if (clips != null) {
                    if (clips.containsKey(CLIP_SHOOT)) return CLIP_SHOOT;
                    if (clips.containsKey(CLIP_ATTACK)) return CLIP_ATTACK;
                    if (clips.containsKey(CLIP_EXPLODE)) return CLIP_EXPLODE;
                }
                return CLIP_IDLE;
            case HIT:
                // حین فلش آسیب، انیمیشن بیکار ادامه پیدا می‌کند
            case IDLE:
            case DEAD:
            default:
                return CLIP_IDLE;
        }
    }

    //  متد اصلی رسم که بقیه‌ی نسخه‌ها در نهایت آن را صدا می‌زنند
    private void drawPlantInternal(Batch batch, PlantType type, String state, float stateTime, float x, float y,
                                   int frozenLevel, boolean octopused, Color tint) {
        Map<String, ClipRef> clips = plantAnimations.get(type);

        if (clips == null) return;

        // اول به دنبال حالت درخواستی (مثلا "shoot") می‌گردد، اگر نبود به "idle" سوئیچ می‌کند
        ClipRef clip = clips.getOrDefault(state, clips.get(CLIP_IDLE));
        if (clip == null) return;

        Map<String, Boolean> visibilityMap = buildVisibilityMap(frozenLevel, octopused);

        // تغییر رنگ موقت بچ برای جلوه‌ها و برگرداندن آن بعد از رسم
        Color oldColor = null;
        if (tint != null) {
            oldColor = new Color(batch.getColor());
            batch.setColor(tint.r, tint.g, tint.b, oldColor.a);
        }

        pamPlayer.draw(batch, clip, stateTime, x, y, true, visibilityMap);

        if (oldColor != null) {
            batch.setColor(oldColor);
        }
    }

    // ساخت هش‌مپ visibility (طبق README کتابخانه):
    //  - اجباری: جزء یخ متناسب با سطح یخ‌زدگی نمایش داده می‌شود
    //    (سطح ۳ = گیاه کاملاً داخل بلوک یخ، طبق خواسته‌ی داک برای فصل غارهای یخی)
    //  - اجباری: اختاپوس روی گیاه نمایش داده می‌شود
    
    private Map<String, Boolean> buildVisibilityMap(int frozenLevel, boolean octopused) {
        Map<String, Boolean> visibilityMap = new HashMap<>();

        if (frozenLevel > 0) {
            int index = Math.min(frozenLevel, FROZEN_PARTS.length) - 1;
            visibilityMap.put(FROZEN_PARTS[index], true);
        }

        if (octopused) {
            visibilityMap.put(OCTOPUS_PART, true);
        }

        return visibilityMap;
    }

    private String getPamPathForPlant(PlantType type) {
        //to do
        switch (type) {
            case SUNFLOWER: return null;
            case TWIN_SUNFLOWER: return null;
            case SUN_SHROOM: return null;
            case PRIMAL_SUNFLOWER: return null;
            case GOLD_BLOOM: return null;

            case PEASHOOTER: return null;
            case REPEATER: return null;
            case THREEPEATER: return null;
            case SNOW_PEA: return null;
            case ROTOBAGA: return null;
            case PEA_POD: return null;
            case SPLIT_PEA: return null;
            case CITRON: return null;
            case CAULIPOWER: return null;
            case ELECTRIC_BLUEBERRY: return null;
            case BOWLING_BULB: return null;
            case CACTUS: return null;
            case FIRE_PEASHOOTER: return null;
            case STARFRUIT: return null;
            case GOO_PEASHOOTER: return null;
            case MEGA_GATLING_PEA: return null;
            case SEA_SHROOM: return null;
            case PUFF_SHROOM: return null;
            case FUME_SHROOM: return null;

            case CABBAGE_PULT: return null;
            case KERNEL_PULT: return null;
            case MELON_PULT: return null;
            case WINTER_MELON: return null;
            case PEPPER_PULT: return null;

            case POTATO_MINE: return null;
            case PRIMAL_POTATO_MINE: return null;
            case CHERRY_BOMB: return null;
            case SQUASH: return null;
            case GRAPESHOT: return null;
            case JALAPENO: return null;
            case DOOM_SHROOM: return null;
            case TANGLE_KELP: return null;
            case ICEBERG_LETTUCE: return null;

            case BONK_CHOY: return null;
            case PHAT_BEET: return null;
            case CHOMPER: return null;
            case WASABI_WHIP: return null;
            case KIWIBEAST: return null;

            case WALL_NUT: return null;
            case TALL_NUT: return null;
            case ENDURIAN: return null;
            case GARLIC: return null;
            case SWEET_POTATO: return null;
            case EXPLODE_O_NUT: return null;
            case PUMPKIN: return null;
            case SUN_BEAN: return null;

            case TORCHWOOD: return null;
            case MAGNET_SHROOM: return null;
            case HYPNO_SHROOM: return null;
            case CAT_TAIL: return null;
            case IMITATER: return null;
            case ICE_SHROOM: return null;
            case LILY_PAD: return null;
            case HOT_POTATO: return null;
            case GRAVE_BUSTER: return null;

            case ENLIGHTEN_MINT: return null;
            case APPEASE_MINT: return null;
            case ARMA_MINT: return null;
            case BOMBARD_MINT: return null;
            case ENFORCE_MINT: return null;
            case REINFORCE_MINT: return null;
            case ENCHANT_MINT: return null;
            case PIERCE_MINT: return null;
            case CAT_TAIL_MINT: return null;

            default: return null;
        }
    }
}
