package com.workshop.views.animators;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Pixmap;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.Batch;
import com.workshop.models.gameModels.entities.projectile.PlantProjectile;
import com.workshop.models.gameModels.entities.projectile.Projectile;
import com.workshop.models.gameModels.entities.projectile.ZombieProjectile;
import com.workshop.models.gameModels.enums.PlantProjectileType;
import com.workshop.models.gameModels.enums.ProjectileState;
import pvz.libpvz.pam.ClipRef;
import pvz.libpvz.pam.PamPlayer;

import java.util.HashMap;
import java.util.Map;

/**
 * کلاس مسئول رندر کردن تمام پرتابه‌های بازی (مثل نخود، کلم، هندوانه و پرتابه‌های زامبی‌ها).
 * این کلاس انیمیشن‌های حرکت در هوا و برخورد (اسپلش) را مدیریت می‌کند.
 */
public class ProjectileAnimator {

    // نام کلیپ‌های استاندارد در فایل‌های PAM پرتابه‌ها
    // TODO: اگر طراح فایل PAM، نام کلیپ پرواز را چیزی جز "idle" گذاشته (مثلاً "fly" یا "move")،
    // باید این مقدار را متناسب با فایل‌های خودتان تغییر دهید.
    private static final String CLIP_FLY = "idle";

    // انیمیشنی که لحظه برخورد پرتابه به زامبی پخش می‌شود (مثل متلاشی شدن هندوانه)
    private static final String CLIP_IMPACT = "impact";

    // کش کردن انیمیشن‌های گیاهان برای جلوگیری از افت فریم در حین بازی
    private final Map<PlantProjectileType, Map<String, ClipRef>> plantProjAnimations = new HashMap<>();

    // TODO (معماری مدل): در حال حاضر کلاس ZombieProjectile هیچ متغیری مثل ZombieProjectileType ندارد.
    // کد نمی‌داند پرتابه زامبی از نوع توپ بسکتبال است یا استخوان!
    // پس از اینکه یک Enum برای پرتابه‌های زامبی ساختید، یک Map مشابهِ خط بالا برای آن‌ها در اینجا تعریف کنید.

    private final PamPlayer pamPlayer;

    public ProjectileAnimator(PamPlayer pamPlayer) {
        this.pamPlayer = pamPlayer;
        loadAllAnimations();
    }

    /**
     * بارگذاری تمام فایل‌های انیمیشن پرتابه‌ها در ابتدای بازی.
     */
    private void loadAllAnimations() {
        for (PlantProjectileType type : PlantProjectileType.values()) {
            Map<String, ClipRef> clips = new HashMap<>();

            // گرفتن مسیر فایل بر اساس نوع پرتابه
            String pamPath = getPamPathForPlantProjectile(type);

            if (pamPath != null) {
                try {
                    // لود کردن همگام (Sync). استفاده از try/catch ضروری است تا اگر
                    // فایلی در مسیر وجود نداشت، کل بازی کرش نکند و فقط همان پرتابه رد شود.
                    pamPlayer.loadSync(pamPath);
                } catch (Exception e) {
                    Gdx.app.error("ProjectileAnimator", "Could not load PAM for " + type + ": " + pamPath, e);
                    continue;
                }

                // گرفتن کلیپ پرواز — نام کلیپ در PAM ممکن است «idle» نباشد؛ چند نام رایج امتحان می‌شود
                ClipRef flyClip = tryGetClipAny(pamPath, CLIP_FLY, "fly", "move", "flight", "main", "animation");
                if (flyClip != null) clips.put(CLIP_FLY, flyClip);

                // گرفتن کلیپ برخورد
                ClipRef impactClip = tryGetClipAny(pamPath, CLIP_IMPACT, "hit", "explode", "splash", "pop");
                if (impactClip != null) clips.put(CLIP_IMPACT, impactClip);

                plantProjAnimations.put(type, clips);
            }
        }
    }

    /**
     * متد کمکی برای گرفتن امن کلیپ از PamPlayer.
     * اگر کلیپ در فایل PAM نباشد، به جای پرتاب Exception، مقدار null برمی‌گرداند.
     */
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

