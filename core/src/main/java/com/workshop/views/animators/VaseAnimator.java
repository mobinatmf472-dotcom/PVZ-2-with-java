package com.workshop.views.animators;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.Pixmap;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.Batch;
import com.workshop.models.Vase;
import com.workshop.services.HandleMapServices;
import com.workshop.views.pam.VaseAssets;
import pvz.libpvz.pam.ClipRef;
import pvz.libpvz.pam.PamPlayer;

import java.util.EnumMap;
import java.util.HashMap;
import java.util.Map;

/**
 * ‫رندر کوزه‌های مینی‌گیم Vase Breaker.
 *
 * ‫باگی که کاربر دید («کوزه نمایش داده نمی‌شود»): هیچ‌جای GameView کوزه‌ها رسم نمی‌شدند —
 * ‫نه انیمیتوری برای کوزه وجود داشت و نه tile.getVase() در پاسِ رسمِ موانع خوانده می‌شد.
 * ‫یعنی VaseBreaker.setUpSurrounding کوزه‌ها را درست روی تایل‌ها می‌گذاشت (منطق سالم بود) ولی
 * ‫هرگز چیزی روی صفحه کشیده نمی‌شد. این کلاس همان حلقه‌ی گم‌شده است.
 *
 * ‫هر نوع کوزه یک فایل PAM جداگانه دارد (VaseAssets.pathFor):
 * ‫  NORMAL           -> 768/FULL/VASEBREAKER/VASE_BROWN/VASE_BROWN.PAM
 * ‫  PLANT_VASE       -> 768/FULL/VASEBREAKER/VASE_GREEN/VASE_GREEN.PAM
 * ‫  GARGANTUAR_VASE  -> 768/FULL/VASEBREAKER/VASE_GARGANTUAR/VASE_GARGANTUAR.PAM
 *
 * ‫نام کلیپ داخل این PAMها همیشه «idle» نیست؛ مثل ObstacleAnimator چند نام رایج امتحان می‌شود
 * ‫و اگر هیچ‌کدام نبود، یک کوزه‌ی ساده‌ی رنگی (فالبک دیداری) رسم می‌شود تا کوزه‌ها دستِ‌کم دیده
 * ‫و قابل‌شکستن باشند.‬
 */
public class VaseAnimator {

    private static final String CLIP_IDLE = "idle";

    // نام‌های کاندیدِ کلیپِ بی‌حرکتِ کوزه، به‌ترتیب اولویت
    private static final String[] IDLE_CLIP_CANDIDATES = {
            "idle", "animation", "main", "vase", "intact", "unbroken",
    };

    private final Map<Vase.Type, ClipRef> vaseClips = new EnumMap<>(Vase.Type.class);

    private final PamPlayer pamPlayer;
    private final HandleMapServices mapServices;

    // فالبک‌های دیداری فقط وقتی ساخته می‌شوند که PAM کوزه پیدا/لود نشود
    private final Map<Vase.Type, Texture> fallbackTextures = new EnumMap<>(Vase.Type.class);

    public VaseAnimator(PamPlayer pamPlayer, HandleMapServices mapServices) {
        this.pamPlayer = pamPlayer;
        this.mapServices = mapServices;
        loadAllAnimations();
    }

    private void loadAllAnimations() {
        for (Vase.Type type : Vase.Type.values()) {
            String pamPath = VaseAssets.pathFor(type);
            if (pamPath == null) continue;

            // مثل ObstacleAnimator: خطای loadSync را نمی‌خوریم و return نمی‌کنیم، چون اگر همین
            // PAM قبلاً (برای نوع دیگری) لود شده باشد، loadSync دوم ممکن است خطا بدهد ولی
            // کلیپ‌هایش در دسترس‌اند
            boolean loadFailed = false;
            try {
                pamPlayer.loadSync(pamPath);
            } catch (Exception e) {
                loadFailed = true;
            }

            ClipRef clip = tryGetClipAny(pamPath, IDLE_CLIP_CANDIDATES);
            if (clip != null) {
                vaseClips.put(type, clip);
            } else if (loadFailed) {
                Gdx.app.error("VaseAnimator", "Could not load PAM for vase " + type + ": " + pamPath
                        + " — فایل در این مسیر پیدا نشد");
            } else {
                Gdx.app.error("VaseAnimator", "PAM loaded but no clip matched for vase " + type + ": " + pamPath
                        + " — نام کلیپ داخل PAM با کاندیدها نمی‌خواند");
            }
        }
    }

