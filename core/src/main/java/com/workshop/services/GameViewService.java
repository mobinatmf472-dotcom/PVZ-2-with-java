package com.workshop.services;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.files.FileHandle;
import com.badlogic.gdx.graphics.*;
import com.badlogic.gdx.graphics.g2d.*;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.math.Matrix4;
import com.badlogic.gdx.math.Vector2;
import com.workshop.models.Game;
import com.workshop.models.gameModels.CurrentGameData;
import com.workshop.models.gameModels.entities.*;
import com.workshop.models.gameModels.entities.bowlingWallNut.*;
import com.workshop.models.gameModels.entities.projectile.*;
import com.workshop.models.gameModels.entities.tiles.Tile;
import com.workshop.models.gameModels.entities.zombies.Zombie;
import com.workshop.models.gameModels.enums.*;
import com.workshop.views.GameView;
import com.workshop.views.animators.*;
import com.workshop.views.inputHandlers.GameInputHandler;
import com.workshop.views.pam.*;
import com.workshop.views.ui.UiAssets;
import java.util.*;
import java.util.function.IntSupplier;
import java.util.function.Supplier;

public class GameViewService {

    private static final float PLANT_Y_OFFSET_PIXELS = 15f;
    private static final float TORNADO_EFFECT_ANCHOR_LIFT_TILES = 0.5f;
    private static final String SHOVEL_CURSOR_PATH = "Exports/shovel.png";
    private static final String PLANT_FOOD_CURSOR_PATH = "Exports/plantfood.png";
    private static final String BRAIN_IMAGE_PATH = "brain.png";
    private static final String RED_X_IMAGE_NAME = "red_X.png";
    private static final float BRAIN_SIZE_TILES = 0.9f;
    private static final float BRAIN_LEFT_OFFSET_FACTOR = 0.95f;
    private static final Color BRAIN_EATEN_TINT = new Color(1f, 1f, 1f, 0.35f);
    private final GameView gameView;
    private final SpriteBatch batch;
    private final ShapeRenderer shapeRenderer;
    private final Texture whitePixel;
    private final OrthographicCamera camera;
    private final HandleMapServices mapServices;
    private final PlantAnimator plantAnimator;
    private final ZombieAnimator zombieAnimator;
    private final CollectibleAnimator collectibleAnimator;
    private final ProjectileAnimator projectileAnimator;
    private final LawnMoverAnimator lawnMoverAnimator;
    private final IceWindAnimator iceWindAnimator;
    private boolean redLineForced;
    private Supplier<PlantType> couchPlantCursorFn;
    private Supplier<ZombieType> couchZombieCursorFn;
    private IntSupplier couchZombieRowFn;
    private IntSupplier couchZombieColFn;
    private Supplier<PlantType> izombiePlantCursorFn;
    private Supplier<ZombieType> izombieZombieCursorFn;
    private GameInputHandler inputHandler;
    private final Map<Zombie, Float> tornadoEffectStateTimes = new HashMap<>();
    private Texture shovelCursorTexture;
    private Texture plantFoodCursorTexture;
    private boolean[] brainRowStates;
    private Texture brainTexture;
    private boolean brainTextureTried = false;
    private float cursorAnimTime = 0f;

    public GameViewService(GameView gameView, SpriteBatch batch, ShapeRenderer shapeRenderer, Texture whitePixel,
            OrthographicCamera camera, HandleMapServices mapServices,
            PlantAnimator plantAnimator, ZombieAnimator zombieAnimator, CollectibleAnimator collectibleAnimator,
            ProjectileAnimator projectileAnimator, LawnMoverAnimator lawnMoverAnimator,
            IceWindAnimator iceWindAnimator) {
        this.gameView = gameView;
        this.batch = batch;
        this.shapeRenderer = shapeRenderer;
        this.whitePixel = whitePixel;
        this.camera = camera;
        this.mapServices = mapServices;
        this.plantAnimator = plantAnimator;
        this.zombieAnimator = zombieAnimator;
        this.collectibleAnimator = collectibleAnimator;
        this.projectileAnimator = projectileAnimator;
        this.lawnMoverAnimator = lawnMoverAnimator;
        this.iceWindAnimator = iceWindAnimator;
        shovelCursorTexture = tryLoadTexture(SHOVEL_CURSOR_PATH);
        plantFoodCursorTexture = tryLoadTexture(PLANT_FOOD_CURSOR_PATH);
    }

