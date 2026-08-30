package com.workshop.views.animators;

import com.workshop.services.HandleMapServices;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Pixmap;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.Batch;
import com.badlogic.gdx.math.Rectangle;
import com.workshop.models.gameModels.entities.projectile.PlantProjectile;
import com.workshop.models.gameModels.entities.projectile.Projectile;
import com.workshop.models.gameModels.entities.projectile.ZombieProjectile;
import com.workshop.models.gameModels.enums.PlantProjectileType;
import com.workshop.models.gameModels.enums.ProjectileState;
import com.workshop.models.gameModels.enums.ZombieProjectileType;
import pvz.libpvz.pam.ClipRef;
import pvz.libpvz.pam.PamPlayer;

import java.util.HashMap;
import java.util.Map;

/**
 * کلاس مسئول رندر کردن تمام پرتابه‌های بازی (هم پرتابه‌های گیاه مثل نخود، کلم و هندوانه، هم پرتابه‌های زامبی‌ها).
 * این کلاس فقط دو حالت دارد: حالتِ عادی/پرواز در هوا (idle/fly — حالتِ FLYING) و حالتِ برخورد
 * (impact — حالتِ IMPACT) را مدیریت می‌کند. وقتی پرتابه با چیزی برخورد می‌کند، حدود یک ثانیه در
 * حالتِ IMPACT می‌ماند و انیمیشنِ برخورد پخش می‌شود؛ در بقیه‌ی موارد همیشه FLYING است.
 *
 * برای هر نوع پرتابه (هم گیاه، هم زامبی)، طبقِ فایل‌های PAM شما، این‌ها به‌صورت جداگانه قابل‌تنظیمند:
 *   - آدرسِ فایلِ PAM و نامِ کلیپِ حالتِ عادی/پرواز (idle) — نامِ کلیپ می‌تواند بینِ پرتابه‌های
 *     مختلف فرق داشته باشد (مثلاً بعضی‌ها "idle"اند، بعضی‌ها "fly" یا چیز دیگر).
 *   - آدرسِ فایلِ PAM و نامِ کلیپِ حالتِ برخورد (impact) — اگر پرتابه‌ای اصلاً پمِ برخورد ندارد،
 *     مقدارِ impactPamPath را null بگذارید؛ در آن صورت هنگامِ برخورد همان کلیپِ idle پخش می‌شود
 *     ولی چشمک‌زن (فقط یکی‌درمیانِ فریم‌های واقعی‌ی نمایش رسم می‌شود) تا مشخص باشد پرتابه در
 *     حالِ برخورد است.
 *
 * پرتابه‌های زامبی (ZombieProjectileType: ICE برای Hunter، OCTOPUS برای Wizard) هم دقیقاً به همان روشی که
 * پرتابه‌های گیاه (PlantProjectileType) هندل می‌شوند در همین کلاس هندل می‌شوند.
 */
public class ProjectileAnimator {

    // نام‌های پیش‌فرضِ کلیپ — فقط زمانی استفاده می‌شوند که در getVisualConfig برای آن پرتابه‌ی
    // خاص نامِ دیگری مشخص نکرده باشید. طبقِ گفته‌ی شما نامِ idle بینِ پرتابه‌های مختلف فرق دارد،‌
    // پس برای هرکدام در سوییچِ پایین نامِ دقیقِ خودش را بنویسید.
    private static final String DEFAULT_CLIP_NAME = "animation";

    // وقتی پرتابه‌ای پمِ برخورد ندارد و باید idle را چشمک‌زن پخش کند: هر چند فریمِ واقعیِ رندر
    // یک‌بار واقعاً رسم شود. مقدار ۲ یعنی «یکی در میان» طبق درخواست.
    private static final int BLINK_EVERY_N_FRAMES = 2;

    // پیکربندی بصریِ خامِ هر نوع پرتابه — همان چیزی که شما برحسب فایل‌های PAM‌تان پر می‌کنید
    private static final class ProjectileVisualConfig {
        final String idlePamPath;
        final String idleClipName;
        final String impactPamPath;   // اگر پمِ برخورد ندارید، null بگذارید
        final String impactClipName;  // فقط وقتی impactPamPath != null خوانده می‌شود

