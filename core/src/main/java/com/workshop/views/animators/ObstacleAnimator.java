package com.workshop.views.animators;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.g2d.Batch;
import com.workshop.models.gameModels.entities.Barrel;
import com.workshop.models.gameModels.entities.Grave;
import com.workshop.models.gameModels.enums.IntegrityState;
import pvz.libpvz.pam.ClipRef;
import pvz.libpvz.pam.PamPlayer;

import java.util.EnumMap;
import java.util.HashMap;
import java.util.Map;

/**
 * کلاس مسئول رندر کردن موانع ثابت محیطی مثل قبر و دبه.
 *
 * نکته‌ی مهم درباره‌ی قبر: هر نوع پاداشِ قبر (Grave.GraveBonus: بدون‌پاداش / سکه‌ی خورشید ۵۰ /
 * غذای گیاه) روی یک فایل PAM جداگانه است، چون نشانِ روی قبر با هم فرق دارد؛ برای همین کش انیمیشنِ
 * قبر بر اساس GraveBonus است (نه یک کلید ثابتِ "GRAVE" مثل قبل). اما ظاهرِ آسیب‌دیدگیِ قبر
 * (undamaged/damage1/damage2/damage3/damage4 = ۵ مرحله) داخل همان فایل PAM به‌صورت لایه‌های
 * (Parts) روشن/خاموش‌شونده است - دقیقاً مثل زره‌های زامبی در ZombieAnimator.
 *
 * مدل قبر (Grave.getIntegrityState) فقط ۳ سطح سلامت دارد (INTACT/DAMAGED/CRITICALLY_DAMAGED)
 * ولی گرافیکِ قبر ۵ مرحله دارد؛ برای همین این کلاس مستقیماً از روی نسبتِ جونِ فعلی به جونِ اولیه‌ی
 * قبر یک شاخصِ ۰ تا ۴ حساب می‌کند (resolveGraveDamageStage) تا هر ۵ مرحله واقعاً تا لحظه‌ی نابودیِ
 * کاملِ قبر دیده شوند. IntegrityState فقط برای دبه (که واقعاً ۳ مرحله دارد) همچنان استفاده می‌شود.
 */
public class ObstacleAnimator {

    private static final String CLIP_IDLE = "idle";
    private static final String CLIP_SPAWN = "spawn"; // انیمیشن بیرون آمدن از زمین (مخصوص قبر در زمان اسپاون)

    // =================================================================
    // TODO: نام لایه‌های ظاهری (Parts) در فایل PAM قبر را اینجا وارد کنید — این نام‌ها باید دقیقاً
    // با نام لایه‌های ۵‌گانه‌ی آسیب‌دیدگی در فایل PAM قبر یکی باشند. هر ۳ نوع پاداش قبر معمولاً همین
    // ۵ نام لایه را دارند (چون فقط نشانِ روی قبر فرق می‌کند، نه مراحلِ آسیب‌دیدگیِ آن)؛ اگر نام‌ها
    // بین فایل‌های PAM هر پاداش فرق داشت، این آرایه را به ازای هر GraveBonus جدا تعریف کنید.
    // =================================================================
    private static final String[] GRAVE_DAMAGE_PARTS = {
           " undamaged", // مرحله ۰ — undamaged
            "damage1", // مرحله ۱ — damage1
            "damage2", // مرحله ۲ — damage2
            "damage3", // مرحله ۳ — damage3
            "damage4", // مرحله ۴ — damage4 (آخرین مرحله، درست قبل از نابودی کامل)
    };

    // TODO: نام لایه‌های ظاهری دبه (بشکه) در فایل PAM آن را اینجا وارد کنید
    private static final String BARREL_PART_INTACT = null;
    private static final String BARREL_PART_DMG = null;
    private static final String BARREL_PART_CRIT = null;

