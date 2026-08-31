package com.workshop.views.ui;

import com.badlogic.gdx.scenes.scene2d.Actor;
import com.badlogic.gdx.scenes.scene2d.InputEvent;
import com.badlogic.gdx.scenes.scene2d.Touchable;
import com.badlogic.gdx.scenes.scene2d.ui.Button;
import com.badlogic.gdx.scenes.scene2d.ui.Label;
import com.badlogic.gdx.scenes.scene2d.ui.Skin;
import com.badlogic.gdx.scenes.scene2d.ui.TextButton;
import com.badlogic.gdx.scenes.scene2d.utils.ClickListener;
import com.badlogic.gdx.scenes.scene2d.utils.Drawable;

/**
 * ‫دکمه‌سازِ روی اسپرایت‌های خودِ بازی (از پوشه‌ی Exports).‬
 * <p>
 * ‫اسکین پروژه فقط چند استایلِ دکمه دارد، ولی منوهای واقعیِ بازی ده‌ها دکمه‌ی مختلف‬
 * ‫(مانند PurpleButton یا button_generic_currency) دارند. این کلاس همان‌ها را به دکمه‌ی‬
 * ‫Scene2D تبدیل می‌کند و اگر اسپرایت پیدا نشد، به دکمه‌ی اسکین برمی‌گردد (هیچ‌وقت کرش نمی‌کند).‬
 */
public final class UiButton {

    private UiButton() {
    }

    /**
     * ‫دکمه‌ی متنی روی اسپرایتِ نه‌تکه‌ای (مثلا PurpleButton).‬
     *
     * @param fallbackStyle ‫استایلِ TextButton در اسکین اگر اسپرایت نبود (مثلا "purple")‬
     */
    public static Actor textButton(Skin skin, String atlasHint, String normal, String down,
                                   String text, String labelStyle, float fontScale,
                                   String fallbackStyle, Runnable action) {
        Drawable up = UiAssets.ninePatch(atlasHint, normal, 22, 22, 18, 18);
        Drawable pressed = down == null ? null : UiAssets.ninePatch(atlasHint, down, 22, 22, 18, 18);

        if (up == null) {
            TextButton fallback = new TextButton(text == null ? "" : text, skin, fallbackStyle);
            fallback.addListener(handler(action));
            return fallback;
        }

        // ‫متنِ دکمه‌ها از یک نقطه بزرگ می‌شود؛ چون هر جا setFontScale صدا زده شود،‬
        // ‫مقیاسِ سراسریِ UiFonts.apply نادیده گرفته می‌شود.‬

        Button.ButtonStyle style = new Button.ButtonStyle();
        style.up = up;
        style.down = pressed != null ? pressed : up;
        Button button = new Button(style);

        if (text != null && !text.isEmpty()) {
            Label label = new Label(text, skin, labelStyle);
            label.setFontScale(UiFonts.buttonScale(fontScale));
            label.setTouchable(Touchable.disabled);
            button.add(label);
        }
        button.addListener(handler(action));
        return button;
    }

    /** ‫دکمه‌ی فقط-تصویری با حالتِ normal/selected خودِ بازی؛ اگر اسپرایت نبود null.‬ */
    public static Actor imageButton(String atlasHint, String normal, String down, Runnable action) {
        Drawable up = UiAssets.drawable(atlasHint, normal);
        if (up == null) return null;
        Drawable pressed = down == null ? null : UiAssets.drawable(atlasHint, down);

        Button.ButtonStyle style = new Button.ButtonStyle();
        style.up = up;
        style.down = pressed != null ? pressed : up;
        Button button = new Button(style);
        button.addListener(handler(action));
        return button;
    }

    private static ClickListener handler(final Runnable action) {
        return new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                if (action != null) action.run();
            }
        };
    }
}
