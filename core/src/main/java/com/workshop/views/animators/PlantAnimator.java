package com.workshop.views.animators;

import com.workshop.services.HandleMapServices;
import com.workshop.models.gameModels.effects.PlantFrozen;
import com.workshop.models.gameModels.entities.plants.Plant;
import com.workshop.models.gameModels.enums.PlantCategory;
import com.workshop.models.gameModels.enums.PlantState;
import com.workshop.models.gameModels.enums.PlantType;
import com.workshop.models.gameModels.enums.PlantProjectileType;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.g2d.Batch;
import com.badlogic.gdx.math.Matrix4;
import com.badlogic.gdx.math.Rectangle;
import pvz.libpvz.pam.ClipRef;
import pvz.libpvz.pam.PamPlayer;

import java.util.HashMap;
import java.util.Map;
import java.util.List;
import java.util.Arrays;

public class PlantAnimator {

    // طبقِ درخواستِ کاربر: قبلاً هر حالت فقط یک نامِ کلیپِ ثابت داشت — اگر گیاهی برای همان حالت،
    // در فایلِ PAM خودش اسمِ متفاوتی به‌کار برده بود، هیچ راهی برای پیداکردنش نبود. حالا هر حالت،
    // به‌جای یک نامِ تکی، یک *لیست*ِ نامِ کاندید (به ترتیبِ اولویت) دارد؛ برای هر گیاه،
    // از اولین استرینگِ همین لیست شروع می‌شود و اولین نامی که آن گیاهِ خاص در PAM خودش
    // داشته باشد انتخاب می‌شود (تابعِ tryGetFirstMatchingClip پایینِ همین فایل). اگر گیاهی برای
    // دو (یا بیشتر) نامِ این لیست هم‌زمان کلیپ داشته باشد، فقط همان اولی (بالاترین
    // اولویت) انتخاب می‌شود. نامِ کانونیِ هر حالت (که به‌عنوان کلیدِ Map و در
    // resolveState/drawPlantInternal استفاده می‌شود) همچنان همان رشته‌ی تکیِ قبلی است و تفاوت
    // نکرده — فقط لیستِ *_NAMES پایین را برای اضافه‌کردنِ نامِ خاصِ یک گیاهِ خاص
    // ویرایش کنید (نامِ رایج را همیشه اولِ لیست نگه دارید)
    private static final String CLIP_IDLE = "idle";             // بخش اجباری: حالت بیکار برای همه‌ی گیاهان
    private static final String CLIP_SHOOT = "shoot";           // زیبایی: انیمیشن شلیک
    private static final String CLIP_ATTACK = "attack";         // زیبایی: انیمیشن ضربه برای گیاهان تن‌به‌تن
    private static final String CLIP_EXPLODE = "explode";       // زیبایی: جلوه انفجار برای گیاهان انفجاری
    private static final String CLIP_SPECIAL = "special";       // انیمیشن ویژه — مثل تولید خورشید در گل آفتابگردان
    private static final String CLIP_PLANT_FOOD = "plantfood";  // اجباری: انیمیشن غذای گیاه که خود گیاه اجرا می‌کند
    private static final String CLIP_INTRO = "intro";           // طبقِ درخواستِ کاربر: انیمیشنِ ورودِ مینت‌ها هنگامِ کاشته‌شدن
    private static final String CLIP_OUT = "outro";             // انیمیشن خروج مینت‌ها قبل از ناپدید شدن
    private static final String CLIP_PLANT_IDLE = "plant_idle"; // طبقِ درخواستِ کاربر: انیمیشنِ زمانِ مسلح‌شدن (به‌جای idle) برای گیاه‌های تله‌ای

    // لیستِ نامِ کاندید برای هر حالت — نامِ رایج همیشه اول است؛ هر نامِ خاصِ یک گیاهِ خاص را
    // به‌عنوان آیتِ بعدی (با اولویتِ کمتر) همین‌جا اضافه کنید (مثال: Arrays.asList(CLIP_IDLE, "idle_alt"))
    private static final List<String> CLIP_IDLE_NAMES = Arrays.asList(CLIP_IDLE, "idle_stage1", "stage1_idle", "attack1","loop","idle1_1","idle_stage1_");
    private static final List<String> CLIP_SHOOT_NAMES = Arrays.asList(CLIP_SHOOT,"special_stage1");
    private static final List<String> CLIP_ATTACK_NAMES = Arrays.asList(CLIP_ATTACK,"attack_stage1");
    private static final List<String> CLIP_EXPLODE_NAMES = Arrays.asList(CLIP_EXPLODE);
    private static final List<String> CLIP_SPECIAL_NAMES = Arrays.asList(CLIP_SPECIAL,"special_stage1");
    private static final List<String> CLIP_PLANT_FOOD_NAMES = Arrays.asList(CLIP_PLANT_FOOD, "idle_plantfood","plantfood_loop");
    private static final List<String> CLIP_INTRO_NAMES = Arrays.asList(CLIP_INTRO);
    private static final List<String> CLIP_OUT_NAMES = Arrays.asList(CLIP_OUT, "out");
    private static final List<String> CLIP_PLANT_IDLE_NAMES = Arrays.asList(CLIP_PLANT_IDLE, "plantfood_stage1");

    // طبقِ درخواستِ کاربر: سه حالتِ جداگانهِ شلیکِ SplitPea (به جلو / به عقب / هم‌زمان هر دو طرف)
    // — TODO (کاربر تکمیل می‌کند): داخلِ لیست‌های *_NAMES پایین (نه فقط همین سه ثابتِ تکی) نامِ
    // دقیقِ همان کلیپ‌های داخلِ فایلِ PAM گیاه را اضافه/جایگزین کنید
    private static final String CLIP_SPLIT_PEA_FRONT = "attack"; // to do
    private static final String CLIP_SPLIT_PEA_BACK = "attack3";   // to do
    private static final String CLIP_SPLIT_PEA_BOTH = "attack2";   // to do

    private static final List<String> CLIP_SPLIT_PEA_FRONT_NAMES = Arrays.asList(CLIP_SPLIT_PEA_FRONT); // to do
    private static final List<String> CLIP_SPLIT_PEA_BACK_NAMES = Arrays.asList(CLIP_SPLIT_PEA_BACK);   // to do
    private static final List<String> CLIP_SPLIT_PEA_BOTH_NAMES = Arrays.asList(CLIP_SPLIT_PEA_BOTH);   // to do

    // طبقِ درخواستِ کاربر: Kernel-pult دو کلیپِ شلیک جدا دارد — ذرت = attack، کره = attack2
    // کلیدِ مپ عمداً با نامِ PAM یکی نیست تا با کلیپ‌های SplitPea تداخل نکند
    private static final String CLIP_KERNEL_PULT_KERNEL = "kernel_pult_attack";
    private static final String CLIP_KERNEL_PULT_BUTTER = "kernel_pult_attack2";
    private static final List<String> CLIP_KERNEL_PULT_KERNEL_NAMES = Arrays.asList("attack");
    private static final List<String> CLIP_KERNEL_PULT_BUTTER_NAMES = Arrays.asList("attack2");

    // Tebgh md: Bowling Bulb se anime-ye partab-e mokhtalef dare (Cyan/Blue/Orange) --
    // //to do: nam-haye vagheiye clip-e har kodum ra tebgh PAM-e vaghei-e in giah (vaghti
    // asset-esh ezafe shod) jaygozin konid; fe'lan hamun "attack"/"attack2"/"attack3" ra
    // emtehan mikonim va agar peida nashan, hamun default (CLIP_SHOOT/CLIP_ATTACK) estefade mishe
    private static final String CLIP_BOWLING_BULB_CYAN = "bowling_bulb_attack_cyan";
    private static final String CLIP_BOWLING_BULB_BLUE = "bowling_bulb_attack_blue";
    private static final String CLIP_BOWLING_BULB_ORANGE = "bowling_bulb_attack_orange";
    private static final List<String> CLIP_BOWLING_BULB_CYAN_NAMES = Arrays.asList("special"); //to do
    private static final List<String> CLIP_BOWLING_BULB_BLUE_NAMES = Arrays.asList("special2"); //to do
    private static final List<String> CLIP_BOWLING_BULB_ORANGE_NAMES = Arrays.asList("special3"); //to do

    // Squash: له کردن جلو/عقب و پرش چپ/راست فودافکت — نام دقیق کلیپ PAM را در لیست‌ها بگذارید
    private static final String CLIP_SQUASH_FRONT = "squash_front";
    private static final String CLIP_SQUASH_BACK = "squash_back";
    private static final String CLIP_SQUASH_FOOD_RIGHT = "squash_food_right";
    private static final String CLIP_SQUASH_FOOD_LEFT = "squash_food_left";
    private static final List<String> CLIP_SQUASH_FRONT_NAMES = Arrays.asList("jump_down_right"); // to do
    private static final List<String> CLIP_SQUASH_BACK_NAMES = Arrays.asList("jump_down_left"); // to do
    private static final List<String> CLIP_SQUASH_FOOD_RIGHT_NAMES = Arrays.asList("plantfood_jump_down_right"); // to do
    private static final List<String> CLIP_SQUASH_FOOD_LEFT_NAMES = Arrays.asList("plantfood_jump_down_left"); // to do

    // Wasabi Whip: ضربه به جلو و ضربه به عقب کلیپ جدا دارند.
    // to do: اسم دقیق ����لیپ ضربه به عقب را از PAM گیاه این‌جا بگذارید
    private static final String CLIP_WASABI_WHIP_FRONT = "wasabi_whip_front";
    private static final String CLIP_WASABI_WHIP_BACK = "wasabi_whip_back";
    private static final List<String> CLIP_WASABI_WHIP_FRONT_NAMES = Arrays.asList("attack");
    private static final List<String> CLIP_WASABI_WHIP_BACK_NAMES = Arrays.asList("attack2"); // to do

