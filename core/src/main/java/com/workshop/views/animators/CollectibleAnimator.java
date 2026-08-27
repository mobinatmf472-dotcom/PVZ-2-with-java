package com.workshop.views.animators;

import com.badlogic.gdx.math.Rectangle;
import com.workshop.services.HandleMapServices;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.Pixmap;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.Batch;
import com.badlogic.gdx.math.Matrix4;
import com.workshop.models.gameModels.entities.PlantFoodDrop;
import com.workshop.models.gameModels.entities.Sun;
import com.workshop.models.gameModels.enums.PlantFoodDropState;
import com.workshop.models.gameModels.enums.SunState;
import com.workshop.models.gameModels.enums.SunType;
import pvz.libpvz.pam.ClipRef;
import pvz.libpvz.pam.PamPlayer;

import java.util.HashMap;
import java.util.Map;

/**
 * کلاس مسئول رندر کردن آیتم‌های قابل جمع‌آوری (خورشید و غذای گیاه) که با کلیک بازیکن برداشته
 * می‌شوند و به مقدار خورشید/غذای گیاهش اضافه می‌کنند.
 *
 * هر ۳ نوع خورشید (NORMAL/SPECIAL/RADIO_ACTIVE) با یک فایل PAM مشترک کار می‌کنند (طبق درخواست)؛
 * تفاوت ظاهری‌شان فقط با اندازه (بر اساس نوع/مقدار خورشید) و رنگِ تینتِ batch ایجاد می‌شود، نه با
 * فایل‌های جدا. مدل (Sun.update) وقتی خورشید رادیواکتیو به زمین می‌رسد خودش را NORMAL می‌کند؛ این
 * کلاس همان لحظه را تشخیص می‌دهد و طیِ چند فریم (نه یک‌دفعه) رنگ و اندازه را نرم از قرمز/بزرگ به
 * زرد/عادی می‌برد.
 */
public class CollectibleAnimator {

    private static final String CLIP_FALL = "spawn"; // انیمیشن افتادن از آسمان
    private static final String CLIP_IDLE = "idle";  // انیمیشن تپیدن روی زمین

    // اندازه‌ی نمایشِ هر نوع خورشید: NORMAL/SPECIAL/RADIO_ACTIVE از قبل دقیقاً سه ردهٔ مقدار خورشید‌اند
    // (به‌ترتیب ۲۵/۵۰/۱۵۰ طبق SunType و Sun.setValue)، پس مقیاسِ رسم را مستقیماً از روی همین نوع تعیین
    // می‌کنیم تا «هرچه مقدار خورشید بیشتر، خورشید بزرگ‌تر دیده شود».
    private static final float NORMAL_SUN_SCALE = 1f;
    private static final float SPECIAL_SUN_SCALE = 1.25f;
    private static final float RADIOACTIVE_SUN_SCALE = 1.6f;

    // رنگِ هر نوع خورشید: عادی رنگِ خودِ انیمیشن (زرد) است پس تینتی رویش اعمال نمی‌شود (WHITE = خنثی)
    private static final Color NORMAL_SUN_TINT = Color.WHITE;
    private static final Color SPECIAL_SUN_TINT = new Color(1f, 0.6f, 0.15f, 1f);      // نارنجی
    private static final Color RADIOACTIVE_SUN_TINT = new Color(1f, 0.15f, 0.15f, 1f); // قرمز

    // مدتِ زمانِ (ثانیه) نرم‌شدنِ گذارِ رادیواکتیو -> عادی هنگامِ فرود روی زمین (رنگ و اندازه با هم)
    private static final float RADIOACTIVE_LANDING_FADE_SECONDS = 0.6f;

    // کش انیمیشنِ خورشید — چون هر ۳ نوع از یک فایل PAM مشترک استفاده می‌کنند، دیگر نیازی به Map جدا
    // به تفکیکِ SunType نیست (برخلاف نسخه‌ی قبلی)
    private final Map<String, ClipRef> sunAnimations = new HashMap<>();
    // اندازه‌ی واقعیِ بومِ هرکدام از کلیپ‌های بالا — دقیقاً همان تکنیکِ PlantAnimator.plantBounds
    private final Map<String, Rectangle> sunBounds = new HashMap<>();

