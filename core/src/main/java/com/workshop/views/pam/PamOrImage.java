package com.workshop.views.pam;

import com.badlogic.gdx.scenes.scene2d.Actor;
import com.badlogic.gdx.scenes.scene2d.Touchable;
import com.badlogic.gdx.scenes.scene2d.ui.Image;
import com.badlogic.gdx.scenes.scene2d.ui.Stack;
import com.badlogic.gdx.utils.Scaling;
import com.workshop.views.ui.UiAssets;

/**
 * ‫چرا این کلاس لازم شد: اگر اسمِ کلیپ یا مسیرِ PAM دقیقا درست نباشد (یا پوشه‌ی asset روی‬
 * ‫دیسک نباشد)، PamActor چیزی رسم نمی‌کند و نتیجه یک صفحه‌ی خالی است.‬
 * ‫راه‌حل: یک PNG ثابت از خودِ اطلس‌های بازی زیرِ انیمیشن می‌گذاریم؛‬
 * ‫اگر PAM پخش شود تصویرِ ثابت پنهان می‌شود، و اگر نشود تصویرِ ثابت دیده می‌شود.‬
 * ‫(قبلا هر دو با هم رسم می‌شدند و همان چیزی شد که در تصویر دیدی: قلعه‌ی بنفشِ PAM‬
 * ‫روی جزیره‌ی PNG یک دنیای دیگر.)‬
 */
public final class PamOrImage {

    private PamOrImage() {
    }

    /**
     * ‫تصویرِ ثابت (اگر در اطلس بود) و انیمیشنِ PAM (اگر لود شد) را روی هم می‌گذارد،‬
     * ‫ولی هر لحظه فقط یکی از آن‌ها دیده می‌شود.‬
     * ‫اگر هیچ‌کدام در دسترس نبود null برمی‌گرداند تا ویو fallback خودش را بگذارد.‬
     */
    public static Actor of(String pamPath, String clipName, String atlasHint, String imageName) {
        Image still = null;
        if (imageName != null) {
            still = atlasHint != null ? UiAssets.image(atlasHint, imageName) : UiAssets.image(imageName);
        }
        if (still != null) {
            still.setScaling(Scaling.fit);
            still.setTouchable(Touchable.disabled);
        }

        PamActor pam = null;
        if (PamAssets.isEnabled() && pamPath != null) {
            pam = new PamActor(pamPath, clipName);
        }

        if (pam == null) return still;
        if (still == null) return pam;
        return new SwapStack(still, pam);
    }

    /** ‫همان بالا ولی بدونِ مشخص‌کردنِ اطلس (جستجوی مستقیم با اسمِ فایل).‬ */
    public static Actor of(String pamPath, String clipName, String imageName) {
        return of(pamPath, clipName, null, imageName);
    }

    /**
     * ‫همانِ of ولی انیمیشن پخش نمی‌شود: فقط فریمِ اولِ PAM به عنوانِ یک سطحِ‬
     * ‫ثابت رسم می‌شود. برای سکویِ زیرِ گره‌هایِ آبی (که نباید تکان بخورد).‬
     */
    public static Actor stillOf(String pamPath, String clipName, String atlasHint, String imageName) {
        Actor actor = of(pamPath, clipName, atlasHint, imageName);
        freeze(actor);
        return actor;
    }

    /** ‫اگر درونِ این اکتور یک PamActor بود، زمانِ آن را قفل می‌کند.‬ */
    private static void freeze(Actor actor) {
        if (actor instanceof PamActor) {
            ((PamActor) actor).setStatic(true);
        } else if (actor instanceof SwapStack) {
            ((SwapStack) actor).pam.setStatic(true);
        }
    }

    /**
     * ‫استکی که تا لود شدنِ PAM تصویرِ ثابت را نشان می‌دهد و بعد از آن فقط انیمیشن را.‬
     */
    private static final class SwapStack extends Stack {

        private final Image still;
        private final PamActor pam;

        SwapStack(Image still, PamActor pam) {
            this.still = still;
            this.pam = pam;
            add(still);
            add(pam);
        }

        @Override
        public void act(float delta) {
            super.act(delta);
            still.setVisible(!pam.isPlaying());
        }
    }
}