    // فقط Wall-nut: در فودافکت plantfood_on پخش شود، نه plantfood
    private static final String CLIP_WALLNUT_PLANT_FOOD = "wallnut_plantfood_on";
    private static final List<String> CLIP_WALLNUT_PLANT_FOOD_NAMES = Arrays.asList("plantfood_on");

    // ظاهر Wall-nut بر اساس HP — کلیپ‌ها از همان PAM خود گیاه لود می‌شوند، مسیر جدا ندارند.
    // حالت اول = idle خود گیاه.
    // گیاه ۳حالته (بقیهٔ خانواده): فقط دو لیست اول.
    // گیاه ۴حالته (Wall-nut / Endurian / Sweet Potato / Explode-o-nut): هر سه لیست.
    // Sun Bean فقط idle است و از این لیست‌ها استفاده نمی‌کند.
    // نام رایج را اول بگذارید؛ اسم خاص یک گیاه را بعدش اضافه کنید.
    private static final String CLIP_WALLNUT_DAMAGE1 = "wallnut_damage1";
    private static final String CLIP_WALLNUT_DAMAGE2 = "wallnut_damage2";
    private static final String CLIP_WALLNUT_DAMAGE3 = "wallnut_damage3";
    private static final List<String> CLIP_WALLNUT_DAMAGE1_NAMES = Arrays.asList("damage", "idle2_damage", "idle2"); // to do
    private static final List<String> CLIP_WALLNUT_DAMAGE2_NAMES = Arrays.asList("damage2", "idle2_damage2", "idle3"); // to do
    private static final List<String> CLIP_WALLNUT_DAMAGE3_NAMES = Arrays.asList("damage3", "idle2_damage3"); // to do

    // ا��م پارتیکل زره روی PAM خود گیاه (مثل زره زامبی در ZombieAnimator).
    // برای هر گیاه اولین اسمی که در PAM باشد روشن می‌شود. اسم رایج را اول بگذارید.
    private static final List<String> PLANT_ARMOR_PARTICLE_NAMES = Arrays.asList(
            "wallnut_plantfood_armor_01",
            "_tallnut_plantfood_armor",
            "armor_damage_1",
            "pumpkin_armor_01",
            "_custom",
            "custom",
            "armor");


    // =================================================================
    // TODO (کاربر تکمیل می‌کند): آدرس فایلِ PAM (که سطح ۱ و سطح ۲ در آن مشترک هستند) و نامِ کلیپِ
    // مخصوصِ هرکدام از این دو سطح — با پر شدنِ این‌ها، به‌جای تغییرِ رنگِ گیاه، همین افکتِ خودِ
    // کاربر (زیرِ گیاه) نمایش داده می‌شود
    // =================================================================
    private static final String ICE_EFFECT_LEVEL_1_2_PAM_PATH = "768/FULL/EFFECTS/FROSTBITE_CHILL_PLANT/FROSTBITE_CHILL_PLANT.PAM"; // to do
    private static final String ICE_EFFECT_LEVEL_1_CLIP_NAME = "chill_stage1"; // to do
    private static final String ICE_EFFECT_LEVEL_2_CLIP_NAME = "chill_stage2"; // to do

    // =================================================================
    // TODO (کاربر تکمیل می‌کند): آدرس فایلِ PAM (جدا از فایلِ بالا) و نامِ کلیپِ افکتِ سطح ۳
    // (یخ‌زدگیِ کامل)
    // =================================================================
    private static final String ICE_EFFECT_LEVEL_3_PAM_PATH = "768/FULL/EFFECTS/FROSTBITE_ICE_BLOCK_PLANT/FROSTBITE_ICE_BLOCK_PLANT.PAM"; // to do
    private static final String ICE_EFFECT_LEVEL_3_CLIP_NAME = "freeze_idle"; // to do
    // سطح ۱ و ۲ این مقدار پیکسل بالاتر از مرکز گیاه رسم می‌شوند — با آزمون‌وخطا عوض کنید
    private static final float ICE_LEVEL_1_2_Y_OFFSET_PIXELS = 15f;

    private static final Color FROZEN_TINT = new Color(0.55f, 0.75f, 1f, 1f);
    private static final Color CAT_CURSE_TINT = new Color(0.75f, 0.55f, 1f, 1f);

    // هر سه کلیپِ افکتِ یخ را بعد از لود اینجا نگه می‌داریم (اندیس ۰=سطح۱, ۱=سطح۲, ۲=سطح۳)
    private final ClipRef[] iceEffectClips = new ClipRef[3];
    // اندازه‌ی واقعیِ بومِ همین سه کلیپ (به همان دلیلِ plantBounds بالا)
    private final Rectangle[] iceEffectBounds = new Rectangle[3];

    // =================================================================
    // TODO (کاربر تکمیل می‌کند): آدرس فایلِ PAM و نامِ کلیپِ افکتِ اختاپوسی که روی گیاه نمایش
    // داده می‌شود (به‌جای تغییرِ رنگِ گیاه)
    // =================================================================
    private static final String OCTOPUS_EFFECT_PAM_PATH = "768/FULL/EFFECTS/ZOMBIE_OCTOPUS_PROJECTILE/ZOMBIE_OCTOPUS_PROJECTILE.PAM";
    private static final String OCTOPUS_EFFECT_CLIP_NAME = "animation3";

    private ClipRef octopusEffectClip;
    // اندازه‌ی واقعیِ بومِ کلیپِ افکتِ اختاپوس (به همان دلیلِ plantBounds بالا)
    private Rectangle octopusEffectBounds;

    // =================================================================
    // TODO (کاربر تکمیل می‌کند): مسیر فایل PAM و نام کلیپِ حلقه‌های صدای Kiwi Beast
    // این افکت هنگام ضربهٔ صوتی (ACTIONING) دور گیاه پخش می‌شود.
    // =================================================================
    private static final String KIWIBEAST_SOUND_RING_PAM_PATH = "768/INITIAL/EFFECTS/KIWIBEAST_PF_PULSE/KIWIBEAST_PF_PULSE.PAM"; // to do: مثلاً "768/FULL/EFFECTS/.../....PAM"
    private static final String KIWIBEAST_SOUND_RING_CLIP_NAME = "animation"; // to do: اسم کلیپ داخل PAM

    private ClipRef kiwiBeastSoundRingClip;
    private Rectangle kiwiBeastSoundRingBounds;

    // مپ اصلی
    private final Map<PlantType, Map<String, ClipRef>> plantAnimations = new HashMap<>();

    // اندازه‌ی واقعیِ بوم (bounds) هر گیاه — طبقِ همان idle که در پایین لود می‌شود؛ چون بومِ هر
    // PAM با بومِ بقیه فرق دارد، همین اندازه برای محاسبه‌ی اسکیلِ دقیقِ «کل کادرِ گیاه = یک
    // تایل» استفاده می‌شود، نه فرمولِ ثابتِ tileWidth/MODEL_UNITS_PER_TILE که برای موجودیت‌هایی
    // با بومِ همسان (زامبی، خورشید، ...) کافی بود ولی برای گیاهان درست از آب در نیامد
    private final Map<PlantType, Rectangle> plantBounds = new HashMap<>();
    // برای هر گیاه، اولین پارتیکل زره که در PAM خودش پیدا شود
    private final Map<PlantType, String> plantArmorParticle = new HashMap<>();
    private final Map<PlantType, ArmorOverlay> plantArmorOverlay = new HashMap<>();

    private final PamPlayer pamPlayer;
    private final HandleMapServices mapServices;

    public PlantAnimator(PamPlayer pamPlayer, HandleMapServices mapServices) {
        this.pamPlayer = pamPlayer;
        this.mapServices = mapServices;
        loadAllPlantAnimations();
        loadIceEffectClips();
        loadOctopusEffectClip();
        loadKiwiBeastSoundRingClip();
    }

    // لود امنِ هر سه کلیپِ افکتِ یخ؛ تا وقتی TODOهای بالا پر نشده باش��د، هرکدام که مسیر/نامِ کلیپش
    // null بماند بارگذاری نمی‌شود و drawIceEffect برای همان سطح بی‌صدا رد می‌شود (بدونِ کرش)
    private void loadIceEffectClips() {
        loadIceEffectClip(0, ICE_EFFECT_LEVEL_1_2_PAM_PATH, ICE_EFFECT_LEVEL_1_CLIP_NAME);
        loadIceEffectClip(1, ICE_EFFECT_LEVEL_1_2_PAM_PATH, ICE_EFFECT_LEVEL_2_CLIP_NAME);
        loadIceEffectClip(2, ICE_EFFECT_LEVEL_3_PAM_PATH, ICE_EFFECT_LEVEL_3_CLIP_NAME);
    }

    private void loadIceEffectClip(int index, String pamPath, String clipName) {
        if (pamPath == null || clipName == null) return;
        try {
            pamPlayer.loadSync(pamPath);
            iceEffectClips[index] = pamPlayer.getClip(pamPath, clipName);
            // اندازه��ی واقعیِ بومِ این افکت را هم می‌خوانیم — این افکت‌ها (که در اصل مالِ زامبی
            // هستند) بومِ متفاوتی از خودِ گیاه دا��ن������، پس اسکیلِ خودشان باید مستقل حساب شود
            iceEffectBounds[index] = pamPlayer.bounds(pamPath, clipName);
        } catch (Exception e) {
            Gdx.app.error("PlantAnimator", "Could not load ice effect PAM: " + pamPath, e);
        }
    }

