package com.workshop.views.ui;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.Pixmap;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.scenes.scene2d.InputEvent;
import com.badlogic.gdx.scenes.scene2d.Touchable;
import com.badlogic.gdx.scenes.scene2d.ui.Image;
import com.badlogic.gdx.scenes.scene2d.ui.Label;
import com.badlogic.gdx.scenes.scene2d.ui.Skin;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import com.badlogic.gdx.scenes.scene2d.utils.ClickListener;
import com.badlogic.gdx.scenes.scene2d.utils.Drawable;
import com.badlogic.gdx.scenes.scene2d.utils.TextureRegionDrawable;
import com.badlogic.gdx.utils.Scaling;

/**
 * ‫باکسِ سکه/الماس — همان طراحیِ منوی ادونچر، حالا به صورتِ ویجتِ مشترک برای همهٔ منوها.‬
 * <p>
 * ‫قبلا فقط GameChapterMenuView یک متدِ خصوصیِ counter(...) داشت و بقیهٔ منوها از نوارِ سادهٔ‬
 * ‫«Coins: 0 / Gems: 0» در Uimanager استفاده می‌کردند. این کلاس همان باکسِ گرافیکی را یک‌جا می‌سازد:‬
 * ‫پس‌زمینهٔ قرصیِ button_generic_currency + آیکنِ coin/gem + عدد + فلشِ سبزِ «+»، و کلیکِ روی آن‬
 * ‫کاربر را به منوی فروشگاه می‌برد.‬
 */
public final class CurrencyBox {

    /** ‫آیکنِ سکه و الماس در همین اطلسِ همیشه‌لودِ بازی هستند.‬ */
    private static final String ATLAS = UiAssets.ALWAYS_LOADED_2;

    private static Texture fallbackPixel;

    private CurrencyBox() {
    }

    /**
     * ‫یک باکسِ تکی (سکه یا الماس).‬
     *
     * @param iconName ‏{@code "coin"} ‫یا‬ ‏{@code "gem"}
     * @param onPlus   ‫وقتی کاربر روی باکس کلیک کند (معمولا رفتن به فروشگاه)؛ می‌تواند null باشد.‬
     */
    public static Table single(Skin skin, String iconName, String value, Runnable onPlus) {
        Table box = new Table();

        Drawable frame = UiAssets.ninePatch(ATLAS, "button_generic_currency_normal", 18, 18, 12, 12);
        if (frame == null) frame = UiAssets.ninePatch(ATLAS, "finish_timer_background", 18, 18, 12, 12);
        if (frame == null) frame = translucentPanel();
        box.setBackground(frame);

        Image icon = UiAssets.image(ATLAS, iconName);
        if (icon != null) {
            icon.setScaling(Scaling.fit);
            box.add(icon).size(30f).padLeft(6f);
        }

        Label label = new Label(value == null ? "0" : value, skin, "secondary");
        label.setFontScale(UiFonts.scale(0.75f));
        label.setColor(Color.WHITE);
        label.setTouchable(Touchable.disabled);
        box.add(label).padLeft(6f).padRight(4f);

        Image plus = UiAssets.image(ATLAS, "Arrow_Up_Green");
        if (plus != null) {
            plus.setScaling(Scaling.fit);
            box.add(plus).size(16f).padRight(6f);
        } else {
            box.add().padRight(6f);
        }

        if (onPlus != null) {
            box.addListener(new ClickListener() {
                @Override
                public void clicked(InputEvent event, float x, float y) {
                    onPlus.run();
                }
            });
        }
        return box;
    }

    /**
     * ‫جفتِ الماس + سکه به همان ترتیبِ منوی ادونچر (اول الماس، بعد سکه).‬
     */
    public static Table wallet(Skin skin, int gems, int coins, Runnable onPlus) {
        Table row = new Table();
        row.add(single(skin, "gem", String.valueOf(gems), onPlus)).height(38f).padRight(10f);
        row.add(single(skin, "coin", String.valueOf(coins), onPlus)).height(38f);
        return row;
    }

    /** ‫اگر اسپرایتِ قاب پیدا نشد، یک قابِ تیرهٔ نیمه‌شفاف تا متن روی هر پس‌زمینه‌ای خوانا بماند.‬ */
    private static Drawable translucentPanel() {
        if (fallbackPixel == null) {
            Pixmap pixmap = new Pixmap(1, 1, Pixmap.Format.RGBA8888);
            pixmap.setColor(0f, 0f, 0f, 0.45f);
            pixmap.fill();
            fallbackPixel = new Texture(pixmap);
            pixmap.dispose();
        }
        return new TextureRegionDrawable(fallbackPixel);
    }

    public static void disposeShared() {
        if (fallbackPixel != null) {
            fallbackPixel.dispose();
            fallbackPixel = null;
        }
    }
}
