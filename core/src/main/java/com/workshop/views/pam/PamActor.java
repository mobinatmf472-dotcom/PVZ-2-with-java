package com.workshop.views.pam;

import com.badlogic.gdx.graphics.g2d.Batch;
import com.badlogic.gdx.math.Matrix4;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.scenes.scene2d.Actor;
import pvz.libpvz.pam.ClipRef;

/**
 * ‫Actor سفارشی برای Scene2D که یک انیمیشن PAM واقعی بازی را درونِ محدوده‌ی خودش پخش می‌کند.‬
 *
 * ‫مهم: getClip در libPVZ تا قبل از لود شدنِ فایل null برمی‌گرداند؛ پس نباید بارِ اول‬
 * ‫خود را برای همیشه خاموش کنیم — چند فریم دوباره تلاش می‌کنیم و فقط اگر واقعا هیچ‬
 * ‫کلیپی نبود تسلیم می‌شویم (و چون PamOrImage یک PNG زیرِ انیمیشن گذاشته، باز هم چیزی دیده می‌شود).‬
 */
public class PamActor extends Actor {

    /** ‫حداکثر تلاش برای گرفتنِ کلیپ (حدود دو ثانیه در ۶۰fps) تا لودِ async تمام شود.‬ */
    private static final int MAX_RESOLVE_TRIES = 120;

    private final String pamPath;
    private final String clipName;
    private final boolean loop;

    private ClipRef clip;
    private Rectangle bounds;
    private float stateTime = 0f;
    private float verticalAnchorFix = 0f;
    private int resolveTries = 0;
    /** ‫حالتِ ثابت: زمان جلو نمی‌رود و فقط فریمِ اول رسم می‌شود (مانندِ سطحِ زیرِ گره‌ها).‬ */
    private boolean frozen = false;
    /** ‫دیگر تلاش نمی‌کنیم (فایل خراب است یا هیچ کلیپی ندارد).‬ */
    private boolean clipUnavailable = false;

    public PamActor(String pamPath, String clipName) {
        this(pamPath, clipName, true);
    }

    public PamActor(String pamPath, String clipName, boolean loop) {
        this.pamPath = pamPath;
        this.clipName = clipName;
        this.loop = loop;
    }

    /**
     * ‫آیا این اکتور واقعا دارد رسم می‌کند؟ PamOrImage از این استفاده می‌کند تا وقتی‬
     * ‫انیمیشن پخش می‌شود تصویرِ ثابتِ پشتِ آن را پنهان کند (تا دو تصویرِ متفاوت روی هم نیفتند).‬
     */
    public boolean isPlaying() {
        return clip != null && !clipUnavailable;
    }

    /**
     * ‫پخش نشود؛ فقط همان فریمِ اولِ PAM به عنوان یک تصویرِ ثابت رسم شود.‬
     * ‫برای سطح/سکویِ زیرِ گره‌ها لازم است تا تکان نخورد.‬
     */
    public PamActor setStatic(boolean value) {
        this.frozen = value;
        return this;
    }

    /** ‫تنطیمِ دستیِ جای‌گیریِ عمودی.‬ */
    public PamActor setVerticalAnchorFix(float pixels) {
        this.verticalAnchorFix = pixels;
        return this;
    }

    @Override
    public void act(float delta) {
        super.act(delta);
        if (!PamAssets.isEnabled()) return;

        if (clip == null && !clipUnavailable) {
            resolveTries++;
            String resolved = PamAssets.resolveClipName(pamPath, clipName);
            if (resolved == null) {
                // ‫مسیر/فایل واقعا خراب است.‬
                clipUnavailable = true;
                return;
            }
            try {
                ClipRef candidate = PamAssets.player().getClip(pamPath, resolved);
                if (candidate != null) {
                    clip = candidate;
                    bounds = PamAssets.player().bounds(pamPath, resolved);
                } else if (resolveTries >= MAX_RESOLVE_TRIES) {
                    System.err.println("PamActor: giving up on " + pamPath + " ('" + resolved
                            + "') after " + resolveTries + " tries.");
                    clipUnavailable = true;
                    return;
                } else {
                    // ‫هنوز لود نشده؛ فریمِ بعد دوباره تلاش می‌کنیم.‬
                    return;
                }
            } catch (Exception e) {
                if (resolveTries >= MAX_RESOLVE_TRIES) {
                    System.err.println("PamActor: could not load " + pamPath + " ('" + resolved + "'): " + e);
                    clipUnavailable = true;
                }
                return;
            }
        }
        if (!frozen) stateTime += delta;
    }

    @Override
    public void draw(Batch batch, float parentAlpha) {
        if (!PamAssets.isEnabled() || clip == null || clipUnavailable) return;

        float cellW = getWidth();
        float cellH = getHeight();

        // ‫مقیاس طوری حساب می‌شود که کلِ انیمیشن (bounds واقعی‌اش) داخلِ محدوده جا شود.‬
        float scale = 1f;
        if (bounds != null && bounds.width > 0 && bounds.height > 0) {
            float margin = 0.85f;
            scale = Math.min(cellW * margin / bounds.width, cellH * margin / bounds.height);
        }

        Matrix4 oldTransform = batch.getTransformMatrix().cpy();
        Matrix4 newTransform = oldTransform.cpy();
        newTransform.translate(getX() + cellW / 2f, getY() + cellH / 2f + verticalAnchorFix, 0);
        newTransform.scale(scale, scale, 1f);
        batch.setTransformMatrix(newTransform);

        PamAssets.player().draw(batch, clip, stateTime, 0, 0, loop);

        batch.setTransformMatrix(oldTransform);
    }
}