        ProjectileVisualConfig(String idlePamPath, String idleClipName,
                               String impactPamPath, String impactClipName) {
            this.idlePamPath = idlePamPath;
            this.idleClipName = idleClipName;
            this.impactPamPath = impactPamPath;
            this.impactClipName = impactClipName;
        }
    }

    // کلیپ‌های واقعاً لودشده برای هر نوع، به‌همراه این‌که آیا پمِ برخورد اختصاصی دارد یا نه
    private static final class LoadedProjectileVisual {
        ClipRef idleClip;
        ClipRef impactClip;       // اگر پمِ برخورد اختصاصی نداشته باشد، null می‌ماند
        boolean hasOwnImpactClip; // true فقط وقتی impactClip واقعاً از PAM مخصوصِ برخورد لود شده باشد
        // اندازه‌ی واقعیِ بومِ هرکدام از این دو کلیپ — دقیقاً مثلِ plantBounds در PlantAnimator؛ چون
        // بومِ هر PAمِ پرتابه با بقیه فرق دارد، اسکیلِ دقیق باید از رویِ همینِ اندازه‌ی واقعی حساب شود،
        // نه فرمولِ ثابتِ mapServices.getEntityScale (tileWidth/MODEL_UNITS_PER_TILE)
        Rectangle idleBounds;
        Rectangle impactBounds;
    }

    // کش کردن انیمیشن‌های گیاهان و زامبی‌ها برای جلوگیری از افت فریم در حین بازی
    private final Map<PlantProjectileType, LoadedProjectileVisual> plantProjAnimations = new HashMap<>();
    private final Map<ZombieProjectileType, LoadedProjectileVisual> zombieProjAnimations = new HashMap<>();

    private final PamPlayer pamPlayer;
    private final HandleMapServices mapServices;

    public ProjectileAnimator(PamPlayer pamPlayer, HandleMapServices mapServices) {
        this.pamPlayer = pamPlayer;
        this.mapServices = mapServices;
        loadAllAnimations();
    }

    /**
     * بارگذاری تمام فایل‌های انیمیشن پرتابه‌های گیاه و زامبی در ابتدای بازی.
     */
    private void loadAllAnimations() {
        for (PlantProjectileType type : PlantProjectileType.values()) {
            LoadedProjectileVisual loaded = loadVisual(getVisualConfig(type), "plant projectile " + type);
            if (loaded.idleClip != null || loaded.impactClip != null) {
                plantProjAnimations.put(type, loaded);
            }
        }

        for (ZombieProjectileType type : ZombieProjectileType.values()) {
            LoadedProjectileVisual loaded = loadVisual(getVisualConfigForZombieProjectile(type), "zombie projectile " + type);
            if (loaded.idleClip != null || loaded.impactClip != null) {
                zombieProjAnimations.put(type, loaded);
            }
        }
    }

    /**
     * طبقِ یک ProjectileVisualConfig (چه برای پرتابه‌ی گیاه، چه زامبی)، کلیپ‌های idle/impact را
     * لود می‌کند. اگر impactPamPath از اول null باشد (پرتابه‌ای بدونِ پمِ برخورد)، loaded.impactClip
     * همچنان null می‌ماند و hasOwnImpactClip هم false — یعنی موقعِ برخورد باید از idleClip
     * به‌صورتِ چشمک‌زن استفاده شود (به drawProjectileInternal نگاه کنید).
     */
    private LoadedProjectileVisual loadVisual(ProjectileVisualConfig config, String debugLabel) {
        LoadedProjectileVisual loaded = new LoadedProjectileVisual();

        // --- حالتِ عادی/پرواز (idle) ---
        if (config.idlePamPath != null) {
            try {
                // لود کردن همگام (Sync). استفاده از try/catch ضروری است تا اگر
                // فایلی در مسیر وجود نداشت، کل بازی کرش نکند و فقط همان پرتابه رد شود.
                pamPlayer.loadSync(config.idlePamPath);
                loaded.idleClip = tryGetClip(config.idlePamPath, config.idleClipName);
                if (loaded.idleClip != null) {
                    loaded.idleBounds = tryGetBounds(config.idlePamPath, config.idleClipName, debugLabel);
                }
            } catch (Exception e) {
                Gdx.app.error("ProjectileAnimator", "Could not load idle PAM for " + debugLabel + ": " + config.idlePamPath, e);
            }
        }

        // --- حالتِ برخورد (impact) — کاملاً اختیاری، فایل/کلیپ جدا از idle ---
        if (config.impactPamPath != null) {
            try {
                pamPlayer.loadSync(config.impactPamPath);
                loaded.impactClip = tryGetClip(config.impactPamPath, config.impactClipName);
                loaded.hasOwnImpactClip = loaded.impactClip != null;
                if (loaded.impactClip != null) {
                    loaded.impactBounds = tryGetBounds(config.impactPamPath, config.impactClipName, debugLabel);
                }
            } catch (Exception e) {
                Gdx.app.error("ProjectileAnimator", "Could not load impact PAM for " + debugLabel + ": " + config.impactPamPath, e);
            }
        }

        return loaded;
    }

