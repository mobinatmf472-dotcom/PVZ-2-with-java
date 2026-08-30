package com.workshop.views.animators;

import com.workshop.services.HandleMapServices;
import com.workshop.models.gameModels.effects.Butter;
import com.workshop.models.gameModels.effects.Chilled;
import com.workshop.models.gameModels.effects.ZombieFrozen;
import com.workshop.models.gameModels.entities.zombies.Zombie;
import com.workshop.models.gameModels.enums.ArmorType;
import com.workshop.models.gameModels.enums.ZombieAttackFx;
import com.workshop.models.gameModels.enums.ZombieState;
import com.workshop.models.gameModels.enums.ZombieType;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.g2d.Batch;
import com.badlogic.gdx.math.Rectangle;
import pvz.libpvz.pam.ClipRef;
import pvz.libpvz.pam.PamPlayer;

import java.util.Arrays;
import java.util.EnumMap;
import java.util.EnumSet;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

public class ZombieAnimator {

    private static final String CLIP_WALK = "walk";
    private static final String CLIP_EAT = "eat";
    private static final String CLIP_IDLE = "idle";
    private static final String CLIP_DEATH = "death";
    private static final String CLIP_SPECIAL_ABILITY = "special_ability";
    private static final String CLIP_WALK_NEWSPAPER = "walk_newspaper";
    private static final String CLIP_EAT_NEWSPAPER = "eat_newspaper";
    private static final String CLIP_IDLE_NEWSPAPER = "idle_newspaper";

    // مثل PlantAnimator: هر حالت به‌جای یک اسم ثابت، یک لیست نام کاندید (به ترتیب اولویت) دارد.
    // برای هر زامبی اولین اسمی که در PAM خودش وجود داشته باشد انتخاب می‌شود.
    // نام رایج را اول نگه دارید؛ اسم خاص یک زامبی را بعداً به همین لیست اضافه کنید.
    private static final List<String> CLIP_WALK_NAMES = Arrays.asList(
        "walk_newspaper", CLIP_WALK, "walking", "run", "push", "animation","idle");
    private static final List<String> CLIP_EAT_NAMES = Arrays.asList(
        "eat_newspaper", CLIP_EAT, "attack", "bite", "chew");
    private static final List<String> CLIP_IDLE_NAMES = Arrays.asList(
        "idle_newspaper", CLIP_IDLE, "loop", "animation", "play");
    private static final List<String> CLIP_DEATH_NAMES = Arrays.asList(
            CLIP_DEATH, "die", "normal_death", "death_normal", "dying", "death_newspaper");


    private static final float ARM_LOSS_HEALTH_PERCENT = 0f;
    private static final float DAMAGED_ARMOR_PERCENT = 2f / 3f;
    private static final float CRITICAL_ARMOR_PERCENT = 1f / 3f;

   //to do
    private static final String ARM_PART = "zombie_arm_outer_lower";
    private static final String HEAD_PART = "zombie_skull";
    private static final String BUTTER_PART = "butter";


    private static final Map<ArmorType, String[]> ARMOR_PARTS = new EnumMap<>(ArmorType.class);
    //to do
    static {
        ARMOR_PARTS.put(ArmorType.CONE,
                new String[]{"zombie_armor_cone_norm", "zombie_armor_cone_damage_01", "zombie_armor_cone_damage_02"});
        ARMOR_PARTS.put(ArmorType.BUCKET,
                new String[]{"zombie_armor_bucket_norm", "zombie_armor_bucket_damage_01", "zombie_armor_bucket_damage_02"});
        ARMOR_PARTS.put(ArmorType.BLOCK,
                new String[]{"zombie_armor_brick_norm", "zombie_armor_brick_damage_01", "zombie_armor_brick_damage_02"});
        // شوالیه روی همان PAMِ DEFAULT است؛ این پارتیکل‌ها پیش‌فرض نامرئی‌اند و باید همه‌شان با هم true شوند.
        // اگر حتی یکی از لایه‌های chain mail از لیست حذف شود، زره دیده نمی‌شود.
        // کلاهخود شوالیه در دیتای بازی «Crown» است؛ روی همین PAM بقیه زره‌ها zombie_armor_*_norm هستند.
        // مثل chain mail همه لایه‌های مرتبط باید همزمان true شوند.
        ARMOR_PARTS.put(ArmorType.HELMET, new String[]{
                "zombie_crown_armor", "_zombie_crown_armor", "zombie_armor_crown", "_zombie_armor_crown",
                "_zombie_armor_crown_states", "zombie_armor_crown_states", "zombie_dark_crown_armor",
                "_zombie_dark_armor_crown", "zombie_armor_crown_norm", "zombie_crown_armor_norm",
                "zombie_dark_armor_crown_norm", "_zombie_dark_armor_crown_states", "_zombie_armor_crown_norm",
                "zombie_helmet_armor", "_zombie_helmet_armor", "zombie_armor_helmet", "_zombie_armor_helmet",
                "_zombie_armor_helmet_states", "zombie_armor_helmet_norm", "zombie_dark_helmet_armor",
                "_zombie_dark_armor_helmet", "zombie_helmet_armor_norm", "zombie_dark_armor_helmet_norm",
                "_zombie_dark_armor_helmet_states", "zombie_knight_armor", "_zombie_knight_armor",
                "zombie_armor_knight", "_zombie_armor_knight", "_zombie_armor_knight_states",
                "zombie_dark_knight_armor", "_zombie_dark_armor_knight", "zombie_armor_knight_norm",
                "zombie_knight_armor_norm", "zombie_armor_knight_helmet", "_zombie_armor_knight_helmet",
                "zombie_knight_helmet", "_zombie_knight_helmet", "zombie_dark_knight_helmet",
                "_zombie_dark_knight_helmet", "zombie_armor_helmet_dark"
        });
        ARMOR_PARTS.put(ArmorType.CHAIN_MAIL, new String[]{
                "zombie_shoulder_armor", "_zombie_shoulder_armor", "zombie_armor_shoulder",
                "_zombie_armor_shoulder", "_zombie_armor_shoulder_states", "zombie_dark_shoulder_armor",
                "_zombie_dark_armor_shoulder", "zombie_armor_chainmail", "zombie_shoulder_armor_norm"
        });
        ARMOR_PARTS.put(ArmorType.NEWSPAPER,
                new String[]{"_zombie_newspaper", "_zombie_newspaper_dmg1", "_zombie_newspaper_dmg2"});
        ARMOR_PARTS.put(ArmorType.BARREL,
                new String[]{"zombie_armor_barrel_norm", "zombie_armor_barrel_dmg1", "zombie_armor_barrel_dmg2"});
        ARMOR_PARTS.put(ArmorType.ARCADE_MACHINE,
                new String[]{"zombie_armor_arcade_norm", "zombie_armor_arcade_dmg1", "zombie_armor_arcade_dmg2"});
        ARMOR_PARTS.put(ArmorType.ICE_BLOCK,
                new String[]{"zombie_armor_iceblock_norm", "zombie_armor_iceblock_dmg1", "zombie_armor_iceblock_dmg2"});
    }