    // لود امنِ کلیپِ افکتِ اختاپوس؛ تا وقتی TODO بالا پر نشده، بارگذاری نمی‌شود و drawOctopusEffect
    // بی‌صدا رد می‌شود (بدونِ کرش)
    private void loadOctopusEffectClip() {
        if (OCTOPUS_EFFECT_PAM_PATH == null || OCTOPUS_EFFECT_CLIP_NAME == null) return;
        try {
            pamPlayer.loadSync(OCTOPUS_EFFECT_PAM_PATH);
            octopusEffectClip = pamPlayer.getClip(OCTOPUS_EFFECT_PAM_PATH, OCTOPUS_EFFECT_CLIP_NAME);
            octopusEffectBounds = pamPlayer.bounds(OCTOPUS_EFFECT_PAM_PATH, OCTOPUS_EFFECT_CLIP_NAME);
        } catch (Exception e) {
            Gdx.app.error("PlantAnimator", "Could not load octopus effect PAM: " + OCTOPUS_EFFECT_PAM_PATH, e);
        }
    }

    // رسمِ افکتِ یخِ متناسب با سطحِ یخ‌زدگی (۱ تا ۳) دقیقاً با همان stateTimeِ گیاه (که وقتی گیاه
    // کاملاً یخ‌زده باشد، طبق فیکسِ GameView.nextStateTime دیگر جلو نمی‌رود)؛ یعنی این افکت هم
    // مثلِ بقیه‌ی گیاه کاملاً ثابت/pause می‌ماند، نه اینکه جدا و پیوسته در حالِ پخش باشد — طبقِ
    // درخواستِ کاربر، بدونِ هیچ تغییرِ رنگی روی خودِ گیاه (این سه افکتِ خودِ کاربر جای تینتِ آبیِ
    // قبلی را می‌گیرند)
    private void drawIceEffect(int frozenLevel, Batch batch, float stateTime, float x, float y) {
        if (frozenLevel < 1 || frozenLevel > iceEffectClips.length) return;
        ClipRef clip = iceEffectClips[frozenLevel - 1];
        if (clip == null) return;
        float scaleX = UniversalPamScale.scaleX(pamPlayer, mapServices);
        float scaleY = UniversalPamScale.scaleY(pamPlayer, mapServices);
        pamPlayer.draw(batch, clip, stateTime, x, y, scaleX, scaleY, true, null);
    }

    // رسمِ افکتِ اختاپوس روی گیاه — بدونِ هیچ تغییرِ رنگی، فقط خودِ افکتِ کاربر روی گیاه نمایش
    // داده می‌شود
    private void drawOctopusEffect(Batch batch, float stateTime, float x, float y) {
        if (octopusEffectClip == null) return;
        float scaleX = UniversalPamScale.scaleX(pamPlayer, mapServices);
        float scaleY = UniversalPamScale.scaleY(pamPlayer, mapServices);
        pamPlayer.draw(batch, octopusEffectClip, stateTime, x, y, scaleX, scaleY, true, null);
    }

    private void loadKiwiBeastSoundRingClip() {
        if (KIWIBEAST_SOUND_RING_PAM_PATH == null || KIWIBEAST_SOUND_RING_CLIP_NAME == null) return;
        try {
            pamPlayer.loadSync(KIWIBEAST_SOUND_RING_PAM_PATH);
            kiwiBeastSoundRingClip = pamPlayer.getClip(KIWIBEAST_SOUND_RING_PAM_PATH, KIWIBEAST_SOUND_RING_CLIP_NAME);
            kiwiBeastSoundRingBounds = pamPlayer.bounds(KIWIBEAST_SOUND_RING_PAM_PATH, KIWIBEAST_SOUND_RING_CLIP_NAME);
        } catch (Exception e) {
            Gdx.app.error("PlantAnimator", "Could not load kiwi beast sound-ring PAM: "
                    + KIWIBEAST_SOUND_RING_PAM_PATH, e);
        }
    }

    // حلقه‌های صدا باید کل خانه‌های تحت تأثیر را بپوشانند؛ شعاع با رشد Kiwi Beast بزرگ می‌شود
    private void drawKiwiBeastSoundRing(Batch batch, Plant plant, float stateTime, float x, float y) {
        if (kiwiBeastSoundRingClip == null) return;
        int radiusTiles = 1;
        com.workshop.models.gameModels.entities.plants.actions.PlantAction action =
                plant != null ? plant.getNormalAction() : null;
        if (action instanceof com.workshop.models.gameModels.entities.plants.actions.MeleeAction) {
            radiusTiles = Math.max(1,
                    ((com.workshop.models.gameModels.entities.plants.actions.MeleeAction) action).getAoeRadiusTiles());
        }
        int diameterTiles = 2 * radiusTiles + 1;
        float targetW = mapServices.getTileWidth() * diameterTiles;
        float targetH = mapServices.getTileHeight() * diameterTiles;
        float scaleX = (kiwiBeastSoundRingBounds != null && kiwiBeastSoundRingBounds.width > 0)
                ? targetW / kiwiBeastSoundRingBounds.width : mapServices.getEntityScaleX() * diameterTiles;
        float scaleY = (kiwiBeastSoundRingBounds != null && kiwiBeastSoundRingBounds.height > 0)
                ? targetH / kiwiBeastSoundRingBounds.height : mapServices.getEntityScaleY() * diameterTiles;
        pamPlayer.draw(batch, kiwiBeastSoundRingClip, stateTime, x, y, scaleX, scaleY, true, null);
    }

