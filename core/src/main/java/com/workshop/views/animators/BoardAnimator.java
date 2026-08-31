package com.workshop.views.animators;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.g2d.Batch;
import com.badlogic.gdx.math.Matrix4;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.scenes.scene2d.utils.ScissorStack;
import com.badlogic.gdx.utils.viewport.Viewport;
import com.workshop.models.Game;
import com.workshop.models.gameChapters.AdventureManager;
import com.workshop.models.gameChapters.BigWaveBeachChapter;
import com.workshop.models.gameChapters.Chapter;
import com.workshop.models.gameModels.CurrentGameData;
import com.workshop.models.gameModels.entities.tiles.Tile;
import com.workshop.models.gameModels.enums.TileType;
import com.workshop.services.HandleMapServices;
import pvz.libpvz.pam.ClipRef;
import pvz.libpvz.pam.PamPlayer;

import java.util.HashMap;
import java.util.Map;


public class BoardAnimator {


    private static final String COASTLINE_PAM_PATH = "768/FULL/BACKGROUNDS/WATER_TIDE_LINE/WATER_TIDE_LINE.PAM";
    private static final String COASTLINE_CLIP_NAME = "idle";


    private static final float COASTLINE_ANIMATION_SCALE = 0.25f;


    private static final String WATER_ON_LAND_PAM_PATH = "768/FULL/BACKGROUNDS/WATER_UNDERLAYER/WATER_UNDERLAYER.PAM";
    private static final String WATER_ON_LAND_CLIP_NAME = "Water";


    private final PamPlayer pamPlayer;


    private final TileAnimator tileAnimator;

    private ClipRef coastlineClip;
    private ClipRef waterOnLandClip;


    private float coastlineStateTime = 0f;
    private float waterOnLandStateTime = 0f;


    private final Map<Object, Float> tileStateTimes = new HashMap<>();

    public BoardAnimator(PamPlayer pamPlayer) {
        this.pamPlayer = pamPlayer;
        this.tileAnimator = new TileAnimator(pamPlayer);
        loadBoardAnimations();
    }

    private void loadBoardAnimations() {
        coastlineClip = loadClip(COASTLINE_PAM_PATH, COASTLINE_CLIP_NAME, "COASTLINE");
        waterOnLandClip = loadClip(WATER_ON_LAND_PAM_PATH, WATER_ON_LAND_CLIP_NAME, "WATER_ON_LAND");
    }


    private ClipRef loadClip(String pamPath, String clipName, String debugLabel) {
        if (pamPath == null || clipName == null) return null;

        try {
            pamPlayer.loadSync(pamPath);
        } catch (Exception e) {
            Gdx.app.error("BoardAnimator", "Could not load PAM for " + debugLabel + ": " + pamPath, e);
            return null;
        }

        try {
            ClipRef clip = pamPlayer.getClip(pamPath, clipName);
            if (clip == null) {
                Gdx.app.error("BoardAnimator", "PAM loaded but clip '" + clipName + "' was not found for "
                    + debugLabel + ": " + pamPath);
            }
            return clip;
        } catch (Exception e) {
            Gdx.app.error("BoardAnimator", "PAM loaded but clip '" + clipName + "' was not found for "
                + debugLabel + ": " + pamPath, e);
            return null;
        }
    }


    public void drawBoard(Batch batch, CurrentGameData gameData, HandleMapServices mapServices,
                          Viewport viewport, float delta) {
        Tile[][] board = gameData.getGamePlay();


        drawWaterOnLand(batch, board, mapServices, viewport, delta);
        drawTileAnimations(batch, board, mapServices, delta);
        runClippedToBoard(batch, mapServices, viewport, () -> drawCoastline(batch, mapServices, delta));
    }


    private void runClippedToBoard(Batch batch, HandleMapServices mapServices, Viewport viewport, Runnable drawAction) {
        runClippedToRegion(batch, viewport,
            mapServices.getBoardOriginX(), mapServices.getBoardOriginY(),
            mapServices.getBoardWidth(), mapServices.getBoardHeight(), drawAction);
    }


    private void runClippedToRegion(Batch batch, Viewport viewport, float x, float y, float width, float height,
                                    Runnable drawAction) {
        Rectangle clipBounds = new Rectangle(x, y, width, height);
        Rectangle scissors = new Rectangle();
        ScissorStack.calculateScissors(viewport.getCamera(), viewport.getScreenX(), viewport.getScreenY(),
            viewport.getScreenWidth(), viewport.getScreenHeight(), batch.getTransformMatrix(), clipBounds, scissors);

        batch.flush();
        ScissorStack.pushScissors(scissors);
        drawAction.run();
        batch.flush();
        ScissorStack.popScissors();
    }


    private void drawWaterOnLand(Batch batch, Tile[][] board, HandleMapServices mapServices, Viewport viewport,
                                 float delta) {
        if (waterOnLandClip == null) return;

        int firstWaterCol = findFirstWaterColumn(board);
        if (firstWaterCol < 0) return;

        float tileWidth = mapServices.getTileWidth();
        int waterColumnCount = Game.PLAYABLE_COLS - firstWaterCol;
        float widthWorld = waterColumnCount * tileWidth;
        float heightWorld = Game.ROWS * mapServices.getTileHeight();


        float windowX = mapServices.getBoardOriginX() + mapServices.getBoardWidth() - widthWorld;
        float windowY = mapServices.getBoardOriginY();


        float anchorX = mapServices.getBoardOriginX() + mapServices.getBoardWidth();
        float anchorY = windowY + heightWorld / 2f;
        float scaleY = heightWorld / HandleMapServices.MODEL_UNITS_PER_TILE;

        waterOnLandStateTime += delta;


        runClippedToRegion(batch, viewport, windowX, windowY, widthWorld, heightWorld, () ->
            drawScaledClip(batch, waterOnLandClip, waterOnLandStateTime, anchorX, anchorY, 1f, scaleY));
    }


