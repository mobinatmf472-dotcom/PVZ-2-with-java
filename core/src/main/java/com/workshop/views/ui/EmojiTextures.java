package com.workshop.views.ui;

import com.badlogic.gdx.graphics.Pixmap;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.scenes.scene2d.ui.Image;
import com.badlogic.gdx.scenes.scene2d.utils.TextureRegionDrawable;

import java.util.HashMap;
import java.util.Map;

/**
 * ایموجی‌های ثابتِ واکنش‌ها (مینی‌گیم دونفره‌ی I, Zombie).
 *
 * چرا این‌جوری؟ چون فونتِ Skinِ بازی گلیفِ ایموجی ندارد و کاراکترهای یونیکدِ ایموجی
 * (😂 😮 😡) موقعِ رندر خالی/نامرئی می‌شدند. برای همین چهره‌ها را در لحظه با Pixmap
 * پیکسل‌به‌پیکسل می‌کشیم: هیچ فایلِ تصویری روی دیسک لازم نیست و هیچ اسمی از است‌های
 * پروژه استفاده نشده که بخواهد وجودش را چک کنیم. هر ایموجی یک‌بار ساخته و کش می‌شود؛
 * createIcon هر بار یک Image جدید روی همان تکسچرِ کش‌شده برمی‌گرداند.
 */
public class EmojiTextures {

    // شناسه‌های ایموجی — همین رشته‌ها در REACTION_EMOJIS و در payloadِ شبکه ردوبدل می‌شوند
    public static final String HAPPY = "HAPPY";   // لبخند
    public static final String WOW = "WOW";       // تعجب
    public static final String ANGRY = "ANGRY";   // عصبانی

    private static final int SIZE = 64; // بومِ کشیدن؛ نمایش بزرگ‌تر با فیلتر Linear نرم می‌ماند
    private static final Map<String, TextureRegionDrawable> CACHE = new HashMap<>();

    private EmojiTextures() {
    }

    /** آیکنِ آماده برای افزودن به یک Table در scene2d. */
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

    /** کشیدنِ چهره. توجه: در Pixmap مبداً بالا-چپ است و y رو به پایین مثبت است. */
    private static Pixmap generate(String id) {
        Pixmap pm = new Pixmap(SIZE, SIZE, Pixmap.Format.RGBA8888);
        boolean angry = ANGRY.equals(id);
        boolean wow = WOW.equals(id);

        // صورت
        if (angry) pm.setColor(0.95f, 0.38f, 0.30f, 1f); // سرخ برای عصبانی
        else pm.setColor(1f, 0.83f, 0.20f, 1f);          // زردِ کلاسیک
        pm.fillCircle(32, 32, 27);
        pm.setColor(0.55f, 0.42f, 0.10f, 1f);            // حاشیه‌ی تیره‌تر
        pm.drawCircle(32, 32, 27);
        pm.drawCircle(32, 32, 26);

        // چشم‌ها
        pm.setColor(0.13f, 0.11f, 0.10f, 1f);
        int eyeR = wow ? 6 : 4;
        pm.fillCircle(21, 25, eyeR);
        pm.fillCircle(43, 25, eyeR);

        if (angry) {
            // ابروهای اخم: سرِ داخلی (سمتِ بینی) پایین‌تر است
            pm.drawLine(14, 15, 26, 21);
            pm.drawLine(14, 16, 26, 22);
            pm.drawLine(50, 15, 38, 21);
            pm.drawLine(50, 16, 38, 22);
        }

        // دهان
        if (wow) {
            pm.fillCircle(32, 45, 8); // دهانِ بازِ گرد برای تعجب
        } else if (angry) {
            drawArc(pm, 32, 56, 12, 200f, 340f, 2); // قوسِ رو‌به‌بالا = اخم
        } else {
            drawArc(pm, 32, 36, 12, 15f, 165f, 2);  // قوسِ رو‌به‌پایین = لبخند
        }
        return pm;
    }

    /** قوس با چسبیدنِ خط‌های کوتاهِ پشت‌سرهم (فقط drawLine) تا به متدهای اضافیِ Pixmap وابسته نباشیم. */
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
