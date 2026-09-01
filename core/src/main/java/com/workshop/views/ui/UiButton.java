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

public final class UiButton {

    private UiButton() {
    }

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