    public void setInputHandler(GameInputHandler inputHandler) {
        this.inputHandler = inputHandler;
    }

    public void setRedLineForced(boolean v) {
        this.redLineForced = v;
    }

    public void setCouchPlayCursors(Supplier<PlantType> plantFn, Supplier<ZombieType> zombieFn,
            IntSupplier rowFn, IntSupplier colFn) {
        couchPlantCursorFn = plantFn;
        couchZombieCursorFn = zombieFn;
        couchZombieRowFn = rowFn;
        couchZombieColFn = colFn;
    }

    public void setIZombiePlantCursorFn(Supplier<PlantType> fn) {
        izombiePlantCursorFn = fn;
    }

    public void setIZombieZombieCursorFn(Supplier<ZombieType> fn) {
        izombieZombieCursorFn = fn;
    }

    public void setBrainRowStates(boolean[] brainRowStates) {
        this.brainRowStates = brainRowStates;
    }

    private Texture tryLoadTexture(String internalPath) {
        try {
            FileHandle file = Gdx.files.internal(internalPath);
            if (file.exists()) {
                return new Texture(file);
            }
        } catch (Exception ignored) {
        }
        return null;
    }

    public void renderTileBowlingWallNuts(Tile tile, CurrentGameData gameData, float delta) {
        if (tile.getBowlingWallNuts() == null) return;
        for (BowlingWallNut walnut : tile.getBowlingWallNuts()) {
            Vector2 position = walnut.getPosition();
            if (position == null) continue;
            float x = mapServices.getBoardOriginX() + mapServices.scaleModelXToWorld(position.x);
            float y = gameView.boardYForModelY(position.y);
            if (!PamAssets.isEnabled()) continue;
            PlantType visualType = (walnut instanceof BigWallNut) ? PlantType.TALL_NUT : PlantType.WALL_NUT;
            CreatureAssets.PamRef ref = CreatureAssets.forPlant(visualType);
            if (ref == null) continue;
            var clip = PamAssets.player().getClip(ref.path, ref.clip);
            if (clip == null) continue;
            var bounds = PamAssets.player().bounds(ref.path, ref.clip);
            float tileSize = mapServices.getTileWidth();
            float scale = 1f;
            if (bounds != null && bounds.width > 0 && bounds.height > 0) {
                scale = Math.min(tileSize * 0.8f / bounds.width, tileSize * 0.8f / bounds.height);
            }
            float rotationDegrees = (walnut.getPosition().x + walnut.getPosition().y) * 1.5f;
            Color oldColor = batch.getColor().cpy();
            if (walnut instanceof ExplotionalWallNut) batch.setColor(1f, 0.55f, 0.35f, 1f);
            Matrix4 oldTransform = batch.getTransformMatrix().cpy();
            Matrix4 newTransform = oldTransform.cpy();
            newTransform.translate(x + tileSize / 2f, y + tileSize / 2f - 30, 0);
            newTransform.rotate(0, 0, 1, rotationDegrees);
            newTransform.scale(scale, scale, 1f);
            batch.setTransformMatrix(newTransform);
            PamAssets.player().draw(batch, clip, gameData.getElapsedTime(), 0, 0, true);
            batch.setTransformMatrix(oldTransform);
            batch.setColor(oldColor);
        }
    }

