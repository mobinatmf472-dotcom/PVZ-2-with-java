package com.workshop.views.ui;

import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.scenes.scene2d.ui.Label;
import com.badlogic.gdx.scenes.scene2d.ui.Skin;
import com.badlogic.gdx.scenes.scene2d.ui.TextButton;
import com.badlogic.gdx.utils.ObjectSet;

/**
 * ‫بزرگ‌کردنِ سراسریِ فونتِ متن‌های منوها (به‌ویژه متنِ دکمه‌ها).‬
 * <p>
 * ‫دو لایه دارد، چون در LibGDX این دو حالت مستقل از همند:‬
 * <ol>
 *   <li>{@link #apply(Skin)}: ‫مقیاسِ خودِ BitmapFont های اسکین را بالا می‌برد؛ این روی هر متنی اثر دارد‬
 *       ‫که خودش setFontScale صدا نزده باشد (یعنی بیشترِ Label ها و همهٔ TextButton های اسکین).‬</li>
 *   <li>{@link #scale(float)}: ‫برای جاهایی که عمدا setFontScale می‌زنیم. در LibGDX وقتی Label.setFontScale‬
 *       ‫صدا زده شود، مقیاسِ دادهٔ فونت نادیده گرفته می‌شود (جایگزین می‌شود، ضرب نمی‌شود)؛‬
 *       ‫پس آن مقدارها را باید دستی از اینجا رد کرد.‬</li>
 * </ol>
 */
public final class UiFonts {

    /** ‫ضریبِ بزرگ‌شدنِ همهٔ متن‌ها.‬ */
    public static final float TEXT_SCALE = 1.35f;

    /** ‫متنِ دکمه‌ها کمی بیشتر از بقیه بزرگ می‌شود (درخواستِ خودِ کاربر).‬ */
    public static final float BUTTON_SCALE = 1.5f;

    /** ‫سقف، تا متن از دکمه بیرون نزند.‬ */
    private static final float MAX_SCALE = 1.15f;

    private static boolean applied = false;

    private UiFonts() {
    }

    /**
     * ‫فونت‌های اسکین را یک‌بار برای همیشه بزرگ می‌کند.‬
     * <p>
     * ‫هر BitmapFont فقط یک‌بار مقیاس می‌خورد (با ObjectSet تکراری‌ها حذف می‌شوند)، وگرنه یک فونتِ‬
     * ‫مشترک بینِ چند استایل، چند بار ضرب می‌شد و غیرقابل‌خواندن بزرگ می‌شد.‬
     */
    public static void apply(Skin skin) {
        if (applied || skin == null) return;
        applied = true;

        ObjectSet<BitmapFont> seen = new ObjectSet<>();
        try {
            for (BitmapFont font : skin.getAll(BitmapFont.class).values()) {
                enlarge(font, seen, TEXT_SCALE);
            }
        } catch (Exception ignored) {
            // ‫اسکین ممکن است فونتِ مستقلی ثبت نکرده باشد؛ مهم نیست، استایل‌ها پایین پوشش داده می‌شوند.‬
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

    /**
     * ‫مقیاسِ دستیِ یک Label را با همان نسبتِ سراسری بزرگ می‌کند (با سقف).‬
     */
    public static float scale(float base) {
        return Math.min(base * TEXT_SCALE, MAX_SCALE);
    }

    /** ‫همان، ولی با ضریبِ دکمه‌ها.‬ */
    public static float buttonScale(float base) {
        return Math.min(base * BUTTON_SCALE, MAX_SCALE);
    }
}