    // بارگذاری اولیه تمام انیمیشن‌ها در ابتدای بازی (ایده‌آل برای جلوگیری از افت فریم در حین بازی)
    private void loadAllPlantAnimations() {
        for (PlantType type : PlantType.values()) {
            Map<String, ClipRef> clips = new HashMap<>();

            // اول مسیر صریحِ ��پ دستی؛ اگر null بود، با نامِ نرمال‌شده‌ی enum — حذف اندرلاین و
            // بدون حس��سیت به حروف — چند مسیر کاندید در فولدرهای PLANT امتحان می‌شود تا فایل پیدا شود
            String pamPath = getPamPathForPlant(type);
            if (pamPath == null) pamPath = findPamPathByNormalizedName(type);

            if (pamPath != null) {
                // loadSync هم ممکن است exception بیندازد (مسیر خراب، فایل پوشه باشد و...)؛
                // در آن صورت فقط همین گیاه رد می‌شود تا کل بازی کرش نکند
                try {
                    pamPlayer.loadSync(pamPath);
                } catch (Exception e) {
                    Gdx.app.error("PlantAnimator", "Could not load PAM for " + type + ": " + pamPath, e);
                    continue;
                }

                // مهم: getClip برای کلیپ‌هایی که در PAM نیستند exception می‌اندازد (نه null)؛
                // پ�� هر کلیپ با tryGetClip گرفته می‌شود تا نبودنش فقط به معنای ردشدن باشد —
                // مثلاً گل آفتابگردان کلیپ shoot ندارد (کلیپ‌هایش: idle, special, plantfood, ...)
                MatchedClip idleMatch = tryGetFirstMatchingClip(pamPath, CLIP_IDLE_NAMES);
                if (idleMatch != null) {
                    clips.put(CLIP_IDLE, idleMatch.clip);
                    // اندازه‌ی واقعیِ بومِ این گیاه (نه فرضِ ثابتِ ۱۰۰ واحد) — بومِ هر PAM با
                    // بق��ه فرق دارد، همین اندازه برای اسکیلِ دقیقِ گیاه در drawPlantInternal
                    // استفاده می‌شود؛ اگر نامعتبر بود، فرمولِ عمومیِ
                    // tileWidth/MODEL_UNITS_PER_TILE به‌عنوان فالبک باقی می‌ماند؛ نکته: bounds() حتماً
                    // باید با همان نامی بخوانده شود که واقعاً پیدا شد (idleMatch.matchedName)، نه لزوماً اولین نامِ لیست
                    try {
                        Rectangle idleBounds = pamPlayer.bounds(pamPath, idleMatch.matchedName);
                        if (idleBounds != null && idleBounds.width > 0 && idleBounds.height > 0) {
                            plantBounds.put(type, idleBounds);
                        }
                    } catch (Exception e) {
                        Gdx.app.error("PlantAnimator", "Could not read bounds for " + type + ": " + pamPath, e);
                    }
                }

                // کلیپ انیمیشنِ قذای گیاه
                MatchedClip plantFoodMatch = tryGetFirstMatchingClip(pamPath, CLIP_PLANT_FOOD_NAMES);
                if (plantFoodMatch != null) {
                    clips.put(CLIP_PLANT_FOOD, plantFoodMatch.clip);
                }

                MatchedClip wallNutPlantFoodMatch = tryGetFirstMatchingClip(pamPath, CLIP_WALLNUT_PLANT_FOOD_NAMES);
                if (wallNutPlantFoodMatch != null) clips.put(CLIP_WALLNUT_PLANT_FOOD, wallNutPlantFoodMatch.clip);

                // کلیپ‌های زیبایی: شلیک / ضربه‌ی تن‌به‌تن / انفجار — هرکدام که در PAM بود اضافه می‌شود
                MatchedClip shootMatch = tryGetFirstMatchingClip(pamPath, CLIP_SHOOT_NAMES);
                if (shootMatch != null) clips.put(CLIP_SHOOT, shootMatch.clip);

                MatchedClip attackMatch = tryGetFirstMatchingClip(pamPath, CLIP_ATTACK_NAMES);
                if (attackMatch != null) clips.put(CLIP_ATTACK, attackMatch.clip);

                MatchedClip explodeMatch = tryGetFirstMatchingClip(pamPath, CLIP_EXPLODE_NAMES);
                if (explodeMatch != null) clips.put(CLIP_EXPLODE, explodeMatch.clip);

                // کلیپ « special »: انیمیشن تولیدِ خورشیدِ گل‌های آفتابگردان و کارهای ویژه‌ی مشابه
                MatchedClip specialMatch = tryGetFirstMatchingClip(pamPath, CLIP_SPECIAL_NAMES);
                if (specialMatch != null) clips.put(CLIP_SPECIAL, specialMatch.clip);

                // کلیپ « intro »: انیمیشنِ ورودِ مینت‌ها هنگامِ کاشته‌شدن (طبقِ درخواستِ کاربر)
                MatchedClip introMatch = tryGetFirstMatchingClip(pamPath, CLIP_INTRO_NAMES);
                if (introMatch != null) clips.put(CLIP_INTRO, introMatch.clip);

                MatchedClip outMatch = tryGetFirstMatchingClip(pamPath, CLIP_OUT_NAMES);
                if (outMatch != null) clips.put(CLIP_OUT, outMatch.clip);

                // کلیپ « plant_idle »: انیمیشنِ متفاوت از idle که در طولِ زمانِ مسلح‌شدنِ گیاه‌های
                // تله‌ای (مثلِ سیب‌زمینیِ مین) می‌شود (طبقِ درخواستِ کاربر)
                MatchedClip plantIdleMatch = tryGetFirstMatchingClip(pamPath, CLIP_PLANT_IDLE_NAMES);
                if (plantIdleMatch != null) clips.put(CLIP_PLANT_IDLE, plantIdleMatch.clip);

                // طبقِ درخواستِ کاربر: سه کلیپِ جداگانهِ شلیکِ SplitPea (جلو/عقب/هردو) — فقط برای گیاهیی که
                // واقعاً در PAMشان این کلیپ‌ها را داشته باشند چیزی اضافه می‌شود (بقیه‌ها بی‌اثر رد می‌شوند)
                MatchedClip splitPeaFrontMatch = tryGetFirstMatchingClip(pamPath, CLIP_SPLIT_PEA_FRONT_NAMES);
                if (splitPeaFrontMatch != null) clips.put(CLIP_SPLIT_PEA_FRONT, splitPeaFrontMatch.clip);

                MatchedClip splitPeaBackMatch = tryGetFirstMatchingClip(pamPath, CLIP_SPLIT_PEA_BACK_NAMES);
                if (splitPeaBackMatch != null) clips.put(CLIP_SPLIT_PEA_BACK, splitPeaBackMatch.clip);

                MatchedClip splitPeaBothMatch = tryGetFirstMatchingClip(pamPath, CLIP_SPLIT_PEA_BOTH_NAMES);
                if (splitPeaBothMatch != null) clips.put(CLIP_SPLIT_PEA_BOTH, splitPeaBothMatch.clip);

                // طبقِ درخواستِ کاربر: دو کلیپِ شلیکِ Kernel-pult (ذرت / کره)
                MatchedClip kernelPultKernelMatch = tryGetFirstMatchingClip(pamPath, CLIP_KERNEL_PULT_KERNEL_NAMES);
                if (kernelPultKernelMatch != null) clips.put(CLIP_KERNEL_PULT_KERNEL, kernelPultKernelMatch.clip);

                MatchedClip kernelPultButterMatch = tryGetFirstMatchingClip(pamPath, CLIP_KERNEL_PULT_BUTTER_NAMES);
                if (kernelPultButterMatch != null) clips.put(CLIP_KERNEL_PULT_BUTTER, kernelPultButterMatch.clip);

                // Tebgh md: se clip-e partab-e Bowling Bulb (Cyan/Blue/Orange) -- //to do: vaghti
                // asset-e vaghei ezafe shod, in bakhsh ro ba nam-haye vaghei check konid
                MatchedClip bowlingBulbCyanMatch = tryGetFirstMatchingClip(pamPath, CLIP_BOWLING_BULB_CYAN_NAMES);
                if (bowlingBulbCyanMatch != null) clips.put(CLIP_BOWLING_BULB_CYAN, bowlingBulbCyanMatch.clip);

                MatchedClip bowlingBulbBlueMatch = tryGetFirstMatchingClip(pamPath, CLIP_BOWLING_BULB_BLUE_NAMES);
                if (bowlingBulbBlueMatch != null) clips.put(CLIP_BOWLING_BULB_BLUE, bowlingBulbBlueMatch.clip);

                MatchedClip bowlingBulbOrangeMatch = tryGetFirstMatchingClip(pamPath, CLIP_BOWLING_BULB_ORANGE_NAMES);
                if (bowlingBulbOrangeMatch != null) clips.put(CLIP_BOWLING_BULB_ORANGE, bowlingBulbOrangeMatch.clip);

                // طبقِ درخواستِ کاربر: دو کلیپِ آسیبِ Wall-nut (یک‌سوم میانی / یک‌سوم پایانیِ HP)
                MatchedClip wallNutDamage1Match = tryGetFirstMatchingClip(pamPath, CLIP_WALLNUT_DAMAGE1_NAMES);
                if (wallNutDamage1Match != null) clips.put(CLIP_WALLNUT_DAMAGE1, wallNutDamage1Match.clip);

                MatchedClip wallNutDamage2Match = tryGetFirstMatchingClip(pamPath, CLIP_WALLNUT_DAMAGE2_NAMES);
                if (wallNutDamage2Match != null) clips.put(CLIP_WALLNUT_DAMAGE2, wallNutDamage2Match.clip);

                MatchedClip wallNutDamage3Match = tryGetFirstMatchingClip(pamPath, CLIP_WALLNUT_DAMAGE3_NAMES);
                if (wallNutDamage3Match != null) clips.put(CLIP_WALLNUT_DAMAGE3, wallNutDamage3Match.clip);

                MatchedClip squashFrontMatch = tryGetFirstMatchingClip(pamPath, CLIP_SQUASH_FRONT_NAMES);
                if (squashFrontMatch != null) clips.put(CLIP_SQUASH_FRONT, squashFrontMatch.clip);
                MatchedClip squashBackMatch = tryGetFirstMatchingClip(pamPath, CLIP_SQUASH_BACK_NAMES);
                if (squashBackMatch != null) clips.put(CLIP_SQUASH_BACK, squashBackMatch.clip);
                MatchedClip squashFoodRightMatch = tryGetFirstMatchingClip(pamPath, CLIP_SQUASH_FOOD_RIGHT_NAMES);
                if (squashFoodRightMatch != null) clips.put(CLIP_SQUASH_FOOD_RIGHT, squashFoodRightMatch.clip);
                MatchedClip squashFoodLeftMatch = tryGetFirstMatchingClip(pamPath, CLIP_SQUASH_FOOD_LEFT_NAMES);
                if (squashFoodLeftMatch != null) clips.put(CLIP_SQUASH_FOOD_LEFT, squashFoodLeftMatch.clip);

                MatchedClip wasabiFrontMatch = tryGetFirstMatchingClip(pamPath, CLIP_WASABI_WHIP_FRONT_NAMES);
                if (wasabiFrontMatch != null) clips.put(CLIP_WASABI_WHIP_FRONT, wasabiFrontMatch.clip);
                MatchedClip wasabiBackMatch = tryGetFirstMatchingClip(pamPath, CLIP_WASABI_WHIP_BACK_NAMES);
                if (wasabiBackMatch != null) clips.put(CLIP_WASABI_WHIP_BACK, wasabiBackMatch.clip);

                if (gainsArmorFromPlantFood(type)) {
                    bindPlantArmor(type, pamPath, wallNutPlantFoodMatch, plantFoodMatch, plantIdleMatch, idleMatch);
                }

                plantAnimations.put(type, clips);
            }
        }
    }

    // فالبک جستجوی PAM بر اساس نام گیاه، طبق قرارداد فولدرهای اسیت:
    // «768/FULL|INITIAL/PLANT/<NAME>/<NAME>.PAM» (مثل BLAZELEAF/BLAZELEAF.PAM)
    // تطبیق نام enum با نام فولدر/فایل بعد از حذف اندرلاین و ��دون حساسیت به حروف است؛
    // چون بعضی فایل‌ها اندرلاین دارند (مثل PRIMAL_PEASHOOTER.PAM) هر دو حالتِ با/بدون اندرلاین
    // برای نام فولدر و نام فایل امتحان می‌شود
    private String findPamPathByNormalizedName(PlantType type) {
        java.util.LinkedHashSet<String> names = new java.util.LinkedHashSet<>();
        names.add(type.name().replace("_", ""));
        names.add(type.name());
        String[] roots = {"768/FULL/PLANT/", "768/INITIAL/PLANT/"};
        for (String root : roots) {
            for (String folder : names) {
                for (String file : names) {
                    String candidate = root + folder + "/" + file + ".PAM";
                    try {
                        pamPlayer.loadSync(candidate);
                        return candidate;
                    } catch (Exception ignored) {
                        // این کاندید وجود نداشت — کاندید بعدی
                    }
                }
            }
        }
        return null;
    }

    // آیا برای این نوع گیاه انیمیشن (حداقل idle) لود شده است؟ — HUD برای آیکون پاکت از این می‌پرسد
    public boolean hasAnimationFor(PlantType type) {
        Map<String, ClipRef> clips = plantAnimations.get(type);
        return clips != null && clips.get(CLIP_IDLE) != null;
    }

    // اندازه‌ی واقعیِ بومِ خامِ idle این گیاه (برحسبِ واحدِ خودِ PAM) — HUD از این برای محاسبه‌ی
    // اسکیلِ مخصوصِ آیکونِ پاکتِ بذر استفاده می‌کند، چون آیکونِ پاکت (برخلافِ خودِ گیاهِ روی زمینِ
    // بازی) هیچ نرمالایزیِ تایل‌محوری ندارد و بومِ خامِ هر گیاه اندازه‌ی متفاوتی دارد
    public Rectangle getPlantBounds(PlantType type) {
        return plantBounds.get(type);
    }