    // =================================================================
    // TODO: اسم کلیپ انیمیشنِ «کار خاص» (special ability) هرکدوم از این زامبی‌ها را اینجا وارد کنید.
    // این انیمیشن‌ها توی همون فایل PAM خودِ زامبی هستند (همون مسیری که getPamPathForZombie برای آن
    // زامبی برمی‌گرداند)؛ فقط اسمِ کلیپ از زامبی به زامبی فرق دارد، برای همین این مپ به‌ازای هر
    // ZombieType یک اسم کلیپ جداگانه نگه می‌دارد. هر مقداری که اینجا null بماند، اصلاً بارگذاری
    // نمی‌شود (بدون کرش رد می‌شود؛ همان زامبی موقع کار خاص فقط idle نشان داده می‌شود).
    // =================================================================
    private static final Map<ZombieType, String> SPECIAL_ABILITY_CLIP_NAMES = new EnumMap<>(ZombieType.class);
    static {
        SPECIAL_ABILITY_CLIP_NAMES.put(ZombieType.GARGANTUAR, "fire"); // کلیپ اول پرتاب ایمپ؛ cannon_fire جدا لود می‌شود
        SPECIAL_ABILITY_CLIP_NAMES.put(ZombieType.ALLSTAR, "kick"); // to do — تکل/حمله‌ی فوتبالیست
        SPECIAL_ABILITY_CLIP_NAMES.put(ZombieType.RA, "power"); // to do — دزدیدن خورشید از زمین
        SPECIAL_ABILITY_CLIP_NAMES.put(ZombieType.TURQUOISE, "power"); // to do — دزدیدن خورشید از بازیکن
        SPECIAL_ABILITY_CLIP_NAMES.put(ZombieType.SNORKEL, null); // to do — شیرجه‌ی غواص//left(زیرآب اینمیشن نداره)
        SPECIAL_ABILITY_CLIP_NAMES.put(ZombieType.HUNTER, "throw"); // to do — شکارچی
        SPECIAL_ABILITY_CLIP_NAMES.put(ZombieType.OCTOPUS, "toss"); // to do — پرتاب اختاپوس
        SPECIAL_ABILITY_CLIP_NAMES.put(ZombieType.TOMB_RAISER, "power");
        // بقیه‌ی زامبی‌های دارای کار خاص (اگر بعداً خواستید برایشان هم انیمیشن جدا نشان داده شود)؛
        // فعلاً چون در SEPARATE_SPECIAL_ABILITY_ANIMATION_TYPES نیستند فقط idle نشانشان می‌دهد،
        // ولی اسم کلیپشان را هم می‌توانید همینجا از الان وارد کنید
        SPECIAL_ABILITY_CLIP_NAMES.put(ZombieType.FISHERMAN, null);
        SPECIAL_ABILITY_CLIP_NAMES.put(ZombieType.JUGGLER, "spin");
        SPECIAL_ABILITY_CLIP_NAMES.put(ZombieType.WIZARD, null);
        SPECIAL_ABILITY_CLIP_NAMES.put(ZombieType.KING, null);
        SPECIAL_ABILITY_CLIP_NAMES.put(ZombieType.PIANO, "play");
        SPECIAL_ABILITY_CLIP_NAMES.put(ZombieType.BARREL_ROLLER, null);
        SPECIAL_ABILITY_CLIP_NAMES.put(ZombieType.PEASHOOTER_ZOMBIE, null);
        SPECIAL_ABILITY_CLIP_NAMES.put(ZombieType.JALAPENO_ZOMBIE, null);
        SPECIAL_ABILITY_CLIP_NAMES.put(ZombieType.SQUASH_ZOMBIE, null);
    }

    // طبق درخواست کاربر: فقط این ۷ نوع (غول‌پیکر / فوتبالیست / دو زامبیِ خورشید‌دزد (Ra و Turquoise) /
    // غواص / شکارچی / اختاپوس‌پرت‌کن) وقتی در حال انجام کار خاص هستند (USING_ABILITY) انیمیشن جدای
    // خودشان را نشان می‌دهند؛ بقیه‌ی زامبی‌ها حتی اگر کار خاص دیگری هم داشته باشند همچنان با idle
    // نشان داده می‌شوند
    private static final Set<ZombieType> SEPARATE_SPECIAL_ABILITY_ANIMATION_TYPES = EnumSet.of(
            ZombieType.GARGANTUAR, ZombieType.ALLSTAR, ZombieType.RA, ZombieType.TURQUOISE,
            ZombieType.SNORKEL, ZombieType.HUNTER, ZombieType.OCTOPUS, ZombieType.PIANO, ZombieType.JUGGLER);


    private static final Color FROZEN_TINT = new Color(0.55f, 0.75f, 1f, 1f);      // یخ‌زده: آبی پررنگ‌تر
    private static final Color CHILLED_TINT = new Color(0.62f, 0.98f, 1f, 1f);      // کندشده: یخی روشن
    private static final Color NEAR_FINISH_TINT = new Color(1f, 0.65f, 0.65f, 1f); // نزدیک خط پایان: قرمز
    private static final Color HYPNOTIZED_TINT = new Color(0.85f, 0.7f, 1f, 1f);   // هیپنوتیزم: بنفش
    private static final Color SUBMERGED_TINT = new Color(0.18f, 0.42f, 0.78f, 1f); // غواص زیر آب: آبی تیره
    // طبقِ درخواستِ کاربر: زامبی‌هایی که بعدِ مرگ فودافکت رها می‌کنند (glowing) از همان لحظه‌ی ورودشان به بازی سبز دیده می‌شوند
    private static final Color GLOWING_TINT = new Color(0.45f, 1f, 0.45f, 1f);

    // =================================================================
    // TODO: مسیر فایل PAM و ��ام کلیپِ افکتِ یخِ اضافه‌��ی که روی زامبیِ کاملاً یخ‌زده (isFrozenSolid)
    // نمایش داده می‌شود را اینجا وارد کنید (علاوه بر تینتِ آبیِ FROZEN_TINT که از قبل هست).
    // =================================================================
    private static final String ICE_EFFECT_PAM_PATH = "768/INITIAL/EFFECTS/ICEBLOOM_ICE_BLOCK_ZOMBIE/ICEBLOOM_ICE_BLOCK_ZOMBIE.PAM"; // to do
    private static final String ICE_EFFECT_CLIP_NAME = "idle"; // to do

    private ClipRef iceEffectClip;

    // =================================================================
    // TODO: مسیر فایل PAM و نام کلیپِ انیمیشنِ گردباد (فصل مصر باستان) را اینجا وارد کنید.
    // این جلوه وقتی نمایش داده می‌شود که Zombie.isInTornado() درست باشد (یعنی درست بعد از
    // این‌که AncientEgyptStrategy.onZombieEntering زامبی را چند خانه جلوتر پرتاب کرده و تاخیرِ
    // AncientEgyptChapter.TORNADO_DELAY_SECONDS هنوز تمام نشده است).
    // =================================================================
    private static final String TORNADO_EFFECT_PAM_PATH = "768/INITIAL/EFFECTS/SANDSTORM_TOP/SANDSTORM_TOP.PAM"; // to do
    private static final String TORNADO_EFFECT_CLIP_NAME = "loop"; // to do

    private ClipRef tornadoEffectClip;

