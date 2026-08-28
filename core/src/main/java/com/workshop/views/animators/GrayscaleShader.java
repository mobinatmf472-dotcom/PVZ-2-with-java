package com.workshop.views.animators;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.g2d.Batch;
import com.badlogic.gdx.graphics.glutils.ShaderProgram;

/**
 * شیدر سیاه‌وسفید برای آیکون Imitater: همان انیمیشن idle گیاه کپی‌شده، بدون رنگ.
 * رنگِ batch (مثلاً تینت زردِ انتخاب) همچنان روی خاکستری ضرب می‌شود.
 */
public final class GrayscaleShader {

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
            + "    float gray = dot(texColor.rgb, vec3(0.299, 0.587, 0.114));\n"
            + "    gl_FragColor = vec4(vec3(gray) * v_color.rgb, texColor.a * v_color.a);\n"
            + "}\n";

    private static ShaderProgram shader;
    private static boolean loggedFailure = false;

    private GrayscaleShader() {
    }

    private static ShaderProgram getShader() {
        if (shader == null) {
            shader = new ShaderProgram(VERTEX_SHADER, FRAGMENT_SHADER);
            if (!shader.isCompiled() && !loggedFailure) {
                loggedFailure = true;
                Gdx.app.error("GrayscaleShader", "Shader compile failed: " + shader.getLog());
            }
        }
        return shader;
    }

    public static void begin(Batch batch) {
        ShaderProgram program = getShader();
        if (program.isCompiled()) {
            batch.setShader(program);
        }
    }

    public static void end(Batch batch) {
        batch.setShader(null);
    }
}