    //  نسخه‌ی مقیاس‌دار: بزرگ/کوچک‌نمایی دورِ نقطه‌ی لنگر (x,y) — برای آیکون پاکت در HUD
    public void drawPlant(Batch batch, PlantType type, String state, float stateTime, float x, float y, float scale) {
        drawPlant(batch, type, state, stateTime, x, y, scale, false);
    }

    public void drawPlant(Batch batch, PlantType type, String state, float stateTime, float x, float y, float scale,
            boolean grayscale) {
        // این نسخه فقط برای آیکون‌های HUD (پاکت بذر) است؛ برخلافِ نسخه‌ی ۶-پارامتریِ زیر که برای
        // پیش‌نمایشِ روی زمینِ بازی (نشانگر موس) اسکیلِ تایل را هم اعمال می‌کند، اینجا فقط همان
        // scaleِ ورودی (اندازه‌ی خودِ آیکون) اعمال می‌شود — آیکونِ HUD صریحاً از اسکیلِ تایلِ زمینِ
        // بازی معاف است، وگرنه اشتباهاً با اندازه‌ی تایل هم ضرب می‌شد
        if (grayscale) GrayscaleShader.begin(batch);
        if (Math.abs(scale - 1f) > 0.001f) {
            Matrix4 oldTransform = batch.getTransformMatrix().cpy();
            batch.setTransformMatrix(oldTransform.cpy()
                .translate(x, y, 0)
                .scale(scale, scale, 1f)
                .translate(-x, -y, 0));
            drawPlantInternal(batch, type, state, stateTime, x, y, false, false, null);
            batch.setTransformMatrix(oldTransform);
        } else {
            drawPlantInternal(batch, type, state, stateTime, x, y, false, false, null);
        }
        if (grayscale) GrayscaleShader.end(batch);
    }

    // گرفتن امن کلیپ: اگر PAM آن کلیپ را نداشته باشد null برمی‌گردد (بدون کرش)
    private ClipRef tryGetClip(String pamPath, String clipName) {
        try {
            return pamPlayer.getClip(pamPath, clipName);
        } catch (IllegalArgumentException e) {
            return null;
        }
    }

    // نگهدارنده‌ی نتیجه‌ی ج��تجوی چندنامی: هم خودِ کلیپ و هم اینکه کدا�� نامِ کاندید واقعاً برای این گیاه پیدا شد (لازم است چون bounds() هم به همان نامِ دقیق نیاز دارد، نه فقط اسمِ اولِ لیست)
    private static final class MatchedClip {
        final String matchedName;
        final ClipRef clip;
        MatchedClip(String matchedName, ClipRef clip) {
            this.matchedName = matchedName;
            this.clip = clip;
        }
    }

    // طبقِ درخواستِ کاربر: هر «اسمِ تکی» قبلی برای هر حالت حالا یک لیستِ نامِ کاندید (به ترتیبِ اولویت) است. اینجا از اولین استرینگِ همین لیست شروع می‌شود و اولین نامی که همین گیاهِ خاص واقعاً در PAM خودش دارد برمی‌گردد. اگر گیاهی برای دو (یا بیشتر) نامِ این لیست هم‌زمان کلیپ داشته باشد، فقط همان اولی (بالاترین اولویت) انتخاب می‌شود
    private MatchedClip tryGetFirstMatchingClip(String pamPath, List<String> candidateNames) {
        for (String candidateName : candidateNames) {
            ClipRef clip = tryGetClip(pamPath, candidateName);
            if (clip != null) return new MatchedClip(candidateName, clip);
        }
        return null;
    }


    //  نسخه‌ی ساده (همان کلیات سمپل): بدون یخ‌زدگی، اختاپوس و جلوه آسیب
    public void drawPlant(Batch batch, PlantType type, String state, float stateTime, float x, float y) {
        drawPlantInternal(batch, type, state, stateTime, x, y, false, true, null);
    }

    //  نسخه‌ی کامل: همه‌ی جزئیات بصری از روی موجودیت گیاه استخراج می‌شود
    //  (سطح یخ‌زدگی، اختاپوس، جلوه‌ی آسیب، انیمیشن غذای گیاه)
    public void drawPlant(Batch batch, Plant plant, float stateTime, float x, float y) {
        drawPlant(batch, plant, resolveState(plant), stateTime, x, y);
    }

    // نسخه‌ی کامل با حال�� دلخواه: اگر خواستید حالت انیمیشن را دستی بدهید ولی
    // جزئیات بصری (یخ‌زدگی، اختاپوس) همچنان خودکار از روی موجودیت حساب می‌شود
    public void drawPlant(Batch batch, Plant plant, String state, float stateTime, float x, float y) {
        // اجباری: سطح یخ‌زدگی گیاه (۰ تا ۳)
        int frozenLevel = 0;
        PlantFrozen frozenEffect = plant.getFrozenEffect();
        if (frozenEffect != null) {
            frozenLevel = frozenEffect.getLevel();
        }

        boolean fullyFrozen = frozenLevel >= 3;
        boolean catCursed = plant.isCatCursed();
        boolean hitFlash = frozenLevel == 0 && !catCursed && plant.getState() == PlantState.HIT;
        Color tint = catCursed ? CAT_CURSE_TINT : (fullyFrozen ? FROZEN_TINT : null);

        // تا وقتی اختاپوس روی گیاه است خودِ گیاه (و یخ/حلقه‌های کیوی) دیده نمی‌شود؛
        // فقط انیمیشن اختاپوس پخش می‌شود و بعد از ازبین‌رفتنش گیاه دوباره ظاهر می‌شود
        if (plant.isOctopused()) {
            drawOctopusEffect(batch, stateTime, x, y);
            return;
        }

        // سطح ۳: بلوک یخ زیر گیاه، خود گیاه آبی — مثل یخ‌زدگی زامبی
        if (fullyFrozen) {
            drawIceEffect(frozenLevel, batch, stateTime, x, y);
        }

        drawPlantInternal(batch, plant.getPlantType(), state, stateTime, x, y, hitFlash, true, plant, tint);

        if (plant.getPlantType() == PlantType.KIWIBEAST && plant.getState() == PlantState.ACTIONING && !catCursed) {
            drawKiwiBeastSoundRing(batch, plant, stateTime, x, y);
        }

        // ��طح ۱ و ۲ همچنان overlay روی گیاه هستند
        if (frozenLevel > 0 && !fullyFrozen) {
            float iceY = y + ICE_LEVEL_1_2_Y_OFFSET_PIXELS;
            drawIceEffect(frozenLevel, batch, stateTime, x, iceY);
        }
    }