    // دستگاه آرکید فایل PAM جدا از خود زامبی دارد و جلوی زامبی رسم می‌شود.
    // مسیر و اسم کلیپ را اینجا وارد کنید.
    private static final String ARCADE_MACHINE_PAM_PATH = "768/FULL/EFFECTS/80S_ARCADE_CABINET/80S_ARCADE_CABINET.PAM"; // to do مثلاً "768/FULL/ZOMBIE/ZOMBIE_80S_ARCADE_MACHINE/ZOMBIE_80S_ARCADE_MACHINE.PAM"
    private static final String ARCADE_MACHINE_CLIP_NAME = "idle"; // to do
    private static final float ARCADE_MACHINE_FRONT_OFFSET_TILES = 1.0f;
    private static final float ARCADE_MACHINE_EXTRA_PIXELS = 20f;
    private ClipRef arcadeMachineClip;

    // پیانو فایل PAM جدا از خود زامبی پیانیست دارد
    private static final String PIANO_INSTRUMENT_PAM_PATH = "768/FULL/ZOMBIE/PIANO/PIANO.PAM";
    private static final String PIANO_INSTRUMENT_IDLE_CLIP = "idle";
    private static final String PIANO_INSTRUMENT_PLAY_CLIP = "play";
    private ClipRef pianoInstrumentIdleClip;
    private ClipRef pianoInstrumentPlayClip;

    // =================================================================
    // TODO (کاربر تکمیل می‌کند): مسیر PAM و اسم کلیپ افکت روی زامبی هدف
    // Electric Blueberry: ابر رعدوبرق بالای زامبی
    // Caulipower: انیمیشن جلوی زامبی
    // Magnet-shroom: انیمیشن جلوی زامبی (جدا از Caulipower)
    // =================================================================
    private static final String ELECTRIC_BLUEBERRY_CLOUD_PAM_PATH = "768/INITIAL/EFFECTS/ELECTRICBLUEBERRY_CLOUD_PROJECTILE/ELECTRICBLUEBERRY_CLOUD_PROJECTILE.PAM"; // to do
    private static final String ELECTRIC_BLUEBERRY_CLOUD_CLIP_NAME = "start"; // to do
    private static final String CAULIPOWER_TARGET_FX_PAM_PATH = "768/INITIAL/EFFECTS/CAULIPOWER_PROJECTILE/CAULIPOWER_PROJECTILE.PAM"; // to do
    private static final String CAULIPOWER_TARGET_FX_CLIP_NAME = "animation3"; // to do
    private static final String MAGNET_TARGET_FX_PAM_PATH = "768/INITIAL/EFFECTS/CAULIPOWER_PROJECTILE/CAULIPOWER_PROJECTILE.PAM"; // to do
    private static final String MAGNET_TARGET_FX_CLIP_NAME = "animation"; // to do

    private ClipRef electricBlueberryCloudClip;
    private Rectangle electricBlueberryCloudBounds;
    private ClipRef caulipowerTargetFxClip;
    private Rectangle caulipowerTargetFxBounds;
    private ClipRef magnetTargetFxClip;
    private Rectangle magnetTargetFxBounds;

    private final Map<ZombieType, Map<String, ClipRef>> zombieAnimations = new HashMap<>();

    // فالبک نهایی: اولین انیمیشنی که با موفقیت لود شود این‌جا نگه داشته می‌شود تا اگر نوعی
    // مسیر PAM نداشت (یا فایلش روی دیسک نبود)، زامبی به‌جای نامرئی‌ماندن با بدنه‌ی یک
    // زامبیِ دیگر رسم شود — ریشه‌ی باگ «گاهی رندر می‌شود، گاهی نه» همین null‌بودن بود
    private Map<String, ClipRef> fallbackClips = null;

    private final PamPlayer pamPlayer;
    private final HandleMapServices mapServices;

    public ZombieAnimator(PamPlayer pamPlayer, HandleMapServices mapServices) {
        this.pamPlayer = pamPlayer;
        this.mapServices = mapServices;
        loadAllZombieAnimations();
        loadIceEffectClip();
        loadTornadoEffectClip();
        loadAttackFxClips();
        loadArcadeMachineClip();
        loadPianoInstrumentClips();
    }

    private void loadArcadeMachineClip() {
        if (ARCADE_MACHINE_PAM_PATH == null || ARCADE_MACHINE_CLIP_NAME == null) return;
        try {
            pamPlayer.loadSync(ARCADE_MACHINE_PAM_PATH);
            arcadeMachineClip = pamPlayer.getClip(ARCADE_MACHINE_PAM_PATH, ARCADE_MACHINE_CLIP_NAME);
        } catch (Exception e) {
            Gdx.app.error("ZombieAnimator", "Could not load arcade machine PAM: " + ARCADE_MACHINE_PAM_PATH, e);
        }
    }

    // لود امنِ کلیپِ افکتِ یخِ اضافه؛ تا وقتی TODO بالا پر نشده، این متد چیزی بارگذاری نمی‌کند و
    // drawIceEffect بی‌صدا رد می‌شود (بدونِ کرش)
    private void loadIceEffectClip() {
        if (ICE_EFFECT_PAM_PATH == null || ICE_EFFECT_CLIP_NAME == null) return;
        try {
            pamPlayer.loadSync(ICE_EFFECT_PAM_PATH);
            iceEffectClip = pamPlayer.getClip(ICE_EFFECT_PAM_PATH, ICE_EFFECT_CLIP_NAME);
        } catch (Exception e) {
            Gdx.app.error("ZombieAnimator", "Could not load ice effect PAM: " + ICE_EFFECT_PAM_PATH, e);
        }
    }

    // رسمِ افکتِ یخِ اضافه دقی��اً با همان stateTimeِ زامبی (که وقتی کاملاً یخ‌زده باشد، طبق فیکسِ
    // GameView.nextStateTime دیگر جلو نمی‌رود)؛ یعنی این افکت هم مثلِ بقیه‌ی زامبی کاملاً
    // ثابت/pause می‌ماند، نه اینکه جدا و پیوسته در حالِ پخش باشد
    private void drawIceEffect(Batch batch, float stateTime, float x, float y) {
        if (iceEffectClip == null) return;
        pamPlayer.draw(batch, iceEffectClip, stateTime, x, y,
                UniversalPamScale.scaleX(pamPlayer, mapServices),
                UniversalPamScale.scaleY(pamPlayer, mapServices), true, null);
    }

    // لود امنِ کلیپِ انیمیشنِ گردباد؛ تا وقتی TODOِ بالا پر نشده، این متد چیزی بارگ��اری نمی‌کند و
    // drawTornadoEffect بی‌صدا رد می‌شود (بدونِ کرش)
    private void loadAttackFxClips() {
        electricBlueberryCloudClip = loadAttackFxClip(ELECTRIC_BLUEBERRY_CLOUD_PAM_PATH,
                ELECTRIC_BLUEBERRY_CLOUD_CLIP_NAME, "electric blueberry cloud");
        if (electricBlueberryCloudClip != null && ELECTRIC_BLUEBERRY_CLOUD_PAM_PATH != null) {
            try {
                electricBlueberryCloudBounds = pamPlayer.bounds(ELECTRIC_BLUEBERRY_CLOUD_PAM_PATH,
                        ELECTRIC_BLUEBERRY_CLOUD_CLIP_NAME);
            } catch (Exception ignored) {}
        }
        caulipowerTargetFxClip = loadAttackFxClip(CAULIPOWER_TARGET_FX_PAM_PATH,
                CAULIPOWER_TARGET_FX_CLIP_NAME, "caulipower target fx");
        if (caulipowerTargetFxClip != null && CAULIPOWER_TARGET_FX_PAM_PATH != null) {
            try {
                caulipowerTargetFxBounds = pamPlayer.bounds(CAULIPOWER_TARGET_FX_PAM_PATH,
                        CAULIPOWER_TARGET_FX_CLIP_NAME);
            } catch (Exception ignored) {}
        }
        magnetTargetFxClip = loadAttackFxClip(MAGNET_TARGET_FX_PAM_PATH,
                MAGNET_TARGET_FX_CLIP_NAME, "magnet target fx");
        if (magnetTargetFxClip != null && MAGNET_TARGET_FX_PAM_PATH != null) {
            try {
                magnetTargetFxBounds = pamPlayer.bounds(MAGNET_TARGET_FX_PAM_PATH, MAGNET_TARGET_FX_CLIP_NAME);
            } catch (Exception ignored) {}
        }
    }

