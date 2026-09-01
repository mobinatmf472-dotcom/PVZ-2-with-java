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


public final class CurrencyBox {

    private static final String ATLAS = UiAssets.ALWAYS_LOADED_2;

    private static Texture fallbackPixel;

    private CurrencyBox() {
    }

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

    public static Table wallet(Skin skin, int gems, int coins, Runnable onPlus) {
        Table row = new Table();
        row.add(single(skin, "gem", String.valueOf(gems), onPlus)).height(38f).padRight(10f);
        row.add(single(skin, "coin", String.valueOf(coins), onPlus)).height(38f);
        return row;
    }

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
}
