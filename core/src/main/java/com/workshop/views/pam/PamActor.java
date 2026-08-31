package com.workshop.views.pam;

import com.badlogic.gdx.graphics.g2d.Batch;
import com.badlogic.gdx.math.Matrix4;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.scenes.scene2d.Actor;
import pvz.libpvz.pam.ClipRef;


public class PamActor extends Actor {


    private static final int MAX_RESOLVE_TRIES = 120;

    private final String[] candidatePaths;
    private int pathIndex = 0;

    private String pamPath;
    private final String clipName;
    private final boolean loop;

    private ClipRef clip;
    private Rectangle bounds;
    private float stateTime = 0f;
    private float verticalAnchorFix = 0f;
    private int resolveTries = 0;

    private boolean frozen = false;

    private boolean clipUnavailable = false;

    public PamActor(String pamPath, String clipName) {
        this(pamPath, clipName, true);
    }

    public PamActor(String pamPath, String clipName, boolean loop) {
        this.candidatePaths = new String[]{pamPath};
        this.pamPath = pamPath;
        this.clipName = clipName;
        this.loop = loop;
    }


    public PamActor(CreatureAssets.PamRef ref) {
        this(ref, ref.clip);
    }

    public PamActor(CreatureAssets.PamRef ref, String clipName) {
        this.candidatePaths = ref.allPaths();
        this.pamPath = this.candidatePaths.length > 0 ? this.candidatePaths[0] : null;
        this.clipName = clipName;
        this.loop = true;
    }


    private void advancePathOrGiveUp(String reason) {
        pathIndex++;
        if (pathIndex < candidatePaths.length) {
            System.out.println("PamActor: '" + pamPath + "' unusable (" + reason
                + ") - falling back to " + candidatePaths[pathIndex]);
            pamPath = candidatePaths[pathIndex];
            resolveTries = 0;
        } else {
            clipUnavailable = true;
        }
    }


    public boolean isPlaying() {
        return clip != null && !clipUnavailable;
    }


    public PamActor setStatic(boolean value) {
        this.frozen = value;
        return this;
    }


    public PamActor setVerticalAnchorFix(float pixels) {
        this.verticalAnchorFix = pixels;
        return this;
    }

    @Override
    public void act(float delta) {
        super.act(delta);
        if (!PamAssets.isEnabled()) return;

        if (clip == null && !clipUnavailable) {
            resolveTries++;
            String resolved = PamAssets.resolveClipName(pamPath, clipName);
            if (resolved == null) {

                advancePathOrGiveUp("file missing or broken");
                return;
            }
            try {
                ClipRef candidate = PamAssets.player().getClip(pamPath, resolved);
                if (candidate != null) {
                    clip = candidate;
                    bounds = PamAssets.player().bounds(pamPath, resolved);
                } else if (resolveTries >= MAX_RESOLVE_TRIES) {
                    System.err.println("PamActor: giving up on " + pamPath + " ('" + resolved
                        + "') after " + resolveTries + " tries.");
                    advancePathOrGiveUp("no clip after " + resolveTries + " tries");
                    return;
                } else {

                    return;
                }
            } catch (Exception e) {
                if (resolveTries >= MAX_RESOLVE_TRIES) {
                    System.err.println("PamActor: could not load " + pamPath + " ('" + resolved + "'): " + e);
                    advancePathOrGiveUp("load error");
                }
                return;
            }
        }
        if (!frozen) stateTime += delta;
    }

    @Override
    public void draw(Batch batch, float parentAlpha) {
        if (!PamAssets.isEnabled() || clip == null || clipUnavailable) return;

        float cellW = getWidth();
        float cellH = getHeight();


        float scale = 1f;
        if (bounds != null && bounds.width > 0 && bounds.height > 0) {
            float margin = 0.85f;
            scale = Math.min(cellW * margin / bounds.width, cellH * margin / bounds.height);
        }

        Matrix4 oldTransform = batch.getTransformMatrix().cpy();
        Matrix4 newTransform = oldTransform.cpy();
        newTransform.translate(getX() + cellW / 2f, getY() + cellH / 2f + verticalAnchorFix, 0);
        newTransform.scale(scale, scale, 1f);
        batch.setTransformMatrix(newTransform);

        PamAssets.player().draw(batch, clip, stateTime, 0, 0, loop);

        batch.setTransformMatrix(oldTransform);
    }
}
