package com.workshop.views.ui;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.Pixmap;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.NinePatch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.scenes.scene2d.utils.Drawable;
import com.badlogic.gdx.scenes.scene2d.utils.NinePatchDrawable;

import java.util.ArrayList;
import java.util.List;

public final class CardFrameDrawable {

    private static final Color PLANT_BORDER = new Color(0.84f, 0.66f, 0.29f, 1f);   // ‫طلاییِ کارتِ گیاه‬
    private static final Color PLANT_INNER = new Color(0.10f, 0.13f, 0.20f, 1f);    // ‫سرمه‌ایِ تیره‌ی پشتِ تصویر‬
    private static final Color PLANT_SELECTED = new Color(1f, 0.90f, 0.45f, 1f);    // ‫لبه‌ی روشن‌ترِ حالت انتخاب‬
    private static final Color ZOMBIE_BORDER = new Color(0.66f, 0.70f, 0.77f, 1f);  // ‫لبه‌ی فلزیِ کارتِ زامبی‬
    private static final Color ZOMBIE_INNER = new Color(0.36f, 0.42f, 0.51f, 1f);   // ‫سرمه‌ای/طوسیِ داخلِ کارتِ زامبی‬
    private static final Color LOCK_BORDER = new Color(0.42f, 0.35f, 0.27f, 1f);    // ‫قفل: لبه‌ی خاموش‬
    private static final Color LOCK_INNER = new Color(0.17f, 0.13f, 0.10f, 0.85f);  // ‫قفل: داخلِ تیره‬
    private static final Color TRANSPARENT = new Color(0f, 0f, 0f, 0f);

    private static final List<Texture> textures = new ArrayList<>();

    private static Drawable plantFill;
    private static Drawable plantBorder;
    private static Drawable plant;
    private static Drawable plantSelected;
    private static Drawable zombieFill;
    private static Drawable zombieBorder;
    private static Drawable zombie;
    private static Drawable locked;
    private static Drawable lockedBorder;

    private CardFrameDrawable() {
    }

    public static Drawable plantFill() {
        if (plantFill == null) plantFill = build(TRANSPARENT, PLANT_INNER, 0, 7);
        return plantFill;
    }

    public static Drawable plantBorder() {
        if (plantBorder == null) plantBorder = build(PLANT_BORDER, TRANSPARENT, 2, 7);
        return plantBorder;
    }

    public static Drawable plant() {
        if (plant == null) plant = build(PLANT_BORDER, PLANT_INNER, 2, 7);
        return plant;
    }

    public static Drawable plantSelected() {
        if (plantSelected == null) plantSelected = build(PLANT_SELECTED, PLANT_INNER, 3, 7);
        return plantSelected;
    }

    /** ‫کارتِ زامبیِ کامل (لبه‌ی روشن + داخلِ سرمه‌ای)، مثل تصویرِ آلماناکِ زامبی‌ها.‬ */
    public static Drawable zombie() {
        if (zombie == null) zombie = build(ZOMBIE_BORDER, ZOMBIE_INNER, 3, 8);
        return zombie;
    }

    /** ‫کارتِ قفل/دیده‌نشده.‬ */
    public static Drawable locked() {
        if (locked == null) locked = build(LOCK_BORDER, LOCK_INNER, 2, 7);
        return locked;
    }

    private static NinePatchDrawable build(Color border, Color inner, int thickness, int radius) {
        int size = radius * 2 + 6;
        Pixmap pixmap = new Pixmap(size, size, Pixmap.Format.RGBA8888);
        pixmap.setBlending(Pixmap.Blending.None);
        pixmap.setColor(0f, 0f, 0f, 0f);
        pixmap.fill();

        roundedRect(pixmap, 0, 0, size, size, radius, border.a > 0f ? border : inner);
        int t = Math.max(0, Math.min(thickness, (size / 2) - 1));
        if (t > 0 || inner.a > 0f) {
            roundedRect(pixmap, t, t, size - 2 * t, size - 2 * t, Math.max(1, radius - t), inner);
        }

        Texture texture = new Texture(pixmap);
        texture.setFilter(Texture.TextureFilter.Linear, Texture.TextureFilter.Linear);
        pixmap.dispose();
        textures.add(texture);

        int inset = radius + 1;
        NinePatch patch = new NinePatch(new TextureRegion(texture), inset, inset, inset, inset);
        return new NinePatchDrawable(patch);
    }

    private static void roundedRect(Pixmap pixmap, int x, int y, int w, int h, int r, Color color) {
        if (w <= 0 || h <= 0) return;
        int radius = Math.max(0, Math.min(r, Math.min(w, h) / 2));
        pixmap.setColor(color);
        pixmap.fillRectangle(x + radius, y, w - 2 * radius, h);
        pixmap.fillRectangle(x, y + radius, radius, h - 2 * radius);
        pixmap.fillRectangle(x + w - radius, y + radius, radius, h - 2 * radius);
        if (radius > 0) {
            pixmap.fillCircle(x + radius, y + radius, radius);
            pixmap.fillCircle(x + w - radius - 1, y + radius, radius);
            pixmap.fillCircle(x + radius, y + h - radius - 1, radius);
            pixmap.fillCircle(x + w - radius - 1, y + h - radius - 1, radius);
        }
    }

    public static void invalidate() {
        for (Texture texture : textures) {
            texture.dispose();
        }
        textures.clear();
        plantFill = null;
        plantBorder = null;
        plant = null;
        plantSelected = null;
        zombieFill = null;
        zombieBorder = null;
        zombie = null;
        locked = null;
        lockedBorder = null;
    }
}
