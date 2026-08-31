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

    /** ‫حداکثر تلاش برای گرفتنِ کلیپ (حدود دو ثانیه در ۶۰fps) تا لودِ async تمام شود.‬ */
    private static final int MAX_RESOLVE_TRIES = 120;

    /** ‫زنجیره‌ی مسیرهای کاندید (اصلی + جانشین‌ها)؛ اولینی که جواب بدهد پخش می‌شود.‬ */
    private final String[] candidatePaths;
    private int pathIndex = 0;

    private String pamPath;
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
        this.candidatePaths = new String[]{pamPath};
        this.pamPath = pamPath;
        this.clipName = clipName;
        this.loop = loop;
    }

    /**
     * ‫ساختن اکتور از روی نگاشتِ CreatureAssets. فایده‌اش این است که اگر پوشه‌ی اول‬
     * ‫روی دیسک نبود، کارتِ کلکسیون خالی نمی‌ماند و سراغ جانشینِ بعدی می‌رود.‬
     */
    public PamActor(CreatureAssets.PamRef ref) {
        this(ref, ref.clip);
    }

    public PamActor(CreatureAssets.PamRef ref, String clipName) {
        this.candidatePaths = ref.allPaths();
        this.pamPath = this.candidatePaths.length > 0 ? this.candidatePaths[0] : null;
        this.clipName = clipName;
        this.loop = true;
    }

    /**
     * ‫مسیرِ فعلی جواب نداد؛ اگر جانشینی مانده، روی آن ادامه می‌دهیم؛ وگرنه تسلیم.‬
     */
    private void advancePathOrGiveUp(String reason) {
        pathIndex++;
        if (pathIndex < candidatePaths.length) {
            System.out.println("PamActor: '" + pamPath + "' unusable (" + reason
                    + ") - falling back to " + candidatePaths[pathIndex]);
            pamPath = candidatePaths[pathIndex];
            resolveTries = 0;
        } else {
            clipUnavailable = true;
        }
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
                // ‫مسیر/فایل واقعا خراب است — سراغ جانشین.‬
                advancePathOrGiveUp("file missing or broken");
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
                    advancePathOrGiveUp("no clip after " + resolveTries + " tries");
                    return;
                } else {
                    // ‫هنوز لود نشده؛ فریمِ بعد دوباره تلاش می‌کنیم.‬
                    return;
                }
            } catch (Exception e) {
                if (resolveTries >= MAX_RESOLVE_TRIES) {
                    System.err.println("PamActor: could not load " + pamPath + " ('" + resolved + "'): " + e);
                    advancePathOrGiveUp("load error");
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
