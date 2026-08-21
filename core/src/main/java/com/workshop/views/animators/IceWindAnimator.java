package com.workshop.views.animators;

import com.workshop.services.HandleMapServices;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.g2d.Batch;
import com.badlogic.gdx.math.Matrix4;
import com.workshop.models.gameModels.entities.IceWind;
import pvz.libpvz.pam.ClipRef;
import pvz.libpvz.pam.PamPlayer;

/**
 * انیمیتورِ «باد یخی» (فصل غارهای یخی).
 *
 * بعد از اصلاحِ طراحی، باد یخی دیگر یک جلوه‌ی ثابت/کشیده‌شده روی کل ردیف نیست؛ خودش مثلِ یک
 * موجودیتِ متحرک (شبیهِ LawnMoverِ فعال) روی کل ردیف حرکت می‌کند و این انیمیتور فقط یک
 * اسپرایتِ ثابت‌اندازه، دقیقاً روی موقعیتِ لحظه‌ایِ آن می‌کشد — نه چیزی که استرچ/کشیده شود.
 *
 * طبق قراردادِ این پروژه (مثل LawnMoverAnimator/TileAnimator)، یک فایل PAM و یک کلیپ کافی‌ست؛
 * مسیر فایل و نامِ کلیپ را در TODOِ زیر وارد کنید. تا وقتی این دو مقدار null هستند، این
 * انیمیتور چیزی لود/رسم نمی‌کند (بازی کرش نمی‌کند).
 */
public class IceWindAnimator {

    // =================================================================
    // TODO: مسیر فایل PAM و نام کلیپِ انیمیشنِ باد یخی را اینجا وارد کنید.
    // =================================================================
    private static final String ICE_WIND_PAM_PATH = "768/FULL/EFFECTS/FROSTBITE_CHILL_WIND/FROSTBITE_CHILL_WIND.PAM"; // to do
    private static final String ICE_WIND_CLIP_NAME = "animation"; // to do

    // اندازه‌ی طبیعیِ این کلیپ نسبت به عرضِ یک تایل بزرگ است؛ دقیقاً مثلِ
    // BoardAnimator.COASTLINE_ANIMATION_SCALE (برای خطِ ساحلی)، این ضریب را با آزمون‌وخطا کم/زیاد
    // کنید تا اسپرایتِ باد یخی به اندازه‌ی مناسب برسد. ۱ یعنی اندازه‌ی خام/بدون‌تغییرِ کلیپ.
    private static final float ICE_WIND_ANIMATION_SCALE = 0.6f; // to do: با آزمون و خطا تنظیم کنید

    private ClipRef iceWindClip;

    private final PamPlayer pamPlayer;
    private final HandleMapServices mapServices;

    public IceWindAnimator(PamPlayer pamPlayer, HandleMapServices mapServices) {
        this.pamPlayer = pamPlayer;
        this.mapServices = mapServices;
        loadIceWindClip();
    }

    // لود امنِ کلیپ؛ تا وقتی TODOِ بالا پر نشده، این متد چیزی بارگذاری نمی‌کند و drawIceWind
    // بی‌صدا رد می‌شود (بدونِ کرش)
    private void loadIceWindClip() {
        if (ICE_WIND_PAM_PATH == null || ICE_WIND_CLIP_NAME == null) return;
        try {
            pamPlayer.loadSync(ICE_WIND_PAM_PATH);
            iceWindClip = tryGetClip(ICE_WIND_PAM_PATH, ICE_WIND_CLIP_NAME);
        } catch (Exception e) {
            Gdx.app.error("IceWindAnimator", "Could not load ice wind PAM: " + ICE_WIND_PAM_PATH, e);
        }
    }

    private ClipRef tryGetClip(String pamPath, String clipName) {
        try {
            return pamPlayer.getClip(pamPath, clipName);
        } catch (Exception e) {
            return null;
        }
    }

    // رسمِ خودِ بادِ یخی دقیقاً روی موقعیتِ لحظه‌ایِ حرکتش (x/y را GameView از
    // IceWind.getPosition() حساب می‌کند) — یک اسپرایتِ ثابت‌اندازه که همراهِ باد حرکت می‌کند،
    // مثلِ چمن‌زنِ فعال؛ نه چیزی که روی عرضِ کل ردیف کشیده شود. ICE_WIND_ANIMATION_SCALE دقیقاً با
    // همان تکنیکِ BoardAnimator.drawScaledClip (کشیدنِ ماتریسِ ترنسفورمِ Batch دورِ نقطه‌ی
    // anchor) اعمال می‌شود تا اسپرایت حولِ همان x/y بزرگ/کوچک شود، نه حولِ گوشه‌ی صفحه
    public void drawIceWind(Batch batch, IceWind iceWind, float stateTime, float x, float y) {
        if (iceWind == null || iceWind.isDestroyed() || iceWindClip == null) return;

        // اسکیلِ واقعیِ تایل (mapServices) در ضریبِ دستیِ ICE_WIND_ANIMATION_SCALE ضرب می‌شود؛ مقدارِ
        // خودِ ضریب دست‌نخورده می‌ماند، فقط دیگر با Matrix4ِ دستی اعمال نمی‌شود بلکه مستقیماً به
        // pamPlayer.draw داده می‌شود (هم‌روش با بقیه‌ی انیمیتورها)
        pamPlayer.draw(batch, iceWindClip, stateTime, x, y,
                mapServices.getEntityScaleX() * ICE_WIND_ANIMATION_SCALE,
                mapServices.getEntityScaleY() * ICE_WIND_ANIMATION_SCALE, true, null);
    }
}
