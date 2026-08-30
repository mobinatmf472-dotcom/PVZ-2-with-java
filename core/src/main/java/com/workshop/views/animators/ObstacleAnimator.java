package com.workshop.views.animators;

import com.workshop.services.HandleMapServices;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.Pixmap;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.Batch;
import com.badlogic.gdx.math.Rectangle;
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
           "undamaged", // مرحله ۰ — undamaged (فاصله‌ی ابتدای رشته تایپو بود و حذف شد)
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
    // اندازه‌ی واقعیِ بومِ هرکدام از کلیپ‌های بالا (کلید = همان کلید کلیپ) — دقیقاً همان تکنیکِ
    // PlantAnimator.plantBounds؛ چون بومِ هر PAمِ قبر/دبه با بومِ فرضیِ ۱۰۰ واحدیِ
    // mapServices.getEntityScale یکی نیست
    private final Map<Grave.GraveBonus, Map<String, Rectangle>> graveBounds = new EnumMap<>(Grave.GraveBonus.class);
    private final Map<String, Rectangle> barrelBounds = new HashMap<>();

    private final PamPlayer pamPlayer;
    private final HandleMapServices mapServices;

    public ObstacleAnimator(PamPlayer pamPlayer, HandleMapServices mapServices) {
        this.pamPlayer = pamPlayer;
        this.mapServices = mapServices;
        loadAllAnimations();
    }

    private void loadAllAnimations() {
        // یک فایل PAM جدا برای هر نوعِ پاداشِ قبر (NONE / SUN_50 / PLANT_FOOD)
        for (Grave.GraveBonus bonus : Grave.GraveBonus.values()) {
            String pamPath = getPamPathForGrave(bonus);
            Map<String, ClipRef> clips = loadClips(pamPath, "GRAVE(" + bonus + ")");
            if (clips != null) {
                graveAnimations.put(bonus, clips);
                graveBounds.put(bonus, loadBoundsForClips(pamPath, clips));
            }
        }

        String barrelPamPath = getPamPathForBarrel();
        Map<String, ClipRef> barrelClips = loadClips(barrelPamPath, "BARREL");
        if (barrelClips != null) {
            barrelAnimations.putAll(barrelClips);
            barrelBounds.putAll(loadBoundsForClips(barrelPamPath, barrelClips));
        }
    }

    // اندازه‌ی واقعیِ بومِ هرکدام از کلیپ‌های لودشده — دقیقاً همان تکنیکِ PlantAnimator.plantBounds؛
    // چون بومِ فایلِ PAمِ قبر/دبه با فرمولِ ثابتِ mapServices.getEntityScale یکی نیست، اسکیلِ دقیق
    // باید از رویِ همینِ اندازه‌ی واقعی حساب شود (به scaleXFor/scaleYFor نگاه کنید)
    private Map<String, Rectangle> loadBoundsForClips(String pamPath, Map<String, ClipRef> clips) {
        Map<String, Rectangle> bounds = new HashMap<>();
        if (pamPath == null) return bounds;
        for (String clipName : clips.keySet()) {
            try {
                Rectangle b = pamPlayer.bounds(pamPath, clipName);
                if (b != null && b.width > 0 && b.height > 0) bounds.put(clipName, b);
            } catch (Exception e) {
                Gdx.app.error("ObstacleAnimator", "Could not read bounds for " + clipName + ": " + pamPath, e);
            }
        }
        return bounds;
    }

    // لود امن یک فایل PAM و برداشتنِ کلیپ‌های idle/spawn آن (اگر مسیر null بود یا لود شکست خورد، null برمی‌گرداند)
    private Map<String, ClipRef> loadClips(String pamPath, String debugLabel) {
        if (pamPath == null) return null;

        boolean loadFailed = false;
        try {
            pamPlayer.loadSync(pamPath);
        } catch (Exception e) {
            // مهم: خطای لود را نمی‌خوریم و برنگشت — مثل SUN.PAM که هم برای خورشید و هم برای
            // قبرِ خورشیدی استفاده می‌شود؛ اگر انیمیتور قبلی آن را لود کرده باشد، loadSync دوم
            // ممکن است خطا بدهد ولی کلیپ‌ها در دسترس‌اند (قبلاً این‌جا return می‌شد و همان
            // باعث می‌شد قبرِ SUN_50 هم هرگز رندر نشود)
            loadFailed = true;
        }

        Map<String, ClipRef> clips = new HashMap<>();

        // نام کلیپ در بعضی PAMها ممکن است «idle» نباشد — چند نام رایج امتحان می‌شود
        ClipRef idleClip = tryGetClipAny(pamPath, CLIP_IDLE, "undamaged", "main", "animation", "gravestone", "grave","roll");
        if (idleClip != null) clips.put(CLIP_IDLE, idleClip);

        ClipRef spawnClip = tryGetClipAny(pamPath, CLIP_SPAWN, "raise", "idle");
        if (spawnClip != null) clips.put(CLIP_SPAWN, spawnClip);

        // مراحل آسیب قبر ممکن است به‌جای لایه (Part) به‌صورت کلیپ جدا در PAM باشند؛ اگر هستند
        // با همان نام‌ها به‌عنوان کلیپ هم نگه می‌داریم تا drawGrave مستقیم استفاده‌شان کند
        for (String stageName : GRAVE_DAMAGE_PARTS) {
            if (stageName == null) continue;
            ClipRef stageClip = tryGetClip(pamPath, stageName);
            if (stageClip != null) clips.put(stageName, stageClip);
        }

        // لاگ دقیق برای تشخیص: «فایل نیست» با «فایل هست ولی نام کلیپ فرق دارد» متفاوت لاگ می‌شود
        if (clips.isEmpty()) {
            if (loadFailed) {
                Gdx.app.error("ObstacleAnimator", "Could not load PAM for " + debugLabel + ": " + pamPath
                        + " — فایل در این مسیر پیدا نشد؛ نام پوشه/فایل را در فولدر GRAVESTONES چک کنید");
            } else {
                Gdx.app.error("ObstacleAnimator", "PAM loaded but no clip matched for " + debugLabel + ": " + pamPath
                        + " — فایل هست ولی نام کلیپ‌هایش با کاندیدها نمی‌خواند؛ نام کلیپ داخل PAM را چک کنید");
            }
        }
        return clips;
    }

    // چند نام کاندید را به‌ترتیب امتحان می‌کند و اولین کلیپ موجود را برمی‌گرداند
    private ClipRef tryGetClipAny(String pamPath, String... clipNames) {
        for (String name : clipNames) {
            ClipRef clip = tryGetClip(pamPath, name);
            if (clip != null) return clip;
        }
        return null;
    }

    // گرفتن امن کلیپ: اگر PAM آن کلیپ را نداشته باشد null برمی‌گردد (بدون کرش)
    private ClipRef tryGetClip(String pamPath, String clipName) {
        try {
            return pamPlayer.getClip(pamPath, clipName);
        } catch (Exception e) {
            // عمداً Exception کلی: وقتی PAM اصلاً لود نشده هم getClip ممکن است خطای دیگری بیندازد
            return null;
        }
    }

    // اسکیلِ دقیقِ رسمِ یک کلیپ — دقیقاً طبقِ همان روشی که PlantAnimator اسکیلِ گیاه را حساب می‌کند:
    // بر اساسِ اندازه‌ی واقعیِ بومِ همینِ کلیپ؛ اگر بوم در دسترس نبود، فالبکِ قبلی
    // (mapServices.getEntityScale) حفظ می‌شود
    private float scaleXFor(Rectangle bounds) {
        return UniversalPamScale.scaleX(pamPlayer, mapServices);
    }

    private float scaleYFor(Rectangle bounds) {
        return UniversalPamScale.scaleY(pamPlayer, mapServices);
    }

    /**
     * رسم موجودیت قبر. نوع پاداشِ قبر (grave.getBonus()) تعیین می‌کند از کدام فایل PAM استفاده
     * شود؛ مرحله‌ی آسیب (۰ تا ۴) هم از روی نسبتِ جونِ فعلی محاسبه و به‌عنوان لایه‌ی قابل‌مشاهده روشن می‌شود.
     */
    public void drawGrave(Batch batch, Grave grave, String state, float stateTime, float x, float y) {
        if (grave.getHp() <= 0) return; // اگر از بین رفته رسم نشود

        Map<String, ClipRef> clips = graveAnimations.get(grave.getBonus());
        Map<String, Rectangle> bounds = graveBounds.get(grave.getBonus());

        // فالبک کلیپ: اگر PAM همین نوع پاداش لود نشده، از هر PAM قبرِ لودشده‌ی دیگری استفاده می‌شود
        if (clips == null || clips.isEmpty()) {
            for (Map.Entry<Grave.GraveBonus, Map<String, ClipRef>> entry : graveAnimations.entrySet()) {
                Map<String, ClipRef> other = entry.getValue();
                if (other != null && !other.isEmpty()) {
                    clips = other;
                    bounds = graveBounds.get(entry.getKey());
                    break;
                }
            }
        }

        // مرحله‌ی آسیب از روی نسبت جون (۰=سالم تا ۴=درحال فروپاشی)
        int stage = resolveGraveDamageStage(grave);
        String stageClipName = GRAVE_DAMAGE_PARTS[stage];

        ClipRef clip = null;
        String usedClipKey = null;
        boolean stageClipUsed = false;
        if (clips != null) {
            // قرارداد ۱: مراحل آسیب به‌صورت کلیپ جدا در PAM — مستقیم کلیپ همان مرحله رسم می‌شود
            if (stageClipName != null && clips.containsKey(stageClipName)) {
                clip = clips.get(stageClipName);
                usedClipKey = stageClipName;
                stageClipUsed = true;
            } else {
                // قرارداد ۲: مراحل آسیب لایه‌هایی (Parts) داخل کلیپ idle هستند — با visibilityMap
                usedClipKey = clips.containsKey(state) ? state : CLIP_IDLE;
                clip = clips.getOrDefault(state, clips.get(CLIP_IDLE));
            }
        }
        if (clip == null) {
            // فالبک دیداری: اگر هیچ PAM قبری لود نشده باشد (مسیر اشتباه یا نام کلیپ متفاوت)،
            // یک سنگ‌قبر ساده رسم می‌شود که با هر مرحله‌ی آسیب تیر��‌تر می‌شود تا مراحل دیده شوند
            Texture fallback = getFallbackGraveTexture();
            float shade = 1f - 0.15f * stage;
            boolean hitFlash = grave.isHit();
            Color oldColor = new Color(batch.getColor());
            batch.setColor(shade, shade, shade, oldColor.a);
            // فلشِ سفید با شیدرِ اختص��صی: ضرب‌رنگِ ساده (batch.setColor با مقادیرِ >۱) نمی‌تواند از
            // رنگِ اصلی روشن‌تر/سفیدتر شود، چون Color.set(...) مقادیر را به بازه‌ی [0,1] کلمپ می‌کند
            if (hitFlash) HitFlashShader.begin(batch);
            batch.draw(fallback, x - 28f, y - 36f, 56f, 72f);
            if (hitFlash) HitFlashShader.end(batch);
            batch.setColor(oldColor);
            return;
        }

        Map<String, Boolean> visibilityMap = stageClipUsed ? null : buildGraveVisibilityMap(grave);

        // فلشِ سفیدِ آسیب با شیدرِ اختصاصی (stateTime دست‌نخورده می‌ماند، فقط رنگ لحظه‌ای عوض می‌شود).
        // قبلاً اینجا با batch.setColor(مقادیرِ >۱) امتحان می‌شد که هیچ اثری نداشت، چون Color.set(...)
        // آن مقادیر را به بازه‌ی [0,1] کلمپ می‌کرد (۱.۶ => ۱.۰ یعنی بدونِ تغییرِ رنگ)
        boolean hitFlash = grave.isHit();
        if (hitFlash) HitFlashShader.begin(batch);

        Rectangle clipBounds = (bounds != null && usedClipKey != null) ? bounds.get(usedClipKey) : null;
        pamPlayer.draw(batch, clip, stateTime, x, y,
                scaleXFor(clipBounds), scaleYFor(clipBounds), true, visibilityMap);

        if (hitFlash) HitFlashShader.end(batch);
    }

    /**
     * ر��م موجودیت دبه (بشکه).
     */
    public void drawBarrel(Batch batch, Barrel barrel, String state, float stateTime, float x, float y) {
        if (barrel.getHp() <= 0) return; // اگر از بین رفته رسم نشود

        ClipRef clip = barrelAnimations.getOrDefault(state, barrelAnimations.get(CLIP_IDLE));
        if (clip == null) {
            // فالبک دیداری برای بشکه — تا مثل قبر نامرئی نماند
            Texture fallback = getFallbackBarrelTexture();
            batch.draw(fallback, x - 28f, y - 28f, 56f, 56f);
            return;
        }

        Map<String, Boolean> visibilityMap = buildBarrelVisibilityMap(barrel.getIntegrityState());
        String usedClipKey = barrelAnimations.containsKey(state) ? state : CLIP_IDLE;
        Rectangle clipBounds = barrelBounds.get(usedClipKey);
        pamPlayer.draw(batch, clip, stateTime, x, y,
                scaleXFor(clipBounds), scaleYFor(clipBounds), true, visibilityMap);
    }

    // بافت‌های فالبک — فقط وقتی PAM قبر/بشکه لود نشده باشد ساخته و رسم می‌شوند
    private Texture fallbackGraveTexture = null;
    private Texture fallbackBarrelTexture = null;

    private Texture getFallbackGraveTexture() {
        if (fallbackGraveTexture == null) {
            int w = 56;
            int h = 72;
            Pixmap pixmap = new Pixmap(w, h, Pixmap.Format.RGBA8888);
            pixmap.setColor(0.55f, 0.55f, 0.6f, 1f);
            pixmap.fillCircle(w / 2, 20, (w - 8) / 2);       // تاج گرد سنگ‌قبر (بالا)
            pixmap.fillRectangle(4, 20, w - 8, h - 20);      // بدنه‌ی سنگ‌قبر (پایین)
            fallbackGraveTexture = new Texture(pixmap);
            pixmap.dispose();
        }
        return fallbackGraveTexture;
    }

    private Texture getFallbackBarrelTexture() {
        if (fallbackBarrelTexture == null) {
            int size = 56;
            Pixmap pixmap = new Pixmap(size, size, Pixmap.Format.RGBA8888);
            pixmap.setColor(0.5f, 0.35f, 0.15f, 1f);
            pixmap.fillCircle(size / 2, size / 2, size / 2 - 2);
            fallbackBarrelTexture = new Texture(pixmap);
            pixmap.dispose();
        }
        return fallbackBarrelTexture;
    }

    // مرحله‌ی آسیبِ قبر (۰ تا GRAVE_DAMAGE_PARTS.length - 1) مستقیماً از روی نسبتِ جونِ فعلی به
    // جونِ اولیه محاسبه می‌شود؛ مستقل از IntegrityState (که فقط ۳ سطح دارد) تا هر ۵ مرحله‌ی گرافیکی
    // واقعاً پیش از نابودیِ کاملِ قبر دیده شوند، نه فقط ۳ تای اول
    private Map<String, Boolean> buildGraveVisibilityMap(Grave grave) {
        Map<String, Boolean> visibilityMap = new HashMap<>();
        int stage = resolveGraveDamageStage(grave);
        // فقط لایه‌ی مرحله‌ی فعلی روشن و بقیه‌ی مراحل صریحاً خاموش — تا اگر PAM همه‌ی لایه‌ها را
        // پیش‌فرض باز نشان می‌دهد، مراحل آسیب روی هم نیفتند و همیشه دقیقاً یک مرحله دیده شود
        for (int i = 0; i < GRAVE_DAMAGE_PARTS.length; i++) {
            String part = GRAVE_DAMAGE_PARTS[i];
            if (part != null) visibilityMap.put(part, i == stage);
        }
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
                return "768/FULL/GRAVESTONES/DARK_SUN/DARK_SUN.PAM";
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
