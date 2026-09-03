package com.workshop.views;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.files.FileHandle;
import com.badlogic.gdx.graphics.*;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.math.Matrix4;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.utils.viewport.FitViewport;
import com.badlogic.gdx.utils.viewport.Viewport;
import com.workshop.models.Game;
import com.workshop.models.Vase;
import com.workshop.models.gameChapters.AdventureManager;
import com.workshop.models.gameChapters.Chapter;
import com.workshop.models.gameModels.CurrentGameData;
import com.workshop.models.gameModels.entities.*;
import com.workshop.models.gameModels.entities.bowlingWallNut.BigWallNut;
import com.workshop.models.gameModels.entities.bowlingWallNut.BowlingWallNut;
import com.workshop.models.gameModels.entities.bowlingWallNut.ExplotionalWallNut;
import com.workshop.models.gameModels.entities.plants.Plant;
import com.workshop.models.gameModels.entities.projectile.PlantProjectile;
import com.workshop.models.gameModels.entities.projectile.Projectile;
import com.workshop.models.gameModels.entities.projectile.ZombieProjectile;
import com.workshop.models.gameModels.entities.tiles.Tile;
import com.workshop.models.gameModels.entities.zombies.Zombie;
import com.workshop.models.gameModels.enums.PlantType;
import com.workshop.models.gameModels.enums.ZombieType;
import com.workshop.services.GameViewService;
import com.workshop.services.HandleMapServices;
import com.workshop.services.SettingsService;
import com.workshop.views.animators.*;
import com.workshop.views.audio.AudioManager;
import com.workshop.views.hud.GameHud;
import com.workshop.views.inputHandlers.GameInputHandler;
import com.workshop.views.pam.CreatureAssets;
import com.workshop.views.pam.PamAssets;
import com.workshop.views.ui.UiAssets;
import pvz.libpvz.pam.PamPlayer;
import pvz.libpvz.textures.TextureBank;
import java.util.*;
import java.util.function.IntSupplier;
import java.util.function.Supplier;

public class GameView {

    private static final float WORLD_WIDTH = 1600f;
    private static final float WORLD_HEIGHT = 900f;
    private float effectiveWorldWidth = WORLD_WIDTH;
    private float effectiveWorldHeight = WORLD_HEIGHT;
    private static final float ZOMBIE_ANCHOR_LIFT_TILES = 0.25f;
    private static final float LOBBER_FOOD_LANDING_LIFT_TILES = 0.85f;
    private static final float NORMAL_LOB_LANDING_DROP_TILES = 0.3f;
    private static final float GRAVE_ANCHOR_LIFT_TILES = 0.15f;
    private static final float VASE_ANCHOR_LIFT_TILES = 0.12f;
    private static final float PLANT_Y_OFFSET_PIXELS = 15f;
    private final HandleMapServices mapServices = new HandleMapServices();
    private static final String MAPS_FOLDER = "maps/";
    private static final String MAPS_FILE_EXTENSION = ".tmx";
    private static final String FALLBACK_CHAPTER_NAME = "Ancient Egypt";
    private static final String SCORE_GAME_MAP_PATH = "maps/score game.tmx";
    private final SpriteBatch batch;
    private final ShapeRenderer shapeRenderer;
    private final Texture whitePixel;
    private final OrthographicCamera camera;
    private final Viewport viewport;
    private final TextureBank textureBank;
    private final PamPlayer pamPlayer;
    private final PlantAnimator plantAnimator;
    private final ZombieAnimator zombieAnimator;
    private final CollectibleAnimator collectibleAnimator;
    private final ProjectileAnimator projectileAnimator;
    private final LawnMoverAnimator lawnMoverAnimator;
    private final ObstacleAnimator obstacleAnimator;
    private final VaseAnimator vaseAnimator;
    private final BoardAnimator boardAnimator;
    private final IceWindAnimator iceWindAnimator;
    private final GameHud hud;
    private final GameViewService gameViewService;
    private final Map<Object, Float> stateTimes = new HashMap<>();
    private final Map<Object, String> lastStates = new HashMap<>();

