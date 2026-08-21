package com.workshop.views.animators;

import com.workshop.services.HandleMapServices;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.g2d.Batch;
import com.workshop.models.gameModels.entities.LawnMover;
import com.workshop.models.gameModels.enums.LawnMoverState;
import pvz.libpvz.pam.ClipRef;
import pvz.libpvz.pam.PamPlayer;

import java.util.HashMap;
import java.util.Map;

/**
 * انیمیتور چمن‌زن (Lawn Mower).
 *
 * طبق مدل LawnMover (LawnMoverState) فقط دو ظاهرِ واقعی داریم:
 *  - IDLE    -> «ثابت آخر (ابتدای) زمین»: قبل از فعال‌شدن، چمن‌زن ساکن در ابتدای ردیف خودش می‌نشیند
 *  - RUNNING -> «در حال حرکت»: چمن‌زن با سرعتِ مدل به سمت راست، توی همان ستون/ردیفِ خودش حرکت می‌کند
 *
 * DESTROYED یعنی چمن‌زن از صفحه خارج شده (LawnMover.update وقتی position.x از ۱۰۰۰ رد شود این
 * حالت را ست می‌کند)؛ همان لحظه دیگر نیازی به رسم نیست، پس drawLawnMower برای این حالت هیچ‌چیزی
 * رسم نمی‌کند (نه کرش می‌کند، نه چیزِ نامربوطی نشان می‌دهد).
 *
 * دقیقاً مثلِ بقیه‌ی انیمیتورها (PlantAnimator/ZombieAnimator/...): یک فایل PAM مشترک (چون فقط یک
 * نوع چمن‌زن در بازی داریم)، با pamPlayer.loadSync لود می‌شود و کلیپ‌ها با tryGetClip (بدون کرش اگر
 * کلیپی در فایل نبود) کش می‌شوند.
 */
public class LawnMoverAnimator {

    private static final String CLIP_IDLE = "idle";       // ثابت، آخر (ابتدای) زمین
    private static final String CLIP_RUNNING = "transition"; // در حال حرکت توی ستون خودش

    // یک فایل PAM مشترک برای همه‌ی چمن‌زن‌ها کافی‌ست (فقط یک نوع چمن‌زن در بازی داریم)
    private final Map<String, ClipRef> lawnMoverAnimations = new HashMap<>();

    private final PamPlayer pamPlayer;
    private final HandleMapServices mapServices;

    public LawnMoverAnimator(PamPlayer pamPlayer, HandleMapServices mapServices) {
        this.pamPlayer = pamPlayer;
        this.mapServices = mapServices;
        loadAllAnimations();
    }

    private void loadAllAnimations() {
        String pamPath = getPamPathForLawnMover();
        if (pamPath == null) return;

        try {
            pamPlayer.loadSync(pamPath);

            ClipRef idleClip = tryGetClip(pamPath, CLIP_IDLE);
            if (idleClip != null) lawnMoverAnimations.put(CLIP_IDLE, idleClip);

            ClipRef runningClip = tryGetClip(pamPath, CLIP_RUNNING);
            if (runningClip != null) lawnMoverAnimations.put(CLIP_RUNNING, runningClip);
        } catch (Exception e) {
            Gdx.app.error("LawnMoverAnimator", "Could not load PAM for lawn mower: " + pamPath, e);
        }
    }

    private ClipRef tryGetClip(String pamPath, String clipName) {
        try {
            return pamPlayer.getClip(pamPath, clipName);
        } catch (IllegalArgumentException e) {
            return null; // اگر کلیپ در فایل نبود، کرش نمی‌کند
        }
    }

    /**
     * رسم موجودیتِ چمن‌زن در هر فریم؛ حالت مستقیماً از روی خودِ موجودیتِ LawnMover خوانده می‌شود.
     */
    public void drawLawnMower(Batch batch, LawnMover lawnMover, float stateTime, float x, float y) {
        if (lawnMover == null || lawnMover.isDestroyed()) return; // از صفحه خارج شده؛ چیزی رسم نمی‌شود

        String clipKey = resolveClipKey(lawnMover.getState());
        ClipRef clip = lawnMoverAnimations.getOrDefault(clipKey, lawnMoverAnimations.get(CLIP_IDLE));
        if (clip == null) return;

        pamPlayer.draw(batch, clip, stateTime, x, y,
                mapServices.getEntityScaleX(), mapServices.getEntityScaleY(), true, null);
    }

    // نسخه‌ی ساده — مثلاً برای پیش‌نمایش/تست مستقیم با نام حالت، بدون نیاز به خودِ موجودیت
    public void drawLawnMower(Batch batch, LawnMoverState state, float stateTime, float x, float y) {
        String clipKey = resolveClipKey(state);
        ClipRef clip = lawnMoverAnimations.getOrDefault(clipKey, lawnMoverAnimations.get(CLIP_IDLE));
        if (clip == null) return;

        pamPlayer.draw(batch, clip, stateTime, x, y,
                mapServices.getEntityScaleX(), mapServices.getEntityScaleY(), true, null);
    }

    private String resolveClipKey(LawnMoverState state) {
        if (state == LawnMoverState.RUNNING) return CLIP_RUNNING;
        return CLIP_IDLE; // IDLE و همچنین حالتِ پیش‌فرضِ امن برای DESTROYED (که در عمل رسم نمی‌شود)
    }

    // =================================================================
    // TODO (مسیرِ فایل PAM): مسیرِ دقیقِ فایلِ چمن‌زن را جایگزینِ null کنید (طبق کتابخونه‌ی libpvz)،
    // باید حداقل دو کلیپ به نام‌های "idle" و "running" داشته باشد.
    // =================================================================
    private String getPamPathForLawnMover() {
        return "768/FULL/MOWERS/MOWER_MODERN/MOWER_MODERN.PAM";
    }
}
