package com.workshop.views.animators;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.g2d.Batch;
import com.badlogic.gdx.graphics.glutils.ShaderProgram;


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