    public GameView() {
        AudioManager.playGameMusic();
        batch = new SpriteBatch();
        shapeRenderer = new ShapeRenderer();

        Pixmap pixmap = new Pixmap(1, 1, Pixmap.Format.RGBA8888);
        pixmap.setColor(Color.WHITE);
        pixmap.fill();
        whitePixel = new Texture(pixmap);
        pixmap.dispose();

        loadMap(resolveMapPathForCurrentChapter());

        effectiveWorldWidth = mapServices.getMapPixelWidth() > 0 ? mapServices.getMapPixelWidth() : WORLD_WIDTH;
        effectiveWorldHeight = mapServices.getMapPixelHeight() > 0 ? mapServices.getMapPixelHeight() : WORLD_HEIGHT;

        camera = new OrthographicCamera();
        viewport = new FitViewport(effectiveWorldWidth, effectiveWorldHeight, camera);
        viewport.apply(true);

        FileHandle assetsFolder = resolveAssetsFolder();
        textureBank = new TextureBank("768", assetsFolder);
        pamPlayer = new PamPlayer(textureBank, assetsFolder);

        plantAnimator = new PlantAnimator(pamPlayer, mapServices);
        zombieAnimator = new ZombieAnimator(pamPlayer, mapServices);
        collectibleAnimator = new CollectibleAnimator(pamPlayer, mapServices);
        projectileAnimator = new ProjectileAnimator(pamPlayer, mapServices);
        lawnMoverAnimator = new LawnMoverAnimator(pamPlayer, mapServices);
        obstacleAnimator = new ObstacleAnimator(pamPlayer, mapServices);
        vaseAnimator = new VaseAnimator(pamPlayer, mapServices);
        boardAnimator = new BoardAnimator(pamPlayer);
        iceWindAnimator = new IceWindAnimator(pamPlayer, mapServices);

        hud = new GameHud(viewport, batch, effectiveWorldWidth, effectiveWorldHeight,
            plantAnimator, collectibleAnimator);

        gameViewService = new GameViewService(this, batch, shapeRenderer, whitePixel, camera, mapServices,
            plantAnimator, zombieAnimator, collectibleAnimator, projectileAnimator, lawnMoverAnimator,
            iceWindAnimator);
    }

    private FileHandle resolveAssetsFolder() {
        FileHandle assetsFolder = Gdx.files.internal("assets");
        if (!assetsFolder.child("RESOURCES.json").exists()) {
            FileHandle internalRoot = Gdx.files.internal("");
            if (internalRoot.child("RESOURCES.json").exists()) {
                return internalRoot;
            } else if (Gdx.files.local("assets/RESOURCES.json").exists()) {
                return Gdx.files.local("assets");
            }
        }
        return assetsFolder;
    }

    public void setInputHandler(GameInputHandler inputHandler) {
        gameViewService.setInputHandler(inputHandler);
        hud.setInputHandler(inputHandler);
    }

    public void setPauseClickListener(Runnable onPauseClicked) {
        hud.setPauseClickListener(onPauseClicked);
    }

    public void setRedLineForced(boolean v) {
        gameViewService.setRedLineForced(v);
    }

    public void setSunAmountOverride(java.util.function.IntSupplier fn) {
        hud.setSunAmountOverride(fn);
    }

    public void setSunCounterVisible(boolean v) {
        hud.setSunCounterVisible(v);
    }

    public void setCouchPlayCursors(Supplier<PlantType> plantFn,
                                    Supplier<ZombieType> zombieFn,
                                    IntSupplier rowFn, IntSupplier colFn) {
        gameViewService.setCouchPlayCursors(plantFn, zombieFn, rowFn, colFn);
    }

    public void setIZombiePlantCursorFn(Supplier<PlantType> fn) {
        gameViewService.setIZombiePlantCursorFn(fn);
    }

    public void setIZombieZombieCursorFn(Supplier<ZombieType> fn) {
        gameViewService.setIZombieZombieCursorFn(fn);
    }

    public void setToolButtonsVisible(boolean visible) {
        hud.setToolButtonsVisible(visible);
    }

    public void setBrainRowStates(boolean[] brainRowStates) {
        gameViewService.setBrainRowStates(brainRowStates);
    }

    public Stage getStage() {
        return hud.getStage();
    }

    public PamPlayer getPamPlayer() {
        return pamPlayer;
    }

    public void loadMap(String internalPath) {
        mapServices.loadMap(internalPath, batch);
    }

