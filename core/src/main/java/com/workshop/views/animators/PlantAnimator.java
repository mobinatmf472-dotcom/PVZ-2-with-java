package com.workshop.views.animators;

import com.workshop.services.HandleMapServices;
import com.workshop.models.gameModels.effects.PlantFrozen;
import com.workshop.models.gameModels.entities.plants.Plant;
import com.workshop.models.gameModels.enums.PlantState;
import com.workshop.models.gameModels.enums.PlantType;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.g2d.Batch;
import com.badlogic.gdx.math.Matrix4;
import com.badlogic.gdx.math.Rectangle;
import pvz.libpvz.pam.ClipRef;
import pvz.libpvz.pam.PamPlayer;

import java.util.HashMap;
import java.util.Map;

public class PlantAnimator {

    private static final String CLIP_IDLE = "idle";             // بخش اجباری: حالت بیکار برای همه‌ی گیاهان
    private static final String CLIP_SHOOT = "shoot";           // زیبایی: انیمیشن شلیک
    private static final String CLIP_ATTACK = "attack";         // زیبایی: انیمیشن ضربه برای گیاهان تن‌به‌تن
    private static final String CLIP_EXPLODE = "explode";       // زیبایی: جلوه انفجار برای گیاهان انفجاری
    private static final String CLIP_SPECIAL = "special";       // انیمیشن ویژه — مثل تولید خورشید در گل آفتابگردان
    private static final String CLIP_PLANT_FOOD = "plantfood";  // اجباری: انیمیشن غذای گیاه که خود گیاه اجرا می‌کند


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

    // هر سه کلیپِ افکتِ یخ را بعد از لود اینجا نگه می‌داریم (اندیس ۰=سطح۱, ۱=سطح۲, ۲=سطح۳)
    private final ClipRef[] iceEffectClips = new ClipRef[3];
    // اندازه‌ی واقعیِ بومِ همین سه کلیپ (به همان دلیلِ plantBounds بالا)
    private final Rectangle[] iceEffectBounds = new Rectangle[3];

    // =================================================================
    // TODO (کاربر تکمیل می‌کند): آدرس فایلِ PAM و نامِ کلیپِ افکتِ اختاپوسی که روی گیاه نمایش
    // داده می‌شود (به‌جای تغییرِ رنگِ گیاه)
    // =================================================================
    private static final String OCTOPUS_EFFECT_PAM_PATH = "768/FULL/EFFECTS/ZOMBIE_OCTOPUS_PROJECTILE/ZOMBIE_OCTOPUS_PROJECTILE.PAM"; // to do
    private static final String OCTOPUS_EFFECT_CLIP_NAME ="animation3"; // to do

    private ClipRef octopusEffectClip;
    // اندازه‌ی واقعیِ بومِ کلیپِ افکتِ اختاپوس (به همان دلیلِ plantBounds بالا)
    private Rectangle octopusEffectBounds;

    // مپ اصلی
    private final Map<PlantType, Map<String, ClipRef>> plantAnimations = new HashMap<>();

    // اندازه‌ی واقعیِ بوم (bounds) هر گیاه — طبقِ همان idle که در پایین لود می‌شود؛ چون بومِ هر
    // PAM با بومِ بقیه فرق دارد، همین اندازه برای محاسبه‌ی اسکیلِ دقیقِ «کل کادرِ گیاه = یک
    // تایل» استفاده می‌شود، نه فرمولِ ثابتِ tileWidth/MODEL_UNITS_PER_TILE که برای موجودیت‌هایی
    // با بومِ همسان (زامبی، خورشید، ...) کافی بود ولی برای گیاهان درست از آب در نیامد
    private final Map<PlantType, Rectangle> plantBounds = new HashMap<>();

    private final PamPlayer pamPlayer;
    private final HandleMapServices mapServices;