    private ClipRef loadAttackFxClip(String pamPath, String clipName, String label) {
        if (pamPath == null || clipName == null) return null;
        try {
            pamPlayer.loadSync(pamPath);
            return pamPlayer.getClip(pamPath, clipName);
        } catch (Exception e) {
            Gdx.app.error("ZombieAnimator", "Could not load " + label + " PAM: " + pamPath, e);
            return null;
        }
    }

    private void drawAttackFx(Batch batch, Zombie zombie, float x, float y) {
        if (zombie == null) return;
        ZombieAttackFx fx = zombie.getAttackFx();
        if (fx == null || fx == ZombieAttackFx.NONE) return;
        float fxTime = zombie.getAttackFxSeconds();
        switch (fx) {
            case THUNDER_CLOUD:
                drawAttackFxClip(batch, electricBlueberryCloudClip, electricBlueberryCloudBounds,
                        fxTime, x, y + mapServices.getTileHeight() * 0.7f);
                break;
            case CAULIPOWER_FRONT:
                drawAttackFxClip(batch, caulipowerTargetFxClip, caulipowerTargetFxBounds,
                        fxTime, x + frontOffsetX(zombie), y);
                break;
            case MAGNET_FRONT:
                drawAttackFxClip(batch, magnetTargetFxClip, magnetTargetFxBounds,
                        fxTime, x + frontOffsetX(zombie), y);
                break;
            default:
                break;
        }
    }

    private float frontOffsetX(Zombie zombie) {
        float offset = mapServices.getTileWidth() * 0.4f;
        return zombie != null && zombie.isHypnotized() ? offset : -offset;
    }

    private void drawAttackFxClip(Batch batch, ClipRef clip, Rectangle bounds, float stateTime, float x, float y) {
        if (clip == null) return;
        float scaleX = UniversalPamScale.scaleX(pamPlayer, mapServices);
        float scaleY = UniversalPamScale.scaleY(pamPlayer, mapServices);
        pamPlayer.draw(batch, clip, stateTime, x, y, scaleX, scaleY, true, null);
    }

    private void loadTornadoEffectClip() {
        if (TORNADO_EFFECT_PAM_PATH == null || TORNADO_EFFECT_CLIP_NAME == null) return;
        try {
            pamPlayer.loadSync(TORNADO_EFFECT_PAM_PATH);
            tornadoEffectClip = pamPlayer.getClip(TORNADO_EFFECT_PAM_PATH, TORNADO_EFFECT_CLIP_NAME);
        } catch (Exception e) {
            Gdx.app.error("ZombieAnimator", "Could not load tornado effect PAM: " + TORNADO_EFFECT_PAM_PATH, e);
        }
    }

    // رسمِ جلوه‌ی گردباد روی زامبی. برخلافِ drawIceEffect (که داخلِ paintZombie صدا زده می‌شود و با
    // stateTimeِ خودِ زامبی pause می‌شود)، این متد public است و GameView آن را در یک ��اسِ کاملاً
    // جداگانه بعد از رسمِ کل صفحه صدا می‌زند تا طبق درخواستِ کاربر روی همه‌چیزِ دیگرِ صفحه (تایل‌ها/
    // گیاهان/زامبی‌ها/پرتابه‌ها/خورشیدها) کشیده شود؛ stateTimeِ آن هم مستقل و پیوسته جلو می‌رود تا
    // خودِ انیمیشنِ گردباد در طولِ تاخیر کامل پخش شود
    public void drawTornadoEffect(Batch batch, float stateTime, float x, float y) {
        if (tornadoEffectClip == null) return;
        pamPlayer.draw(batch, tornadoEffectClip, stateTime, x, y,
                UniversalPamScale.scaleX(pamPlayer, mapServices),
                UniversalPamScale.scaleY(pamPlayer, mapServices), true, null);
    }