    private String resolveMapPathForCurrentChapter() {
        CurrentGameData activeGameData = CurrentGameData.getCurrentGameData();
        if (activeGameData != null && activeGameData.getCurrGame() != null
            && activeGameData.getCurrGame().isScoreGame() && SCORE_GAME_MAP_PATH != null) {
            return SCORE_GAME_MAP_PATH;
        }
        Chapter chapter = AdventureManager.getInstance().getCurrentChapter();
        if (chapter == null && !AdventureManager.getInstance().getChapters().isEmpty()) {
            chapter = AdventureManager.getInstance().getChapters().get(0);
        }
        String chapterName = (chapter != null) ? chapter.getChapterName() : FALLBACK_CHAPTER_NAME;
        return MAPS_FOLDER + chapterName + MAPS_FILE_EXTENSION;
    }

    public void showMessage(String text) {
        hud.showMessage(text);
    }

    public void showMessage(String text, Color color) {
        hud.showMessage(text, color);
    }

    public void showAnnouncement(String text) {
        hud.showAnnouncement(text);
    }

    public void showReadySetPlant() {
        hud.showReadySetPlant();
    }

    public void render(CurrentGameData gameData, float delta) {
        Gdx.gl.glClearColor(0f, 0f, 0f, 1f);
        Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT);

        batch.setColor(Color.WHITE);
        mapServices.getRenderer().setView(camera);
        mapServices.getRenderer().render();
        viewport.apply();

        gameViewService.renderInteractionHighlight();
        gameViewService.renderRedLine();
        textureBank.update();

        batch.setProjectionMatrix(camera.combined);
        batch.begin();
        if (gameData != null) {
            boardAnimator.drawBoard(batch, gameData, mapServices, viewport, delta);
            renderBoard(gameData, delta);
            gameViewService.renderIceWinds(gameData, delta);
            gameViewService.renderTornadoEffects(gameData, delta);
            gameViewService.renderBrainColumn();
            gameViewService.renderCursorAttachment(delta);
            gameViewService.renderCouchPlayCursors(delta);
        }
        batch.end();