    // نگاشت وضعیت منطقی گیاه به نام کلیپ انیمیشن
    private String resolveState(Plant plant) {
        if (plant != null && plant.isCatCursed()) return CLIP_IDLE;
        switch (plant.getState()) {
            case FOOD_EFFECTING: {
                Map<String, ClipRef> foodClips = plantAnimations.get(plant.getPlantType());
                if (plant.getPlantType() == PlantType.SQUASH && foodClips != null) {
                    com.workshop.models.gameModels.entities.plants.foodEffects.PlantFoodEffect food =
                            plant.getPlantFoodEffect();
                    boolean jumpLeft = food instanceof com.workshop.models.gameModels.entities.plants.foodEffects.SquashFoodEffect
                            && ((com.workshop.models.gameModels.entities.plants.foodEffects.SquashFoodEffect) food).isJumpingLeft();
                    if (jumpLeft && foodClips.containsKey(CLIP_SQUASH_FOOD_LEFT)) return CLIP_SQUASH_FOOD_LEFT;
                    if (foodClips.containsKey(CLIP_SQUASH_FOOD_RIGHT)) return CLIP_SQUASH_FOOD_RIGHT;
                    if (foodClips.containsKey(CLIP_SQUASH_FOOD_LEFT)) return CLIP_SQUASH_FOOD_LEFT;
                }
                if (foodClips != null && foodClips.containsKey(CLIP_WALLNUT_PLANT_FOOD)) {
                    return CLIP_WALLNUT_PLANT_FOOD;
                }
                return CLIP_PLANT_FOOD;
            }
            case INTRO: {
                // طبقِ درخواستِ کاربر: انیمیشنِ ورودِ مینت‌ها هنگامِ کاشته‌شدن
                Map<String, ClipRef> introClips = plantAnimations.get(plant.getPlantType());
                if (introClips != null && introClips.containsKey(CLIP_INTRO)) return CLIP_INTRO;
                return CLIP_IDLE;
            }
            case OUT: {
                Map<String, ClipRef> outClips = plantAnimations.get(plant.getPlantType());
                if (outClips != null && outClips.containsKey(CLIP_OUT)) return CLIP_OUT;
                return CLIP_IDLE;
            }
            case ACTIONING:
                // هر گیاه با اولین کلیپِ اکشنی که دارد اجرا می‌شود
                Map<String, ClipRef> clips = plantAnimations.get(plant.getPlantType());

                if (plant.getPlantType() == PlantType.SQUASH && clips != null) {
                    com.workshop.models.gameModels.entities.plants.actions.PlantAction squashAction = plant.getNormalAction();
                    boolean crushBack = squashAction instanceof com.workshop.models.gameModels.entities.plants.actions.SquashAction
                            && ((com.workshop.models.gameModels.entities.plants.actions.SquashAction) squashAction).isCrushingBack();
                    if (crushBack && clips.containsKey(CLIP_SQUASH_BACK)) return CLIP_SQUASH_BACK;
                    if (clips.containsKey(CLIP_SQUASH_FRONT)) return CLIP_SQUASH_FRONT;
                    if (clips.containsKey(CLIP_SQUASH_BACK)) return CLIP_SQUASH_BACK;
                }

                // طبقِ درخواستِ کاربر: SplitPea بسته به جهتِ شلیک (جلو/عقب/هردو)
                // کلیپِ جداگانهِ خودش را دارد؛ نامِ دقیقِ هر کلیپ را در همین فایل
                // (بالا، سه ثابتِ CLIP_SPLIT_PEA_FRONT/BACK/BOTH) با نامِ واقعی داخلِ فایل PAM گیاه جایگزین کنید
                if (plant.getPlantType() == PlantType.WASABI_WHIP && clips != null) {
                    com.workshop.models.gameModels.entities.plants.actions.PlantAction wasabiAction = plant.getNormalAction();
                    if (wasabiAction instanceof com.workshop.models.gameModels.entities.plants.actions.MeleeAction) {
                        com.workshop.models.gameModels.entities.plants.actions.MeleeAction wasabiMelee =
                                (com.workshop.models.gameModels.entities.plants.actions.MeleeAction) wasabiAction;
                        if (wasabiMelee.isMeleeBackActive() && !wasabiMelee.isMeleeFrontActive()
                                && clips.containsKey(CLIP_WASABI_WHIP_BACK)) {
                            return CLIP_WASABI_WHIP_BACK;
                        }
                        if (clips.containsKey(CLIP_WASABI_WHIP_FRONT)) return CLIP_WASABI_WHIP_FRONT;
                    }
                }

                if (plant.getPlantType() == PlantType.SPLIT_PEA && clips != null) {
                    com.workshop.models.gameModels.entities.plants.actions.PlantAction splitPeaAction = plant.getNormalAction();
                    if (splitPeaAction instanceof com.workshop.models.gameModels.entities.plants.actions.ShootAction) {
                        com.workshop.models.gameModels.entities.plants.actions.ShootAction splitPeaShootAction =
                                (com.workshop.models.gameModels.entities.plants.actions.ShootAction) splitPeaAction;
                        boolean splitFront = splitPeaShootAction.isSplitPeaFrontActive();
                        boolean splitBack = splitPeaShootAction.isSplitPeaBackActive();
                        if (splitFront && splitBack && clips.containsKey(CLIP_SPLIT_PEA_BOTH)) return CLIP_SPLIT_PEA_BOTH;
                        if (splitFront && !splitBack && clips.containsKey(CLIP_SPLIT_PEA_FRONT)) return CLIP_SPLIT_PEA_FRONT;
                        if (splitBack && !splitFront && clips.containsKey(CLIP_SPLIT_PEA_BACK)) return CLIP_SPLIT_PEA_BACK;
                    }
                }

                // طبقِ درخواستِ کاربر: Kernel-pult بسته به نوع پرتابهِ همین اکشن
                // (ذرت = attack، کره = attack2) کلیپ جدا می‌گیرد
                if (plant.getPlantType() == PlantType.KERNEL_PULT && clips != null) {
                    com.workshop.models.gameModels.entities.plants.actions.PlantAction kernelPultAction = plant.getNormalAction();
                    if (kernelPultAction instanceof com.workshop.models.gameModels.entities.plants.actions.ShootAction) {
                        com.workshop.models.gameModels.entities.plants.actions.ShootAction kernelPultShootAction =
                                (com.workshop.models.gameModels.entities.plants.actions.ShootAction) kernelPultAction;
                        if (kernelPultShootAction.isShootingAltProjectile()
                                && clips.containsKey(CLIP_KERNEL_PULT_BUTTER)) {
                            return CLIP_KERNEL_PULT_BUTTER;
                        }
                        if (clips.containsKey(CLIP_KERNEL_PULT_KERNEL)) {
                            return CLIP_KERNEL_PULT_KERNEL;
                        }
                    }
                }

                // Tebgh md: Bowling Bulb bayad daghighan hamun tier-e partab-e in dor
                // (Cyan/Blue/Orange -- pendingBulbOverrideType-e ShootAction) ro anime konad,
                // hamun olgoo-ye Kernel-pult-e balaee
                if (plant.getPlantType() == PlantType.BOWLING_BULB && clips != null) {
                    com.workshop.models.gameModels.entities.plants.actions.PlantAction bowlingBulbAction = plant.getNormalAction();
                    if (bowlingBulbAction instanceof com.workshop.models.gameModels.entities.plants.actions.ShootAction) {
                        com.workshop.models.gameModels.entities.plants.actions.ShootAction bowlingBulbShootAction =
                                (com.workshop.models.gameModels.entities.plants.actions.ShootAction) bowlingBulbAction;
                        PlantProjectileType pendingBulbType = bowlingBulbShootAction.getPendingBulbOverrideType();
                        if (pendingBulbType == PlantProjectileType.BULB_ORANGE
                                && clips.containsKey(CLIP_BOWLING_BULB_ORANGE)) {
                            return CLIP_BOWLING_BULB_ORANGE;
                        }
                        if (pendingBulbType == PlantProjectileType.BULB_BLUE
                                && clips.containsKey(CLIP_BOWLING_BULB_BLUE)) {
                            return CLIP_BOWLING_BULB_BLUE;
                        }
                        if (clips.containsKey(CLIP_BOWLING_BULB_CYAN)) {
                            return CLIP_BOWLING_BULB_CYAN;
                        }
                    }
                }

                if (clips != null) {
                    if (clips.containsKey(CLIP_SHOOT)) return CLIP_SHOOT;
                    if (clips.containsKey(CLIP_ATTACK)) return CLIP_ATTACK;
                    if (clips.containsKey(CLIP_EXPLODE)) return CLIP_EXPLODE;
                    if (clips.containsKey(CLIP_SPECIAL)) return CLIP_SPECIAL;
                }
                return CLIP_IDLE;
            case HIT:
                // حین فلش آسیب، انیمیشن بیکار ادامه پیدا می‌کند
            case IDLE:
                // طبقِ درخواستِ کاربر: گیاه‌های تله‌ای تا زمانی که کاملاً مسلح نشده‌اند،
                // به‌جای idle کلیپ plant_idle را نشان می‌دهند
                if (plant.getState() == PlantState.IDLE && isArmingUp(plant)) {
                    Map<String, ClipRef> armingClips = plantAnimations.get(plant.getPlantType());
                    if (armingClips != null && armingClips.containsKey(CLIP_PLANT_IDLE)) return CLIP_PLANT_IDLE;
                }
                String wallNutIdle = resolveWallNutIdleClip(plant);
                if (wallNutIdle != null) return wallNutIdle;
            case DEAD:
            default:
                return CLIP_IDLE;
        }
    }

    // آیا این گیاه یک اکشنِ مین/تله (TrapExplodeAction) است که هنوز زمانِ مسلح‌شدنش تمام نشده؟
    private boolean isArmingUp(Plant plant) {
        com.workshop.models.gameModels.entities.plants.actions.PlantAction action = plant.getNormalAction();
        if (action instanceof com.workshop.models.gameModels.entities.plants.actions.TrapExplodeAction) {
            return !((com.workshop.models.gameModels.entities.plants.actions.TrapExplodeAction) action).isArmed();
        }
        return false;
    }

    // برای GameView: کلیدِ استیت‌تایمی که با کلیپِ واقعاً رسم‌شده (idle حینِ ضربه) هم��خوان است — طبق
    // درخواست کاربر حینِ ضربه‌خوردن نباید تایمرِ انیمیشن صفر شود؛ چون در این حالت هم کلیپِ نمایشی
    // idle است، اگر گیاه از قبل idle بوده شمارنده‌ی فریمش ادامه پیدا می‌کند و ان��میشن از اول پخش نمی‌شود
    public String resolveAnimStateKey(Plant plant) {
        if (plant != null && plant.isCatCursed()) return PlantState.IDLE.name() + "_cat";
        String base = plant.getState() == PlantState.HIT ? PlantState.IDLE.name() : plant.getState().name();
        if (isWallNutFamily(plant) && (plant.getState() == PlantState.IDLE || plant.getState() == PlantState.HIT)) {
            return base + "_" + wallNutDamageStage(plant);
        }
        if (plant.getPlantType() == PlantType.WASABI_WHIP && plant.getState() == PlantState.ACTIONING) {
            com.workshop.models.gameModels.entities.plants.actions.PlantAction wasabiAction = plant.getNormalAction();
            if (wasabiAction instanceof com.workshop.models.gameModels.entities.plants.actions.MeleeAction) {
                com.workshop.models.gameModels.entities.plants.actions.MeleeAction wasabiMelee =
                        (com.workshop.models.gameModels.entities.plants.actions.MeleeAction) wasabiAction;
                if (wasabiMelee.isMeleeBackActive() && !wasabiMelee.isMeleeFrontActive()) return base + "_back";
                return base + "_front";
            }
        }
        if (plant.getPlantType() == PlantType.SQUASH) {
            com.workshop.models.gameModels.entities.plants.actions.PlantAction squashAction = plant.getNormalAction();
            if (plant.getState() == PlantState.ACTIONING
                    && squashAction instanceof com.workshop.models.gameModels.entities.plants.actions.SquashAction) {
                return base + (((com.workshop.models.gameModels.entities.plants.actions.SquashAction) squashAction).isCrushingBack() ? "_back" : "_front");
            }
            com.workshop.models.gameModels.entities.plants.foodEffects.PlantFoodEffect food = plant.getPlantFoodEffect();
            if (plant.getState() == PlantState.FOOD_EFFECTING
                    && food instanceof com.workshop.models.gameModels.entities.plants.foodEffects.SquashFoodEffect) {
                return base + (((com.workshop.models.gameModels.entities.plants.foodEffects.SquashFoodEffect) food).isJumpingLeft() ? "_left" : "_right");
            }
        }
        return base;
    }

    private boolean isWallNutFamily(Plant plant) {
        return plant != null && plant.getPlantType() != null
                && plant.getPlantType().getFamily() == PlantCategory.WALL_NUT;
    }