    /**
     * متد اصلی رسم که توسط GameView یا کنترلر رندر در هر فریم صدا زده می‌شود.
     */
    public void drawProjectile(Batch batch, Projectile projectile, float stateTime, float x, float y) {
        // پرتابه‌هایی که از بین رفته‌اند نباید رسم شوند[cite: 7]
        if (projectile.isDestroyed()) return;

        // تشخیص اینکه پرتابه در هواست یا در حال برخورد[cite: 7]
        String state = resolveState(projectile);

        // تفکیک پرتابه گیاه از زامبی
        if (projectile instanceof PlantProjectile) {
            PlantProjectile plantProj = (PlantProjectile) projectile;
            drawPlantProjectileInternal(batch, plantProj.getType(), state, stateTime, x, y);
        }
        else if (projectile instanceof ZombieProjectile) {
            // TODO: پس از اضافه کردن ZombieProjectileType به کلاس مدل[cite: 8]،
            // متدی مشابه drawPlantProjectileInternal برای رسم پرتابه زامبی‌ها اینجا بنویسید.
            // ZombieProjectile zombieProj = (ZombieProjectile) projectile;
            // drawZombieProjectileInternal(batch, zombieProj.getType(), state, stateTime, x, y);
        }
    }

    /**
     * نگاشت وضعیت منطقی پرتابه به نام کلیپ انیمیشن.
     * اگر وضعیت پرتابه IMPACT باشد (یعنی در حال پخش انیمیشن 0.2 ثانیه‌ای برخورد است)[cite: 7]،
     * کلیپ impact را برمی‌گرداند، در غیر این صورت کلیپ پرواز.
     */
    private String resolveState(Projectile projectile) {
        if (projectile.getProjectileState() == ProjectileState.IMPACT) {
            return CLIP_IMPACT;
        }
        return CLIP_FLY;
    }

    /**
     * رندر نهایی پرتابه گیاه.
     */
    private void drawPlantProjectileInternal(Batch batch, PlantProjectileType type, String state, float stateTime, float x, float y) {
        Map<String, ClipRef> clips = plantProjAnimations.get(type);

        // جستجوی کلیپ وضعیت فعلی؛ اگر پیدا نشد، کلیپ پرواز را به عنوان پیش‌فرض قرار می‌دهد
        ClipRef clip = (clips != null) ? clips.getOrDefault(state, clips.get(CLIP_FLY)) : null;

        if (clip == null) {
            // فالبک دیداری: اگر PAM پرتابه به هر دلیلی (مسیر اشتباه/placeholder، نام کلیپ متفاوت)
            // لود نشد، یک گلوله‌ی سبز ساده رسم می‌شود تا پرتابه هرگز نامرئی نماند — این‌طوری فوراً
            // مشخص است که مشکل از منطق شلیک نیست، بلکه از مسیر/کلیپ فایل PAM است
            drawFallbackProjectile(batch, x, y);
            return;
        }

        // رسم پرتابه. پارامتر آخر (VisibilityMap) برای پرتابه‌ها نال است چون معمولاً تغییر زره یا قطعه ندارند.
        pamPlayer.draw(batch, clip, stateTime, x, y, true, null);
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
     * مسیر فایل‌های PAM پرتابه‌های مختلف.
     *
     * TODO: این بخش ناقص گذاشته شده است زیرا نام فایل‌ها و فولدرهای PAM
     * کاملاً به پوشه assets پروژه شما و فایل اکسلی که در اختیار دارید بستگی دارد.
     * شما باید مسیر دقیق هر فایل PAM را پیدا کرده و در قالب String در اینجا قرار دهید.
     * اگر انیمیشن پرتابه‌ای را ندارید، مقدار null برگردانید.
     */
    private String getPamPathForPlantProjectile(PlantProjectileType type) {
        if (type == null) return null;

        switch (type) {
            // --- پرتابه‌های مستقیم (Straight) ---
            case PEA:
                return "768/INITIAL/EFFECTS/MEGAGATLING_PROJECTILE/MEGAGATLING_PROJECTILE.PAM";// fals path.
            case SNOW_PEA:
                return null;
            case FIRE_PEA:
                return null;
            case POISON_PEA:
                return null;
            case SPIKE:
                return null;
            case SPORE:
                return null;
            case FUME:
                return null;
            case PLASMA:
                return null;
            case BULB:
                return null;
            case SPLIT_PEA:
                return null;
            case THREE_PEA:
                return null;
            case STAR:
                return null;
            case DIAGONAL_PEA:
                return null;

            // --- پرتابه‌های منحنی (Lobbed) ---
            case CABBAGE:
                return null;
            case KERNEL:
                return null;
            case BUTTER:
                return null;
            case MELON:
                return null;
            case WINTER_MELON:
                return null;
            case PEPPER:
                return null;
            case MAGIC:
                return null;
            case LIGHTNING:
                return null;
            case HOMING_SPIKE:
                return null;

            default:
                return null;
        }
    }
}