    // کش کردن انیمیشن غذای گیاه (چون فقط یک نوع است، نیازی به Map تودرتو نیست)
    private final Map<String, ClipRef> plantFoodAnimations = new HashMap<>();
    private final Map<String, Rectangle> plantFoodBounds = new HashMap<>();

    // ردیابیِ لحظه‌ی گذارِ رادیواکتیو -> عادی به تفکیکِ هر موجودیتِ خورشید (برای گذارِ نرمِ رنگ/اندازه).
    // چون Sun اکوالز/هش‌کدِ خودش را اورراید نمی‌کند، مقایسه بر اساسِ آیدنتیتیِ خودِ آبجکت (رفتار پیش‌فرض HashMap) درست است.
    private final Map<Sun, SunType> lastObservedSunType = new HashMap<>();
    private final Map<Sun, Float> landingFadeElapsed = new HashMap<>();

    private final PamPlayer pamPlayer;
    private final HandleMapServices mapServices;

    public CollectibleAnimator(PamPlayer pamPlayer, HandleMapServices mapServices) {
        this.pamPlayer = pamPlayer;
        this.mapServices = mapServices;
        loadAllAnimations();
    }

    private void loadAllAnimations() {
        // ۱. لود کردنِ فایل PAM مشترکِ بینِ هر ۳ نوع خورشید
        String sunPamPath = getPamPathForSun();
        if (sunPamPath != null) {
            try {
                pamPlayer.loadSync(sunPamPath);

                // نام کلیپ در PAM خورشید ممکن است «spawn»/«idle» نباشد — چند نام رایج امتحان می‌شود
                ClipMatch fallMatch = tryGetClipAnyWithName(sunPamPath, CLIP_FALL, "fall", "falling", "drop", "idle");
                if (fallMatch != null) {
                    sunAnimations.put(CLIP_FALL, fallMatch.clip);
                    cacheBounds(sunBounds, sunPamPath, CLIP_FALL, fallMatch.clipName);
                }

                ClipMatch idleMatch = tryGetClipAnyWithName(sunPamPath, CLIP_IDLE, "main", "animation", "spawn");
                if (idleMatch != null) {
                    sunAnimations.put(CLIP_IDLE, idleMatch.clip);
                    cacheBounds(sunBounds, sunPamPath, CLIP_IDLE, idleMatch.clipName);
                }
            } catch (Exception e) {
                Gdx.app.error("CollectibleAnimator", "Could not load PAM for SUN", e);
            }
        }

        // ۲. لود کردنِ انیمیشنِ غذای گیاه
        String foodPamPath = getPamPathForPlantFood();
        if (foodPamPath != null) {
            try {
                pamPlayer.loadSync(foodPamPath);

                ClipMatch fallMatch = tryGetClipAnyWithName(foodPamPath, CLIP_FALL, "fall", "falling", "drop", "idle");
                if (fallMatch != null) {
                    plantFoodAnimations.put(CLIP_FALL, fallMatch.clip);
                    cacheBounds(plantFoodBounds, foodPamPath, CLIP_FALL, fallMatch.clipName);
                }

                ClipMatch idleMatch = tryGetClipAnyWithName(foodPamPath, CLIP_IDLE, "main", "animation", "spawn");
                if (idleMatch != null) {
                    plantFoodAnimations.put(CLIP_IDLE, idleMatch.clip);
                    cacheBounds(plantFoodBounds, foodPamPath, CLIP_IDLE, idleMatch.clipName);
                }
            } catch (Exception e) {
                Gdx.app.error("CollectibleAnimator", "Could not load PAM for PLANT_FOOD", e);
            }
        }
    }

    // جفتِ یک کلیپِ پیداشده به‌همراهِ نامِ واقعی‌ای که در PAM پیدا شد
    private static final class ClipMatch {
        final String clipName;
        final ClipRef clip;

        ClipMatch(String clipName, ClipRef clip) {
            this.clipName = clipName;
            this.clip = clip;
        }
    }

    private ClipMatch tryGetClipAnyWithName(String pamPath, String... clipNames) {
        for (String name : clipNames) {
            ClipRef clip = tryGetClip(pamPath, name);
            if (clip != null) return new ClipMatch(name, clip);
        }
        return null;
    }

