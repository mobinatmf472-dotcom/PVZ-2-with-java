package com.workshop.views.animators;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.g2d.Batch;
import com.badlogic.gdx.math.Matrix4;
import com.workshop.models.gameModels.entities.tiles.Tile;
import com.workshop.models.gameModels.enums.Direction;
import com.workshop.models.gameModels.enums.TileType;
import pvz.libpvz.pam.ClipRef;
import pvz.libpvz.pam.PamPlayer;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;


public class TileAnimator {


    public enum SpecialTileKind {
        SLIPPERY_UP,
        SLIPPERY_DOWN,
        NECROMANCY,
        LOW_BEACH
    }


    private final Map<SpecialTileKind, ClipRef> clips = new EnumMap<>(SpecialTileKind.class);


    private static final float LOW_BEACH_ANIMATION_SCALE = 0.4f;

    private final PamPlayer pamPlayer;

    public TileAnimator(PamPlayer pamPlayer) {
        this.pamPlayer = pamPlayer;
        loadAllTileAnimations();
    }


    private String getPamPathFor(SpecialTileKind kind) {
        switch (kind) {
            case SLIPPERY_UP:
                return "768/FULL/EFFECTS/TILESLIDER_ICEAGE_UP/TILESLIDER_ICEAGE_UP.PAM";
            case SLIPPERY_DOWN:
                return "768/FULL/EFFECTS/TILESLIDER_ICEAGE_DOWN/TILESLIDER_ICEAGE_DOWN.PAM";
            case NECROMANCY:
                return "768/FULL/EFFECTS/SCORCHED_EARTH_TILE/SCORCHED_EARTH_TILE.PAM";
            case LOW_BEACH:
                return "768/FULL/WORLDMAP/BEACH/ANIM20/ANIM20.PAM";
            default:
                return null;
        }
    }

    private String getClipNameFor(SpecialTileKind kind) {
        switch (kind) {
            case SLIPPERY_UP, SLIPPERY_DOWN, LOW_BEACH:
                return "idle";
            case NECROMANCY:
                return "animation2";
            default:
                return null;
        }
    }


    private void loadAllTileAnimations() {
        for (SpecialTileKind kind : SpecialTileKind.values()) {
            String pamPath = getPamPathFor(kind);
            String clipName = getClipNameFor(kind);
            if (pamPath == null || clipName == null) continue;

            try {
                pamPlayer.loadSync(pamPath);
            } catch (Exception e) {

                Gdx.app.error("TileAnimator", "Could not load PAM for " + kind + ": " + pamPath, e);
                continue;
            }

            ClipRef clip = tryGetClip(pamPath, clipName);
            if (clip != null) {
                clips.put(kind, clip);
            } else {
                Gdx.app.error("TileAnimator", "PAM loaded but clip '" + clipName + "' was not found for "
                    + kind + ": " + pamPath);
            }
        }
    }


    private ClipRef tryGetClip(String pamPath, String clipName) {
        try {
            return pamPlayer.getClip(pamPath, clipName);
        } catch (Exception e) {
            return null;
        }
    }


    public boolean hasAnimationFor(SpecialTileKind kind) {
        return clips.get(kind) != null;
    }


    private List<SpecialTileKind> resolveKinds(Tile tile) {
        List<SpecialTileKind> kinds = new ArrayList<>();
        if (tile.getType() == TileType.SLIPPERY) {


            Direction slipDirection = tile.getSlipDirection();
            if (slipDirection == Direction.UP) {
                kinds.add(SpecialTileKind.SLIPPERY_UP);
            } else if (slipDirection == Direction.DOWN) {
                kinds.add(SpecialTileKind.SLIPPERY_DOWN);
            }
        }
        if (tile.getType() == TileType.NECROMANCY) kinds.add(SpecialTileKind.NECROMANCY);
        if (tile.isLowBeach()) kinds.add(SpecialTileKind.LOW_BEACH);
        return kinds;
    }


    public void drawTile(Batch batch, Tile tile, float stateTime, float x, float y) {
        for (SpecialTileKind kind : resolveKinds(tile)) {
            ClipRef clip = clips.get(kind);
            if (clip == null) continue;
            drawClipForKind(batch, kind, clip, stateTime, x, y);
        }
    }


    public void drawTileKind(Batch batch, SpecialTileKind kind, float stateTime, float x, float y) {
        ClipRef clip = clips.get(kind);
        if (clip == null) return;
        drawClipForKind(batch, kind, clip, stateTime, x, y);
    }


    private void drawClipForKind(Batch batch, SpecialTileKind kind, ClipRef clip, float stateTime, float x, float y) {
        float extraScale = getExtraScaleFor(kind);
        boolean needsExtraScale = Math.abs(extraScale - 1f) > 0.001f;

        Matrix4 oldTransform = null;
        if (needsExtraScale) {
            oldTransform = batch.getTransformMatrix().cpy();
            batch.setTransformMatrix(oldTransform.cpy()
                .translate(x, y, 0)
                .scale(extraScale, extraScale, 1f)
                .translate(-x, -y, 0));
        }

        pamPlayer.draw(batch, clip, stateTime, x, y, true);

        if (needsExtraScale) {
            batch.setTransformMatrix(oldTransform);
        }
    }


    private float getExtraScaleFor(SpecialTileKind kind) {
        if (kind == SpecialTileKind.LOW_BEACH) return LOW_BEACH_ANIMATION_SCALE;
        return 1f;
    }


    public boolean hasAnyAnimation(Tile tile) {
        for (SpecialTileKind kind : resolveKinds(tile)) {
            if (clips.get(kind) != null) return true;
        }
        return false;
    }
}