    /**
     * متد کمکی برای گرفتن امن کلیپ از PamPlayer.
     * اگر کلیپ در فایل PAM نباشد، به جای پرتاب Exception، مقدار null برمی‌گرداند.
     */
    private ClipRef tryGetClip(String pamPath, String clipName) {
        if (clipName == null) return null;
        try {
            return pamPlayer.getClip(pamPath, clipName);
        } catch (IllegalArgumentException e) {
            return null;
        }
    }

    // گرفتنِ امنِ اندازه‌ی واقعیِ بومِ یک کلیپ — دقیقاً همان تکنیکِ PlantAnimator.plantBounds؛ اگر
    // نامعتبر بود یا خواندنش شکست خورد، null برمی‌گردد تا در آن صورت فالبکِ mapServices.getEntityScale
    // برای همان پرتابه استفاده شود (به scaleXFor/scaleYFor نگاه کنید)
    private Rectangle tryGetBounds(String pamPath, String clipName, String debugLabel) {
        try {
            Rectangle bounds = pamPlayer.bounds(pamPath, clipName);
            if (bounds != null && bounds.width > 0 && bounds.height > 0) {
                return bounds;
            }
        } catch (Exception e) {
            Gdx.app.error("ProjectileAnimator", "Could not read bounds for " + debugLabel + ": " + pamPath, e);
        }
        return null;
    }

    // اسکیلِ دقیقِ رسمِ یک کلیپِ پرتابه — دقیقاً طبقِ همان روشی که PlantAnimator اسکیلِ گیاه را حساب
    // می‌کند: بر اساسِ اندازه‌ی واقعیِ بومِ همینِ کلیپ (نه فرمولِ ثابتِ tileWidth/MODEL_UNITS_PER_TILE
    // که چون بومِ هر PAمِ پرتابه با بقیه فرق دارد، اندازه‌ی درستی نمی‌داد)؛ اگر بوم در دسترس نبود،
    // فالبکِ قبلی (mapServices.getEntityScale) حفظ می‌شود
    private float scaleXFor(Rectangle bounds, float manualScale) {
        return UniversalPamScale.scaleX(pamPlayer, mapServices) * manualScale;
    }

    private float scaleYFor(Rectangle bounds, float manualScale) {
        return UniversalPamScale.scaleY(pamPlayer, mapServices) * manualScale;
    }

    private float drawScaleX(Rectangle bounds, float manualScale, boolean flipX) {
        float scaleX = scaleXFor(bounds, manualScale);
        return flipX ? -scaleX : scaleX;
    }

    // اسکیلِ دستیِ مخصوصِ هر نوع پرتابه‌ی گیاه — روی همان اسکیلِ UniversalPamScale ضرب می‌شود؛ فعلاً همه ۱ هستند.
    //to do: اگر پرتابه‌ای نسبت به بقیه‌ی پرتابه‌ها خیلی بزرگ/کوچک بود، برای همان یک مقدار غیر از ۱ اینجا برگردانید
    // (مثلاً: case MELON: return 1.3f;)
    private float manualScaleFor(PlantProjectileType type) {
        if (type == null) return 1f;
        switch (type) {
           case PlantProjectileType.CABBAGE:
                return 0.6f;
            case PlantProjectileType.BUTTER:
                return 0.5f;
            // Tebgh darkhast-e karbar: faghat projectile-e food-effect-e Bowling Bulb kami
            // bozorgtar az halat-e adi (BULB) rasm mishavad; adad ra dar surat-e niaz avaz konid
            case PlantProjectileType.BULB_FOOD_EFFECT:
                return 1.3f; //to do
           default:
                return 1f;
        }
    }

