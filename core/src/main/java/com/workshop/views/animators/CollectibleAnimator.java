package com.workshop.views.animators;

import com.badlogic.gdx.math.Rectangle;
import com.workshop.services.HandleMapServices;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.files.FileHandle;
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
 * طبقِ درخواستِ کاربر: خورشیدِ عادی و ویژه دیگر رنگِ متفاوت ندارند و فقط از نظرِ اندازه با هم
 * فرق دارند (هر دو همان یک فایلِ PAM مشترکِ SUN.PAM را استفاده می‌کنند). خورشیدِ رادیواکتیو
 * برخلافِ آن دو، فایلِ PAM کاملاً جداگانه‌ی خودش را دارد (پایین‌تر: RADIOACTIVE_SUN_PAM_PATH/
 * RADIOACTIVE_SUN_CLIP_NAME — فعلاً TODO). مدل (Sun.update) وقتی خورشیدِ رادیواکتیو به زمین
 * می‌رسد نوعش را خودش به NORMAL تبدیل می‌کند؛ همان لحظه این کلاس هم بی‌درنگ از فایلِ PAM
 * رادیواکتیو به فایلِ PAM مشترکِ عادی/ویژه سوییچ می‌کند (بدونِ هیچ گذارِ رنگی، چون رنگ دیگر
 * معنایی ندارد).
 */
public class CollectibleAnimator {

    private static final String CLIP_FALL = "spawn"; // انیمیشن افتادن از آسمان
    private static final String CLIP_IDLE = "idle";  // انیمیشن تپیدن روی زمین

    // اندازه‌ی نمایشِ هر نوع خورشید: NORMAL/SPECIAL/RADIO_ACTIVE از قبل دقیقاً سه ردهٔ مقدار خورشید‌اند
    // (به‌ترتیب ۲۵/۵۰/۱۵۰ طبق SunType و Sun.setValue)، پس مقیاسِ رسم را مستقیماً از روی همین نوع تعیین
    // می‌کنیم تا «هرچه مقدار خورشید بیشتر، خورشید بزرگ‌تر دیده شود».
    private static final float NORMAL_SUN_SCALE = 1f;
    private static final float SPECIAL_SUN_SCALE = 1.4f;
    private static final float RADIOACTIVE_SUN_SCALE = 1.6f;

    // طبقِ درخواستِ کاربر: دیگر هیچ خورشیدی تینتِ رنگیِ متفاوت ندارد (نه ویژه، نه رادیواکتیو)؛
    // تنها تفاوتِ ظاهریِ عادی/ویژه با اندازه (بالا) ایجاد می‌شود، و رادیواکتیو هم دیگر با تینتِ
    // قرمز روی همین فایل رسم نمی‌شود، بلکه فایلِ PAM کاملاً جداگانه‌ی خودش را دارد (پایین‌تر)
    private static final Color NORMAL_SUN_TINT = Color.WHITE;

    //to do: مسیرِ فایلِ PAM مخصوصِ خورشیدِ رادیواکتیو (متفاوت با فایلِ خورشیدِ عادی/ویژه که در
    //       getPamPathForSun است) را جایگزینِ null کنید
    private static final String RADIOACTIVE_SUN_PAM_PATH = "768/FULL/EFFECTS/SUN_BOMB/SUN_BOMB.PAM";
    //to do: نامِ کلیپِ انیمیشنِ خورشیدِ رادیواکتیو داخلِ همان فایلِ PAM را اینجا بنویسید (اگر آن
    //       فایل فقط یک انیمیشن دارد، همین یک اسم برای هر دو حالتِ افتادن/رویِ‌زمین امتحان می‌شود)
    private static final String RADIOACTIVE_SUN_CLIP_NAME = "animation";