    public void renderRedLine() {
        if (!redLineForced) return;

        int redLineColumn = 3;
        Gdx.gl.glEnable(GL20.GL_BLEND);
        Gdx.gl.glBlendFunc(GL20.GL_SRC_ALPHA, GL20.GL_ONE_MINUS_SRC_ALPHA);
        shapeRenderer.setProjectionMatrix(camera.combined);
        shapeRenderer.begin(ShapeRenderer.ShapeType.Filled);

        shapeRenderer.setColor(1f, 0f, 0f, 0.6f);
        float lineX = redLineColumn * 100 + 400 - 30;
        float lineWidth = 4f;
        float boardHeight = 9 * 100 - 350;
        float cutFromBottom = 60f;
        shapeRenderer.rect(
            lineX - (lineWidth / 2f),
            20 + cutFromBottom,
            lineWidth,
            boardHeight - cutFromBottom
        );

        shapeRenderer.end();
        Gdx.gl.glDisable(GL20.GL_BLEND);
    }

    public void renderIceWinds(CurrentGameData gameData, float delta) {
        for (IceWind iceWind : gameData.getIceWinds()) {
            if (iceWind == null || iceWind.isDestroyed()) continue;

            Vector2 position = iceWind.getPosition();
            if (position == null) continue;

            int row = iceWind.getRow();
            float x = mapServices.getBoardOriginX() + mapServices.scaleModelXToWorld(position.x);
            float y = gameView.boardYForRow(row) + mapServices.getTileHeight() / 2f;

            float stateTime = gameView.nextStateTime(iceWind, "moving", delta);
            iceWindAnimator.drawIceWind(batch, iceWind, stateTime, x, y);
        }
    }

    public void renderTornadoEffects(CurrentGameData gameData, float delta) {
        Set<Zombie> stillInTornado = new HashSet<>();

        for (Zombie zombie : gameData.getZombies()) {
            if (!zombie.isInTornado()) continue;
            stillInTornado.add(zombie);

            Vector2 position = zombie.getPosition();
            if (position == null) continue;

            int row = zombie.getRow();
            float x = mapServices.getBoardOriginX() + mapServices.scaleModelXToWorld(position.x);
            float y = gameView.boardYForRow(row)
                + mapServices.scaleModelYToWorld(position.y - row * HandleMapServices.MODEL_UNITS_PER_TILE)
                + mapServices.getTileHeight() * TORNADO_EFFECT_ANCHOR_LIFT_TILES;

            float stateTime = tornadoEffectStateTimes.getOrDefault(zombie, 0f) + delta;
            tornadoEffectStateTimes.put(zombie, stateTime);

            zombieAnimator.drawTornadoEffect(batch, stateTime, x, y);
        }

        tornadoEffectStateTimes.keySet().retainAll(stillInTornado);
    }

    public void renderRowLawnMower(CurrentGameData gameData, int row, float delta) {
        for (LawnMover lawnMover : gameData.getLawnMovers()) {
            if (lawnMover == null || lawnMover.getLine() != row) continue;
            Vector2 position = lawnMover.getPosition();
            if (position == null) continue;

            float x = mapServices.getBoardOriginX() + mapServices.scaleModelXToWorld(position.x);
            float y = gameView.boardYForRow(row) + mapServices.getTileHeight() / 2f;

            float stateTime = gameView.nextStateTime(lawnMover, lawnMover.getState().name(), delta);
            lawnMoverAnimator.drawLawnMower(batch, lawnMover, stateTime, x, y);
        }
    }

    private boolean isLobbedZombieProjectile(Projectile projectile) {
        return projectile instanceof ZombieProjectile && projectile.isLobbed();
    }

    public void renderLobbedZombieProjectiles(CurrentGameData gameData, float delta) {
        for (Projectile projectile : gameData.getProjectiles()) {
            if (!isLobbedZombieProjectile(projectile)) continue;
            Vector2 position = projectile.getPosition();
            if (position == null) continue;

            float x = mapServices.getBoardOriginX() + mapServices.scaleModelXToWorld(position.x);
            float heightOffset = mapServices.scaleModelYToWorld(projectile.getHeightAboveGround());

            float y = mapServices.getBoardOriginY()
                + Game.ROWS * mapServices.getTileHeight()
                - mapServices.scaleModelYToWorld(position.y)
                + heightOffset
                + PLANT_Y_OFFSET_PIXELS;

            float stateTime = gameView.nextStateTime(projectile, projectile.getProjectileState().name(), delta);
            projectileAnimator.drawProjectile(batch, projectile, stateTime, x, y);
        }
    }