    private void loadAllZombieAnimations() {
        for (ZombieType type : ZombieType.values()) {

            // همه‌ی نوع‌هایی که مسیر PAM دارند لود ��ی‌شوند — حتی زره‌دارها؛ قبلاً زره‌دارها
            // (CONE_HEAD/BUCKET_HEAD/BRICK_HEAD/NEWS_PAPER) با بهانه‌ی نگاشت به بدنه‌ی پایه رد
            // می‌شدند و چون DEFAULT هم مسیر ندارد، عملاً هیچ‌کدامشان هرگز رندر نمی‌شدند
            Map<String, ClipRef> clips = new HashMap<>();
            String pamPath = loadFirstAvailablePamPath(type);

            if (pamPath != null) {

                // مهم: getClip برای کلیپ‌هایی که در PAM نیستند exception می‌اندازد (نه null)؛
                // پس هر کلیپ با tryGetClip گرفته می‌شود تا نبودنش فقط به معنای ردشدن باشد

                // کلیپ‌های روزنامه جدا لود می‌شوند تا بعد از بین رفتن زره، انیمیشن walk/‌eat/‌idle بدون روزنامه پخش شود
                putClipIfPresent(clips, pamPath, CLIP_WALK_NEWSPAPER);
                putClipIfPresent(clips, pamPath, CLIP_EAT_NEWSPAPER);
                putClipIfPresent(clips, pamPath, CLIP_IDLE_NEWSPAPER);

                // حالت پیش‌فرض زامبی — walk عادی، بدون اینکه walk_newspaper جایش را بگیرد
                ClipRef walkClip = tryGetClipExcluding(pamPath, CLIP_WALK_NAMES, CLIP_WALK_NEWSPAPER);
                if (walkClip != null) clips.put(CLIP_WALK, walkClip);

                // کلیپ خوردن گیاه
                ClipRef eatClip = tryGetClipExcluding(pamPath, CLIP_EAT_NAMES, CLIP_EAT_NEWSPAPER);
                if (eatClip != null) clips.put(CLIP_EAT, eatClip);

                // کلیپ بیکار
                ClipRef idleClip = tryGetClipExcluding(pamPath, CLIP_IDLE_NAMES, CLIP_IDLE_NEWSPAPER);
                if (idleClip != null) clips.put(CLIP_IDLE, idleClip);

                // کلیپ مرگ — نامش در بعضی PAMها «death» نیست؛ چند نام رایج به‌ترتیب امتحان می‌شود
                ClipRef deathClip = tryGetFirstMatchingClip(pamPath, CLIP_DEATH_NAMES);
                if (deathClip != null) clips.put(CLIP_DEATH, deathClip);

                // کلیپ انیمی��ن «کار خاص»؛ اسمش برای هر زامبی از SPECIAL_ABILITY_CLIP_NAMES خوانده
                // می‌شود (همان PAM خودِ زامبی، فقط اسم کلیپ فرق دارد). تا وقتی آن مپ برای این نوع
                // پر نشده (null)، این کلیپ لود نمی‌ش��د و بعداً به idle بازمی‌گردیم
                String specialAbilityClipName = SPECIAL_ABILITY_CLIP_NAMES.get(type);
                if (specialAbilityClipName != null) {
                    ClipRef specialAbilityClip = tryGetClip(pamPath, specialAbilityClipName);
                    if (specialAbilityClip != null) {
                        clips.put(CLIP_SPECIAL_ABILITY, specialAbilityClip);
                        clips.put(specialAbilityClipName, specialAbilityClip);
                    }
                }
                // کلیپ‌های دومرحله‌ای گارگانتوار: smash_left بعد eat، cannon_fire بعد fire
                if (type == ZombieType.GARGANTUAR) {
                    putClipIfPresent(clips, pamPath, "smash_left");
                    putClipIfPresent(clips, pamPath, "cannon_fire");
                    putClipIfPresent(clips, pamPath, "fire");
                }

                fillMissingBodyClips(clips);
                if (!clips.isEmpty()) {
                    zombieAnimations.put(type, clips);
                    if (fallbackClips == null) fallbackClips = clips;
                }
            }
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

    // چند نام کاندید را به‌ترتیب امتحان می‌کند و اولین کلیپ موجود را برمی‌گرداند
    private ClipRef tryGetClipAny(String pamPath, String... clipNames) {
        for (String name : clipNames) {
            ClipRef clip = tryGetClip(pamPath, name);
            if (clip != null) return clip;
        }
        return null;
    }

    // مثل PlantAnimator: از اول لیست شروع می‌شود و اولین نامی که در PAM همین زامبی باشد برمی‌گردد
    private ClipRef tryGetFirstMatchingClip(String pamPath, List<String> candidateNames) {
        if (candidateNames == null) return null;
        for (String candidateName : candidateNames) {
            ClipRef clip = tryGetClip(pamPath, candidateName);
            if (clip != null) return clip;
        }
        return null;
    }

    private void putClipIfPresent(Map<String, ClipRef> clips, String pamPath, String clipName) {
        ClipRef clip = tryGetClip(pamPath, clipName);
        if (clip != null) clips.put(clipName, clip);
    }

    private boolean isOneShotClip(String state) {
        return "smash_left".equals(state)
                || "cannon_fire".equals(state)
                || "fire".equals(state);
    }

    private ClipRef tryGetClipExcluding(String pamPath, List<String> candidateNames, String excludedName) {
        if (candidateNames == null) return null;
        for (String candidateName : candidateNames) {
            if (candidateName == null || candidateName.equals(excludedName)) continue;
            ClipRef clip = tryGetClip(pamPath, candidateName);
            if (clip != null) return clip;
        }
        return null;
    }

    private boolean hasNewspaperArmor(Zombie zombie) {
        return zombie != null
                && zombie.getType() == ZombieType.NEWS_PAPER
                && zombie.getArmors() != null
                && zombie.getArmors().contains(ArmorType.NEWSPAPER);
    }

    private boolean hasNewspaperArmor(List<ArmorType> armors) {
        return armors != null && armors.contains(ArmorType.NEWSPAPER);
    }

    private String loadFirstAvailablePamPath(ZombieType type) {
        for (String path : getPamPathsForZombie(type)) {
            if (path == null) continue;
            try {
                pamPlayer.loadSync(path);
                return path;
            } catch (Exception e) {
                Gdx.app.error("ZombieAnimator", "Could not load PAM for " + type + ": " + path, e);
            }
        }
        return null;
    }

    private String[] getPamPathsForZombie(ZombieType type) {
        String primary = getPamPathForZombie(type);
        if (type == ZombieType.PIANO) {
            return new String[] {
                    "768/FULL/ZOMBIE/ZOMBIE_PIANO/ZOMBIE_PIANO.PAM",
                    primary
            };
        }
        if (type == ZombieType.KING) {
            return new String[] {
                    primary,
                    "768/FULL/ZOMBIE/ZOMBIE_KING/ZOMBIE_KING.PAM",
                    "768/FULL/ZOMBIE/KING/KING.PAM"
            };
        }
        return primary == null ? new String[0] : new String[] { primary };
    }

    private void fillMissingBodyClips(Map<String, ClipRef> clips) {
        ClipRef any = null;
        for (ClipRef clip : clips.values()) {
            if (clip != null) {
                any = clip;
                break;
            }
        }
        if (any == null) return;
        if (!clips.containsKey(CLIP_WALK)) clips.put(CLIP_WALK, any);
        if (!clips.containsKey(CLIP_IDLE)) clips.put(CLIP_IDLE, any);
        if (!clips.containsKey(CLIP_EAT)) clips.put(CLIP_EAT, any);
    }

    private void loadPianoInstrumentClips() {
        if (PIANO_INSTRUMENT_PAM_PATH == null) return;
        try {
            pamPlayer.loadSync(PIANO_INSTRUMENT_PAM_PATH);
            pianoInstrumentIdleClip = tryGetClip(PIANO_INSTRUMENT_PAM_PATH, PIANO_INSTRUMENT_IDLE_CLIP);
            pianoInstrumentPlayClip = tryGetClip(PIANO_INSTRUMENT_PAM_PATH, PIANO_INSTRUMENT_PLAY_CLIP);
            if (pianoInstrumentPlayClip == null) pianoInstrumentPlayClip = pianoInstrumentIdleClip;
            if (pianoInstrumentIdleClip == null) pianoInstrumentIdleClip = pianoInstrumentPlayClip;
        } catch (Exception e) {
            Gdx.app.error("ZombieAnimator", "Could not load piano instrument PAM: " + PIANO_INSTRUMENT_PAM_PATH, e);
        }
    }

    private void drawPianoInstrument(Batch batch, Zombie zombie, float stateTime, float x, float y) {
        if (zombie == null || zombie.getType() != ZombieType.PIANO) return;
        boolean playing = zombie.getZombieState() == ZombieState.USING_ABILITY;
        ClipRef clip = playing ? pianoInstrumentPlayClip : pianoInstrumentIdleClip;
        if (clip == null) return;
        float scaleX = UniversalPamScale.scaleX(pamPlayer, mapServices);
        if (zombie.isHypnotized()) scaleX = -scaleX;
        pamPlayer.draw(batch, clip, stateTime, x, y,
                scaleX, UniversalPamScale.scaleY(pamPlayer, mapServices), true, null);
    }

    private void drawArcadeMachine(Batch batch, Zombie zombie, float stateTime, float x, float y) {
        if (arcadeMachineClip == null || zombie == null || !zombie.isPushingArcadeMachine()) return;
        float offset = mapServices.getTileWidth() * ARCADE_MACHINE_FRONT_OFFSET_TILES + ARCADE_MACHINE_EXTRA_PIXELS;
        float machineX = zombie.isHypnotized() ? x + offset : x - offset;
        float scaleX = UniversalPamScale.scaleX(pamPlayer, mapServices);
        if (zombie.isHypnotized()) scaleX = -scaleX;
        pamPlayer.draw(batch, arcadeMachineClip, stateTime, machineX, y,
                scaleX, UniversalPamScale.scaleY(pamPlayer, mapServices), true, null);
    }

    //   کلیات سمپل
    public void drawZombie(Batch batch, ZombieType type, String state, float stateTime, float x, float y) {
        paintZombieInternal(batch, type, state, stateTime, x, y,
                1f, null, null, false, false, null, false, false, null);
    }

    //  نسخه‌ی کامل
    //  (زره و شکل آن بر اساس جون، افتادن دست/سر، تغییر رنگ وضعیت‌ها)
    public void drawZombie(Batch batch, Zombie zombie, float stateTime, float x, float y) {
         paintZombie(batch, zombie, resolveState(zombie), stateTime, x, y);
    }

    // نسخه‌ی کامل با حالت دلخواه: اگر خواستید حالت انیمیشن را دستی بدهید
    // جزئیات بصری (زره، اعضا، رنگ) همچنان خودکار از روی موجودیت حساب شود
    public void paintZombie(Batch batch, Zombie zombie, String state, float stateTime, float x, float y) {
        float healthPercent = zombie.getFirstHp() > 0
                ? Math.max(0f, (float) zombie.getHp() / zombie.getFirstHp())
                : 1f;

        boolean dead = zombie.isDeadOrDying();
        boolean buttered = false;
        boolean chilled = false;
        boolean frozen = zombie.isFrozenSolid();

        for (com.workshop.models.gameModels.effects.Effect effect : zombie.getEffects()) {
            if (effect instanceof Butter) buttered = true;
            else if (effect instanceof Chilled) chilled = true;
            else if (effect instanceof ZombieFrozen) frozen = true;
        }

        Color tint = resolveTint(zombie, frozen, chilled);
        boolean submerged = zombie.isSubmerged();
        // طبق اصلاحِ باگ: فلشِ سفیدِ ضربه دیگر با ضرب‌رنگِ batch.setColor(مقادیرِ >۱) پیاده نمی‌شود،
        // چون آن مقادیر توسطِ Color.set(...) به بازه‌ی [0,1] کلمپ می‌شدند و عملاً هیچ تغییری در
        // رنگ ایجاد نمی‌کردند (۱.۶ => ۱.۰ یعنی بدونِ تینت). حالا از شیدرِ اختصاصیِ HitFlashShader
        // استفاده می‌شود که رنگِ پیکسل را واقعاً به‌سمتِ سفید می‌برد. همان اولویتِ قبلی حفظ شده:
        // اگر یخ‌زده/کندشده باشد، همان تینتِ رنگی دیده می‌شود و فلشِ سفید موقتاً سرکوب می‌شود.
        // همچنین اگر زامبی دارد می‌میرد/در حالِ مردن است (dead)، فلش سرکوب می‌شود تا انیمیشنِ
        // مرگ (CLIP_DEATH) همیشه با رنگِ طبیعی خودش دیده شود، حتی اگر ضربه‌ی کشنده همزمان با مرگ رسیده باشد
        boolean hitFlash = !frozen && !chilled && !submerged && !dead && zombie.isHit();

        // یخ باید اول (زیرِ زامبی) کشیده شود و بعد خودِ زامبیِ آبی‌شدهِ و ثابت/pause‌شده رویش کشیده شود
        if (frozen) {
            drawIceEffect(batch, stateTime, x, y);
        }

        drawPianoInstrument(batch, zombie, stateTime, x, y);
        boolean flipX = zombie.isHypnotized() ^ zombie.isComingFromBehind();
        paintZombieInternal(batch, zombie.getType(), state, stateTime, x, y,
                healthPercent, zombie.getArmors(), zombie.getArmorsHp(),
                dead, buttered, tint, hitFlash, flipX, zombie);

        drawArcadeMachine(batch, zombie, stateTime, x, y);
        drawAttackFx(batch, zombie, x, y);
    }

    // نگاشت وضعیت منطقی زامبی به نام کلیپ انیمیشن. طبق اصلاحِ منطق: ضربه‌خوردن دیگر یک
    // استیتِ جداگانه نیست: zombieState همیشه همان کارِ واقعیی در حال انجام (حرکت/حمله/
    // کارِ خاص/idle/...) را نشان می‌دهد و با ضربه‌خوردن عوض نمی‌شود، پس دیگر نیازی به
    // previousState/resolveEffectiveState نیست — همان استیت واقعی مستقیماً به کلیپ نگاشته می‌شود
    // و فقط رنگش (resolveTint) روشن می‌شود
    private String resolveState(Zombie zombie) {
        return resolveClipForState(zombie, zombie.getZombieState());
    }

    private String resolveClipForState(Zombie zombie, ZombieState state) {
        boolean newspaper = hasNewspaperArmor(zombie);
        switch (state) {
            case ATTACKING:
                String attackClip = zombie != null ? zombie.getAttackAnimClipName() : null;
                if (attackClip != null) return attackClip;
                return newspaper ? CLIP_EAT_NEWSPAPER : CLIP_EAT;
            case IDLE:
                return newspaper ? CLIP_IDLE_NEWSPAPER : CLIP_IDLE;
            case DEAD:
            case POWDERED:
                //to do
                return CLIP_DEATH;
            case USING_ABILITY:
                String abilityClip = zombie != null ? zombie.getAbilityAnimClipName() : null;
                if (abilityClip != null) return abilityClip;
                return SEPARATE_SPECIAL_ABILITY_ANIMATION_TYPES.contains(zombie.getType())
                        ? CLIP_SPECIAL_ABILITY : CLIP_IDLE;
            case MOVING:
            case HIT:
            case FLYING:
            default:
                if (zombie != null && zombie.getType() == ZombieType.PIANO) return CLIP_IDLE;
                return newspaper ? CLIP_WALK_NEWSPAPER : CLIP_WALK;
        }
    }

    // برای GameView: چون zombieState دیگر با ضربه‌خوردن عوض نمی‌شود، همین مقدار همیشه هم‌خوان
    // با کلیپِ واقعاً رسم‌شده است و کلیدِ nextStateTime هرگز با ورود/خروج از حالتِ ضربه عو�� نمی‌شود
    public String resolveAnimStateKey(Zombie zombie) {
        String key = zombie.getZombieState().name();
        if (hasNewspaperArmor(zombie)) key += "_newspaper";
        String clip = resolveClipForState(zombie, zombie.getZombieState());
        if (clip != null) key += "_" + clip;
        return key;
    }

    // انتخاب رنگ جلوه بر اساس وضعیت زامبی (اولویت: یخ‌زده > زیر آب > کندشده > نزدیک پایان > هیپنوتیزم)
    private Color resolveTint(Zombie zombie, boolean frozen, boolean chilled) {
        if (frozen) return FROZEN_TINT;
        if (zombie != null && zombie.isSubmerged()) return SUBMERGED_TINT;
        if (chilled) return CHILLED_TINT;
        if (zombie.isNearFinishLine()) return NEAR_FINISH_TINT;
        if (zombie.isHypnotized()) return HYPNOTIZED_TINT;
        // طبقِ درخواستِ کاربر: کمترین اولویت، چون فقط یک نشانه‌ی دائمیِ هویتی است، نه یک وضعیتِ موقتِ نبرد؛
        // اگر زامبی هم‌زمان یکی از حالت‌های بالا را هم داشت، همان حالت مهم‌تر است
        if (zombie != null && zombie.isGlowing()) return GLOWING_TINT;
        return null;
    }


    //  متد اصلی رسم که بقیه‌ی نسخه‌ها د�� نهایت آن را صدا می‌زنند
    private void paintZombieInternal(Batch batch, ZombieType type, String state, float stateTime, float x, float y,
                                    float healthPercent, List<ArmorType> armors, List<Integer> armorsHp,
                                    boolean dead, boolean buttered, Color tint, boolean hitFlash, boolean flipX,
                                    Zombie zombie) {
        // اول PAM خود همین نوع؛ زره‌دارهای بدون فایل جدا (مخروطی/سطلی/بلوکی) بعداً به بدنه‌ی پایه می‌روند.
        // Newspaper فایل PAM جدا دارد و نباید با DEFAULT عوض شود.
        Map<String, ClipRef> clips = zombieAnimations.get(type);
        if (clips == null || clips.isEmpty()) {
            ZombieType baseType = getBaseZombieType(type);
            if (baseType != type) clips = zombieAnimations.get(baseType);
        }
        if (clips == null || clips.isEmpty()) clips = fallbackClips;

        if (clips == null) return;

        // اول به دنبال حالت درخواستی می‌گردد؛ برای حالت «کار خاص» اگر آن کلیپ هنوز لود نشده باشد
        // (چون اسمش در SPECIAL_ABILITY_CLIP_NAMES پر نشده یا در PAM نبود) اول به idle و در نهایت
        // (برای بقیه‌ی حالت‌ها) به walk سوئیچ می‌کند
        ClipRef clip = clips.get(state);
        if (clip == null && CLIP_WALK_NEWSPAPER.equals(state)) clip = clips.get(CLIP_WALK);
        if (clip == null && CLIP_EAT_NEWSPAPER.equals(state)) clip = clips.get(CLIP_EAT);
        if (clip == null && CLIP_IDLE_NEWSPAPER.equals(state)) clip = clips.get(CLIP_IDLE);
        if (clip == null && CLIP_SPECIAL_ABILITY.equals(state)) {
            clip = clips.get(CLIP_IDLE);
        }
        if (clip == null && "cannon_fire".equals(state)) {
            clip = clips.get(CLIP_SPECIAL_ABILITY);
            if (clip == null) clip = clips.get("fire");
        }
        if (clip == null && "smash_left".equals(state)) {
            clip = clips.get(CLIP_EAT);
        }
        if (clip == null) {
            clip = clips.get(CLIP_WALK);
        }
        if (clip == null) clip = clips.get(CLIP_IDLE);
        if (clip == null) {
            for (ClipRef candidate : clips.values()) {
                if (candidate != null) {
                    clip = candidate;
                    break;
                }
            }
        }
        if (clip == null && fallbackClips != null && fallbackClips != clips) {
            clip = fallbackClips.get(CLIP_WALK);
            if (clip == null) clip = fallbackClips.get(CLIP_IDLE);
        }
        if (clip == null) return;

        Map<String, Boolean> visibilityMap =
                buildVisibilityMap(type, healthPercent, armors, armorsHp, dead, buttered, zombie);

        // تغییر رنگ موقت بچ برای جلوه‌های وضعیت و برگرداندن آن بعد از رسم
        Color oldColor = null;
        if (tint != null) {
            oldColor = new Color(batch.getColor());
            batch.setColor(tint.r, tint.g, tint.b, oldColor.a);
        }

        // فلشِ سفیدِ آسیب با شیدرِ اختصاصی (نه ضرب‌رنگ) — دلیل در توضیحاتِ HitFlashShader
        if (hitFlash) HitFlashShader.begin(batch);

        float scaleX = UniversalPamScale.scaleX(pamPlayer, mapServices);
        if (flipX) scaleX = -scaleX;
        boolean loop = !isOneShotClip(state);
        pamPlayer.draw(batch, clip, stateTime, x, y,
                scaleX, UniversalPamScale.scaleY(pamPlayer, mapServices), loop, visibilityMap);

        if (hitFlash) HitFlashShader.end(batch);

        if (oldColor != null) {
            batch.setColor(oldColor);
        }
    }


    // ساخت هش‌مپ visibility بر اساس جون بدن و زره‌ها (طبق README کتابخانه):
    //  - هر زره با سه شکل (سالم/ترک‌خورده/درحال‌فروپاشی) و با نسبت جونش انتخاب می‌شود
    //  - زره‌ای که از بین رفته در لیست زره‌ها نیست، پس اصلاً true نمی‌شود و نمایش داده نمی‌��ود
    //  - دست زامبی زیر آستانه‌ی جون پنهان می‌شود (می‌افتد)
    //  - سر زامبی هنگام مرگ پنهان می‌شود (می‌افتد)
    //  - کره روی سر زامبی‌ای که کره خورده نمایش داده می‌شود
    //  نکته: خودِ پرتاب‌شدن عضو جد��افتاده یک افکت جداست که ویو بازی می‌تواند
    //  لحظه‌ی عبور از آستانه، یک انیمیشن سقوط برایش پخش کند؛ اینجا فقط نمایش/پنهان‌شدگی مدیریت می‌شود.
    private Map<String, Boolean> buildVisibilityMap(ZombieType type, float healthPercent, List<ArmorType> armors,
                                                    List<Integer> armorsHp, boolean dead, boolean buttered,
                                                    Zombie zombie) {
        ZombiePartVisibility visibilityMap = new ZombiePartVisibility();

        List<ArmorType> effectiveArmors = armors;
        if (type == ZombieType.KNIGHT && (effectiveArmors == null || effectiveArmors.isEmpty())) {
            effectiveArmors = List.of(ArmorType.HELMET, ArmorType.CHAIN_MAIL);
        }

        // زره‌ها: شکل زره بر اساس نسبت جون فعلی به جون اولیه‌ی خودش
        if (effectiveArmors != null) {
            for (int i = 0; i < effectiveArmors.size(); i++) {
                ArmorType armor = effectiveArmors.get(i);
                if (armor == ArmorType.ARCADE_MACHINE) continue;
                // دبه پیش‌فرض مرئی است؛ نمایش/پنهان شدنش پایین‌تر با hideContaining("barrel") است
                if (armor == ArmorType.BARREL) continue;
                String[] parts = ARMOR_PARTS.get(armor);
                if (parts == null) continue;

                int maxHp = armor.getHp();
                int currentHp = (armorsHp != null && i < armorsHp.size()) ? armorsHp.get(i) : maxHp;
                float armorRatio = maxHp > 0 ? (float) currentHp / maxHp : 0f;

                if (armor == ArmorType.HELMET || armor == ArmorType.CHAIN_MAIL) {
                    // این زره‌ها چند لایهٔ همزمان دارند؛ نباید hide-all/show-one رویشان اجرا شود
                    // چون خاموش کردن حتی یک لایه کل شکل را غیب می‌کند.
                    for (String part : parts) {
                        if (part != null && !part.isEmpty()) visibilityMap.put(part, true);
                    }
                    continue;
                }
                String armorPart;
                if (armorRatio > DAMAGED_ARMOR_PERCENT) {
                    armorPart = parts[0]; // سالم
                } else if (armorRatio > CRITICAL_ARMOR_PERCENT) {
                    armorPart = parts[1]; // ترک‌خورده
                } else {
                    armorPart = parts[2]; // درحال‌فروپاشی
                }
                // اول همه مراحل زره پنهان می‌شوند تا شکل قبلی/پیش‌فرض روی روزنامه نماند
                for (String part : parts) {
                    visibilityMap.put(part, false);
                }
                visibilityMap.put(armorPart, true);
            }
        }

        if (!hasNewspaperArmor(effectiveArmors)) {
            String[] newspaperParts = ARMOR_PARTS.get(ArmorType.NEWSPAPER);
            if (newspaperParts != null) {
                for (String part : newspaperParts) {
                    visibilityMap.put(part, false);
                }
            }
        }

        // افتادن دست با کمتر شدن ج��ن از آستانه (برای بعضی زامبی‌ها طبق PDF)
        if (dead || healthPercent <= ARM_LOSS_HEALTH_PERCENT) {
            visibilityMap.put(ARM_PART, false);
        }

        // افتادن سر هنگام مرگ
        if (dead) {
            visibilityMap.put(HEAD_PART, false);
        }

        // کره روی سر زامبی
        if (buttered) {
            visibilityMap.put(BUTTER_PART, true);
        }

        if (zombie != null && type == ZombieType.EXPLORER && !zombie.isTorchLit()) {
            visibilityMap.hideContaining("torch_fire_");
        }
        if (zombie != null && type == ZombieType.PROSPECTOR && !zombie.isDynamiteLit()) {
            visibilityMap.hideContaining("dynamite");
        }
        if (zombie != null && type == ZombieType.BARREL_ROLLER && !zombie.hasAttachedBarrel()) {
            visibilityMap.hideContaining("barrel","zombie");
        }
        if (zombie != null && type == ZombieType.GARGANTUAR && zombie.hasThrownImp()) {
            visibilityMap.hideContaining("imp");
        }

        return visibilityMap;
    }

    // زامبی‌هایی که ظاهرشان = زامبی پایه + زره هستند، به زامبی پ��یه نگاشت می‌شوند.
    // Newspaper فایل و کلیپ جدا دارد؛ فقط مخروط/سطل/بلوک از بدنه‌ی DEFAULT استفاده می‌کنند.
    private ZombieType getBaseZombieType(ZombieType type) {
        switch (type) {
            case CONE_HEAD:
            case BUCKET_HEAD:
            case BRICK_HEAD:
            case KNIGHT:
                return ZombieType.DEFAULT;
            default:
                return type;
        }
    }

    private String getPamPathForZombie(ZombieType type) {
        switch (type) {
            case DEFAULT: return "768/FULL/ZOMBIE/ZOMBIE_DARK_BASIC_BRICK/ZOMBIE_DARK_BASIC_BRICK.PAM";
            case CONE_HEAD: return null;
            case BUCKET_HEAD: return null;
            case BRICK_HEAD: return null;
            case KNIGHT: return null;

            case GARGANTUAR: return "768/FULL/ZOMBIE/DARK_GARGANTUAR/DARK_GARGANTUAR.PAM";
            case IMP: return "768/FULL/ZOMBIE/ZOMBIE_DARK_IMP_MONK/ZOMBIE_DARK_IMP_MONK.PAM";

            case RA: return "768/INITIAL/ZOMBIE/ZOMBIE_EGYPT_RA/ZOMBIE_EGYPT_RA.PAM";
            case EXPLORER: return "768/INITIAL/ZOMBIE/ZOMBIE_EXPLORER/ZOMBIE_EXPLORER.PAM";
            case TOMB_RAISER: return "768/INITIAL/ZOMBIE/ZOMBIE_EGYPT_TOMBRAISER/ZOMBIE_EGYPT_TOMBRAISER.PAM";

            case DODO: return "768/FULL/ZOMBIE/ZOMBIE_STPATRICKS_DODORIDER/ZOMBIE_STPATRICKS_DODORIDER.PAM";
            case HUNTER: return "768/FULL/ZOMBIE/ZOMBIE_ICEAGE_HUNTER/ZOMBIE_ICEAGE_HUNTER.PAM";// relichunter not ice age hunter!
            case TROGLOBITE: return "768/FULL/ZOMBIE/ZOMBIE_DINO_TROGLOBITE/ZOMBIE_DINO_TROGLOBITE.PAM";

            case FISHERMAN: return "768/FULL/ZOMBIE/ZOMBIE_BEACH_FISHERMAN/ZOMBIE_BEACH_FISHERMAN.PAM";
            case OCTOPUS: return "768/FULL/ZOMBIE/ZOMBIE_BEACH_OCTOPUS/ZOMBIE_BEACH_OCTOPUS.PAM";
            case SNORKEL: return "768/FULL/ZOMBIE/ZOMBIE_BEACH_SNORKELER/ZOMBIE_BEACH_SNORKELER.PAM";

            case JUGGLER: return "768/FULL/ZOMBIE/ZOMBIE_DARK_JESTER/ZOMBIE_DARK_JESTER.PAM";
            case WIZARD: return "768/FULL/ZOMBIE/ZOMBIE_DARK_WIZARD/ZOMBIE_DARK_WIZARD.PAM";
            case KING: return "768/FULL/ZOMBIE/ZOMBIE_DARK_KING/ZOMBIE_DARK_KING.PAM"; // fallback paths in getPamPathsForZombie
            case IMP_DRAGON: return "768/FULL/ZOMBIE/ZOMBIE_DARK_IMP_DRAGON/ZOMBIE_DARK_IMP_DRAGON.PAM";

            case ALLSTAR: return "768/FULL/ZOMBIE/ZOMBIE_MODERN_ALLSTAR/ZOMBIE_MODERN_ALLSTAR.PAM";
            case ARCADE: return "768/FULL/ZOMBIE/ZOMBIE_80S_ARCADE/ZOMBIE_80S_ARCADE.PAM";
            case PARASOL: return "768/FULL/ZOMBIE/ZOMBIE_LOSTCITY_JANE/ZOMBIE_LOSTCITY_JANE.PAM";
            case TURQUOISE: return "768/FULL/ZOMBIE/ZOMBIE_LOSTCITY_CRYSTALSKULL/ZOMBIE_LOSTCITY_CRYSTALSKULL.PAM";
            case PROSPECTOR: return "768/FULL/ZOMBIE/ZOMBIE_PROSPECTOR/ZOMBIE_PROSPECTOR.PAM";
            case PIANO: return "768/FULL/ZOMBIE/ZOMBIE_PIANO/ZOMBIE_PIANO.PAM";
            case NEWS_PAPER: return "768/FULL/ZOMBIE/ZOMBIE_MODERN_NEWSPAPER/ZOMBIE_MODERN_NEWSPAPER.PAM";
            case BARREL_ROLLER: return "768/FULL/ZOMBIE/ZOMBIE_PIRATE_BARREL_PUSHER/ZOMBIE_PIRATE_BARREL_PUSHER.PAM";

            case PEASHOOTER_ZOMBIE: return null;
            case WALLNUT_ZOMBIE: return null;
            case JALAPENO_ZOMBIE: return null;
            case SQUASH_ZOMBIE: return null;

            default: return null;
        }
    }
}
