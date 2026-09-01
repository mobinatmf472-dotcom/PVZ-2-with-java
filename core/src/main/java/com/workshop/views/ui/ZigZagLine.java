package com.workshop.views.ui;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.Pixmap;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.Batch;
import com.badlogic.gdx.scenes.scene2d.Actor;
import com.badlogic.gdx.scenes.scene2d.Touchable;

public class ZigZagLine extends Actor {

    private static Texture pixel;

    private final int teeth;
    private final float thickness;
    private final boolean lit;

    public ZigZagLine(int teeth, float thickness, boolean lit) {
        this.teeth = Math.max(2, teeth);
        this.thickness = thickness;
        this.lit = lit;
        setTouchable(Touchable.disabled);
    }

    private static Texture pixel() {
        if (pixel == null) {
            Pixmap pixmap = new Pixmap(1, 1, Pixmap.Format.RGBA8888);
            pixmap.setColor(Color.WHITE);
            pixmap.fill();
            pixel = new Texture(pixmap);
            pixmap.dispose();
        }
        return pixel;
    }

    @Override
    public void draw(Batch batch, float parentAlpha) {
        float w = getWidth();
        float h = getHeight();
        if (w <= 1f || h <= 1f) return;

        float baseY = getY() + h * 0.5f;
        float amp = Math.min(h * 0.45f, w / teeth * 0.9f);
        float step = w / teeth;

        drawChain(batch, parentAlpha, baseY, amp, step, thickness * 2.6f, lit ? 0.28f : 0.16f);
        drawChain(batch, parentAlpha, baseY, amp, step, thickness, lit ? 0.95f : 0.45f);
    }

    private void drawChain(Batch batch, float parentAlpha, float baseY, float amp, float step,
                           float lineWidth, float alpha) {
        Color tint = batch.getColor();
        float oldR = tint.r, oldG = tint.g, oldB = tint.b, oldA = tint.a;
        batch.setColor(1f, 1f, 1f, alpha * parentAlpha * getColor().a);

        float x = getX();
        float y = baseY - amp * 0.5f;
        for (int i = 0; i < teeth; i++) {
            float nextX = x + step;
            float nextY = (i % 2 == 0) ? baseY + amp * 0.5f : baseY - amp * 0.5f;
            drawSegment(batch, x, y, nextX, nextY, lineWidth);
            x = nextX;
            y = nextY;
        }

        batch.setColor(oldR, oldG, oldB, oldA);
    }

    private void drawSegment(Batch batch, float x1, float y1, float x2, float y2, float lineWidth) {
        float dx = x2 - x1;
        float dy = y2 - y1;
        float length = (float) Math.sqrt(dx * dx + dy * dy);
        if (length <= 0f) return;
        float angle = (float) Math.toDegrees(Math.atan2(dy, dx));
        batch.draw(pixel(),
                x1, y1 - lineWidth * 0.5f,
                0f, lineWidth * 0.5f,
                length, lineWidth,
                1f, 1f, angle,
                0, 0, 1, 1, false, false);
    }

    public static void disposeShared() {
        if (pixel != null) {
            pixel.dispose();
            pixel = null;
        }
    }
}