    public void renderRowSuns(CurrentGameData gameData, int row, float delta) {
        for (Sun sun : gameData.getSunsOnFloor()) {
            Tile tile = sun.getTile();
            Vector2 position = sun.getPosition();
            if (tile == null || position == null || tile.getRow() != row) continue;

            float x = mapServices.xForCol(tile.getCol()) + mapServices.getTileWidth() / 2f;
            float y = gameView.boardYForRow(row) + mapServices.getTileHeight() / 2f
                + mapServices.scaleModelYToWorld(row * HandleMapServices.MODEL_UNITS_PER_TILE - position.y);

            float stateTime = gameView.nextStateTime(sun, sun.getSunState().name(), delta);
            collectibleAnimator.drawSun(batch, sun, stateTime, delta, x, y);
        }
    }

    public void renderRowPlantFood(CurrentGameData gameData, int row, float delta) {
        for (PlantFoodDrop food : gameData.getPlantFoodDrops()) {
            Tile tile = food.getTile();
            Vector2 position = food.getPosition();
            if (tile == null || position == null || tile.getRow() != row) continue;

            float x = mapServices.xForCol(tile.getCol()) + mapServices.getTileWidth() / 2f;
            float y = gameView.boardYForRow(row) + mapServices.getTileHeight() / 2f
                + mapServices.scaleModelYToWorld(row * HandleMapServices.MODEL_UNITS_PER_TILE - position.y);

            float stateTime = gameView.nextStateTime(food, food.getState().name(), delta);
            collectibleAnimator.drawPlantFood(batch, food, stateTime, x, y);
        }
    }

    public void renderInteractionHighlight() {
        if (inputHandler == null || inputHandler.getMode() == GameInputHandler.Mode.NONE) return;
        int[] hover = currentHoverTile();
        if (hover == null) return;
        int row = hover[0];
        int col = hover[1];
        if (col >= Game.PLAYABLE_COLS) return;
        Gdx.gl.glEnable(GL20.GL_BLEND);
        Gdx.gl.glBlendFunc(GL20.GL_SRC_ALPHA, GL20.GL_ONE_MINUS_SRC_ALPHA);
        shapeRenderer.setProjectionMatrix(camera.combined);
        shapeRenderer.begin(ShapeRenderer.ShapeType.Filled);

        shapeRenderer.setColor(1f, 1f, 1f, 0.15f);
        shapeRenderer.rect(mapServices.getBoardOriginX(), gameView.boardYForRow(row),
            mapServices.getBoardWidth(), mapServices.getTileHeight());
        shapeRenderer.rect(mapServices.xForCol(col), mapServices.getBoardOriginY(),
            mapServices.getTileWidth(), mapServices.getBoardHeight());

        shapeRenderer.setColor(1f, 1f, 1f, 0.35f);
        shapeRenderer.rect(mapServices.xForCol(col), gameView.boardYForRow(row),
            mapServices.getTileWidth(), mapServices.getTileHeight());
        shapeRenderer.end();
        Gdx.gl.glDisable(GL20.GL_BLEND);
    }

    private int[] currentHoverTile() {
        Vector2 mouse = gameView.screenToWorld(Gdx.input.getX(), Gdx.input.getY());
        return gameView.worldToTile(mouse.x, mouse.y);
    }

    public void renderCouchPlayCursors(float delta) {
        if (couchPlantCursorFn == null) return;

        PlantType selPlant = couchPlantCursorFn.get();
        if (selPlant != null) {
            Vector2 mouse = gameView.screenToWorld(Gdx.input.getX(), Gdx.input.getY());
            plantAnimator.drawPlant(batch, selPlant, "idle", cursorAnimTime, mouse.x, mouse.y);
        }

        ZombieType selZombie = couchZombieCursorFn != null ? couchZombieCursorFn.get() : null;
        if (selZombie != null) {
            Vector2 mouse = gameView.screenToWorld(Gdx.input.getX(), Gdx.input.getY());
            zombieAnimator.drawZombie(batch, selZombie, "idle", cursorAnimTime, mouse.x, mouse.y);
        }
    }