    // اندازه‌ی واقعیِ بومِ همان کلیپِ واقعیرا می‌خواند و کش می‌کند — دقیقاً همان تکنیکِ PlantAnimator.plantBounds
    private void cacheBounds(Map<String, Rectangle> boundsMap, String pamPath, String canonicalKey, String actualClipName) {
        try {
            Rectangle bounds = pamPlayer.bounds(pamPath, actualClipName);
            if (bounds != null && bounds.width > 0 && bounds.height > 0) {
                boundsMap.put(canonicalKey, bounds);
            }
        } catch (Exception e) {
            Gdx.app.error("CollectibleAnimator", "Could not read bounds for " + actualClipName + ": " + pamPath, e);
        }
    }

    private ClipRef tryGetClip(String pamPath, String clipName) {
        try {
            return pamPlayer.getClip(pamPath, clipName);
        } catch (IllegalArgumentException e) {
            return null; // اگر کلیپ در فایل نبود، کرش نمی‌کند
        }
    }

    // چند نام کاندید را به‌ترتیب امتحان می‌کند و اولین کلیپ موجود را برمی‌گرداند — برای فایل‌های
    // PAM که نام کلیپشان با قرارداد ما فرق دارد (ریشه‌ی «خورشید رندر نمی‌شود» همین بود)
    private ClipRef tryGetClipAny(String pamPath, String... clipNames) {
        for (String name : clipNames) {
            ClipRef clip = tryGetClip(pamPath, name);
            if (clip != null) return clip;
        }
        return null;
    }

    /**
     * رسم موجودیتِ خورشید در هر فریم.
     *
     * @param delta ثانیه‌های سپری‌شده از فریمِ قبل — فقط برای جلو بردنِ گذارِ نرمِ رنگ/اندازه‌ی
     *              «رادیواکتیو -> عادی» لازم است، مستقل از stateTime انیمیشنِ PAM
     */
    public void drawSun(Batch batch, Sun sun, float stateTime, float delta, float x, float y) {
        // اگر جمع شده، نباید رسم شود
        if (sun.getSunState() == SunState.COLLECTED) return;

        // تشخیصِ انیمیشن بر اساسِ وضعیتِ روی‌زمین‌بودن یا در‌حالِ‌سقوط‌بودن
        String clipKey = (sun.getSunState() == SunState.ON_GROUND) ? CLIP_IDLE : CLIP_FALL;
        ClipRef clip = sunAnimations.getOrDefault(clipKey, sunAnimations.get(CLIP_IDLE));

        // ۰ = تازه فرود آمده (قرمز/بزرگ) ... ۱ = گذار کامل شده (زرد/عادی)
        float fadeProgress = updateLandingFade(sun, delta);

        Color tint = resolveSunTint(sun, fadeProgress);
        float scale = resolveSunScale(sun, fadeProgress);

        if (clip == null) {
            // فالبک دیداری: اگر PAM خورشید به هر دلیلی (مسیر اشتباه، نام کلیپ متفاوت) لود نشد،
            // یک دایره‌ی زرد رسم می‌شود تا خورشید هرگز نامرئی نماند — این‌طوری فوراً مشخص است که
            // مشکل از منطق تولید نیست، بلکه از مسیر/کلیپ فایل PAM است
            drawFallbackSun(batch, x, y, tint, scale);
            return;
        }

        String usedClipKey = sunAnimations.containsKey(clipKey) ? clipKey : CLIP_IDLE;
        Rectangle bounds = sunBounds.get(usedClipKey);
        drawTintedAndScaled(batch, clip, bounds, stateTime, x, y, tint, scale, true);
    }

    // اندازه‌ی خورشید بر اساسِ نوعش تعیین می‌شود (نوع = ردهٔ مقدارِ خورشید)؛ اگر همین الان از رادیواکتیو
    // به عادی تبدیل شده، اندازه هم مثل رنگ نرم و طیِ چند فریم به اندازه‌ی عادی می‌رسد (نه یک‌دفعه)
    private float resolveSunScale(Sun sun, float fadeProgress) {
        float targetScale = resolveScaleForType(sun.getSunType());

        if (sun.getSunType() == SunType.NORMAL && fadeProgress < 1f) {
            float fromScale = RADIOACTIVE_SUN_SCALE; // اندازه‌ی قبل از فرود (وقتی هنوز رادیواکتیو بود)
            return fromScale + (targetScale - fromScale) * fadeProgress;
        }
        return targetScale;
    }

