package com.workshop.views.ui;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.Pixmap;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.Batch;
import com.badlogic.gdx.scenes.scene2d.Actor;
import com.badlogic.gdx.scenes.scene2d.Touchable;

public class CurvedBand extends Actor {

    private static final int SEGMENTS = 28;

    private static Texture pixel;

    private final float thickness;
    private final boolean lit;
    private final boolean bowUp;
    private final boolean risesRight;

    public CurvedBand(float thickness, boolean lit, boolean risesRight, boolean bowUp) {
        this.thickness = thickness;
        this.lit = lit;
        this.risesRight = risesRight;
        this.bowUp = bowUp;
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
        if (w <= 2f || h <= 2f) return;

        float x0 = getX();
        float x2 = getX() + w;
        float low = getY() + h * 0.22f;
        float high = getY() + h * 0.78f;

        float y0 = risesRight ? low : high;
        float y2 = risesRight ? high : low;

        float bow = h * 0.55f * (bowUp ? 1f : -1f);
        float x1 = getX() + w * 0.5f;
        float y1 = (y0 + y2) * 0.5f + bow;

        float fade = lit ? 1f : 0.45f;

        drawCurve(batch, parentAlpha, x0, y0, x1, y1, x2, y2,
                thickness * 2.4f, 0.16f, 0.38f, 0.78f, 0.42f * fade);
        drawCurve(batch, parentAlpha, x0, y0, x1, y1, x2, y2,
                thickness, 0.30f, 0.68f, 1f, 0.92f * fade);
        drawCurve(batch, parentAlpha, x0, y0, x1, y1, x2, y2,
                Math.max(1.5f, thickness * 0.34f), 0.86f, 0.96f, 1f, 0.95f * fade);
    }

    private void drawCurve(Batch batch, float parentAlpha,
                           float x0, float y0, float x1, float y1, float x2, float y2,
                           float lineWidth, float r, float g, float b, float alpha) {
        Color tint = batch.getColor();
        float oldR = tint.r, oldG = tint.g, oldB = tint.b, oldA = tint.a;
        batch.setColor(r, g, b, alpha * parentAlpha * getColor().a);

        float prevX = x0;
        float prevY = y0;
        for (int i = 1; i <= SEGMENTS; i++) {
            float t = i / (float) SEGMENTS;
            float inv = 1f - t;
            float px = inv * inv * x0 + 2f * inv * t * x1 + t * t * x2;
            float py = inv * inv * y0 + 2f * inv * t * y1 + t * t * y2;
            drawSegment(batch, prevX, prevY, px, py, lineWidth);
            prevX = px;
            prevY = py;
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
                length + lineWidth * 0.5f, lineWidth,
                1f, 1f, angle,
                0, 0, 1, 1, false, false);
    }
}