    public void renderCursorAttachment(float delta) {
        cursorAnimTime += delta;
        Vector2 mouse = gameView.screenToWorld(Gdx.input.getX(), Gdx.input.getY());
        boolean drewPlant = false;
        boolean drewZombie = false;
        if (inputHandler != null) {
            GameInputHandler.Mode mode = inputHandler.getMode();
            if (mode == GameInputHandler.Mode.PLANT) {
                PlantType selected = inputHandler.getSelectedPlantType();
                if (selected != null) {
                    plantAnimator.drawPlant(batch, selected, "idle", cursorAnimTime, mouse.x, mouse.y);
                    drewPlant = true;
                }
            } else if (mode == GameInputHandler.Mode.ZOMBIE_HAND) {
                ZombieType selectedZombie = inputHandler.getSelectedZombieType();
                if (selectedZombie != null) {
                    zombieAnimator.drawZombie(batch, selectedZombie, "idle", cursorAnimTime, mouse.x, mouse.y);
                    drewZombie = true;
                }
            } else if (mode == GameInputHandler.Mode.SHOVEL) {
                if (shovelCursorTexture != null) {
                    batch.draw(shovelCursorTexture, mouse.x - 30f, mouse.y - 30f, 60f, 60f);
                } else {
                    batch.setColor(0.5f, 0.35f, 0.2f, 0.9f);
                    batch.draw(whitePixel, mouse.x - 20f, mouse.y - 20f, 40f, 40f);
                    batch.setColor(1f, 1f, 1f, 1f);
                }
            } else if (mode == GameInputHandler.Mode.PLANT_FOOD) {
                if (plantFoodCursorTexture != null) {
                    batch.draw(plantFoodCursorTexture, mouse.x - 30f, mouse.y - 30f, 60f, 60f);
                } else {
                    batch.setColor(0.2f, 0.8f, 0.2f, 0.9f);
                    batch.draw(whitePixel, mouse.x - 20f, mouse.y - 20f, 40f, 40f);
                    batch.setColor(1f, 1f, 1f, 1f);
                }
            }
        }
        if (!drewPlant && izombiePlantCursorFn != null) {
            PlantType plant = izombiePlantCursorFn.get();
            if (plant != null) {
                plantAnimator.drawPlant(batch, plant, "idle", cursorAnimTime, mouse.x, mouse.y);
            }
        }
        if (!drewZombie && izombieZombieCursorFn != null) {
            ZombieType zombie = izombieZombieCursorFn.get();
            if (zombie != null) {
                zombieAnimator.drawZombie(batch, zombie, "idle", cursorAnimTime, mouse.x, mouse.y);
            }
        }
    }

    private List<BowlingWallNut> collectBowlingNuts(Tile[][] board) {
        List<BowlingWallNut> nuts = new ArrayList<>();
        if (board == null) return nuts;
        for (int row = 0; row < board.length; row++) {
            for (int col = 0; col < board[row].length; col++) {
                Tile tile = board[row][col];
                if (tile == null || tile.getBowlingWallNuts() == null) continue;
                for (BowlingWallNut nut : tile.getBowlingWallNuts()) {
                    if (nut != null && nut.getPosition() != null) nuts.add(nut);
                }
            }
        }
        return nuts;
    }

    public void renderBowlingGuides(CurrentGameData gameData) {
        List<BowlingWallNut> nuts = collectBowlingNuts(gameData.getGamePlay());
        if (nuts.isEmpty()) return;
        float tileSize = mapServices.getTileWidth();
        Gdx.gl.glEnable(GL20.GL_BLEND);
        Gdx.gl.glBlendFunc(GL20.GL_SRC_ALPHA, GL20.GL_ONE_MINUS_SRC_ALPHA);
        shapeRenderer.setProjectionMatrix(camera.combined);
        shapeRenderer.begin(ShapeRenderer.ShapeType.Filled);
        for (int index = 0; index < nuts.size(); index++) {
            drawNutGuide(nuts.get(index), tileSize);
        }
        shapeRenderer.end();
        Gdx.gl.glDisable(GL20.GL_BLEND);
    }