    private float resolveScaleForType(SunType type) {
        switch (type) {
            case SPECIAL:
                return SPECIAL_SUN_SCALE;
            case RADIO_ACTIVE:
                return RADIOACTIVE_SUN_SCALE;
            case NORMAL:
            default:
                return NORMAL_SUN_SCALE;
        }
    }

    // رنگِ خورشید: عادی = بدونِ تینت (زردِ خودِ انیمیشن)، ویژه = نارنجی، رادیواکتیو = قرمز؛
    // گذارِ رادیواکتیو -> عادی هنگامِ فرود، نرم بینِ قرمز و زرد (نه یک‌دفعه) درون‌یابی می‌شود
    private Color resolveSunTint(Sun sun, float fadeProgress) {
        if (sun.getSunType() == SunType.SPECIAL) return SPECIAL_SUN_TINT;
        if (sun.getSunType() == SunType.RADIO_ACTIVE) return RADIOACTIVE_SUN_TINT;

        // NORMAL: اگر همین الان از رادیواکتیو فرود آمده، رنگ را نرم بینِ قرمز و «بدونِ تینت» درون‌یابی کن
        if (fadeProgress < 1f) {
            Color from = RADIOACTIVE_SUN_TINT;
            Color to = NORMAL_SUN_TINT;
            return new Color(
                    from.r + (to.r - from.r) * fadeProgress,
                    from.g + (to.g - from.g) * fadeProgress,
                    from.b + (to.b - from.b) * fadeProgress,
                    1f);
        }
        return NORMAL_SUN_TINT;
    }

    // تشخیصِ لحظه‌ی تبدیلِ رادیواکتیو -> عادی (هنگامِ فرود روی زمین، طبقِ Sun.update) و جلو بردنِ
    // تایمرِ گذارِ نرم؛ خروجی بینِ ۰ (تازه فرود آمده) تا ۱ (گذار کامل شده) است
    private float updateLandingFade(Sun sun, float delta) {
        SunType previousType = lastObservedSunType.get(sun);
        SunType currentType = sun.getSunType();

        boolean justLandedFromRadioactive = previousType == SunType.RADIO_ACTIVE && currentType == SunType.NORMAL;
        if (justLandedFromRadioactive) {
            landingFadeElapsed.put(sun, 0f);
        }
        lastObservedSunType.put(sun, currentType);

        Float elapsed = landingFadeElapsed.get(sun);
        if (elapsed == null) {
            return 1f; // هیچ‌وقت رادیواکتیو نبوده یا گذارش قبلاً تمام شده
        }

        elapsed += delta;
        if (elapsed >= RADIOACTIVE_LANDING_FADE_SECONDS) {
            landingFadeElapsed.remove(sun); // گذار تمام شد؛ دیگر لازم نیست ردیابی شود
            return 1f;
        }

        landingFadeElapsed.put(sun, elapsed);
        return elapsed / RADIOACTIVE_LANDING_FADE_SECONDS;
    }

    // بافت فالبک خورشید (دایره‌ی زرد) — فقط وقتی PAM خورشید در دسترس نباشد ساخته و رسم می‌شود
    private Texture fallbackSunTexture = null;

    private void drawFallbackSun(Batch batch, float x, float y, Color tint, float scale) {
        if (fallbackSunTexture == null) {
            int size = 48;
            Pixmap pixmap = new Pixmap(size, size, Pixmap.Format.RGBA8888);
            pixmap.setColor(1f, 0.85f, 0.1f, 1f);
            pixmap.fillCircle(size / 2, size / 2, size / 2 - 2);
            fallbackSunTexture = new Texture(pixmap);
            pixmap.dispose();
        }
        float drawSize = 48f * scale;
        Color oldColor = new Color(batch.getColor());
        batch.setColor(tint.r, tint.g, tint.b, oldColor.a);
        batch.draw(fallbackSunTexture, x - drawSize / 2f, y - drawSize / 2f, drawSize, drawSize);
        batch.setColor(oldColor);
    }

