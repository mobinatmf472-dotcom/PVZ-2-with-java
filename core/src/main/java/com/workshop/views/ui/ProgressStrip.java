package com.workshop.views.ui;

import com.badlogic.gdx.graphics.g2d.Batch;
import com.badlogic.gdx.scenes.scene2d.Actor;
import com.badlogic.gdx.scenes.scene2d.utils.Drawable;

/**
 * ‫نوار پیشرفتِ بذر روی کارت‌های آلماناک (همان نوار سبز زیر هر گیاه در تصویر مرجع).‬
 * ‫چرا ProgressBar خودِ Scene2D استفاده نشد؟ چون استایل‌های اسکین ارتفاع/۹-برشِ خودشان را دارند و‬
 * ‫با اسپرایت‌های خام بازی (progress_bar_upgrade_background + ..._green_fill) دقیقا جفت نمی‌شوند.‬
 */
public class ProgressStrip extends Actor {

    private final Drawable background;
    private final Drawable fill;
    private float value;
    private float padX = 3f;
    private float padY = 3f;

    public ProgressStrip(Drawable background, Drawable fill, float value) {
        this.background = background;
        this.fill = fill;
        setValue(value);
    }

    /** ‫مقدار بین ۰ و ۱.‬ */
    public void setValue(float value) {
        this.value = Math.max(0f, Math.min(1f, value));
    }

    public float getValue() {
        return value;
    }

    public ProgressStrip setPadding(float padX, float padY) {
        this.padX = padX;
        this.padY = padY;
        return this;
    }

    @Override
    public void draw(Batch batch, float parentAlpha) {
        float x = getX();
        float y = getY();
        float width = getWidth();
        float height = getHeight();

        if (background != null) {
            background.draw(batch, x, y, width, height);
        }
        if (fill != null && value > 0f) {
            float innerWidth = Math.max(0f, width - padX * 2f);
            float innerHeight = Math.max(0f, height - padY * 2f);
            fill.draw(batch, x + padX, y + padY, innerWidth * value, innerHeight);
        }
    }
}