    public PlantAnimator(PamPlayer pamPlayer, HandleMapServices mapServices) {
        this.pamPlayer = pamPlayer;
        this.mapServices = mapServices;
        loadAllPlantAnimations();
        loadIceEffectClips();
        loadOctopusEffectClip();
    }

    // لود امنِ هر سه کلیپِ افکتِ یخ؛ تا وقتی TODOهای بالا پر نشده باشند، هرکدام که مسیر/نامِ کلیپش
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
            // اندازه‌ی واقعیِ بومِ این افکت را هم می‌خوانیم — این افکت‌ها (که در اصل مالِ زامبی
            // هستند) بومِ متفاوتی از خودِ گیاه دارند، پس اسکیلِ خودشان باید مستقل حساب شود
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
        // اسکیل بر اساسِ بومِ واقعیِ همینِ کلیپِ افکت (نه بومِ فرضیِ ۱۰۰ واحدی)
        Rectangle bounds = iceEffectBounds[frozenLevel - 1];
        float scaleX = (bounds != null && bounds.width > 0) ? mapServices.getTileWidth() / bounds.width : mapServices.getEntityScaleX();
        float scaleY = (bounds != null && bounds.height > 0) ? mapServices.getTileHeight() / bounds.height : mapServices.getEntityScaleY();
        pamPlayer.draw(batch, clip, stateTime, x, y, scaleX, scaleY, true, null);
    }

    // رسمِ افکتِ اختاپوس روی گیاه — بدونِ هیچ تغییرِ رنگی، فقط خودِ افکتِ کاربر روی گیاه نمایش
    // داده می‌شود
    private void drawOctopusEffect(Batch batch, float stateTime, float x, float y) {
        if (octopusEffectClip == null) return;
        // اسکیل بر اساسِ بومِ واقعیِ کلیپِ افکتِ اختاپوس (نه بومِ فرضیِ ۱۰۰ واحدی)
        float scaleX = (octopusEffectBounds != null && octopusEffectBounds.width > 0) ? mapServices.getTileWidth() / octopusEffectBounds.width : mapServices.getEntityScaleX();
        float scaleY = (octopusEffectBounds != null && octopusEffectBounds.height > 0) ? mapServices.getTileHeight() / octopusEffectBounds.height : mapServices.getEntityScaleY();
        pamPlayer.draw(batch, octopusEffectClip, stateTime, x, y, scaleX, scaleY, true, null);
    }

    // بارگذاری اولیه تمام انیمیشن‌ها در ابتدای بازی (ایده‌آل برای جلوگیری از افت فریم در حین بازی)
    private void loadAllPlantAnimations() {
        for (PlantType type : PlantType.values()) {
            Map<String, ClipRef> clips = new HashMap<>();

            // اول مسیر صریحِ مپ دستی؛ اگر null بود، با نامِ نرمال‌شده‌ی enum — حذف اندرلاین و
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
                // پس هر کلیپ با tryGetClip گرفته می‌شود تا نبودنش فقط به معنای ردشدن باشد —
                // مثلاً گل آفتابگردان کلیپ shoot ندارد (کلیپ‌هایش: idle, special, plantfood, ...)
                ClipRef idleClip = tryGetClip(pamPath, CLIP_IDLE);
                if (idleClip != null) {
                    clips.put(CLIP_IDLE, idleClip);
                    // اندازه‌ی واقعیِ بومِ این گیاه (نه فرضِ ثابتِ ۱۰۰ واحد) — چون بومِ هر PAM با
                    // بقیه فرق دارد، همین اندازه برای اسکیلِ دقیقِ گیاه در drawPlantInternal
                    // استفاده می‌شود؛ اگر نامعتبر بود، فرمولِ عمومیِ
                    // tileWidth/MODEL_UNITS_PER_TILE به‌عنوان فالبک باقی می‌ماند
                    try {
                        Rectangle idleBounds = pamPlayer.bounds(pamPath, CLIP_IDLE);
                        if (idleBounds != null && idleBounds.width > 0 && idleBounds.height > 0) {
                            plantBounds.put(type, idleBounds);
                        }
                    } catch (Exception e) {
                        Gdx.app.error("PlantAnimator", "Could not read bounds for " + type + ": " + pamPath, e);
                    }
                }

                // کلیپ انیمیشن غذای گیاه
                ClipRef plantFoodClip = tryGetClip(pamPath, CLIP_PLANT_FOOD);
                if (plantFoodClip != null) clips.put(CLIP_PLANT_FOOD, plantFoodClip);

                // کلیپ‌های زیبایی: شلیک / ضربه‌ی تن‌به‌تن / انفجار — هرکدام که در PAM بود اضافه می‌شود
                ClipRef shootClip = tryGetClip(pamPath, CLIP_SHOOT);
                if (shootClip != null) clips.put(CLIP_SHOOT, shootClip);

                ClipRef attackClip = tryGetClip(pamPath, CLIP_ATTACK);
                if (attackClip != null) clips.put(CLIP_ATTACK, attackClip);

                ClipRef explodeClip = tryGetClip(pamPath, CLIP_EXPLODE);
                if (explodeClip != null) clips.put(CLIP_EXPLODE, explodeClip);

                // کلیپ «special»: انیمیشن تولید خورشیدِ گل‌های آفتابگردان و کارهای ویژه‌ی مشابه
                ClipRef specialClip = tryGetClip(pamPath, CLIP_SPECIAL);
                if (specialClip != null) clips.put(CLIP_SPECIAL, specialClip);

                plantAnimations.put(type, clips);
            }
        }
    }

    // فالبک جستجوی PAM بر اساس نام گیاه، طبق قرارداد فولدرهای اسیت:
    // «768/FULL|INITIAL/PLANT/<NAME>/<NAME>.PAM» (مثل BLAZELEAF/BLAZELEAF.PAM)
    // تطبیق نام enum با نام فولدر/فایل بعد از حذف اندرلاین و بدون حساسیت به حروف است؛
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
        // این نسخه فقط برای آیکون‌های HUD (پاکت بذر) است؛ برخلافِ نسخه‌ی ۶-پارامتریِ زیر که برای
        // پیش‌نمایشِ روی زمینِ بازی (نشانگر موس) اسکیلِ تایل را هم اعمال می‌کند، اینجا فقط همان
        // scaleِ ورودی (اندازه‌ی خودِ آیکون) اعمال می‌شود — آیکونِ HUD صریحاً از اسکیلِ تایلِ زمینِ
        // بازی معاف است، وگرنه اشتباهاً با اندازه‌ی تایل هم ضرب می‌شد
        if (Math.abs(scale - 1f) > 0.001f) {
            Matrix4 oldTransform = batch.getTransformMatrix().cpy();
            batch.setTransformMatrix(oldTransform.cpy()
                .translate(x, y, 0)
                .scale(scale, scale, 1f)
                .translate(-x, -y, 0));
            drawPlantInternal(batch, type, state, stateTime, x, y, false, false);
            batch.setTransformMatrix(oldTransform);
        } else {
            drawPlantInternal(batch, type, state, stateTime, x, y, false, false);
        }
    }

    // گرفتن امن کلیپ: اگر PAM آن کلیپ را نداشته باشد null برمی‌گردد (بدون کرش)
    private ClipRef tryGetClip(String pamPath, String clipName) {
        try {
            return pamPlayer.getClip(pamPath, clipName);
        } catch (IllegalArgumentException e) {
            return null;
        }
    }


    //  نسخه‌ی ساده (همان کلیات سمپل): بدون یخ‌زدگی، اختاپوس و جلوه آسیب
    public void drawPlant(Batch batch, PlantType type, String state, float stateTime, float x, float y) {
        drawPlantInternal(batch, type, state, stateTime, x, y, false, true);
    }

    //  نسخه‌ی کامل: همه‌ی جزئیات بصری از روی موجودیت گیاه استخراج می‌شود
    //  (سطح یخ‌زدگی، اختاپوس، جلوه‌ی آسیب، انیمیشن غذای گیاه)
    public void drawPlant(Batch batch, Plant plant, float stateTime, float x, float y) {
        drawPlant(batch, plant, resolveState(plant), stateTime, x, y);
    }

    // نسخه‌ی کامل با حالت دلخواه: اگر خواستید حالت انیمیشن را دستی بدهید ولی
    // جزئیات بصری (یخ‌زدگی، اختاپوس) همچنان خودکار از روی موجودیت حساب می‌شود
    public void drawPlant(Batch batch, Plant plant, String state, float stateTime, float x, float y) {
        // اجباری: سطح یخ‌زدگی گیاه (۰ تا ۳)
        int frozenLevel = 0;
        PlantFrozen frozenEffect = plant.getFrozenEffect();
        if (frozenEffect != null) {
            frozenLevel = frozenEffect.getLevel();
        }

        // طبقِ درخواستِ کاربر: یخ‌زدگی هیچ تغییرِ رنگی روی گیاه ایجاد نمی‌کند؛ فقط فلشِ سفیدِ آسیب
        // (جلوه‌ی لحظه‌ایِ زیبایی، با شیدرِ سفیدکننده) همچنان مثلِ قبل کار می‌کند — به‌جز وقتی گیاه
        // یخ‌زده است، طبقِ همان اولویتِ قبلی، تا این دو جلوه با هم تداخل نکنند
        boolean hitFlash = frozenLevel == 0 && plant.getState() == PlantState.HIT;

        // یخ (بدونِ هیچ تغییرِ رنگی، فقط افکتِ خودِ کاربر متناسب با سطح) باید اول (زیرِ گیاه) کشیده شود
        if (frozenLevel > 0) {
            drawIceEffect(frozenLevel, batch, stateTime, x, y);
        }

        drawPlantInternal(batch, plant.getPlantType(), state, stateTime, x, y, hitFlash, true);

        // اختاپوس (بدونِ هیچ تغییرِ رنگی، فقط افکتِ خودِ کاربر) روی گیاه، بعد از خودِ گیاه کشیده می‌شود
        if (plant.isOctopused()) {
            drawOctopusEffect(batch, stateTime, x, y);
        }
    }

    // نگاشت وضعیت منطقی گیاه به نام کلیپ انیمیشن
    private String resolveState(Plant plant) {
        switch (plant.getState()) {
            case FOOD_EFFECTING:
                // اجباری: انیمیشن غذای گیاه که خود گیاه اجرا می‌کند
                return CLIP_PLANT_FOOD;
            case ACTIONING:
                // هر گیاه با اولین کلیپ اکشنی ��ه دارد اجرا می‌شود:
                // تیراندازها "shoot"، تن‌به‌تن‌ها "attack"، انفجاری‌ها "explode"
                Map<String, ClipRef> clips = plantAnimations.get(plant.getPlantType());
                if (clips != null) {
                    if (clips.containsKey(CLIP_SHOOT)) return CLIP_SHOOT;
                    if (clips.containsKey(CLIP_ATTACK)) return CLIP_ATTACK;
                    if (clips.containsKey(CLIP_EXPLODE)) return CLIP_EXPLODE;
                    // تولیدکننده‌های خورشید کلیپ اکشن ندارند؛ انیمیشن «special» همان انیمیشن
                    // تولید خورشید است — قبلاً لود ��می‌شد و گیاه همیشه idle دیده می‌شد، برای همین
                    // به‌نظر می‌رسید گیاه هرگز وارد حالت تولید نمی‌شود
                    if (clips.containsKey(CLIP_SPECIAL)) return CLIP_SPECIAL;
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

    // برای GameView: کلیدِ استیت‌تایمی که با کلیپِ واقعاً رسم‌شده (idle حینِ ضربه) هم‌خوان است — طبق
    // درخواست کاربر حینِ ضربه‌خوردن نباید تایمرِ انیمیشن صفر شود؛ چون در این حالت هم کلیپِ نمایشی
    // idle است، اگر گیاه از قبل idle بوده شمارنده‌ی فریمش ادامه پیدا می‌کند و انیمیشن از اول پخش نمی‌شود
    public String resolveAnimStateKey(Plant plant) {
        return plant.getState() == PlantState.HIT ? PlantState.IDLE.name() : plant.getState().name();
    }

    //  متد اصلی رسم که بقیه‌ی نسخه‌ها در نهایت آن را صدا می‌زنند — طبقِ درخواستِ کاربر دیگر هیچ
    //  تغییرِ رنگی (نه برای یخ‌زدگی، نه برای اختاپوس) اینجا اعمال نمی‌شود؛ آن دو جلوه با
    //  drawIceEffect/drawOctopusEffect جدا و روی همین گیاه رسم می‌شوند
    private void drawPlantInternal(Batch batch, PlantType type, String state, float stateTime, float x, float y,
                                   boolean hitFlash, boolean applyTileScale) {
        Map<String, ClipRef> clips = plantAnimations.get(type);

        if (clips == null) return;

        // اول به دنبال حالت درخواستی (مثلا "shoot") می‌گردد، اگر نبود به "idle" سوئیچ می‌کند
        ClipRef clip = clips.getOrDefault(state, clips.get(CLIP_IDLE));
        if (clip == null) return;

        // فلشِ سفیدِ آسیب با شیدرِ اختصاصی (نه ضرب‌رنگ) — دلیل در توضیحاتِ HitFlashShader
        if (hitFlash) HitFlashShader.begin(batch);

        // applyTileScale فقط برای رسمِ واقعیِ گیاه روی زمینِ بازی true است (چه گیاهِ کاشته‌شده، چه
        // پیش‌نمایشِ کنارِ نشانگرِ موس)؛ برای آیکونِ HUD (پاکتِ بذر) false است چون آن آیکون اندازه‌ی
        // خودش را دارد و نباید با اندازه‌ی تایلِ زمینِ بازی ضرب شود.
        // طبقِ دستورِ صریحِ کاربر: دیگر از بومِ واقعیِ خودِ گیاه (plantBounds) استفاده نمی‌شود؛ به‌جای آن
        // همان مدلِ UniversalPamScale که برای زامبی/پرتابه/قبر/... استفاده می‌شود اینجا هم به‌کار می‌رود،
        // به‌همراه اسکیلِ دستیِ مخصوصِ همین نوع گیاه (manualScaleFor) که کاربر جدا تنظیم می‌کند
        float scaleX = 1f;
        float scaleY = 1f;
        if (applyTileScale) {
            float manualScale = manualScaleFor(type);
            scaleX = UniversalPamScale.scaleX(pamPlayer, mapServices) * manualScale;
            scaleY = UniversalPamScale.scaleY(pamPlayer, mapServices) * manualScale;
        }
        pamPlayer.draw(batch, clip, stateTime, x, y, scaleX, scaleY, true, null);

        if (hitFlash) HitFlashShader.end(batch);
    }

    // اسکیلِ دستیِ مخصوصِ هر نوع گیاه — روی همان اسکیلِ UniversalPamScale ضرب می‌شود؛ فعلاً همه ۱ هستند.
    //to do: اگر گیاهی نسبت به بقیه‌ی گیاهان خیلی بزرگ/کوچک بود، برای همان یک مقدار غیر از ۱ اینجا برگردانید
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
            case SNOW_PEA: return null;
            case ROTOBAGA: return null;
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
            case CAT_TAIL: return null;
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
            case PIERCE_MINT: return null; // مسیر PAM ندارد — رشته‌ی خالی نگذارید (loadSync("") پوشه را به‌جای فایل می‌خواند و AccessDeniedException می‌دهد)
            case CAT_TAIL_MINT: return null;

            default: return null;
        }
    }
}
