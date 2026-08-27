package com.workshop.views.animators;

import com.workshop.services.HandleMapServices;
import pvz.libpvz.pam.PamPlayer;

/**
 * نسبت واحد تبدیل اندازه خام فایل های PAM به اندازه روی صفحه بازی.
 *
 * نسخهِ قبلی این کلاس سعی می‌کرد این نسبت را خودکار و از روی بومِ کلیپ قبر (Grave) حساب کند؛ ولی طبقِ
 * دستور صریحِ کاربر، آن روش نتیجهِ درستی نداد (اندازه‌ها همچنان فرق داشتند). پس طبقِ دستورِ مستقیمِ
 * کاربر، دیگر از روی بوم محاسبه نمی‌شود؛ بلکه همان فرمولِ اولیهٔ پروژه (mapServices.getEntityScaleX/Y — همانی
 * که پیش از هر تغییری برای پروجکتایل/زامبی/خورشید/لان‌موور/قبر استفاده می‌شد) حفظ شده، ولی
 * رویش ضریبِ MANUAL_SCALE_RATIO (۰.۶۶ — با آزمون‌وخطای خودِ کاربر به دست آمده) اعمال می‌شود تا اندازهِ
 * نهایی درست شود — دقیقا مثلِ روشی که خودِ پروژه برای BoardAnimator/TileAnimator استفاده کرده.
 *
 * (BoardAnimator و TileAnimator از این کلاس استفاده نمی‌کنند؛ اسکیلِ آنها با آزمون‌وخطای خودشان تنظیم
 * شده و نباید تغییر کند.)
 */
public final class UniversalPamScale {

    // تنظیم دستی طبقِ دستورِ مستقیمِ کاربر
    private static final float MANUAL_SCALE_RATIO = 0.74f;

    private UniversalPamScale() {
    }

    public static float scaleX(PamPlayer pamPlayer, HandleMapServices mapServices) {
        return mapServices.getEntityScaleX() * MANUAL_SCALE_RATIO;
    }

    public static float scaleY(PamPlayer pamPlayer, HandleMapServices mapServices) {
        return mapServices.getEntityScaleY() * MANUAL_SCALE_RATIO;
    }
}
