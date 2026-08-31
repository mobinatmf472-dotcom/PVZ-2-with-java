package com.workshop.views.animators;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.g2d.Batch;
import com.badlogic.gdx.math.Rectangle;
import com.workshop.models.gameModels.entities.LawnMover;
import com.workshop.models.gameModels.enums.LawnMoverState;
import com.workshop.services.HandleMapServices;
import pvz.libpvz.pam.ClipRef;
import pvz.libpvz.pam.PamPlayer;

import java.util.HashMap;
import java.util.Map;


public class LawnMoverAnimator {

    private static final String CLIP_IDLE = "idle";
    private static final String CLIP_RUNNING = "transition";


    private final Map<String, ClipRef> lawnMoverAnimations = new HashMap<>();

    private final Map<String, Rectangle> lawnMoverBounds = new HashMap<>();

    private final PamPlayer pamPlayer;
    private final HandleMapServices mapServices;

    public LawnMoverAnimator(PamPlayer pamPlayer, HandleMapServices mapServices) {
        this.pamPlayer = pamPlayer;
        this.mapServices = mapServices;
        loadAllAnimations();
    }

    private void loadAllAnimations() {
        String pamPath = getPamPathForLawnMover();
        if (pamPath == null) return;

        try {
            pamPlayer.loadSync(pamPath);

            ClipRef idleClip = tryGetClip(pamPath, CLIP_IDLE);
            if (idleClip != null) {
                lawnMoverAnimations.put(CLIP_IDLE, idleClip);
                putBoundsIfValid(pamPath, CLIP_IDLE);
            }

            ClipRef runningClip = tryGetClip(pamPath, CLIP_RUNNING);
            if (runningClip != null) {
                lawnMoverAnimations.put(CLIP_RUNNING, runningClip);
                putBoundsIfValid(pamPath, CLIP_RUNNING);
            }
        } catch (Exception e) {
            Gdx.app.error("LawnMoverAnimator", "Could not load PAM for lawn mower: " + pamPath, e);
        }
    }

    private ClipRef tryGetClip(String pamPath, String clipName) {
        try {
            return pamPlayer.getClip(pamPath, clipName);
        } catch (IllegalArgumentException e) {
            return null;
        }
    }


    private void putBoundsIfValid(String pamPath, String clipKey) {
        try {
            Rectangle bounds = pamPlayer.bounds(pamPath, clipKey);
            if (bounds != null && bounds.width > 0 && bounds.height > 0) {
                lawnMoverBounds.put(clipKey, bounds);
            }
        } catch (Exception e) {
            Gdx.app.error("LawnMoverAnimator", "Could not read bounds for " + clipKey + ": " + pamPath, e);
        }
    }


    private float scaleXFor(String clipKey) {
        return UniversalPamScale.scaleX(pamPlayer, mapServices);
    }

    private float scaleYFor(String clipKey) {
        return UniversalPamScale.scaleY(pamPlayer, mapServices);
    }


    public void drawLawnMower(Batch batch, LawnMover lawnMover, float stateTime, float x, float y) {
        if (lawnMover == null || lawnMover.isDestroyed()) return;

        String clipKey = resolveClipKey(lawnMover.getState());
        ClipRef clip = lawnMoverAnimations.getOrDefault(clipKey, lawnMoverAnimations.get(CLIP_IDLE));
        if (clip == null) return;

        String usedClipKey = lawnMoverAnimations.containsKey(clipKey) ? clipKey : CLIP_IDLE;
        pamPlayer.draw(batch, clip, stateTime, x, y,
            scaleXFor(usedClipKey), scaleYFor(usedClipKey), true, null);
    }


    public void drawLawnMower(Batch batch, LawnMoverState state, float stateTime, float x, float y) {
        String clipKey = resolveClipKey(state);
        ClipRef clip = lawnMoverAnimations.getOrDefault(clipKey, lawnMoverAnimations.get(CLIP_IDLE));
        if (clip == null) return;

        String usedClipKey = lawnMoverAnimations.containsKey(clipKey) ? clipKey : CLIP_IDLE;
        pamPlayer.draw(batch, clip, stateTime, x, y,
            scaleXFor(usedClipKey), scaleYFor(usedClipKey), true, null);
    }

    private String resolveClipKey(LawnMoverState state) {
        if (state == LawnMoverState.RUNNING) return CLIP_RUNNING;
        return CLIP_IDLE;
    }


    private String getPamPathForLawnMover() {
        return "768/FULL/MOWERS/MOWER_MODERN/MOWER_MODERN.PAM";
    }
}
