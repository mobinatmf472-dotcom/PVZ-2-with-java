package com.workshop.views.ui;

import com.badlogic.gdx.graphics.Pixmap;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.scenes.scene2d.ui.Image;
import com.badlogic.gdx.scenes.scene2d.utils.TextureRegionDrawable;

import java.util.HashMap;
import java.util.Map;


public class EmojiTextures {

    public static final String HAPPY = "HAPPY";
    public static final String WOW = "WOW";
    public static final String ANGRY = "ANGRY";

    private static final int SIZE = 64;
    private static final Map<String, TextureRegionDrawable> CACHE = new HashMap<>();

    private EmojiTextures() {
    }

    public static Image createIcon(String id) {
        return new Image(drawable(id));
    }

    private static TextureRegionDrawable drawable(String id) {
        TextureRegionDrawable cached = CACHE.get(id);
        if (cached != null) return cached;
        Pixmap pixmap = generate(id);
        Texture texture = new Texture(pixmap);
        texture.setFilter(Texture.TextureFilter.Linear, Texture.TextureFilter.Linear);
        pixmap.dispose();
        TextureRegionDrawable created = new TextureRegionDrawable(new TextureRegion(texture));
        CACHE.put(id, created);
        return created;
    }

    private static Pixmap generate(String id) {
        Pixmap pm = new Pixmap(SIZE, SIZE, Pixmap.Format.RGBA8888);
        boolean angry = ANGRY.equals(id);
        boolean wow = WOW.equals(id);

        // صورت
        if (angry) pm.setColor(0.95f, 0.38f, 0.30f, 1f);
        else pm.setColor(1f, 0.83f, 0.20f, 1f);
        pm.fillCircle(32, 32, 27);
        pm.setColor(0.55f, 0.42f, 0.10f, 1f);
        pm.drawCircle(32, 32, 27);
        pm.drawCircle(32, 32, 26);

        // چشم‌ها
        pm.setColor(0.13f, 0.11f, 0.10f, 1f);
        int eyeR = wow ? 6 : 4;
        pm.fillCircle(21, 25, eyeR);
        pm.fillCircle(43, 25, eyeR);

        if (angry) {
            pm.drawLine(14, 15, 26, 21);
            pm.drawLine(14, 16, 26, 22);
            pm.drawLine(50, 15, 38, 21);
            pm.drawLine(50, 16, 38, 22);
        }

        // دهان
        if (wow) {
            pm.fillCircle(32, 45, 8);
        } else if (angry) {
            drawArc(pm, 32, 56, 12, 200f, 340f, 2); // قوسِ رو‌به‌بالا = اخم
        } else {
            drawArc(pm, 32, 36, 12, 15f, 165f, 2);  // قوسِ رو‌به‌پایین = لبخند
        }
        return pm;
    }

    private static void drawArc(Pixmap pm, int cx, int cy, int radius, float startDeg, float endDeg, int thickness) {
        for (int t = 0; t < thickness; t++) {
            int r = radius - t;
            float prevX = cx + r * MathUtils.cosDeg(startDeg);
            float prevY = cy + r * MathUtils.sinDeg(startDeg);
            for (float a = startDeg + 3f; a <= endDeg; a += 3f) {
                float x = cx + r * MathUtils.cosDeg(a);
                float y = cy + r * MathUtils.sinDeg(a);
                pm.drawLine(Math.round(prevX), Math.round(prevY), Math.round(x), Math.round(y));
                prevX = x;
                prevY = y;
            }
        }
    }
}