    // هر نوع پاداشِ قبر یک فایل PAM جدا دارد؛ کش بر اساس GraveBonus است، نه یک کلید ثابت
    private final Map<Grave.GraveBonus, Map<String, ClipRef>> graveAnimations = new EnumMap<>(Grave.GraveBonus.class);
    private final Map<String, ClipRef> barrelAnimations = new HashMap<>();

    private final PamPlayer pamPlayer;

    public ObstacleAnimator(PamPlayer pamPlayer) {
        this.pamPlayer = pamPlayer;
        loadAllAnimations();
    }

    private void loadAllAnimations() {
        // یک فایل PAM جدا برای هر نوعِ پاداشِ قبر (NONE / SUN_50 / PLANT_FOOD)
        for (Grave.GraveBonus bonus : Grave.GraveBonus.values()) {
            Map<String, ClipRef> clips = loadClips(getPamPathForGrave(bonus), "GRAVE(" + bonus + ")");
            if (clips != null) graveAnimations.put(bonus, clips);
        }

        Map<String, ClipRef> barrelClips = loadClips(getPamPathForBarrel(), "BARREL");
        if (barrelClips != null) barrelAnimations.putAll(barrelClips);
    }

    // لود امن یک فایل PAM و برداشتنِ کلیپ‌های idle/spawn آن (اگر مسیر null بود یا لود شکست خورد، null برمی‌گرداند)
    private Map<String, ClipRef> loadClips(String pamPath, String debugLabel) {
        if (pamPath == null) return null;

        try {
            pamPlayer.loadSync(pamPath);
        } catch (Exception e) {
            Gdx.app.error("ObstacleAnimator", "Could not load PAM for " + debugLabel, e);
            return null;
        }

        Map<String, ClipRef> clips = new HashMap<>();

        ClipRef idleClip = tryGetClip(pamPath, CLIP_IDLE);
        if (idleClip != null) clips.put(CLIP_IDLE, idleClip);

        ClipRef spawnClip = tryGetClip(pamPath, CLIP_SPAWN);
        if (spawnClip != null) clips.put(CLIP_SPAWN, spawnClip);

        return clips;
    }

    // گرفتن امن کلیپ: اگر PAM آن کلیپ را نداشته باشد null برمی‌گردد (بدون کرش)
    private ClipRef tryGetClip(String pamPath, String clipName) {
        try {
            return pamPlayer.getClip(pamPath, clipName);
        } catch (IllegalArgumentException e) {
            return null;
        }
    }

    /**
     * رسم موجودیت قبر. نوع پاداشِ قبر (grave.getBonus()) تعیین می‌کند از کدام فایل PAM استفاده
     * شود؛ مرحله‌ی آسیب (۰ تا ۴) هم از روی نسبتِ جونِ فعلی محاسبه و به‌عنوان لایه‌ی قابل‌مشاهده روشن می‌شود.
     */
    public void drawGrave(Batch batch, Grave grave, String state, float stateTime, float x, float y) {
        if (grave.getHp() <= 0) return; // اگر از بین رفته رسم نشود

        Map<String, ClipRef> clips = graveAnimations.get(grave.getBonus());
        if (clips == null) return;

        ClipRef clip = clips.getOrDefault(state, clips.get(CLIP_IDLE));
        if (clip == null) return;

        Map<String, Boolean> visibilityMap = buildGraveVisibilityMap(grave);
        pamPlayer.draw(batch, clip, stateTime, x, y, true, visibilityMap);
    }

    /**
     * رسم موجودیت دبه (بشکه).
     */
    public void drawBarrel(Batch batch, Barrel barrel, String state, float stateTime, float x, float y) {
        if (barrel.getHp() <= 0) return; // اگر از بین رفته رسم نشود

        ClipRef clip = barrelAnimations.getOrDefault(state, barrelAnimations.get(CLIP_IDLE));
        if (clip == null) return;

        Map<String, Boolean> visibilityMap = buildBarrelVisibilityMap(barrel.getIntegrityState());
        pamPlayer.draw(batch, clip, stateTime, x, y, true, visibilityMap);
    }