    // اسکیلِ دستیِ مخصوصِ هر نوع پرتابه‌ی زامبی — همان الگو
    private float manualScaleFor(ZombieProjectileType type) {
        if (type == null) return 1f;
        switch (type) {
            case ZombieProjectileType.ICE:
                return 0.55f;
            default:
                return 1f;
        }
    }

    /**
     * متد اصلی رسم که توسط GameView یا کنترلر رندر در هر فریم صدا زده می‌شود.
     */
    public void drawProjectile(Batch batch, Projectile projectile, float stateTime, float x, float y) {
        // پرتابه‌هایی که از بین رفته‌اند نباید رسم شوند
        if (projectile.isDestroyed()) return;

        boolean impacting = projectile.getProjectileState() == ProjectileState.IMPACT;

        // تفکیک پرتابه گیاه از زامبی — هر دو با همان منطقِ مشترکِ drawProjectileInternal رسم می‌شوند
        if (projectile instanceof PlantProjectile) {
            PlantProjectile plantProj = (PlantProjectile) projectile;
            LoadedProjectileVisual loaded = plantProjAnimations.get(plantProj.getType());
            drawProjectileInternal(batch, loaded, impacting, stateTime, x, y, manualScaleFor(plantProj.getType()), false);
        } else if (projectile instanceof ZombieProjectile) {
            ZombieProjectile zombieProj = (ZombieProjectile) projectile;
            LoadedProjectileVisual loaded = zombieProjAnimations.get(zombieProj.getType());
            boolean flipX = zombieProj.getType() == ZombieProjectileType.ICE;
            drawProjectileInternal(batch, loaded, impacting, stateTime, x, y, manualScaleFor(zombieProj.getType()), flipX);
        }
    }

    /**
     * رندر نهایی پرتابه (چه گیاه، چه زامبی) — هر دو نوع طبقِ یک منطقِ یکسان رسم می‌شوند:
     *  - حالتِ برخورد: اگر پمِ برخورد مخصوص دارد همان پخش می‌شود؛ در غیرِ این صورت idle
     *    به‌صورتِ چشمک‌زن (یکی‌درمیانِ فریم‌های واقعیِ نمایش) پخش می‌شود.
     *  - حالتِ عادی (پرواز): همیشه کلیپِ idleِ همان نوع پخش می‌شود.
     */
    private void drawProjectileInternal(Batch batch, LoadedProjectileVisual loaded, boolean impacting,
                                         float stateTime, float x, float y, float manualScale, boolean flipX) {
        if (loaded == null || (loaded.idleClip == null && loaded.impactClip == null)) {
            // فالبک دیداری: اگر PAM پرتابه به هر دلیلی (مسیر اشتباه/placeholder، نام کلیپ متفاوت،
            // یا نوعِ زامبی/گیاهِ بدونِ پیکربندی) لود نشد، یک گلوله‌ی سبز ساده رسم می‌شود تا پرتابه
            // هرگز نامرئی نماند
            drawFallbackProjectile(batch, x, y);
            return;
        }

        if (impacting) {
            if (loaded.hasOwnImpactClip) {
                // این پرتابه پمِ برخورد اختصاصیِ خودش را دارد
                pamPlayer.draw(batch, loaded.impactClip, stateTime, x, y,
                        drawScaleX(loaded.impactBounds, manualScale, flipX), scaleYFor(loaded.impactBounds, manualScale), true, null);
                return;
            }
            if (loaded.idleClip != null) {
                // پمِ برخورد ندارد → همان idle پخش می‌شود ولی چشمک‌زن: فقط یکی‌درمیانِ
                // فریم‌های وا����عیِ نمایش رسم می‌شود (در فریم‌های دیگر چیزی رسم نمی‌شود)
                if (Gdx.graphics.getFrameId() % BLINK_EVERY_N_FRAMES == 0) {
                    pamPlayer.draw(batch, loaded.idleClip, stateTime, x, y,
                            drawScaleX(loaded.idleBounds, manualScale, flipX), scaleYFor(loaded.idleBounds, manualScale), true, null);
                }
                return;
            }
            drawFallbackProjectile(batch, x, y);
            return;
        }

        // حالتِ عادی/پرواز
        if (loaded.idleClip != null) {
            pamPlayer.draw(batch, loaded.idleClip, stateTime, x, y,
                    drawScaleX(loaded.idleBounds, manualScale, flipX), scaleYFor(loaded.idleBounds, manualScale), true, null);
        } else {
            drawFallbackProjectile(batch, x, y);
        }
    }

