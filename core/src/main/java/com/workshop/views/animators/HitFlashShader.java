package com.workshop.views.animators;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.g2d.Batch;
import com.badlogic.gdx.graphics.glutils.ShaderProgram;

/**
 * ابزار مشترک برای فلشِ سفیدِ لحظه‌ی ضربه‌خوردنِ گیاه/زامبی/قبر.
 *
 * چرا این کلاس لازم شد: روش قبلی این بود که با batch.setColor(r,g,b,a) یک رنگِ بزرگ‌تر از ۱
 * (مثلاً ۱٫۶) روی رنگ ست شود تا رنگِ اسپرایت «روشن‌تر» دیده شود. این روش عملاً هیچ اثری نداشت،
 * چون Batch.setColor(...) در نهایت com.badlogic.gdx.graphics.Color.set(...) را صدا می‌زند و
 * آن متد مقادیر را به بازه‌ی [0,1] کلمپ می‌کند — یعنی ۱٫۶ همیشه به ۱٫۰ (بدون هیچ تغییری در رنگ)
 * تبدیل می‌شد. از طرفی حتی بدونِ این باگ، «ضرب‌رنگ» (multiply tint) اصلاً نمی‌تواند رنگی را از
 * رنگِ اصلیِ خودش روشن‌تر/سفیدتر کند؛ حداکثرِ اثرش برابر با خودِ رنگِ اصلی است، نه بیشتر.
 *
 * برای همین، فلشِ واقعاً «سفید» با یک شیدرِ اختصاصی پیاده شده که رنگِ هر پیکسل را (با حفظِ‌ آلفا/
 * شکلِ اسپرایت) کاملاً به سفید تبدیل می‌کند. این شیدر فقط در لحظه‌ی رسمِ اسپرایتِ درحالِ فلش روی
 * batch ست می‌شود و بلافاصله بعد از رسم به حالتِ پیش‌فرض (null = شیدرِ استاندارد SpriteBatch)
 * برمی‌گردد؛ پس روی بقیه‌ی رسم‌های صفحه (تایل‌ها، بقیه‌ی گیاه‌ها/زامبی‌ها، پرتابه‌ها و ...) هیچ اثری‌ ندارد.
 */
public final class HitFlashShader {

    private static final String VERTEX_SHADER =
            "attribute vec4 a_position;\n"
            + "attribute vec4 a_color;\n"
            + "attribute vec2 a_texCoord0;\n"
            + "uniform mat4 u_projTrans;\n"
            + "varying vec4 v_color;\n"
            + "varying vec2 v_texCoords;\n"
            + "void main() {\n"
            + "    v_color = a_color;\n"
            + "    v_color.a = v_color.a * (255.0 / 254.0);\n"
            + "    v_texCoords = a_texCoord0;\n"
            + "    gl_Position = u_projTrans * a_position;\n"
            + "}\n";

    // نکته: نتیجه‌ی این فرگمنت‌شیدر عمداً مستقل از رنگِ اصلیِ بافت است (فقط شکل/آلفا از بافت گرفته
    // می‌شود) تا همیشه واقعاً «سفیدِ خالص» دیده شود، نه فقط یک رنگِ روشن‌ترِ نزدیک به سفید
    private static final String FRAGMENT_SHADER =
            "#ifdef GL_ES\n"
            + "#define LOWP lowp\n"
            + "precision mediump float;\n"
            + "#else\n"
            + "#define LOWP\n"
            + "#endif\n"
            + "varying LOWP vec4 v_color;\n"
            + "varying vec2 v_texCoords;\n"
            + "uniform sampler2D u_texture;\n"
            + "void main() {\n"
            + "    vec4 texColor = texture2D(u_texture, v_texCoords);\n"
            + "    gl_FragColor = vec4(1.0, 1.0, 1.0, texColor.a * v_color.a);\n"
            + "}\n";

    private static ShaderProgram shader;
    private static boolean loggedFailure = false;

    private HitFlashShader() {
    }

    private static ShaderProgram getShader() {
        if (shader == null) {
            shader = new ShaderProgram(VERTEX_SHADER, FRAGMENT_SHADER);
            if (!shader.isCompiled() && !loggedFailure) {
                loggedFailure = true;
                Gdx.app.error("HitFlashShader", "Shader compile failed: " + shader.getLog());
            }
        }
        return shader;
    }

    /**
     * شیدرِ فلشِ سفید را روی batch فعال می‌کند. باید بلافاصله بعد از رسم با {@link #end(Batch)}
     * به حالتِ پیش‌فرض برگردانده شود تا روی بقیه‌ی رسم‌های صحنه اثر نگذارد.
     */
    public static void begin(Batch batch) {
        ShaderProgram program = getShader();
        if (program.isCompiled()) {
            batch.setShader(program);
        }
    }

    /** بازگرداندنِ batch به شیدرِ پیش‌فرضِ خودش. */
    public static void end(Batch batch) {
        batch.setShader(null);
    }
}
