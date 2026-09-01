package com.workshop.views.ui;

import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.scenes.scene2d.ui.Label;
import com.badlogic.gdx.scenes.scene2d.ui.Skin;
import com.badlogic.gdx.scenes.scene2d.ui.TextButton;
import com.badlogic.gdx.utils.ObjectSet;

public final class UiFonts {
    public static final float TEXT_SCALE = 1.35f;
    public static final float BUTTON_SCALE = 1.5f;
    private static final float MAX_SCALE = 1.15f;

    private static boolean applied = false;

    private UiFonts() {
    }

    public static void apply(Skin skin) {
        if (applied || skin == null) return;
        applied = true;

        ObjectSet<BitmapFont> seen = new ObjectSet<>();
        try {
            for (BitmapFont font : skin.getAll(BitmapFont.class).values()) {
                enlarge(font, seen, TEXT_SCALE);
            }
        } catch (Exception ignored) {
        }

        try {
            for (Label.LabelStyle style : skin.getAll(Label.LabelStyle.class).values()) {
                enlarge(style.font, seen, TEXT_SCALE);
            }
        } catch (Exception ignored) {
        }

        try {
            for (TextButton.TextButtonStyle style : skin.getAll(TextButton.TextButtonStyle.class).values()) {
                enlarge(style.font, seen, BUTTON_SCALE);
            }
        } catch (Exception ignored) {
        }
    }

    private static void enlarge(BitmapFont font, ObjectSet<BitmapFont> seen, float factor) {
        if (font == null || !seen.add(font)) return;
        font.getData().setScale(font.getData().scaleX * factor, font.getData().scaleY * factor);
    }

    public static float scale(float base) {
        return Math.min(base * TEXT_SCALE, MAX_SCALE);
    }

    public static float buttonScale(float base) {
        return Math.min(base * BUTTON_SCALE, MAX_SCALE);
    }
}