    private int findFirstWaterColumn(Tile[][] board) {
        for (int col = 0; col < Game.PLAYABLE_COLS; col++) {
            Tile tile = board[0][col];
            if (tile != null && tile.getType() == TileType.WATER) {
                return col;
            }
        }
        return -1;
    }


    private void drawTileAnimations(Batch batch, Tile[][] board, HandleMapServices mapServices, float delta) {
        for (int row = 0; row < Game.ROWS; row++) {
            for (int col = 0; col < Game.TOTAL_COLS; col++) {
                Tile tile = board[row][col];
                if (tile == null || !tileAnimator.hasAnyAnimation(tile)) continue;

                float x = mapServices.xForCol(tile.getCol()) + mapServices.getTileWidth() / 2f;
                float y = rowToY(mapServices, tile.getRow()) + mapServices.getTileHeight() / 2f;

                float scaleX = mapServices.getTileWidth() / HandleMapServices.MODEL_UNITS_PER_TILE;
                float scaleY = mapServices.getTileHeight() / HandleMapServices.MODEL_UNITS_PER_TILE;
                boolean needsScale = Math.abs(scaleX - 1f) > 0.001f || Math.abs(scaleY - 1f) > 0.001f;

                Matrix4 oldTransform = null;
                if (needsScale) {
                    oldTransform = batch.getTransformMatrix().cpy();
                    batch.setTransformMatrix(oldTransform.cpy()
                        .translate(x, y, 0)
                        .scale(scaleX, scaleY, 1f)
                        .translate(-x, -y, 0));
                }

                float stateTime = nextTileStateTime(tile, delta);
                tileAnimator.drawTile(batch, tile, stateTime, x, y);

                if (needsScale) {
                    batch.setTransformMatrix(oldTransform);
                }
            }
        }
    }

    private float nextTileStateTime(Tile tile, float delta) {
        float updated = tileStateTimes.getOrDefault(tile, 0f) + delta;
        tileStateTimes.put(tile, updated);
        return updated;
    }


    private void drawCoastline(Batch batch, HandleMapServices mapServices, float delta) {
        if (coastlineClip == null) return;
        if (!isBigWaveBeachChapterActive()) return;


        int furthestReachableWaterColumn = Game.PLAYABLE_COLS - BigWaveBeachChapter.MAX_WATER_COLUMNS;
        if (furthestReachableWaterColumn < 0 || furthestReachableWaterColumn >= Game.PLAYABLE_COLS) return;


        float heightWorld = Game.ROWS * mapServices.getTileHeight();
        float widthWorld = mapServices.getTileWidth();

        float x = mapServices.xForCol(furthestReachableWaterColumn) + 15.0f;
        float y = mapServices.getBoardOriginY() + heightWorld / 2f;

        coastlineStateTime += delta;
        drawStretchedClip(batch, coastlineClip, coastlineStateTime, x, y, widthWorld, heightWorld, COASTLINE_ANIMATION_SCALE);
    }

    private boolean isBigWaveBeachChapterActive() {
        Chapter chapter = AdventureManager.getInstance().getCurrentChapter();
        return chapter instanceof BigWaveBeachChapter;
    }


    private void drawStretchedClip(Batch batch, ClipRef clip, float stateTime, float x, float y,
                                   float widthWorld, float heightWorld) {
        drawStretchedClip(batch, clip, stateTime, x, y, widthWorld, heightWorld, 1f);
    }


    private void drawStretchedClip(Batch batch, ClipRef clip, float stateTime, float x, float y,
                                   float widthWorld, float heightWorld, float extraScale) {
        float scaleX = (widthWorld / HandleMapServices.MODEL_UNITS_PER_TILE) * extraScale;
        float scaleY = (heightWorld / HandleMapServices.MODEL_UNITS_PER_TILE) * extraScale;
        drawScaledClip(batch, clip, stateTime, x, y, scaleX, scaleY);
    }


    private void drawScaledClip(Batch batch, ClipRef clip, float stateTime, float x, float y,
                                float scaleX, float scaleY) {
        boolean needsScale = Math.abs(scaleX - 1f) > 0.001f || Math.abs(scaleY - 1f) > 0.001f;

        Matrix4 oldTransform = null;
        if (needsScale) {
            oldTransform = batch.getTransformMatrix().cpy();
            batch.setTransformMatrix(oldTransform.cpy()
                .translate(x, y, 0)
                .scale(scaleX, scaleY, 1f)
                .translate(-x, -y, 0));
        }

        pamPlayer.draw(batch, clip, stateTime, x, y, true);

        if (needsScale) {
            batch.setTransformMatrix(oldTransform);
        }
    }

    private float rowToY(HandleMapServices mapServices, int row) {
        return mapServices.getBoardOriginY() + (Game.ROWS - 1 - row) * mapServices.getTileHeight();
    }
}