    // بافت فالبک پرتابه (گلوله‌ی سبز) — فقط وقتی PAM پرتابه در دسترس نباشد ساخته و رسم می‌شود
    private Texture fallbackProjectileTexture = null;

    private void drawFallbackProjectile(Batch batch, float x, float y) {
        if (fallbackProjectileTexture == null) {
            int w = 32;
            int h = 20;
            Pixmap pixmap = new Pixmap(w, h, Pixmap.Format.RGBA8888);
            pixmap.setColor(0.35f, 0.9f, 0.35f, 1f);
            pixmap.fillCircle(w / 2, h / 2, h / 2 - 1);
            fallbackProjectileTexture = new Texture(pixmap);
            pixmap.dispose();
        }
        batch.draw(fallbackProjectileTexture, x - 16f, y - 10f, 32f, 20f);
    }

    /**
     * پیکربندیِ بصریِ هر نوع پرتابه‌ی گیاه.
     *
     * TODO: این بخش را برحسب فایل‌های PAM واقعیِ خودتان کامل کنید:
     *   - idlePamPath / idleClipName: فایل و نامِ کلیپِ حالتِ پرواز — نامِ کلیپ می‌تواند برای
     *     هر پرتابه فرق داشته باشد (به‌جای DEFAULT_CLIP_NAME مقدارِ دقیقِ خودش را بگذارید).
     *   - impactPamPath / impactClipName: فایل و نامِ کلیپِ حالتِ برخورد. اگر پرتابه‌ای پمِ
     *     برخورد ندارد، impactPamPath را null بگذارید — چشمک‌زنِ idle به‌جایش پخش می‌شود.
     */
    private ProjectileVisualConfig getVisualConfig(PlantProjectileType type) {
        if (type == null) {
            return new ProjectileVisualConfig(null, DEFAULT_CLIP_NAME, null, DEFAULT_CLIP_NAME);
        }

        switch (type) {
            // --- پرتابه‌های مستقیم (Straight) ---
            case PEA:
                // TODO: این مسیر placeholder/اشتباه است (مالِ MEGAGATLING بود) — با پمِ واقعیِ
                // نخود جایگزین کنید. فعلاً پمِ برخوردِ اختصاصی هم برایش تعریف نشده (چشمک‌زن می‌شود).
                return new ProjectileVisualConfig("768/INITIAL/EFFECTS/T_PEA_PROJECTILE/T_PEA_PROJECTILE.PAM",DEFAULT_CLIP_NAME,
                        "768/INITIAL/EFFECTS/T_SPLAT_PEA/T_SPLAT_PEA.PAM", DEFAULT_CLIP_NAME);
            case SNOW_PEA:
                return new ProjectileVisualConfig("768/INITIAL/EFFECTS/T_SNOW_PEA/T_SNOW_PEA.PAM",
                    DEFAULT_CLIP_NAME, "768/INITIAL/EFFECTS/T_SPLAT_SNOW_PEA/T_SPLAT_SNOW_PEA.PAM", DEFAULT_CLIP_NAME);
            case FIRE_PEA:
                return new ProjectileVisualConfig("768/INITIAL/EFFECTS/T_FIRE_PEA/T_FIRE_PEA.PAM",
                    "animation2", "768/INITIAL/EFFECTS/T_SPLAT_FIRE_PEA/T_SPLAT_FIRE_PEA.PAM", DEFAULT_CLIP_NAME);
            case POISON_PEA:
                return new ProjectileVisualConfig("768/INITIAL/EFFECTS/SHADOWPEASHOOTER_PROJECTILE/SHADOWPEASHOOTER_PROJECTILE.PAM", DEFAULT_CLIP_NAME,
                    "768/INITIAL/EFFECTS/SHADOWPEASHOOTER_PROJECTILE_HIT/SHADOWPEASHOOTER_PROJECTILE_HIT.PAM", DEFAULT_CLIP_NAME);
            case SPIKE:
                return new ProjectileVisualConfig("768/INITIAL/EFFECTS/T_CACTUS_PROJECTILE/T_CACTUS_PROJECTILE.PAM", "idle",
                "768/INITIAL/EFFECTS/CACTUS_PROJECTILE_HIT/CACTUS_PROJECTILE_HIT.PAM", DEFAULT_CLIP_NAME);
            case SPORE:
                return new ProjectileVisualConfig("768/INITIAL/EFFECTS/T_PUFFSHROOM_PROJECTILE/T_PUFFSHROOM_PROJECTILE.PAM", DEFAULT_CLIP_NAME,
                    "768/INITIAL/EFFECTS/T_PUFFSHROOM_HIT/T_PUFFSHROOM_HIT.PAM", DEFAULT_CLIP_NAME);
            case FUME:
                return new ProjectileVisualConfig("768/INITIAL/EFFECTS/FUMESHROOM_BUBBLES/FUMESHROOM_BUBBLES.PAM", "special",
                    "768/INITIAL/EFFECTS/FUMESHROOM_BUBBLES_HIT/FUMESHROOM_BUBBLES_HIT.PAM", DEFAULT_CLIP_NAME);//not sure
            case PLASMA:
                return new ProjectileVisualConfig("768/FULL/EFFECTS/CITRON_CITRUS_ORB/CITRON_CITRUS_ORB.PAM", "Citron_Citrus_Orb",
                    "768/FULL/EFFECTS/CITRON_CITRUS_ORB_HIT/CITRON_CITRUS_ORB_HIT.PAM", DEFAULT_CLIP_NAME);// نمیدونم اینجا چه خبره
            case BULB:
                // Cyan -- noe-e asli/pishfarz-e Bowling Bulb (har 2 sanie)
                return new ProjectileVisualConfig("768/FULL/EFFECTS/BOWLINGBULB_PROJECTILE1/BOWLINGBULB_PROJECTILE1.PAM", DEFAULT_CLIP_NAME,
                    null, DEFAULT_CLIP_NAME);
            case BULB_FOOD_EFFECT:
                // Tebgh darkhast-e karbar: daghighan hamun PAM-e BULB, faghat ba scale-e
                // dasti-e bozorgtar dar manualScaleFor rasm mishavad (chun faghat baraye
                // food-effect-e Gatling-e in giah estefade mishavad)
                return new ProjectileVisualConfig("768/FULL/EFFECTS/BOWLINGBULB_PROJECTILE1/BOWLINGBULB_PROJECTILE1.PAM", DEFAULT_CLIP_NAME,
                    null, DEFAULT_CLIP_NAME);
            case BULB_BLUE:
                // Tebgh md: noe-e Blue-e Bowling Bulb (har 5 sanie) -- //to do: masir-e PAM va
                // nam-e clip-e partab/barkhord-e vagheiesh ra inja bezarid; fe'lan fallback-e
                // sade (hamun projectile-e Cyan) rasm mishavad
                return new ProjectileVisualConfig("768/FULL/EFFECTS/BOWLINGBULB_PROJECTILE2/BOWLINGBULB_PROJECTILE2.PAM", DEFAULT_CLIP_NAME,
                    null, DEFAULT_CLIP_NAME); //to do
            case BULB_ORANGE:
                // Tebgh md: noe-e Orange-e Bowling Bulb (har 10 sanie) -- //to do: masir-e PAM va
                // nam-e clip-e partab/barkhord-e vagheiesh ra inja bezarid; fe'lan fallback-e
                // sade (hamun projectile-e Cyan) rasm mishavad
                return new ProjectileVisualConfig("768/FULL/EFFECTS/BOWLINGBULB_PROJECTILE3/BOWLINGBULB_PROJECTILE3.PAM", DEFAULT_CLIP_NAME,
                    null, DEFAULT_CLIP_NAME); //to do
            case SPLIT_PEA:
                return new ProjectileVisualConfig("768/INITIAL/EFFECTS/T_PEA_PROJECTILE/T_PEA_PROJECTILE.PAM",DEFAULT_CLIP_NAME,
                "768/INITIAL/EFFECTS/T_SPLAT_PEA/T_SPLAT_PEA.PAM", DEFAULT_CLIP_NAME);
            case THREE_PEA:
                // Threepeater har se shakhe (soteon/radif) hamin YEK noe-ye piaz-e yeksan ro
                // partab mikone (bar khalaf-e Bowling Bulb)
                return new ProjectileVisualConfig("768/INITIAL/EFFECTS/T_PEA_PROJECTILE/T_PEA_PROJECTILE.PAM",DEFAULT_CLIP_NAME,
                    "768/INITIAL/EFFECTS/T_SPLAT_PEA/T_SPLAT_PEA.PAM", DEFAULT_CLIP_NAME);
            case STAR:
                return new ProjectileVisualConfig("768/INITIAL/EFFECTS/T_STARFRUIT_PROJECTILE/T_STARFRUIT_PROJECTILE.PAM", DEFAULT_CLIP_NAME,
                    "768/INITIAL/EFFECTS/T_STARFRUIT_PROJECTILE_HIT/T_STARFRUIT_PROJECTILE_HIT.PAM", DEFAULT_CLIP_NAME);
            case DIAGONAL_PEA:
                return new ProjectileVisualConfig("768/FULL/EFFECTS/ROTORUTABAGA_PROJECTILE2/ROTORUTABAGA_PROJECTILE2.PAM", DEFAULT_CLIP_NAME,
                    "768/FULL/EFFECTS/T_ROTORUTABAGA_PROJECTILE_HIT/T_ROTORUTABAGA_PROJECTILE_HIT.PAM", DEFAULT_CLIP_NAME);
            case GRAPE:
                // TODO: مسیر PAM و نام کلیپ پرتابهٔ Grapeshot را اینجا وارد کنید
                return new ProjectileVisualConfig("768/INITIAL/EFFECTS/GRAPESHOT_PROJECTILE/GRAPESHOT_PROJECTILE.PAM", "animation_forward",
                    "768/INITIAL/EFFECTS/GRAPESHOT_HIT/GRAPESHOT_HIT.PAM", DEFAULT_CLIP_NAME);

            // --- پرتابه‌های منحنی (Lobbed) ---
            case CABBAGE:
                return new ProjectileVisualConfig("768/INITIAL/EFFECTS/T_CABBAGEPULT_PROJECTILE/T_CABBAGEPULT_PROJECTILE.PAM", DEFAULT_CLIP_NAME,
                    "768/INITIAL/EFFECTS/SPLAT_CABBAGEPULT/SPLAT_CABBAGEPULT.PAM", DEFAULT_CLIP_NAME);
            case KERNEL:
                return new ProjectileVisualConfig("768/INITIAL/EFFECTS/T_KERNALPULT_PROJECTILE/T_KERNALPULT_PROJECTILE.PAM", DEFAULT_CLIP_NAME,
                    "768/INITIAL/EFFECTS/SPLAT_KERNALPULT_BUTTER/SPLAT_KERNALPULT_BUTTER.PAM", DEFAULT_CLIP_NAME);
            case BUTTER:
                return new ProjectileVisualConfig("768/INITIAL/EFFECTS/BUTTERCUP_BUTTER/BUTTERCUP_BUTTER.PAM", "animation2", "768/INITIAL/EFFECTS/BUTTERCUP_BUTTER/BUTTERCUP_BUTTER.PAM", "animation3");
            case MELON:
                return new ProjectileVisualConfig("768/INITIAL/EFFECTS/T_MELON_PROJECTILE/T_MELON_PROJECTILE.PAM", DEFAULT_CLIP_NAME,
                    "768/INITIAL/EFFECTS/T_SPLAT_MELONPULT/T_SPLAT_MELONPULT.PAM", DEFAULT_CLIP_NAME);
            case WINTER_MELON:
                return new ProjectileVisualConfig("768/FULL/EFFECTS/T_WINTERMELON_PROJECTILE/T_WINTERMELON_PROJECTILE.PAM", DEFAULT_CLIP_NAME,
                    "768/FULL/EFFECTS/T_SPLAT_WINTERMELON/T_SPLAT_WINTERMELON.PAM", DEFAULT_CLIP_NAME);
            case PEPPER:
                return new ProjectileVisualConfig("768/FULL/EFFECTS/T_PEPPERPULT_PROJECTILE/T_PEPPERPULT_PROJECTILE.PAM", DEFAULT_CLIP_NAME,
                    "768/FULL/EFFECTS/T_PEPPERPULT_PROJECTILE_SPLAT/T_PEPPERPULT_PROJECTILE_SPLAT.PAM", DEFAULT_CLIP_NAME);
            case MAGIC:
                return new ProjectileVisualConfig(null, DEFAULT_CLIP_NAME, null, DEFAULT_CLIP_NAME);//LEFT
            case LIGHTNING:
                return new ProjectileVisualConfig("768/INITIAL/EFFECTS/ELECTRIC_PEASHOOTER_ELECTROBALL_EFFECTS/ELECTRIC_PEASHOOTER_ELECTROBALL_EFFECTS.PAM", DEFAULT_CLIP_NAME,
                    null, DEFAULT_CLIP_NAME);
            case HOMING_SPIKE:
                return new ProjectileVisualConfig("768/INITIAL/EFFECTS/T_HOMING_THISTLE_PROJECTILE/T_HOMING_THISTLE_PROJECTILE.PAM", DEFAULT_CLIP_NAME,
                    "768/INITIAL/EFFECTS/T_HOMING_THISTLE_PROJECTILE_HIT/T_HOMING_THISTLE_PROJECTILE_HIT.PAM", DEFAULT_CLIP_NAME);//come

            default:
                return new ProjectileVisualConfig(null, DEFAULT_CLIP_NAME, null, DEFAULT_CLIP_NAME);
        }
    }