    private void drawNutGuide(BowlingWallNut nut, float tileSize) {
        Vector2 position = nut.getPosition();
        float centerX = mapServices.getBoardOriginX() + mapServices.scaleModelXToWorld(position.x) + tileSize / 2f;
        float centerY = gameView.boardYForModelY(position.y) + tileSize / 2f - 30f;
        Color guideColor;
        if (nut instanceof ExplotionalWallNut) guideColor = new Color(1f, 0.55f, 0.3f, 1f);
        else if (nut instanceof BigWallNut) guideColor = new Color(1f, 0.86f, 0.35f, 1f);
        else guideColor = new Color(0.95f, 0.97f, 1f, 1f);
        shapeRenderer.setColor(guideColor.r, guideColor.g, guideColor.b, 0.20f);
        shapeRenderer.circle(centerX, centerY - tileSize * 0.18f, tileSize * 0.30f, 24);
        float dirX = nut.getVelocityX();
        float dirY = nut.getVelocityY();
        float length = (float) Math.sqrt(dirX * dirX + dirY * dirY);
        if (length < 0.001f) return;
        dirX /= length;
        dirY /= length;
        float stepX = mapServices.scaleModelXToWorld(dirX * 22f);
        float stepY = -mapServices.scaleModelYToWorld(dirY * 22f);
        int dashes = Math.max(3, 7 - nut.getHitCount());
        for (int dash = 0; dash < dashes; dash++) {
            float startX = centerX + stepX * (dash + 0.6f);
            float startY = centerY + stepY * (dash + 0.6f);
            float endX = centerX + stepX * (dash + 1.15f);
            float endY = centerY + stepY * (dash + 1.15f);
            float alpha = 0.75f * (1f - (float) dash / dashes);
            shapeRenderer.setColor(guideColor.r, guideColor.g, guideColor.b, alpha);
            shapeRenderer.rectLine(startX, startY, endX, endY, Math.max(3f, tileSize * 0.045f));
        }
    }

    public void renderBrainColumn() {
        if (brainRowStates == null) return;
        Texture brain = brainTexture();
        TextureRegion cross = UiAssets.region(UiAssets.DANGER_ROOM, RED_X_IMAGE_NAME);
        if (brain == null && cross == null) return;
        float tileWidth = mapServices.getTileWidth();
        float tileHeight = mapServices.getTileHeight();
        float size = Math.min(tileWidth, tileHeight) * BRAIN_SIZE_TILES;
        float x = mapServices.getBoardOriginX() - size * BRAIN_LEFT_OFFSET_FACTOR;

        int rows = Math.min(Game.ROWS, brainRowStates.length);
        for (int row = 0; row < rows; row++) {
            float y = gameView.boardYForRow(row) + (tileHeight - size) / 2f;
            boolean eaten = brainRowStates[row];

            if (brain != null) {
                batch.setColor(eaten ? BRAIN_EATEN_TINT : Color.WHITE);
                batch.draw(brain, x, y, size, size);
                batch.setColor(Color.WHITE);
            }
            if (eaten && cross != null) {
                float crossSize = size * 0.78f;
                batch.draw(cross, x + (size - crossSize) / 2f, y + (size - crossSize) / 2f, crossSize, crossSize);
            }
        }
    }

    private Texture brainTexture() {
        if (!brainTextureTried) {
            brainTextureTried = true;
            brainTexture = tryLoadTexture(BRAIN_IMAGE_PATH);
            if (brainTexture == null) brainTexture = tryLoadTexture("assets/" + BRAIN_IMAGE_PATH);
            if (brainTexture == null) {
                System.out.println("GameView: brain art not found (" + BRAIN_IMAGE_PATH + ")");
            }
        }
        return brainTexture;
    }

    public void dispose() {
        if (brainTexture != null) brainTexture.dispose();
        if (shovelCursorTexture != null) shovelCursorTexture.dispose();
        if (plantFoodCursorTexture != null) plantFoodCursorTexture.dispose();
    }
}
