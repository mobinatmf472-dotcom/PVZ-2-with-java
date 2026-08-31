package com.workshop.views.animators;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.g2d.Batch;
import com.badlogic.gdx.math.Rectangle;
import com.workshop.models.gameModels.entities.IceWind;
import com.workshop.services.HandleMapServices;
import pvz.libpvz.pam.ClipRef;
import pvz.libpvz.pam.PamPlayer;


public class IceWindAnimator {


    private static final String ICE_WIND_PAM_PATH = "768/FULL/EFFECTS/FROSTBITE_CHILL_WIND/FROSTBITE_CHILL_WIND.PAM";
    private static final String ICE_WIND_CLIP_NAME = "animation";


    private static final float ICE_WIND_ANIMATION_SCALE = 0.6f;

    private ClipRef iceWindClip;


    private Rectangle iceWindBounds;

    private final PamPlayer pamPlayer;
    private final HandleMapServices mapServices;

    public IceWindAnimator(PamPlayer pamPlayer, HandleMapServices mapServices) {
        this.pamPlayer = pamPlayer;
        this.mapServices = mapServices;
        loadIceWindClip();
    }


    private void loadIceWindClip() {
        if (ICE_WIND_PAM_PATH == null || ICE_WIND_CLIP_NAME == null) return;
        try {
            pamPlayer.loadSync(ICE_WIND_PAM_PATH);
            iceWindClip = tryGetClip(ICE_WIND_PAM_PATH, ICE_WIND_CLIP_NAME);
            if (iceWindClip != null) {
                Rectangle bounds = pamPlayer.bounds(ICE_WIND_PAM_PATH, ICE_WIND_CLIP_NAME);
                if (bounds != null && bounds.width > 0 && bounds.height > 0) iceWindBounds = bounds;
            }
        } catch (Exception e) {
            Gdx.app.error("IceWindAnimator", "Could not load ice wind PAM: " + ICE_WIND_PAM_PATH, e);
        }
    }

    private ClipRef tryGetClip(String pamPath, String clipName) {
        try {
            return pamPlayer.getClip(pamPath, clipName);
        } catch (Exception e) {
            return null;
        }
    }


    public void drawIceWind(Batch batch, IceWind iceWind, float stateTime, float x, float y) {
        if (iceWind == null || iceWind.isDestroyed() || iceWindClip == null) return;


        float baseScaleX = UniversalPamScale.scaleX(pamPlayer, mapServices);
        float baseScaleY = UniversalPamScale.scaleY(pamPlayer, mapServices);
        pamPlayer.draw(batch, iceWindClip, stateTime, x, y,
            baseScaleX * ICE_WIND_ANIMATION_SCALE,
            baseScaleY * ICE_WIND_ANIMATION_SCALE, true, null);
    }
}
