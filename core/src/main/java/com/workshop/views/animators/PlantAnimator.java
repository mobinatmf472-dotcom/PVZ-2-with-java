package com.workshop.views.animators;

import com.workshop.models.gameModels.effects.PlantFrozen;
import com.workshop.models.gameModels.entities.plants.Plant;
import com.workshop.models.gameModels.enums.PlantState;
import com.workshop.models.gameModels.enums.PlantType;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.g2d.Batch;
import com.badlogic.gdx.math.Matrix4;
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

    // =================================================================
    // TODO: مسیر فایل PAM و نام کلیپِ افکتِ یخِ اضافه‌ای که روی گیاهانِ یخ‌زده (frozenLevel > 0)
    // نمایش داده می‌شود را اینجا وارد کنید (علاوه بر تینتِ آبی و اجزای یخِ خودِ گیاه که از قبل هست).
    // =================================================================
    private static final String ICE_EFFECT_PAM_PATH = null; // to do
    private static final String ICE_EFFECT_CLIP_NAME = null; // to do

    // مپ اصلی
    private final Map<PlantType, Map<String, ClipRef>> plantAnimations = new HashMap<>();

    private final PamPlayer pamPlayer;

    private ClipRef iceEffectClip;

    public PlantAnimator(PamPlayer pamPlayer) {
        this.pamPlayer = pamPlayer;
        loadAllPlantAnimations();
        loadIceEffectClip();
    }

    // لود امنِ کلیپِ افکتِ یخِ اضافه؛ تا وقتی TODO بالا پر نشده، این متد چیزی بارگذاری نمی‌کند و
    // drawIceEffect بی‌صدا رد می‌شود (بدونِ کرش)
    private void loadIceEffectClip() {
        if (ICE_EFFECT_PAM_PATH == null || ICE_EFFECT_CLIP_NAME == null) return;
        try {
            pamPlayer.loadSync(ICE_EFFECT_PAM_PATH);
            iceEffectClip = pamPlayer.getClip(ICE_EFFECT_PAM_PATH, ICE_EFFECT_CLIP_NAME);
        } catch (Exception e) {
            Gdx.app.error("PlantAnimator", "Could not load ice effect PAM: " + ICE_EFFECT_PAM_PATH, e);
        }
    }

    // رسمِ افکتِ یخِ اضافه دقیقاً با همان stateTimeِ گیاه (که وقتی گیاه کاملاً یخ‌زده باشد، طبق
    // فیکسِ GameView.nextStateTime دیگر جلو نمی‌رود)؛ یعنی این افکت هم مثلِ بقیه‌ی گیاه کاملاً
    // ثابت/pause می‌ماند، نه اینکه جدا و پیوسته در حالِ پخش باشد
    private void drawIceEffect(Batch batch, float stateTime, float x, float y) {
        if (iceEffectClip == null) return;
        pamPlayer.draw(batch, iceEffectClip, stateTime, x, y, true);
    }

    // بارگذاری اولیه تمام انیمیشن‌ها در ابتدای بازی (ایده‌آل برای جلوگیری از افت فریم در حین بازی)
    private void loadAllPlantAnimations() {
        for (PlantType type : PlantType.values()) {
            Map<String, ClipRef> clips = new HashMap<>();

            // اول مسیر صریحِ مپ دستی؛ اگر null بود، با نامِ نرمال‌شده‌ی enum — حذف اندرلاین و
            // بدون حساسیت به حروف — چند مسیر کاندید در فولدرهای PLANT امتحان می‌شود تا فایل پیدا شود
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
                if (idleClip != null) clips.put(CLIP_IDLE, idleClip);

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

    //  نسخه‌ی مقیاس‌دار: بزرگ/کوچک‌نمایی دورِ نقطه‌ی لنگر (x,y) — برای آیکون پاکت در HUD
    public void drawPlant(Batch batch, PlantType type, String state, float stateTime, float x, float y, float scale) {
        if (Math.abs(scale - 1f) > 0.001f) {
            Matrix4 oldTransform = batch.getTransformMatrix().cpy();
            batch.setTransformMatrix(oldTransform.cpy()
                    .translate(x, y, 0)
                    .scale(scale, scale, 1f)
                    .translate(-x, -y, 0));
            drawPlant(batch, type, state, stateTime, x, y);
            batch.setTransformMatrix(oldTransform);
        } else {
            drawPlant(batch, type, state, stateTime, x, y);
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
        drawPlantInternal(batch, type, state, stateTime, x, y, 0, false, null, false);
    }

    //  نسخه‌ی کامل: همه‌ی جزئیات بصری از روی موجودیت گیاه استخراج می‌شود
    //  (سطح یخ‌زدگی، اختاپوس، جلوه‌ی آسیب، انیمیشن غذای گیاه)
    public void drawPlant(Batch batch, Plant plant, float stateTime, float x, float y) {
        drawPlant(batch, plant, resolveState(plant), stateTime, x, y);
    }

    // نسخه‌ی کامل با حالت دلخواه: اگر خواستید حالت انیمیشن را دستی بدهید ولی
    // جزئیات بصری (یخ‌زدگی، اختاپوس، رنگ) همچنان خودکار از روی موجودیت حسا�� شود
    public void drawPlant(Batch batch, Plant plant, String state, float stateTime, float x, float y) {
        // اجباری: سطح یخ‌زدگی گیاه (۰ تا �� طبق فاز یک)
        int frozenLevel = 0;
        PlantFrozen frozenEffect = plant.getFrozenEffect();
        if (frozenEffect != null) {
            frozenLevel = frozenEffect.getLevel();
        }

        // اولویت رنگ: یخ‌زدگی (وضعیت ماندگارِ اجباری، با ضرب‌رنگِ معمولی) > فلش آسیب (جلوه‌ی لحظه‌ایِ
        // زیبایی، با شیدرِ سفیدکننده — چون ضرب‌رنگِ معمولی نمی‌تواند از رنگِ اصلیِ گیاه روشن‌تر/
        // سفیدتر شود
        Color tint = null;
        boolean hitFlash = false;
        if (frozenLevel > 0) {
            tint = FROZEN_TINTS[Math.min(frozenLevel, FROZEN_TINTS.length) - 1];
        } else if (plant.getState() == PlantState.HIT) {
            hitFlash = true;
        }

        // یخ باید اول (زیرِ گیاه) کشیده شود و بعد خودِ گیاهِ آبی‌شده‌ و ثابت/pause‌شده رویش کشیده شود
        if (frozenLevel > 0) {
            drawIceEffect(batch, stateTime, x, y);
        }

        drawPlantInternal(batch, plant.getPlantType(), state, stateTime, x, y,
                frozenLevel, plant.isOctopused(), tint, hitFlash);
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

    //  متد اصلی رسم که بقیه‌ی نسخه‌ها در نهایت آن را صدا می‌زنند
    private void drawPlantInternal(Batch batch, PlantType type, String state, float stateTime, float x, float y,
                                   int frozenLevel, boolean octopused, Color tint, boolean hitFlash) {
        Map<String, ClipRef> clips = plantAnimations.get(type);

        if (clips == null) return;

        // اول به دنبال حالت درخواستی (مثلا "shoot") می‌گردد، اگر نبود به "idle" سوئیچ می‌کند
        ClipRef clip = clips.getOrDefault(state, clips.get(CLIP_IDLE));
        if (clip == null) return;

        Map<String, Boolean> visibilityMap = buildVisibilityMap(frozenLevel, octopused);

        // تغییر ر��گ موقت بچ برای جلوه‌ها و برگرداندن آن بعد از رسم
        Color oldColor = null;
        if (tint != null) {
            oldColor = new Color(batch.getColor());
            batch.setColor(tint.r, tint.g, tint.b, oldColor.a);
        }

        // فلشِ سفیدِ آسیب با شیدرِ اختصاصی (نه ضرب‌رنگ) — دلیل در توضیحاتِ HitFlashShader
        if (hitFlash) HitFlashShader.begin(batch);

        pamPlayer.draw(batch, clip, stateTime, x, y, true, visibilityMap);

        if (hitFlash) HitFlashShader.end(batch);

        if (oldColor != null) {
            batch.setColor(oldColor);
        }
    }

    // ساخت هش‌مپ visibility (طبق README کتابخانه):
    //  - اجباری: جزء ی�� متناسب با سطح یخ‌زدگی نمایش داده می‌شود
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