    /**
     * پیکربندیِ بصریِ هر نوع پرتابه‌ی زامبی (ICE برای Hunter، OCTOPUS برای Wizard) — دقیقاً به همان
     * روشِ پرتابه‌های گیاه (getVisualConfig بالا) کار می‌کند.
     *
     * TODO: این بخش را برحسب فایل‌های PAM واقعیِ خودتان کامل کنید (آدرسِ PAM و نامِ کلیپِ idle/impact
     * برای هرکدام از ICE و OCTOPUS).
     */
    private ProjectileVisualConfig getVisualConfigForZombieProjectile(ZombieProjectileType type) {
        if (type == null) {
            return new ProjectileVisualConfig(null, DEFAULT_CLIP_NAME, null, DEFAULT_CLIP_NAME);
        }

        switch (type) {
            case ICE:
                // TODO: پرتابه‌ی یخیِ زامبی Hunter — آدرسِ PAM و نامِ کلیپِ idle/impact واقعی را اینجا بگذارید
                return new ProjectileVisualConfig("768/INITIAL/EFFECTS/T_SNOW_PEA/T_SNOW_PEA.PAM", "animation",
                    "768/FULL/EFFECTS/ZOMBIE_HUNTER_SNOWBALL_SPLAT/ZOMBIE_HUNTER_SNOWBALL_SPLAT.PAM", "animation");
            case OCTOPUS:
                // TODO: پرتابه‌ی اختاپوسیِ زامبی Wizard — آدرسِ PAM و نامِ کلیپِ idle/impact واقعی را اینجا بگذارید
                return new ProjectileVisualConfig("768/FULL/EFFECTS/ZOMBIE_OCTOPUS_PROJECTILE/ZOMBIE_OCTOPUS_PROJECTILE.PAM", "animation",
                    "768/FULL/EFFECTS/ZOMBIE_OCTOPUS_PROJECTILE/ZOMBIE_OCTOPUS_PROJECTILE.PAM", "animation2");
            default:
                return new ProjectileVisualConfig(null, DEFAULT_CLIP_NAME, null, DEFAULT_CLIP_NAME);
        }
    }
}