    // رسم با تینتِ رنگِ موقت و مقیاس (بزرگ/کوچ����‌نماییِ دورِ نقطه‌ی لنگرِ x,y).
    // applyTileScale=true فقط برای رسمِ خورشیدِ روی زمینِ بازی (drawSun) است — اسکیلِ تایل با اسکیلِ
    // نسبیِ نوعِ خورشید (scale) ضرب می‌شود. برای آیکونِ HUD (drawSunIcon) این پارامتر false است، چون
    // آن آیکون اندازه‌ی خودش را دارد و به اندازه‌ی تایلِ زمینِ بازی ربطی ندارد
    private void drawTintedAndScaled(Batch batch, ClipRef clip, Rectangle bounds, float stateTime, float x, float y, Color tint,
                                      float scale, boolean applyTileScale) {
        Color oldColor = new Color(batch.getColor());
        batch.setColor(tint.r, tint.g, tint.b, oldColor.a);

        // اسکیلِ پایه دیگر از فرمولِ ثابتِ mapServices.getEntityScale نمی‌آید، بلکه دقیقاً مثلِ PlantAnimator
        // از رویِ اندازه‌ی واقعیِ بومِ همینِ کلیپ حساب می‌شود؛ ضریبِ نسبیِ نوعِ خورشید (scale) دست‌نخورده روی همان اسکیلِ پایه ضرب می‌شود
        float baseScaleX = UniversalPamScale.scaleX(pamPlayer, mapServices);
        float baseScaleY = UniversalPamScale.scaleY(pamPlayer, mapServices);
        float scaleX = applyTileScale ? baseScaleX * scale : scale;
        float scaleY = applyTileScale ? baseScaleY * scale : scale;
        pamPlayer.draw(batch, clip, stateTime, x, y, scaleX, scaleY, true, null);

        batch.setColor(oldColor);
    }

    /**
     * رسم آیکون خورشید برای HUD (گوشه‌ی صفحه) — همان کلیپ idle خورشید با مقیاس دلخواه؛
     * اگر PAM خورشید لود نشده باشد، همان دایره‌ی زرد فالبک رسم می‌شود تا آیکون هرگز خالی نماند
     */
    public void drawSunIcon(Batch batch, float stateTime, float x, float y, float scale) {
        ClipRef clip = sunAnimations.get(CLIP_IDLE);
        if (clip == null) {
            drawFallbackSun(batch, x, y, NORMAL_SUN_TINT, scale);
            return;
        }
        drawTintedAndScaled(batch, clip, sunBounds.get(CLIP_IDLE), stateTime, x, y, NORMAL_SUN_TINT, scale, false);
    }

    /**
     * رسم موجودیتِ غذای گیاه در هر فریم.
     */
    public void drawPlantFood(Batch batch, PlantFoodDrop food, float stateTime, float x, float y) {
        // اگر جمع شده است، نباید رسم شود
        if (food.getState() == PlantFoodDropState.COLLECTED) return;

        String clipKey = (food.getState() == PlantFoodDropState.ON_GROUND) ? CLIP_IDLE : CLIP_FALL;
        ClipRef clip = plantFoodAnimations.getOrDefault(clipKey, plantFoodAnimations.get(CLIP_IDLE));
        if (clip == null) return;

        String usedClipKey = plantFoodAnimations.containsKey(clipKey) ? clipKey : CLIP_IDLE;
        Rectangle bounds = plantFoodBounds.get(usedClipKey);
        float scaleX = UniversalPamScale.scaleX(pamPlayer, mapServices);
        float scaleY = UniversalPamScale.scaleY(pamPlayer, mapServices);
        pamPlayer.draw(batch, clip, stateTime, x, y, scaleX, scaleY, true, null);
    }

    // =================================================================
    // TODO (مسیرِ فایل‌های PAM): مسیرِ دقیقِ فایل‌ها را جایگزینِ null کنید.
    // =================================================================

    // مسیرِ مشترکِ فایلِ PAM خورشید — هر ۳ نوع خورشید (عادی/ویژه/رادیواکتیو) از همین یک فایل استفاده
    // می‌کنند؛ تفاوتِ ظاهری‌شان با اندازه (resolveSunScale) و رنگ (resolveSunTint) در همین کلاس ایجاد می‌شود
    private String getPamPathForSun() {
        return "768/INITIAL/EFFECTS/SUN/SUN.PAM";
    }

    private String getPamPathForPlantFood() {
        // TODO: مسیرِ دقیقِ فایلِ PAM مربوط به برگِ سبزرنگِ غذای گیاه را جایگزینِ null کنید
        return null;
    }
}
