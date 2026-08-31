package com.workshop.views.animators;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.Pixmap;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.Batch;
import com.workshop.models.Vase;
import com.workshop.services.HandleMapServices;
import com.workshop.views.pam.VaseAssets;
import pvz.libpvz.pam.ClipRef;
import pvz.libpvz.pam.PamPlayer;

import java.util.EnumMap;
import java.util.HashMap;
import java.util.Map;


public class VaseAnimator {

    private static final String CLIP_IDLE = "idle";


    private static final String[] IDLE_CLIP_CANDIDATES = {
            "idle", "animation", "main", "vase", "intact", "unbroken",
    };

    private final Map<Vase.Type, ClipRef> vaseClips = new EnumMap<>(Vase.Type.class);

    private final PamPlayer pamPlayer;
    private final HandleMapServices mapServices;


    private final Map<Vase.Type, Texture> fallbackTextures = new EnumMap<>(Vase.Type.class);

    public VaseAnimator(PamPlayer pamPlayer, HandleMapServices mapServices) {
        this.pamPlayer = pamPlayer;
        this.mapServices = mapServices;
        loadAllAnimations();
    }

    private void loadAllAnimations() {
        for (Vase.Type type : Vase.Type.values()) {
            String pamPath = VaseAssets.pathFor(type);
            if (pamPath == null) continue;




            boolean loadFailed = false;
            try {
                pamPlayer.loadSync(pamPath);
            } catch (Exception e) {
                loadFailed = true;
            }

            ClipRef clip = tryGetClipAny(pamPath, IDLE_CLIP_CANDIDATES);
            if (clip != null) {
                vaseClips.put(type, clip);
            } else if (loadFailed) {
                Gdx.app.error("VaseAnimator", "Could not load PAM for vase " + type + ": " + pamPath
                        + " — فایل در این مسیر پیدا نشد");
            } else {
                Gdx.app.error("VaseAnimator", "PAM loaded but no clip matched for vase " + type + ": " + pamPath
                        + " — نام کلیپ داخل PAM با کاندیدها نمی‌خواند");
            }
        }
    }

    private ClipRef tryGetClipAny(String pamPath, String... clipNames) {
        for (String name : clipNames) {
            try {
                ClipRef clip = pamPlayer.getClip(pamPath, name);
                if (clip != null) return clip;
            } catch (Exception e) {

            }
        }
        return null;
    }


    public void drawVase(Batch batch, Vase vase, float stateTime, float x, float y) {
        if (vase == null || vase.isBroken()) return;

        Vase.Type type = vase.getType();
        ClipRef clip = type != null ? vaseClips.get(type) : null;



        if (clip == null) {
            for (ClipRef other : vaseClips.values()) {
                if (other != null) {
                    clip = other;
                    break;
                }
            }
        }

        if (clip == null) {
            drawFallback(batch, type, x, y);
            return;
        }

        pamPlayer.draw(batch, clip, stateTime, x, y,
                mapServices.getEntityScaleX(), mapServices.getEntityScaleY(), true, null);
    }


    private void drawFallback(Batch batch, Vase.Type type, float x, float y) {
        Texture texture = fallbackTexture(type);
        float w = mapServices.getTileWidth() * 0.62f;
        float h = mapServices.getTileHeight() * 0.72f;
        Color old = new Color(batch.getColor());
        batch.setColor(Color.WHITE);
        batch.draw(texture, x - w / 2f, y - h / 2f, w, h);
        batch.setColor(old);
    }

    private Texture fallbackTexture(Vase.Type type) {
        Vase.Type key = type != null ? type : Vase.Type.NORMAL;
        Texture cached = fallbackTextures.get(key);
        if (cached != null) return cached;

        int w = 56;
        int h = 72;
        Pixmap pixmap = new Pixmap(w, h, Pixmap.Format.RGBA8888);

        switch (key) {
            case PLANT_VASE -> pixmap.setColor(0.30f, 0.62f, 0.25f, 1f);
            case GARGANTUAR_VASE -> pixmap.setColor(0.45f, 0.25f, 0.55f, 1f);
            default -> pixmap.setColor(0.55f, 0.36f, 0.20f, 1f);
        }

        pixmap.fillCircle(w / 2, h / 2 + 10, w / 2 - 4);
        pixmap.fillRectangle(w / 2 - 12, 6, 24, 18);
        pixmap.setColor(0f, 0f, 0f, 0.35f);
        pixmap.drawRectangle(w / 2 - 12, 6, 24, 18);

        Texture texture = new Texture(pixmap);
        pixmap.dispose();
        fallbackTextures.put(key, texture);
        return texture;
    }

    public void dispose() {
        for (Texture texture : fallbackTextures.values()) {
            if (texture != null) texture.dispose();
        }
        fallbackTextures.clear();
        vaseClips.clear();
    }
}