    // مرحله‌ی آسیبِ قبر (۰ تا GRAVE_DAMAGE_PARTS.length - 1) مستقیماً از روی نسبتِ جونِ فعلی به
    // جونِ اولیه محاسبه می‌شود؛ مستقل از IntegrityState (که فقط ۳ سطح دارد) تا هر ۵ مرحله‌ی گرافیکی
    // واقعاً پیش از نابودیِ کاملِ قبر دیده شوند، نه فقط ۳ تای اول
    private Map<String, Boolean> buildGraveVisibilityMap(Grave grave) {
        Map<String, Boolean> visibilityMap = new HashMap<>();
        int stage = resolveGraveDamageStage(grave);
        String part = GRAVE_DAMAGE_PARTS[stage];
        if (part != null) visibilityMap.put(part, true);
        return visibilityMap;
    }

    private int resolveGraveDamageStage(Grave grave) {
        int firstHp = grave.getFirstHp();
        float ratio = firstHp > 0 ? (float) grave.getHp() / firstHp : 0f;
        ratio = Math.max(0f, Math.min(1f, ratio));

        int stageCount = GRAVE_DAMAGE_PARTS.length; // ۵
        // ratio = ۱ (سالمِ کامل) -> مرحله‌ی ۰ (undamaged) | ratio نزدیکِ ۰ -> آخرین مرحله (damage4)
        int stage = (int) Math.floor((1f - ratio) * stageCount);
        return Math.max(0, Math.min(stageCount - 1, stage));
    }

    // روشن کردنِ لایه‌ی مناسبِ دبه بر اساس IntegrityState (دبه واقعاً فقط ۳ مرحله‌ی گرافیکی دارد)
    private Map<String, Boolean> buildBarrelVisibilityMap(IntegrityState state) {
        Map<String, Boolean> visibilityMap = new HashMap<>();
        if (state == IntegrityState.INTACT && BARREL_PART_INTACT != null) {
            visibilityMap.put(BARREL_PART_INTACT, true);
        } else if (state == IntegrityState.DAMAGED && BARREL_PART_DMG != null) {
            visibilityMap.put(BARREL_PART_DMG, true);
        } else if (state == IntegrityState.CRITICALLY_DAMAGED && BARREL_PART_CRIT != null) {
            visibilityMap.put(BARREL_PART_CRIT, true);
        }
        return visibilityMap;
    }

    /**
     * متد مخصوصِ گرفتنِ مسیرِ فایل‌های PAM قبر بر اساس نوع پاداش (Bonus) — هر پاداش یک فایل PAM جدا دارد.
     */
    private String getPamPathForGrave(Grave.GraveBonus bonus) {
        if (bonus == null) return null;

        switch (bonus) {
            case NONE:
                // TODO: مسیر دقیق فایل PAM قبر معمولی (بدون پاداش) را جایگزین null کنید
                return"768/FULL/GRAVESTONES/DARK_NOOP/DARK_NOOP.PAM";
            case SUN_50:
                // TODO: مسیر دقیق فایل PAM قبری که نشانِ خورشید (۵۰ امتیازی) روی آن است
                return "768/INITIAL/EFFECTS/SUN/SUN.PAM";
            case PLANT_FOOD:
                // TODO: مسیر دقیق فایل PAM قبری که نشانِ غذای گیاه (برگ) روی آن است
                return "768/FULL/GRAVESTONES/DARK_PLANTFOOD/DARK_PLANTFOOD.PAM";
            default:
                return null;
        }
    }

    /**
     * متد مخصوصِ گرفتنِ مسیرِ فایل PAM دبه (بشکه)
     */
    private String getPamPathForBarrel() {
        // TODO: مسیر دقیق فایل PAM دبه را جایگزین null کنید
        return "768/FULL/ZOMBIE/ZOMBIE_PIRATE_BARREL_PUSHER_BARREL/ZOMBIE_PIRATE_BARREL_PUSHER_BARREL.PAM";
    }
}
