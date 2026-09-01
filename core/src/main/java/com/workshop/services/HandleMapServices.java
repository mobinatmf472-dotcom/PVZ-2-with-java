package com.workshop.services;

import com.badlogic.gdx.graphics.g2d.Batch;
import com.badlogic.gdx.maps.MapLayer;
import com.badlogic.gdx.maps.MapObject;
import com.badlogic.gdx.maps.MapObjects;
import com.badlogic.gdx.maps.objects.RectangleMapObject;
import com.badlogic.gdx.maps.tiled.TiledMap;
import com.badlogic.gdx.maps.tiled.TmxMapLoader;
import com.badlogic.gdx.maps.tiled.renderers.OrthogonalTiledMapRenderer;
import com.badlogic.gdx.math.Rectangle;
import com.workshop.models.Game;

public class HandleMapServices {

    public static final String GAME_PLAY_OBJECT_TYPE = "game play";
    public static final String TYPE_PROPERTY_KEY = "type";


    public static final float MODEL_UNITS_PER_TILE = 100f;

    private TiledMap tiledMap;
    private OrthogonalTiledMapRenderer renderer;

    private float boardOriginX;
    private float boardOriginY;
    private float tileWidth;
    private float tileHeight;
    private Rectangle gamePlayBounds;
    private Rectangle spawnColumnBounds;


    public void loadMap(String internalPath, Batch batch) {
        dispose();
        tiledMap = new TmxMapLoader().load(internalPath);
        renderer = new OrthogonalTiledMapRenderer(tiledMap, batch);
        computeBoardGeometry();
    }

    private void computeBoardGeometry() {
        RectangleMapObject gamePlayObject = findGamePlayObject();
        if (gamePlayObject == null) {
            throw new IllegalStateException(
                    "نقشه‌ی Tiled فاقد آبجکت مستطیلی با پراپرتی type=\"" + GAME_PLAY_OBJECT_TYPE + "\" است");
        }

        Rectangle rect = gamePlayObject.getRectangle();
        gamePlayBounds = rect;

        boardOriginX = rect.x;
        boardOriginY = rect.y;
        tileWidth = rect.width / Game.PLAYABLE_COLS;
        tileHeight = rect.height / Game.ROWS;


        spawnColumnBounds = new Rectangle(rect.x + rect.width, rect.y, tileWidth, rect.height);
    }


    private RectangleMapObject findGamePlayObject() {
        for (MapLayer layer : tiledMap.getLayers()) {
            MapObjects objects = layer.getObjects();
            for (MapObject object : objects) {
                if (!(object instanceof RectangleMapObject)) continue;
                Object typeValue = object.getProperties().get(TYPE_PROPERTY_KEY);
                if (typeValue != null && GAME_PLAY_OBJECT_TYPE.equalsIgnoreCase(String.valueOf(typeValue))) {
                    return (RectangleMapObject) object;
                }
            }
        }
        return null;
    }


    public float getTileWidth() {
        return tileWidth;
    }

    public float getTileHeight() {
        return tileHeight;
    }

    public float getBoardOriginX() {
        return boardOriginX;
    }

    public float getBoardOriginY() {
        return boardOriginY;
    }

    public Rectangle getGamePlayBounds() {
        return gamePlayBounds;
    }

    public Rectangle getSpawnColumnBounds() {
        return spawnColumnBounds;
    }

    public float xForCol(int col) {
        return boardOriginX + col * tileWidth;
    }

    public float getBoardWidth() {
        return Game.PLAYABLE_COLS * tileWidth;
    }

    public float getBoardHeight() {
        return Game.ROWS * tileHeight;
    }

    public float getTotalWidthWithSpawnColumn() {
        return Game.TOTAL_COLS * tileWidth;
    }


    public float scaleModelXToWorld(float modelX) {
        return modelX * (tileWidth / MODEL_UNITS_PER_TILE);
    }

    public float scaleModelYToWorld(float modelY) {
        return modelY * (tileHeight / MODEL_UNITS_PER_TILE);
    }


    public float getEntityScaleX() {
        return tileWidth / MODEL_UNITS_PER_TILE;
    }

    public float getEntityScaleY() {
        return tileHeight / MODEL_UNITS_PER_TILE;
    }



    public OrthogonalTiledMapRenderer getRenderer() {
        return renderer;
    }

    public TiledMap getTiledMap() {
        return tiledMap;
    }


    public float getMapPixelWidth() {
        if (tiledMap == null) return 0f;
        Integer widthInTiles = tiledMap.getProperties().get("width", Integer.class);
        Integer tileWidthPx = tiledMap.getProperties().get("tilewidth", Integer.class);
        if (widthInTiles == null || tileWidthPx == null) return 0f;
        return widthInTiles * tileWidthPx;
    }

    public float getMapPixelHeight() {
        if (tiledMap == null) return 0f;
        Integer heightInTiles = tiledMap.getProperties().get("height", Integer.class);
        Integer tileHeightPx = tiledMap.getProperties().get("tileheight", Integer.class);
        if (heightInTiles == null || tileHeightPx == null) return 0f;
        return heightInTiles * tileHeightPx;
    }

    public void dispose() {
        if (renderer != null) {
            renderer.dispose();
            renderer = null;
        }
        if (tiledMap != null) {
            tiledMap.dispose();
            tiledMap = null;
        }
    }
}