    // کش انیمیشنِ خورشیدِ عادی/ویژه (فایلِ PAM مشترک)
    private final Map<String, ClipRef> sunAnimations = new HashMap<>();
    // اندازه‌ی واقعیِ بومِ هرکدام از کلیپ‌های بالا — دقیقاً همان تکنیکِ PlantAnimator.plantBounds
    private final Map<String, Rectangle> sunBounds = new HashMap<>();

    // کشِ انیمیشنِ خورشیدِ رادیواکتیو — فایلِ PAM کاملاً جدا از sunAnimations بالا (طبقِ درخواستِ کاربر)
    private final Map<String, ClipRef> radioactiveSunAnimations = new HashMap<>();
    private final Map<String, Rectangle> radioactiveSunBounds = new HashMap<>();

    // غذای گیاه دیگر با فایل PAM رسم نمی‌شود: فقط یک عکسِ ثابت (بدون انیمیشن) روی زمین رسم می‌شود؛
    // مسیرش با getImagePathForPlantFood پایین تعیین می‌شود
    private Texture plantFoodImageTexture = null;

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

        // ۱.۵ لود کردنِ فایلِ PAM جداگانه‌ی خورشیدِ رادیواکتیو (طبقِ درخواستِ کاربر) — تا وقتی
        // RADIOACTIVE_SUN_PAM_PATH خالی است (پر نشده)، این بخش کاری نمی‌کند و رادیواکتیو با
        // فالبکِ دایره‌ی زرد (بزرگ‌تر) رسم می‌شود تا هیچ‌وقت نامرئی نماند
        String radioactiveSunPamPath = getPamPathForRadioactiveSun();
        if (radioactiveSunPamPath != null) {
            try {
                pamPlayer.loadSync(radioactiveSunPamPath);

                ClipMatch fallMatch = tryGetClipAnyWithName(radioactiveSunPamPath, CLIP_FALL,
                        RADIOACTIVE_SUN_CLIP_NAME, "fall", "falling", "drop", "idle");
                if (fallMatch != null) {
                    radioactiveSunAnimations.put(CLIP_FALL, fallMatch.clip);
                    cacheBounds(radioactiveSunBounds, radioactiveSunPamPath, CLIP_FALL, fallMatch.clipName);
                }

                ClipMatch idleMatch = tryGetClipAnyWithName(radioactiveSunPamPath, CLIP_IDLE,
                        RADIOACTIVE_SUN_CLIP_NAME, "main", "animation", "spawn");
                if (idleMatch != null) {
                    radioactiveSunAnimations.put(CLIP_IDLE, idleMatch.clip);
                    cacheBounds(radioactiveSunBounds, radioactiveSunPamPath, CLIP_IDLE, idleMatch.clipName);
                }
            } catch (Exception e) {
                Gdx.app.error("CollectibleAnimator", "Could not load PAM for RADIOACTIVE SUN", e);
            }
        }

