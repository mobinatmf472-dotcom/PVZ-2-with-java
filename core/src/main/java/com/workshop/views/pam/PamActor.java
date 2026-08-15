package com.workshop.views.pam;

import com.badlogic.gdx.graphics.g2d.Batch;
import com.badlogic.gdx.math.Matrix4;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.scenes.scene2d.Actor;
import pvz.libpvz.pam.ClipRef;

/**
 * ‫Actor سفارشی برای Scene2D که یک انیمیشن PAM واقعی بازی (گیاه/زامبی) رو داخل هر سلول جدول‬
 * ‫(مثلاً کارت‌های کالکشن) پخش می‌کنه. اگه asset ها فعال نباشن (PamAssets.isEnabled()==false) یا‬
 * ‫کلیپ هنوز لود نشده باشه، چیزی رسم نمی‌کنه (view بیرونی باید یه fallback ساده هم داشته باشه).‬
 *
 * ‫نکته: چون امکان اجرای واقعی libGDX رو تو محیط توسعه ندارم، مقیاس/جای‌گیری اینجا بر پایه‌ی‬
 * ‫bounds() واقعی کلیپه ولی ممکنه لازم باشه بعد از دیدن نتیجه‌ی واقعی، آفست عمودی رو کمی تنظیم کنی‬
 * ‫(متد setVerticalAnchorFix زیر دقیقا برای همین گذاشته شده).‬
 */
public class PamActor extends Actor {

    private final String pamPath;
    private final String clipName;
    private final boolean loop;

    private ClipRef clip;
    private Rectangle bounds;
    private float stateTime = 0f;
    private float verticalAnchorFix = 0f;

    public PamActor(String pamPath, String clipName) {
        this(pamPath, clipName, true);
    }

    public PamActor(String pamPath, String clipName, boolean loop) {
        this.pamPath = pamPath;
        this.clipName = clipName;
        this.loop = loop;
    }

    /** برای تنظیم دستی جای‌گیری عمودی اگه بعد از دیدن نتیجه، شخصیت کمی بالا/پایین‌تر از مرکز بود. */
    public PamActor setVerticalAnchorFix(float pixels) {
        this.verticalAnchorFix = pixels;
        return this;
    }

    @Override
    public void act(float delta) {
        super.act(delta);
        if (!PamAssets.isEnabled()) return;

        if (clip == null) {
            clip = PamAssets.player().getClip(pamPath, clipName);
            if (clip != null) {
                bounds = PamAssets.player().bounds(pamPath, clipName);
            }
        }
        stateTime += delta;
    }

    @Override
    public void draw(Batch batch, float parentAlpha) {
        if (!PamAssets.isEnabled() || clip == null) return;

        float cellW = getWidth();
        float cellH = getHeight();

        // مقیاس رو طوری حساب می‌کنیم که کل انیمیشن (bounds واقعی‌اش) داخل سلول جا بشه، با کمی حاشیه.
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