    private ClipRef tryGetClipAny(String pamPath, String... clipNames) {
        for (String name : clipNames) {
            try {
                ClipRef clip = pamPlayer.getClip(pamPath, name);
                if (clip != null) return clip;
            } catch (Exception e) {
                // این PAM چنین کلیپی ندارد — کاندید بعدی
            }
        }
        return null;
    }

    /**
     * ‫رسم یک کوزه روی مرکز تایل. اگر کوزه شکسته باشد چیزی رسم نمی‌شود (خودِ مدل هم آن را از
     * ‫تایل برمی‌دارد، این فقط محافظِ اضافه است).‬
     */
    public void drawVase(Batch batch, Vase vase, float stateTime, float x, float y) {
        if (vase == null || vase.isBroken()) return;

        Vase.Type type = vase.getType();
        ClipRef clip = type != null ? vaseClips.get(type) : null;

        // فالبک کلیپ: اگر PAM این نوع لود نشده، از هر PAM کوزه‌ی لودشده‌ی دیگری استفاده می‌شود
        // تا کوزه در هر حالت روی صفحه دیده شود
        if (clip == null) {
            for (ClipRef other : vaseClips.values()) {
                if (other != null) {
                    clip = other;
                    break;
                }
            }
        }

        if (clip == null) {
            drawFallback(batch, type, x, y);
            return;
        }

        pamPlayer.draw(batch, clip, stateTime, x, y,
                mapServices.getEntityScaleX(), mapServices.getEntityScaleY(), true, null);
    }

    // کوزه‌ی ساده‌ی رنگی: قهوه‌ای = معمولی، سبز = کوزه‌ی گیاه، بنفش = کوزه‌ی غول
    private void drawFallback(Batch batch, Vase.Type type, float x, float y) {
        Texture texture = fallbackTexture(type);
        float w = mapServices.getTileWidth() * 0.62f;
        float h = mapServices.getTileHeight() * 0.72f;
        Color old = new Color(batch.getColor());
        batch.setColor(Color.WHITE);
        batch.draw(texture, x - w / 2f, y - h / 2f, w, h);
        batch.setColor(old);
    }

    private Texture fallbackTexture(Vase.Type type) {
        Vase.Type key = type != null ? type : Vase.Type.NORMAL;
        Texture cached = fallbackTextures.get(key);
        if (cached != null) return cached;

        int w = 56;
        int h = 72;
        Pixmap pixmap = new Pixmap(w, h, Pixmap.Format.RGBA8888);

        switch (key) {
            case PLANT_VASE -> pixmap.setColor(0.30f, 0.62f, 0.25f, 1f);
            case GARGANTUAR_VASE -> pixmap.setColor(0.45f, 0.25f, 0.55f, 1f);
            default -> pixmap.setColor(0.55f, 0.36f, 0.20f, 1f);
        }

        pixmap.fillCircle(w / 2, h / 2 + 10, w / 2 - 4);       // بدنه‌ی گردِ کوزه
        pixmap.fillRectangle(w / 2 - 12, 6, 24, 18);            // گردنِ کوزه
        pixmap.setColor(0f, 0f, 0f, 0.35f);
        pixmap.drawRectangle(w / 2 - 12, 6, 24, 18);            // خطِ لبه‌ی دهانه

        Texture texture = new Texture(pixmap);
        pixmap.dispose();
        fallbackTextures.put(key, texture);
        return texture;
    }

    public void dispose() {
        for (Texture texture : fallbackTextures.values()) {
            if (texture != null) texture.dispose();
        }
        fallbackTextures.clear();
        vaseClips.clear();
    }
}