        // ۲. لود کردنِ عکسِ غذای گیاه (بدون فایل PAM — فقط یک عکسِ ثابت، طبقِ درخواستِ کاربر)
        loadPlantFoodImage();
    }

    // مسیرِ عکسِ غذای گیاهِ روی زمین را می‌خواند و در plantFoodImageTexture ذخیره می‌کند؛ اگر فایل پیدا نشد یا
    // لود شکست خورد، همان مربعِ سبزرنگِ قبلی فالبک (drawFallbackPlantFood) می‌ماند
    private void loadPlantFoodImage() {
        String imagePath = getImagePathForPlantFood();
        if (imagePath == null) return;
        try {
            FileHandle file = Gdx.files.internal(imagePath);
            if (file.exists()) {
                plantFoodImageTexture = new Texture(file);
            } else {
                Gdx.app.error("CollectibleAnimator", "Plant food image not found: " + imagePath);
            }
        } catch (Exception e) {
            Gdx.app.error("CollectibleAnimator", "Could not load image for PLANT_FOOD: " + imagePath, e);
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
     * @param delta دیگر برای هیچ گذارِ رنگی/اندازه‌ای استفاده نمی‌شود (طبقِ درخواستِ کاربر آن
     *              گذارِ نرم حذف شد)؛ فقط برای سازگاری با امضای قبلی نگه داشته شده است
     */
    public void drawSun(Batch batch, Sun sun, float stateTime, float delta, float x, float y) {
        // اگر جمع شده، نباید رسم شود
        if (sun.getSunState() == SunState.COLLECTED) return;

        // طبقِ درخواستِ کاربر: خورشیدِ رادیواکتیو فایلِ PAM کاملاً جداگانه‌ی خودش را دارد؛ به‌محضِ
        // اینکه Sun.update نوعش را (هنگامِ فرود روی زمین) به NORMAL تبدیل کند، اینجا هم بی‌درنگ به
        // فایلِ PAM مشترکِ عادی/ویژه سوییچ می‌کند (بدونِ هیچ گذارِ نرمی، چون رنگ/فایل دیگر یکی نیست)
        if (sun.getSunType() == SunType.RADIO_ACTIVE) {
            drawRadioactiveSun(batch, sun, stateTime, x, y);
            return;
        }

        // تشخیصِ انیمیشن بر اساسِ وضعیتِ روی‌زمین‌بودن یا در‌حالِ‌سقوط‌بودن
        String clipKey = (sun.getSunState() == SunState.ON_GROUND) ? CLIP_IDLE : CLIP_FALL;
        ClipRef clip = sunAnimations.getOrDefault(clipKey, sunAnimations.get(CLIP_IDLE));

        float scale = resolveScaleForType(sun.getSunType());

        if (clip == null) {
            // فالبک دیداری: اگر PAM خورشید به هر دلیلی (مسیر اشتباه، نام کلیپ متفاوت) لود نشد،
            // یک دایره‌ی زرد رسم می‌شود تا خورشید هرگز نامرئی نماند — این‌طوری فوراً مشخص است که
            // مشکل از منطق تولید نیست، بلکه از مسیر/کلیپ فایل PAM است
            drawFallbackSun(batch, x, y, NORMAL_SUN_TINT, scale);
            return;
        }

        String usedClipKey = sunAnimations.containsKey(clipKey) ? clipKey : CLIP_IDLE;
        Rectangle bounds = sunBounds.get(usedClipKey);
        drawTintedAndScaled(batch, clip, bounds, stateTime, x, y, NORMAL_SUN_TINT, scale, true);
    }

    // رسمِ خورشیدِ رادیواکتیو با فایلِ PAM جداگانه‌ی خودش (بدونِ هیچ تینتی، طبقِ درخواستِ کاربر)؛
    // اگر آن فایل هنوز لود نشده باشد (RADIOACTIVE_SUN_PAM_PATH پر نشده)، فالبکِ دایره‌ی زرد
    // (با اندازه‌ی بزرگ‌ترِ RADIOACTIVE_SUN_SCALE) رسم می‌شود تا خورشید هیچ‌وقت نامرئی نماند
    private void drawRadioactiveSun(Batch batch, Sun sun, float stateTime, float x, float y) {
        String clipKey = (sun.getSunState() == SunState.ON_GROUND) ? CLIP_IDLE : CLIP_FALL;
        ClipRef clip = radioactiveSunAnimations.getOrDefault(clipKey, radioactiveSunAnimations.get(CLIP_IDLE));

        if (clip == null) {
            drawFallbackSun(batch, x, y, NORMAL_SUN_TINT, RADIOACTIVE_SUN_SCALE);
            return;
        }

        String usedClipKey = radioactiveSunAnimations.containsKey(clipKey) ? clipKey : CLIP_IDLE;
        Rectangle bounds = radioactiveSunBounds.get(usedClipKey);
        drawTintedAndScaled(batch, clip, bounds, stateTime, x, y, NORMAL_SUN_TINT, RADIOACTIVE_SUN_SCALE, true);
    }

    // اندازه‌ی خورشیدِ عادی/ویژه بر اساسِ نوعش تعیین می‌شود؛ رادیواکتیو دیگر از این متد رد نمی‌شود
    // (drawRadioactiveSun مستقیماً از RADIOACTIVE_SUN_SCALE استفاده می‌کند)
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

    // مسیرِ فایلِ PAM جداگانه‌ی خورشیدِ رادیواکتیو (TODO؛ در بالای کلاس تعریف شده)
    private String getPamPathForRadioactiveSun() {
        return RADIOACTIVE_SUN_PAM_PATH;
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

        // دیگر از فایل PAM استفاده نمی‌شود — همیشه همان یک عکسِ ثابت (plantFoodImageTexture) بدون توجّه
        // به حالتِ افتادن/روی‌زمین رسم می‌شود (حرکت/محوو‌شدن خودِ مختصاتِ x,y در renderRowPlantFood تأمین می‌شود)
        if (plantFoodImageTexture == null) {
            // فالبک دیداری: تا وقتی مسیرِ عکس (getImagePathForPlantFood) ست نشده یا فایل پیدا نشده
            drawFallbackPlantFood(batch, x, y);
            return;
        }

        float scaleX = UniversalPamScale.scaleX(pamPlayer, mapServices);
        float scaleY = UniversalPamScale.scaleY(pamPlayer, mapServices);
        float drawWidth = plantFoodImageTexture.getWidth() * scaleX;
        float drawHeight = plantFoodImageTexture.getHeight() * scaleY;
        batch.draw(plantFoodImageTexture, x - drawWidth / 2f, y - drawHeight / 2f, drawWidth, drawHeight);
    }

    // بافتِ فالبکِ غذای گیاه (دایره‌ی سبز) — فقط وقتی PAM غذای گیاه در دسترس نباشد (فعلاً مسیرش
    // TODO است) ساخته و رسم می‌شود؛ دقیقاً همان الگوی drawFallbackSun
    private Texture fallbackPlantFoodTexture = null;

    private void drawFallbackPlantFood(Batch batch, float x, float y) {
        if (fallbackPlantFoodTexture == null) {
            int size = 40;
            Pixmap pixmap = new Pixmap(size, size, Pixmap.Format.RGBA8888);
            pixmap.setColor(0.25f, 0.85f, 0.25f, 1f);
            pixmap.fillCircle(size / 2, size / 2, size / 2 - 2);
            fallbackPlantFoodTexture = new Texture(pixmap);
            pixmap.dispose();
        }
        float drawSize = 40f;
        batch.draw(fallbackPlantFoodTexture, x - drawSize / 2f, y - drawSize / 2f, drawSize, drawSize);
    }

    // =================================================================
    // TODO (مسیرِ فایل‌های PAM): مسیرِ دقیقِ فایل‌ها را جایگزینِ null کنید.
    // =================================================================

    // مسیرِ مشترکِ فایلِ PAM خورشیدِ عادی/ویژه — طبقِ درخواستِ کاربر این دو نوع فقط با اندازه
    // (resolveScaleForType) فرق دارند، نه رنگ. خورشیدِ رادیواکتیو دیگر از این فایل استفاده
    // نمی‌کند؛ فایلِ جداگانه‌ی خودش را دارد (getPamPathForRadioactiveSun بالاتر)
    private String getPamPathForSun() {
        return "768/INITIAL/EFFECTS/SUN/SUN.PAM";
    }

    // مسیرِ عکسِ (مثلاً PNG) غذای گیاهِ روی زمین — مسیرِ نسبی به پوشهِ assets اینترنال پروژه (مثل SHOVEL_CURSOR_PATH در GameView).
    private String getImagePathForPlantFood() {
        // TODO: مسیرِ دقیقِ فایلِ عکسِ غذای گیاه را اینجا بنویسید (مثال: "Exports/plantfood.png")
        return "Exports/plantfood_icon.png";
    }
}