        if (gameData != null) {
            hud.update(gameData, delta);
        }
        if (gameData != null) gameViewService.renderBowlingGuides(gameData);
        hud.render(delta);
    }

    private void renderBoard(CurrentGameData gameData, float delta) {
        Tile[][] board = gameData.getGamePlay();
        groupZombiesByRenderRow(gameData);

        for (int row = 0; row < Game.ROWS; row++) {
            for (int col = 0; col < Game.TOTAL_COLS; col++) {
                Tile tile = board[row][col];
                if (tile == null) continue;
                if (tile.hasCrater()) {
                    float craterX = mapServices.xForCol(tile.getCol());
                    float craterY = boardYForRow(tile.getRow());
                    batch.setColor(0.45f, 0.28f, 0.12f, 0.85f);
                    batch.draw(whitePixel, craterX, craterY, mapServices.getTileWidth(), mapServices.getTileHeight());
                    batch.setColor(Color.WHITE);
                }
                renderTileObstacles(tile, delta);
                renderTilePlants(tile, delta);
                gameViewService.renderTileBowlingWallNuts(tile, CurrentGameData.getCurrentGameData(), delta);
            }
            renderRowZombies(gameData, row, delta);
            gameViewService.renderRowLawnMower(gameData, row, delta);
            renderRowProjectiles(gameData, row, delta);
            gameViewService.renderRowSuns(gameData, row, delta);
            gameViewService.renderRowPlantFood(gameData, row, delta);
        }
        gameViewService.renderLobbedZombieProjectiles(gameData, delta);
    }

    private void renderTileObstacles(Tile tile, float delta) {
        Vase vase = tile.getVase();
        if (!tile.hasGrave() && !tile.hasBarrel() && vase == null) return;

        float x = mapServices.xForCol(tile.getCol()) + mapServices.getTileWidth() / 2f;
        float y = boardYForRow(tile.getRow()) + mapServices.getTileHeight() / 2f;

        Grave grave = tile.getGrave();
        if (grave != null) {
            grave.updateHitFlash(delta);
            float stateTime = nextStateTime(grave, "idle", delta);
            float graveY = y + mapServices.getTileHeight() * GRAVE_ANCHOR_LIFT_TILES;
            obstacleAnimator.drawGrave(batch, grave, "idle", stateTime, x, graveY);
        }
        Barrel barrel = tile.getBarrel();
        if (barrel != null) {
            float stateTime = nextStateTime(barrel, "idle", delta);
            obstacleAnimator.drawBarrel(batch, barrel, "idle", stateTime, x, y);
        }

        if (vase != null) {
            float stateTime = nextStateTime(vase, "idle", delta);
            float vaseY = y + mapServices.getTileHeight() * VASE_ANCHOR_LIFT_TILES;
            vaseAnimator.drawVase(batch, vase, stateTime, x, vaseY);
        }
    }

    private void renderTilePlants(Tile tile, float delta) {
        List<Plant> plants = new ArrayList<>(tile.getPlants());
        if (plants.isEmpty()) return;

        plants.sort(Comparator.comparingInt(this::stackPriority));

        for (Plant plant : plants) {
            Tile drawTile = plant.getDisplayTile() != null ? plant.getDisplayTile() : tile;
            float x = mapServices.xForCol(drawTile.getCol()) + mapServices.getTileWidth() / 2f;
            float y = boardYForRow(drawTile.getRow()) + mapServices.getTileHeight() / 2f + PLANT_Y_OFFSET_PIXELS;

            float effectiveDelta = plant.isFullyFrozen() ? 0f : delta;
            float stateTime = nextStateTime(plant, plantAnimator.resolveAnimStateKey(plant), effectiveDelta);
            plantAnimator.drawPlant(batch, plant, stateTime, x, y);
        }
    }

    private int stackPriority(Plant plant) {
        PlantType type = plant.getPlantType();
        if (type == PlantType.LILY_PAD) return 0;
        if (type == PlantType.PUMPKIN) return 2;
        return 1;
    }

    private final Map<Integer, List<Zombie>> zombiesByRenderRow = new HashMap<>();

    private void groupZombiesByRenderRow(CurrentGameData gameData) {
        for (List<Zombie> bucket : zombiesByRenderRow.values()) {
            bucket.clear();
        }
        for (Zombie zombie : gameData.getZombies()) {
            if (zombie == null || zombie.getPosition() == null) continue;
            int row = renderRowOf(zombie);
            List<Zombie> bucket = zombiesByRenderRow.get(row);
            if (bucket == null) {
                bucket = new ArrayList<>();
                zombiesByRenderRow.put(row, bucket);
            }
            bucket.add(zombie);
        }
    }

    private int renderRowOf(Zombie zombie) {
        Vector2 position = zombie.getPosition();
        int row = (int) Math.floor(position.y / HandleMapServices.MODEL_UNITS_PER_TILE);
        if (row < 0 || row >= Game.ROWS) row = zombie.getRow();
        if (row < 0) row = 0;
        if (row >= Game.ROWS) row = Game.ROWS - 1;
        return row;
    }

    private void renderRowZombies(CurrentGameData gameData, int row, float delta) {
        List<Zombie> rowZombies = zombiesByRenderRow.get(row);
        if (rowZombies == null || rowZombies.isEmpty()) return;

        for (Zombie zombie : rowZombies) {
            Vector2 position = zombie.getPosition();
            if (position == null || zombie.getRow() != row) continue;

            float x = mapServices.getBoardOriginX() + mapServices.scaleModelXToWorld(position.x);
            float heightOffset = mapServices.scaleModelYToWorld(zombie.getHeightAboveGround());
            float y = boardYForRow(row)
                + mapServices.scaleModelYToWorld(position.y - row * HandleMapServices.MODEL_UNITS_PER_TILE)
                + mapServices.getTileHeight() * ZOMBIE_ANCHOR_LIFT_TILES
                + heightOffset;

            float effectiveDelta = (zombie.isFrozenSolid() || zombie.isInTornado()) ? 0f : delta;
            float stateTime = nextStateTime(zombie, zombieAnimator.resolveAnimStateKey(zombie), effectiveDelta);
            zombieAnimator.drawZombie(batch, zombie, stateTime, x, y);
        }
    }

    private void renderRowProjectiles(CurrentGameData gameData, int row, float delta) {
        for (Projectile projectile : gameData.getProjectiles()) {
            Vector2 position = projectile.getPosition();
            if (position == null || projectile.getRow() != row) continue;
            if (isLobbedZombieProjectile(projectile)) continue;

            float x = mapServices.getBoardOriginX() + mapServices.scaleModelXToWorld(position.x);
            float heightOffset = mapServices.scaleModelYToWorld(projectile.getHeightAboveGround());
            float y;

            boolean bouncingPlantProjectile = projectile instanceof PlantProjectile
                && ((PlantProjectile) projectile).isBouncing();
            boolean crossRowLob = projectile instanceof PlantProjectile
                && ((PlantProjectile) projectile).isCrossRowLob();

            boolean smoothMultiRowProjectile = projectile instanceof PlantProjectile
                && ((PlantProjectile) projectile).isContinuousRowMovement();

            if (crossRowLob || bouncingPlantProjectile || smoothMultiRowProjectile) {
                y = mapServices.getBoardOriginY()
                    + Game.ROWS * mapServices.getTileHeight()
                    - mapServices.scaleModelYToWorld(position.y)
                    + heightOffset;
                if (crossRowLob) {
                    y += mapServices.getTileHeight() * LOBBER_FOOD_LANDING_LIFT_TILES;
                }
            } else {
                y = boardYForRow(row)
                    + mapServices.scaleModelYToWorld(position.y - row * HandleMapServices.MODEL_UNITS_PER_TILE)
                    + heightOffset;
                if (projectile.isLobbed() && projectile.hasLanded()) {
                    y -= mapServices.getTileHeight() * NORMAL_LOB_LANDING_DROP_TILES;
                }
            }

            if (projectile instanceof PlantProjectile && !bouncingPlantProjectile) {
                y += PLANT_Y_OFFSET_PIXELS;
            }

            float stateTime = nextStateTime(projectile, projectile.getProjectileState().name(), delta);
            projectileAnimator.drawProjectile(batch, projectile, stateTime, x, y);
        }
    }

    private boolean isLobbedZombieProjectile(Projectile projectile) {
        return projectile instanceof ZombieProjectile && projectile.isLobbed();
    }

    public Vector2 screenToWorld(int screenX, int screenY) {
        return viewport.unproject(new Vector2(screenX, screenY));
    }

    public int[] worldToTile(float worldX, float worldY) {
        int col = MathUtils.floor((worldX - mapServices.getBoardOriginX()) / mapServices.getTileWidth());
        int rowFromBottom = MathUtils.floor((worldY - mapServices.getBoardOriginY()) / mapServices.getTileHeight());
        int row = Game.ROWS - 1 - rowFromBottom;
        if (row < 0 || row >= Game.ROWS || col < 0 || col >= Game.TOTAL_COLS) return null;
        return new int[]{row, col};
    }

    public boolean hasEnoughSunFor(PlantType type, CurrentGameData gameData) {
        return hud.hasEnoughSunFor(type, gameData);
    }

    public boolean isPlantableNow(PlantType type, CurrentGameData gameData) {
        return hud.isPlantableNow(type, gameData);
    }

    public float boardYForRow(int row) {
        return mapServices.getBoardOriginY() + (Game.ROWS - 1 - row) * mapServices.getTileHeight();
    }

    public float boardYForModelY(float modelY) {
        return mapServices.getBoardOriginY()
            + Game.ROWS * mapServices.getTileHeight()
            - mapServices.scaleModelYToWorld(modelY);
    }

    public float nextStateTime(Object entity, String stateKey, float delta) {
        String lastState = lastStates.get(entity);
        if (lastState == null || !lastState.equals(stateKey)) {
            lastStates.put(entity, stateKey);
            stateTimes.put(entity, 0f);
            return 0f;
        }
        float stateTime = stateTimes.getOrDefault(entity, 0f) + delta;
        stateTimes.put(entity, stateTime);
        return stateTime;
    }

    public void resize(int width, int height) {
        viewport.update(width, height, true);
    }

    public void dispose() {
        hud.dispose();
        batch.dispose();
        shapeRenderer.dispose();
        whitePixel.dispose();
        mapServices.dispose();
        vaseAnimator.dispose();
        gameViewService.dispose();
        stateTimes.clear();
        lastStates.clear();
    }
}