    // تعداد ظاهر بر اساس HP: 1=فقط idle، 3=idle+دو آسیب، 4=idle+سه آسیب
    private int wallNutIdleStageCount(Plant plant) {
        if (plant == null || plant.getPlantType() == null) return 0;
        switch (plant.getPlantType()) {
            case SUN_BEAN:
                return 1;
            case WALL_NUT:
            case ENDURIAN:
            case SWEET_POTATO:
            case EXPLODE_O_NUT:
                return 4;
            default:
                return 3;
        }
    }

    // بالاترین عدد = سالم (idle). برای ۴ مرحله: 4 سالم، 3/2/1 آسیب. برای ۳ مرحله: 3 سالم، 2/1 آسیب.
    private int wallNutDamageStage(Plant plant) {
        int stages = wallNutIdleStageCount(plant);
        if (stages <= 1) return 1;
        int firstHp = Math.max(1, plant.getFirstHp());
        int hp = Math.max(0, plant.getHp());
        for (int stage = stages; stage > 1; stage--) {
            if (hp * stages > firstHp * (stage - 1)) return stage;
        }
        return 1;
    }

    private String resolveWallNutIdleClip(Plant plant) {
        if (!isWallNutFamily(plant) || plant.getState() == PlantState.DEAD) return null;
        Map<String, ClipRef> clips = plantAnimations.get(plant.getPlantType());
        if (clips == null) return null;
        int stages = wallNutIdleStageCount(plant);
        if (stages <= 1) return CLIP_IDLE;
        int stage = wallNutDamageStage(plant);
        if (stage == stages) return CLIP_IDLE;
        if (stage == stages - 1 && clips.containsKey(CLIP_WALLNUT_DAMAGE1)) return CLIP_WALLNUT_DAMAGE1;
        if (stage == stages - 2 && clips.containsKey(CLIP_WALLNUT_DAMAGE2)) return CLIP_WALLNUT_DAMAGE2;
        if (stages >= 4 && stage == 1 && clips.containsKey(CLIP_WALLNUT_DAMAGE3)) return CLIP_WALLNUT_DAMAGE3;
        return CLIP_IDLE;
    }

    //  متد اصلی رسم که بقیه‌ی نسخه‌ها در نهایت آن را صدا می‌زنند — طبقِ درخواستِ کاربر دیگر هیچ
    //  تغییرِ رنگی (نه برای یخ‌زدگی، نه برای اختاپوس) اینجا اعمال نمی‌شود؛ آن دو جلوه با
    //  drawIceEffect/drawOctopusEffect جدا و ر��ی همین گیاه رسم می‌شوند
    private void drawPlantInternal(Batch batch, PlantType type, String state, float stateTime, float x, float y,
                                   boolean hitFlash, boolean applyTileScale, Plant plant) {
        drawPlantInternal(batch, type, state, stateTime, x, y, hitFlash, applyTileScale, plant, null);
    }

    private void drawPlantInternal(Batch batch, PlantType type, String state, float stateTime, float x, float y,
                                   boolean hitFlash, boolean applyTileScale, Plant plant, Color tint) {
        Map<String, ClipRef> clips = plantAnimations.get(type);

        if (clips == null) return;

        // اول به دنبال حالت درخواستی (مثلا "shoot") می‌گردد، اگر نبود به "idle" سوئیچ می‌کند
        ClipRef clip = clips.getOrDefault(state, clips.get(CLIP_IDLE));
        if (clip == null) return;

        Color oldColor = null;
        if (tint != null) {
            oldColor = new Color(batch.getColor());
            batch.setColor(tint.r, tint.g, tint.b, oldColor.a);
        }

        // فلشِ سفیدِ آسیب با شیدرِ اختصاصی (نه ضرب‌رنگ) — دلیل در توضیحاتِ HitFlashShader
        if (hitFlash) HitFlashShader.begin(batch);

        // applyTileScale فقط برای رسمِ واقعیِ گیاه روی زمینِ بازی true است (چه گیاهِ کاشته‌شده، چه
        // پیش‌نمایشِ کنارِ نشانگرِ موس)؛ برای آیکونِ HUD (پاکتِ بذر) false است چون آن آیکون اندازه‌ی
        // خودش را دارد و نباید ��ا اندازه‌ی تایلِ زمینِ بازی ضرب شود.
        // طبقِ دستورِ صریحِ کاربر: دیگر از بومِ واقعیِ خودِ گیاه (plantBounds) استفاده نمی‌شود؛ به‌جای آن
        // همان مدلِ UniversalPamScale که ب��ای زامبی/پرتابه/قبر/... استفاده می‌شود اینجا هم به‌کار می‌رود،
        // به‌همراه اسکیلِ دستیِ مخصوصِ همین نوع گیاه (manualScaleFor) که کاربر جدا تنظیم می‌کند
        float scaleX = 1f;
        float scaleY = 1f;
        if (applyTileScale) {
            float manualScale = manualScaleFor(type);
            scaleX = UniversalPamScale.scaleX(pamPlayer, mapServices) * manualScale;
            scaleY = UniversalPamScale.scaleY(pamPlayer, mapServices) * manualScale;
        }
        boolean drawingFoodClip = CLIP_PLANT_FOOD.equals(state) || CLIP_WALLNUT_PLANT_FOOD.equals(state);
        pamPlayer.draw(batch, clip, stateTime, x, y, scaleX, scaleY, true,
                drawingFoodClip ? buildPlantVisibilityMap(plant, type) : null);
        if (plant != null && plant.hasArmor() && gainsArmorFromPlantFood(type) && !drawingFoodClip) {
            drawArmorOverlay(batch, type, x, y, scaleX, scaleY);
        }

        if (hitFlash) HitFlashShader.end(batch);

        if (oldColor != null) {
            batch.setColor(oldColor);
        }
    }

    // مثل زره زامبی: پارتیکل زره پیش‌فرض پنهان است. اسم‌هایی که در PAM نیستند نادیده گرفته می‌شوند.
    // همهٔ کاندیدها را true می‌کنیم تا بعد از تمام شدن plantfood هم زره روی idle بماند.
    private boolean gainsArmorFromPlantFood(PlantType type) {
        if (type == null) return false;
        switch (type) {
            case WALL_NUT:
            case TALL_NUT:
            case ENDURIAN:
            case EXPLODE_O_NUT:
            case PUMPKIN:
            case SUN_BEAN:
                return true;
            default:
                return false;
        }
    }

    private Map<String, Boolean> buildPlantVisibilityMap(Plant plant, PlantType type) {
        if (plant == null || !plant.hasArmor() || !gainsArmorFromPlantFood(type)) return null;
        Map<String, Boolean> visibilityMap = new HashMap<>();
        String cached = plantArmorParticle.get(type);
        if (cached != null) visibilityMap.put(cached, true);
        for (String candidateName : PLANT_ARMOR_PARTICLE_NAMES) {
            if (candidateName == null || candidateName.isEmpty()) continue;
            visibilityMap.put(candidateName, true);
        }
        if (visibilityMap.isEmpty()) return null;
        return visibilityMap;
    }

    private static final class ArmorOverlay {
        final String pamPath;
        final String clipName;
        final String partName;
        final float holdTime;

        ArmorOverlay(String pamPath, String clipName, String partName, float holdTime) {
            this.pamPath = pamPath;
            this.clipName = clipName;
            this.partName = partName;
            this.holdTime = holdTime;
        }
    }

    private void bindPlantArmor(PlantType type, String pamPath,
                                MatchedClip plantfoodOn, MatchedClip plantfood,
                                MatchedClip plantIdle, MatchedClip idle) {
        if (tryBindArmor(type, pamPath, plantfoodOn)) return;
        if (tryBindArmor(type, pamPath, plantfood)) return;
        if (tryBindArmor(type, pamPath, plantIdle)) return;
        tryBindArmor(type, pamPath, idle);
    }

    private boolean tryBindArmor(PlantType type, String pamPath, MatchedClip match) {
        if (type == null || pamPath == null || match == null || match.clip == null) return false;
        String part = findFirstVisibleArmorParticle(match.clip);
        if (part == null) return false;
        Rectangle[] frames = pamPlayer.partBoundsByFrame(match.clip, part);
        int last = 0;
        if (frames != null) {
            for (int i = 0; i < frames.length; i++) {
                if (frames[i] != null) last = i;
            }
        }
        int span = (frames == null || frames.length == 0) ? 1 : frames.length;
        float duration = pamPlayer.clipDurationSeconds(pamPath, match.matchedName);
        float holdTime = (last + 0.5f) * duration / span;
        plantArmorParticle.put(type, part);
        plantArmorOverlay.put(type, new ArmorOverlay(pamPath, match.matchedName, part, holdTime));
        return true;
    }

    private void drawArmorOverlay(Batch batch, PlantType type, float x, float y, float scaleX, float scaleY) {
        ArmorOverlay overlay = plantArmorOverlay.get(type);
        if (overlay == null || overlay.partName == null) return;
        boolean scaled = Math.abs(scaleX - 1f) > 0.001f || Math.abs(scaleY - 1f) > 0.001f;
        Matrix4 oldTransform = null;
        if (scaled) {
            oldTransform = batch.getTransformMatrix().cpy();
            batch.setTransformMatrix(oldTransform.cpy()
                    .translate(x, y, 0)
                    .scale(scaleX, scaleY, 1f)
                    .translate(-x, -y, 0));
        }
        pamPlayer.drawPart(batch, overlay.pamPath, overlay.clipName, overlay.holdTime, x, y, overlay.partName);
        if (oldTransform != null) {
            batch.setTransformMatrix(oldTransform);
        }
    }

    private String findFirstVisibleArmorParticle(ClipRef clip) {
        if (clip == null) return null;
        for (String candidateName : PLANT_ARMOR_PARTICLE_NAMES) {
            if (candidateName == null || candidateName.isEmpty()) continue;
            try {
                Rectangle[] frames = pamPlayer.partBoundsByFrame(clip, candidateName);
                if (frames == null) continue;
                for (Rectangle frame : frames) {
                    if (frame != null) return candidateName;
                }
            } catch (Exception ignored) {
                // این اسم در PAM این گیاه نیست
            }
        }
        return null;
    }

    // اسکیلِ دستیِ مخصوصِ هر نوع گیاه — روی همان اسکیلِ UniversalPamScale ضرب می‌شود؛ فعلاً ��مه ۱ هستند.
    //to do: اگر گیاهی نسبت به بقیه‌ی گیاهان خیلی بزرگ/کوچک بود، برای همان یک مقدار غیر از ۱ اینجا برگردان��د
    // (مثلاً: case CHOMPER: return 1.2f;)
    private float manualScaleFor(PlantType type) {
        if (type == null) return 1f;
        switch (type) {
            default:
                return 1f;
        }
    }

    private String getPamPathForPlant(PlantType type) {
        //to do
        switch (type) {
            case SUNFLOWER: return "768/INITIAL/PLANT/SUNFLOWER/SUNFLOWER.PAM";
            case TWIN_SUNFLOWER: return "768/INITIAL/PLANT/SUNFLOWER_TWIN/SUNFLOWER_TWIN.PAM";
            case SUN_SHROOM: return "768/FULL/PLANT/SUNSHROOM/SUNSHROOM.PAM";
            case PRIMAL_SUNFLOWER: return "768/FULL/PLANT/PRIMAL_SUNFLOWER/PRIMAL_SUNFLOWER.PAM";
            case GOLD_BLOOM: return "768/INITIAL/PLANT/GOLDBLOOM/GOLDBLOOM.PAM";

            case PEASHOOTER: return "768/INITIAL/PLANT/PEASHOOTER/PEASHOOTER.PAM";
            case REPEATER: return "768/INITIAL/PLANT/REPEATER/REPEATER.PAM";
            case THREEPEATER: return "768/INITIAL/PLANT/THREEPEATER/THREEPEATER.PAM";
            case SNOW_PEA: return "768/INITIAL/PLANT/SNOWPEA/SNOWPEA.PAM";
            case ROTOBAGA: return "768/FULL/PLANT/ROTORUTABAGA/ROTORUTABAGA.PAM";
            case PEA_POD: return "768/FULL/PLANT/PEAPOD/PEAPOD.PAM";
            case SPLIT_PEA: return "768/FULL/PLANT/SPLITPEA/SPLITPEA.PAM";
            case CITRON: return "768/FULL/PLANT/CITRON/CITRON.PAM";
            case CAULIPOWER: return "768/INITIAL/PLANT/CAULIPOWER/CAULIPOWER.PAM";
            case ELECTRIC_BLUEBERRY: return "768/INITIAL/PLANT/ELECTRICBLUEBERRY/ELECTRICBLUEBERRY.PAM";
            case BOWLING_BULB: return "768/FULL/PLANT/BOWLINGBULB/BOWLINGBULB.PAM";
            case CACTUS: return "768/INITIAL/PLANT/CACTUS/CACTUS.PAM";
            case FIRE_PEASHOOTER: return "768/INITIAL/PLANT/FIREPEASHOOTER/FIREPEASHOOTER.PAM";
            case STARFRUIT: return "768/INITIAL/PLANT/STARFRUIT/STARFRUIT.PAM";
            case GOO_PEASHOOTER: return "768/INITIAL/PLANT/GOOPEASHOOTER/GOOPEASHOOTER.PAM";
            case MEGA_GATLING_PEA: return "768/INITIAL/PLANT/MEGAGATLING/MEGAGATLING.PAM";// its a plant or project tile??!!
            case SEA_SHROOM: return "768/FULL/PLANT/SEASHROOM/SEASHROOM.PAM";
            case PUFF_SHROOM: return "768/INITIAL/PLANT/PUFFSHROOM/PUFFSHROOM.PAM";
            case FUME_SHROOM: return "768/INITIAL/PLANT/FUMESHROOM/FUMESHROOM.PAM";

            case CABBAGE_PULT: return "768/INITIAL/PLANT/CABBAGEPULT/CABBAGEPULT.PAM";
            case KERNEL_PULT: return "768/INITIAL/PLANT/KERNALPULT/KERNALPULT.PAM";
            case MELON_PULT: return "768/INITIAL/PLANT/MELONPULT/MELONPULT.PAM";
            case WINTER_MELON: return "768/FULL/PLANT/WINTERMELON/WINTERMELON.PAM";
            case PEPPER_PULT: return "768/FULL/PLANT/PEPPERPULT/PEPPERPULT.PAM";

            case POTATO_MINE: return "768/INITIAL/PLANT/POTATOMINE/POTATOMINE.PAM";
            case PRIMAL_POTATO_MINE: return "768/FULL/PLANT/PRIMAL_POTATOMINE/PRIMAL_POTATOMINE.PAM";
            case CHERRY_BOMB: return "768/FULL/PLANT/CHERRYBOMB/CHERRYBOMB.PAM";
            case SQUASH: return "768/INITIAL/PLANT/SQUASH/SQUASH.PAM";
            case GRAPESHOT: return "768/INITIAL/PLANT/GRAPESHOT/GRAPESHOT.PAM";
            case JALAPENO: return "768/INITIAL/PLANT/JALAPENO/JALAPENO.PAM";
            case DOOM_SHROOM: return "768/FULL/PLANT/DOOMSHROOM/DOOMSHROOM.PAM";
            case TANGLE_KELP: return "768/FULL/PLANT/TANGLEKELP/TANGLEKELP.PAM";
            case ICEBERG_LETTUCE: return "768/INITIAL/PLANT/ICEBURG/ICEBURG.PAM";

            case BONK_CHOY: return "768/INITIAL/PLANT/BONKCHOY/BONKCHOY.PAM";
            case PHAT_BEET: return "768/FULL/PLANT/PHATBEETS/PHATBEETS.PAM";
            case CHOMPER: return "768/INITIAL/PLANT/CHOMPER/CHOMPER.PAM";
            case WASABI_WHIP: return "768/INITIAL/PLANT/WASABIWHIP/WASABIWHIP.PAM";
            case KIWIBEAST: return "768/INITIAL/PLANT/KIWIBEAST/KIWIBEAST.PAM";

            case WALL_NUT: return "768/INITIAL/PLANT/WALLNUT/WALLNUT.PAM";
            case TALL_NUT: return "768/FULL/PLANT/TALLNUT/TALLNUT.PAM";
            case ENDURIAN: return "768/FULL/PLANT/ENDURIAN/ENDURIAN.PAM";
            case GARLIC: return "768/FULL/PLANT/GARLIC/GARLIC.PAM";
            case SWEET_POTATO: return "768/INITIAL/PLANT/SWEETPOTATO/SWEETPOTATO.PAM";
            case EXPLODE_O_NUT: return "768/INITIAL/PLANT/EXPLODEONUT/EXPLODEONUT.PAM";
            case PUMPKIN: return "768/INITIAL/PLANT/PUMPKIN/PUMPKIN.PAM";
            case SUN_BEAN: return "768/FULL/PLANT/SUNBEAN/SUNBEAN.PAM";

            case TORCHWOOD: return "768/INITIAL/PLANT/TORCHWOOD/TORCHWOOD.PAM";
            case MAGNET_SHROOM: return "768/FULL/PLANT/MAGNETSHROOM/MAGNETSHROOM.PAM";
            case HYPNO_SHROOM: return "768/INITIAL/PLANT/HYPNOSHROOM/HYPNOSHROOM.PAM";
            case CAT_TAIL: return "768/FULL/PLANT/SWEETHEARTSNARE/SWEETHEARTSNARE.PAM";
            case IMITATER: return "768/INITIAL/PLANT/IMITATER/IMITATER.PAM";
            case ICE_SHROOM: return "768/FULL/PLANT/ICESHROOM/ICESHROOM.PAM";
            case LILY_PAD: return "768/FULL/PLANT/LILYPAD/LILYPAD.PAM";
            case HOT_POTATO: return "768/FULL/PLANT/HOTPOTATO/HOTPOTATO.PAM";
            case GRAVE_BUSTER: return "768/INITIAL/PLANT/GRAVEBUSTER/GRAVEBUSTER.PAM";

            case ENLIGHTEN_MINT: return "768/INITIAL/EMPOWERMINTS/PLANT/ENLIGHTENMINT/ENLIGHTENMINT.PAM";
            case APPEASE_MINT: return "768/INITIAL/EMPOWERMINTS/PLANT/APPEASEMINT/APPEASEMINT.PAM";
            case ARMA_MINT: return "768/INITIAL/EMPOWERMINTS/PLANT/ARMAMINT/ARMAMINT.PAM";
            case BOMBARD_MINT: return "768/INITIAL/EMPOWERMINTS/PLANT/BOMBARDMINT/BOMBARDMINT.PAM";
            case ENFORCE_MINT: return "768/INITIAL/EMPOWERMINTS/PLANT/ENFORCEMINT/ENFORCEMINT.PAM";
            case REINFORCE_MINT: return "768/INITIAL/EMPOWERMINTS/PLANT/REINFORCEMINT/REINFORCEMINT.PAM";
            case ENCHANT_MINT: return "768/INITIAL/EMPOWERMINTS/PLANT/ENCHANTMINT/ENCHANTMINT.PAM";
            case PIERCE_MINT: return "768/INITIAL/EMPOWERMINTS/PLANT/CONTAINMINT/CONTAINMINT.PAM"; // مسیر PAM ندارد — رشته‌ی خالی نگذارید (loadSync("") پوشه را به‌جای فایل می‌خواند و AccessDeniedException می‌دهد)
            case CAT_TAIL_MINT: return "768/INITIAL/EMPOWERMINTS/PLANT/SPEARMINT/SPEARMINT.PAM";

            default: return null;
        }
    }
}
