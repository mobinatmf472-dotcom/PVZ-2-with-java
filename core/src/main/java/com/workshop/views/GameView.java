package com.workshop.views;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.files.FileHandle;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.graphics.Pixmap;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.utils.viewport.FitViewport;
import com.badlogic.gdx.utils.viewport.Viewport;
import com.workshop.models.gameModels.CurrentGameData;
import com.workshop.models.gameModels.Vec2;
import com.workshop.models.gameModels.entities.plants.Plant;
import com.workshop.models.gameModels.entities.tiles.Tile;
import com.workshop.models.gameModels.entities.zombies.Zombie;
import com.workshop.models.gameModels.enums.PlantType;
import com.workshop.views.animators.PlantAnimator;
import com.workshop.views.animators.ZombieAnimator;
import com.workshop.views.hud.GameHud;
import com.workshop.views.inputHandlers.GameInputHandler;
import pvz.libpvz.pam.PamPlayer;
import pvz.libpvz.textures.TextureBank;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * ویوی گرافیکی بازی — فقط مسئول رسم است (جایگزین گرافیکی ویوی ترمینالی).
 *
 * شروط دوربین طبق داک فاز دوم:
 *  - جدول اصلی بازی (۵ در ۹) همیشه کاملاً قابل‌مشاهده است  ->  FitViewport با دنیای مجازی ثابت
 *  - پس‌زمینه کل صفحه را بدون تغییر نسبت ابعاد می‌پوشاند    ->  رسم cover در مختصات صفحه
 *
 * ترتیب رسم: ردیف‌های بالایی (ردیف ۰) اول کشیده می‌شوند تا ردیف‌های پایین‌تر روی آن‌ها بیفتند.
 *
 * UI تعامل‌ها (پاکت‌های گیاه، دکمه‌ی بیل، دکمه‌ی غذای گیاه، پیام خطا) همگی در
 * کلاس جداگانه‌ی GameHud (پکیج views.hud) با ویجت‌های Scene2D و اسکین pvz-skin
 * پیاده‌سازی شده‌اند؛ این کلاس فقط زمین، موجودیت‌ها، هایلایت خانه‌ی هدف و نماد
 * کنار نشانگر موس را رسم می‌کند و کارهای HUD را به hud واگذار می‌کند.
 */
public class GameView {

    // ------------------------------------------------------------------
    // دنیای مجازی و چیدمان زمین
    // ------------------------------------------------------------------
    private static final float WORLD_WIDTH = 1600f;
    private static final float WORLD_HEIGHT = 900f;

    private static final int ROWS = 5;          // Game.ROWS
    private static final int COLS = 10;         // Game.TOTAL_COLS (۹ ستون بازی + ستون اسپاون)
    private static final float TILE = 100f;     // هر خانه ۱۰۰ پیکسل (طبق منطق مدل: row = y/100)

    // TODO: این دو مقدار را طوری تنظیم کنید که جدول دقیقاً روی زمینِ تصویر پس‌زمینه بنشیند
    private static final float BOARD_X0 = 280f; // فاصله‌ی لبه‌ی چپ جدول از لبه‌ی چپ دنیای مجازی
    private static final float BOARD_Y0 = 170f; // فاصله‌ی لبه‌ی پایین جدول از لبه‌ی پایین دنیای مجازی

    // TODO: مسیر پیش‌فرض پس‌زمینه؛ بعداً بر اساس فصل جاری عوضش کنید (هر فصل پس‌زمینه‌ی خودش را دارد)
    private static final String DEFAULT_BACKGROUND_PATH = "Exports/Egypt/texture.png"; //to do

    // ------------------------------------------------------------------
    // مسیر اسیت‌های نماد کنار موس (اسکین این بخش را پوشش نمی‌دهد)
    //to do: آدرس فایل‌ها را با اسیت‌های خودتان پر کنید
    // ------------------------------------------------------------------
    private static final String SHOVEL_CURSOR_PATH = "Exports/shovel.png";       //to do — نماد بیلچه کنار موس
    private static final String PLANT_FOOD_CURSOR_PATH = "Exports/plantfood.png";   //to do — نماد برگ کنار موس

    private final SpriteBatch batch;
    private final ShapeRenderer shapeRenderer;
    private final Texture whitePixel; // بافت ۱×۱ سفید برای فالبک نمادهای کنار موس
    private final OrthographicCamera camera;
    private final Viewport viewport;
    // دوربین دوم فقط برای رسم پس‌زمینه در مختصات پیکسلیِ صفحه (تا کل صفحه را بپوشاند)
    private final OrthographicCamera screenCamera;

    private Texture backgroundTexture;

    // ------------------------------------------------------------------
    // libPVZ
    // ------------------------------------------------------------------
    private final TextureBank textureBank;
    private final PamPlayer pamPlayer;
    private final PlantAnimator plantAnimator;
    private final ZombieAnimator zombieAnimator;

    // HUD اسکین‌دار (Scene2D): پاکت‌ها، دکمه‌ی بیل، دکمه‌ی غذا، پیام خطا
    private final GameHud hud;

    // هندلر ورودی — ویو فقط حالت تعامل را از آن می‌خواند (نشانگر موس و هایلایت)
    private GameInputHandler inputHandler;

    // stateTime جدا برای هر موجودیت تا انیمیشن‌ها با هم قاطی نشوند و هنگام تعویض حالت ریست شوند
    private final Map<Object, Float> stateTimes = new HashMap<>();
    private final Map<Object, String> lastStates = new HashMap<>();

    // تکسچرهای نماد کنار موس (با فالبک امن اگر فایل هنوز گذاشته نشده باشد)
    private Texture shovelCursorTexture;
    private Texture plantFoodCursorTexture;

    private float cursorAnimTime = 0f;

    public GameView() {
        batch = new SpriteBatch();
        shapeRenderer = new ShapeRenderer();

        // ساخت بافت ۱×۱ سفید برای فالبک نمادهای کنار موس
        Pixmap pixmap = new Pixmap(1, 1, Pixmap.Format.RGBA8888);
        pixmap.setColor(Color.WHITE);
        pixmap.fill();
        whitePixel = new Texture(pixmap);
        pixmap.dispose();

        camera = new OrthographicCamera();
        // FitViewport: نسبت ابعاد حفظ می‌شود و کل جدول همیشه داخل کادر دید است
        viewport = new FitViewport(WORLD_WIDTH, WORLD_HEIGHT, camera);
        viewport.apply(true);

        screenCamera = new OrthographicCamera();

        // --- راه‌اندازی libPVZ طبق README ---
        // بسته به کانفیگ اجرای پروژه، ریشه‌ی فایل‌های internal ممکن است خودِ پوشه‌ی assets
        // باشد (نه ریشه‌ی پروژه)؛ برای همین اول «assets» را امتحان می‌کنیم و اگر
        // RESOURCES.json آنجا نبود، ریشه‌ی internal و سپس مسیر local را امتحان می‌کنیم
        // تا خطای File not found: assets/RESOURCES.json رخ ندهد
        FileHandle assetsFolder = Gdx.files.internal("assets");
        if (!assetsFolder.child("RESOURCES.json").exists()) {
            FileHandle internalRoot = Gdx.files.internal("");
            if (internalRoot.child("RESOURCES.json").exists()) {
                assetsFolder = internalRoot;
            } else if (Gdx.files.local("assets/RESOURCES.json").exists()) {
                assetsFolder = Gdx.files.local("assets");
            }
        }
        textureBank = new TextureBank("768", assetsFolder);
        pamPlayer = new PamPlayer(textureBank, assetsFolder);

        plantAnimator = new PlantAnimator(pamPlayer);
        zombieAnimator = new ZombieAnimator(pamPlayer);

        shovelCursorTexture = tryLoadTexture(SHOVEL_CURSOR_PATH);
        plantFoodCursorTexture = tryLoadTexture(PLANT_FOOD_CURSOR_PATH);

        loadBackground(DEFAULT_BACKGROUND_PATH);

        // HUD روی همان viewport/batch دنیای مجازی سوار می‌شود تا مختصاتش با رندر زمین هم‌مقیاس باشد
        hud = new GameHud(viewport, batch, WORLD_WIDTH, WORLD_HEIGHT);
    }

    public void setInputHandler(GameInputHandler inputHandler) {
        this.inputHandler = inputHandler;
        hud.setInputHandler(inputHandler);
    }

    // GameScreen این Stage را همراه GameInputHandler در InputMultiplexer ثبت می‌کند
    public Stage getStage() {
        return hud.getStage();
    }

    // جایی برای گذاشتن بک‌گراند بازی؛ با عوض‌کردن فصل این متد را با مسیر پس‌زمینه‌ی همان فصل صدا بزنید
    public void loadBackground(String internalPath) {
        if (backgroundTexture != null) {
            backgroundTexture.dispose();
            backgroundTexture = null;
        }
        backgroundTexture = tryLoadTexture(internalPath);
    }

    // لود امن تکسچر: اگر فایل نبود null برمی‌گردد تا فالبک رسم شود (کرش نمی‌کند)
    private Texture tryLoadTexture(String internalPath) {
        try {
            FileHandle file = Gdx.files.internal(internalPath);
            if (file.exists()) {
                return new Texture(file);
            }
        } catch (Exception ignored) {
        }
        System.out.println("lllll");
        return null;
    }

    public void showMessage(String text) {
        hud.showMessage(text);
    }

    public void render(CurrentGameData gameData, float delta) {
        Gdx.gl.glClearColor(0.15f, 0.35f, 0.15f, 1f);
        Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT);

        // پس‌زمینه: کل صفحه را می‌پوشاند بدون اینکه کشیده/فشرده شود
        drawBackgroundCover();

        viewport.apply();

        // هایلایت خانه‌ی هدف (زیر موجودیت‌ها، بالای پس‌زمینه)
        renderInteractionHighlight();

        // الزامی طبق README کتابخانه: به‌روزرسانی صف لود بافت‌ها در هر فریم
        textureBank.update();

        batch.setProjectionMatrix(camera.combined);
        batch.begin();
        if (gameData != null) {
            renderBoard(gameData, delta);
            renderCursorAttachment(delta);
        }
        batch.end();

        // ویجت‌های Scene2D (پاکت‌ها، دکمه‌ی بیل، دکمه‌ی غذا، پیام) روی همان viewport رسم می‌شوند
        if (gameData != null) {
            hud.update(gameData, delta);
        }
        hud.render(delta);
    }

    // رسم پس‌زمینه به حالت cover: بزرگ‌نمایی یکسان در هر دو بعد تا کل صفحه پوشانده شود و نسبت ابعاد حفظ شود
    private void drawBackgroundCover() {
        if (backgroundTexture == null) return;

        float screenWidth = Gdx.graphics.getWidth();
        float screenHeight = Gdx.graphics.getHeight();
        screenCamera.setToOrtho(false, screenWidth, screenHeight);
        screenCamera.update();

        float bgWidth = backgroundTexture.getWidth();
        float bgHeight = backgroundTexture.getHeight();
        float scale = Math.max(screenWidth / bgWidth, screenHeight / bgHeight);
        float drawWidth = bgWidth * scale;
        float drawHeight = bgHeight * scale;

        batch.setProjectionMatrix(screenCamera.combined);
        batch.begin();
        batch.draw(backgroundTexture,
                (screenWidth - drawWidth) / 2f, (screenHeight - drawHeight) / 2f,
                drawWidth, drawHeight);
        batch.end();
    }

    // رسم زمین: ردیف ۰ (بالای صفحه) اول کشیده می‌شود تا ردیف‌های پایین‌تر رویش بیفتند
    private void renderBoard(CurrentGameData gameData, float delta) {
        Tile[][] board = gameData.getGamePlay();

        for (int row = 0; row < ROWS; row++) {
            // ۱) گیاهان این ردیف
            for (int col = 0; col < COLS; col++) {
                Tile tile = board[row][col];
                if (tile == null) continue;
                renderTilePlants(tile, delta);
            }
            // ۲) زامبی‌های این ردیف (بعد از گیاهانِ همان ردیف و زیر موجودیت‌های ردیف پایین‌تر)
            renderRowZombies(gameData, row, delta);
        }
    }

    // گیاهانِ روی‌هم‌افتاده‌ی یک خانه با ترتیب درست: لیلی‌پد زیر همه، کدو روی همه
    private void renderTilePlants(Tile tile, float delta) {
        List<Plant> plants = new ArrayList<>(tile.getPlants());
        if (plants.isEmpty()) return;

        plants.sort(Comparator.comparingInt(this::stackPriority));

        float x = BOARD_X0 + tile.getCol() * TILE;
        float y = boardYForRow(tile.getRow());

        for (Plant plant : plants) {
            float stateTime = nextStateTime(plant, plant.getState().name(), delta);
            plantAnimator.drawPlant(batch, plant, stateTime, x, y);
        }
    }

    private int stackPriority(Plant plant) {
        PlantType type = plant.getPlantType();
        if (type == PlantType.LILY_PAD) return 0;
        if (type == PlantType.PUMPKIN) return 2;
        return 1;
    }

    private void renderRowZombies(CurrentGameData gameData, int row, float delta) {
        for (Zombie zombie : gameData.getZombies()) {
            Vec2 position = zombie.getPosition();
            if (position == null || zombie.getRow() != row) continue;

            float x = BOARD_X0 + position.x;
            float y = boardYForRow(row) + (position.y - row * TILE);

            float stateTime = nextStateTime(zombie, zombie.getZombieState().name(), delta);
            zombieAnimator.drawZombie(batch, zombie, stateTime, x, y);
        }
    }

    // ==================================================================
    //  هایلایت تعامل — طبق داک: «سطر و ستون محل کاشت سفیدرنگ می‌شوند»
    // ==================================================================
    private void renderInteractionHighlight() {
        if (inputHandler == null || inputHandler.getMode() == GameInputHandler.Mode.NONE) return;
        int[] hover = currentHoverTile();
        if (hover == null) return;

        int row = hover[0];
        int col = hover[1];

        Gdx.gl.glEnable(GL20.GL_BLEND);
        Gdx.gl.glBlendFunc(GL20.GL_SRC_ALPHA, GL20.GL_ONE_MINUS_SRC_ALPHA);
        shapeRenderer.setProjectionMatrix(camera.combined);
        shapeRenderer.begin(ShapeRenderer.ShapeType.Filled);

        // کل سطر و ستون خانه‌ی هدف، سفیدِ کم‌رنگ
        shapeRenderer.setColor(1f, 1f, 1f, 0.15f);
        shapeRenderer.rect(BOARD_X0, boardYForRow(row), COLS * TILE, TILE);        // سطر
        shapeRenderer.rect(BOARD_X0 + col * TILE, BOARD_Y0, TILE, ROWS * TILE);   // ستون

        // خودِ خانه‌ی هدف پررنگ‌تر
        shapeRenderer.setColor(1f, 1f, 1f, 0.35f);
        shapeRenderer.rect(BOARD_X0 + col * TILE, boardYForRow(row), TILE, TILE);

        shapeRenderer.end();
        Gdx.gl.glDisable(GL20.GL_BLEND);
    }

    // ==================================================================
    //  نماد کنار نشانگر موس (طبق داک):
    //  کاشت -> انیمیشن بیکار گیاه | برداشت -> نماد بیلچه | غذا -> نماد برگ
    // ==================================================================
    private void renderCursorAttachment(float delta) {
        if (inputHandler == null) return;
        GameInputHandler.Mode mode = inputHandler.getMode();
        if (mode == GameInputHandler.Mode.NONE) return;

        cursorAnimTime += delta;
        Vector2 mouse = screenToWorld(Gdx.input.getX(), Gdx.input.getY());

        switch (mode) {
            case PLANT: {
                PlantType selected = inputHandler.getSelectedPlantType();
                if (selected != null) {
                    plantAnimator.drawPlant(batch, selected, "idle", cursorAnimTime,
                            mouse.x - 50f, mouse.y - 30f);
                }
                break;
            }
            case SHOVEL: {
                if (shovelCursorTexture != null) {
                    batch.draw(shovelCursorTexture, mouse.x - 30f, mouse.y - 30f, 60f, 60f);
                } else {
                    batch.setColor(0.5f, 0.35f, 0.2f, 0.9f);
                    batch.draw(whitePixel, mouse.x - 20f, mouse.y - 20f, 40f, 40f);
                    batch.setColor(1f, 1f, 1f, 1f);
                }
                break;
            }
            case PLANT_FOOD: {
                if (plantFoodCursorTexture != null) {
                    batch.draw(plantFoodCursorTexture, mouse.x - 30f, mouse.y - 30f, 60f, 60f);
                } else {
                    batch.setColor(0.2f, 0.8f, 0.2f, 0.9f);
                    batch.draw(whitePixel, mouse.x - 20f, mouse.y - 20f, 40f, 40f);
                    batch.setColor(1f, 1f, 1f, 1f);
                }
                break;
            }
            default:
                break;
        }
    }

    // ==================================================================
    //  کمکی‌های تبدیل مختصات (توسط GameInputHandler استفاده می‌شوند)
    // ==================================================================
    public Vector2 screenToWorld(int screenX, int screenY) {
        return viewport.unproject(new Vector2(screenX, screenY));
    }

    // مختصات دنیای مجازی -> {row, col} یا null اگر بیرون جدول باشد
    public int[] worldToTile(float worldX, float worldY) {
        int col = (int) ((worldX - BOARD_X0) / TILE);
        int rowFromBottom = (int) ((worldY - BOARD_Y0) / TILE);
        int row = ROWS - 1 - rowFromBottom; // ردیف ۰ بالای صفحه است
        if (row < 0 || row >= ROWS || col < 0 || col >= COLS) return null;
        return new int[]{row, col};
    }

    private int[] currentHoverTile() {
        Vector2 mouse = screenToWorld(Gdx.input.getX(), Gdx.input.getY());
        return worldToTile(mouse.x, mouse.y);
    }

    // ==================================================================
    //  وضعیت قابل‌کاشت‌بودن — واگذار به HUD (GameInputHandler از اینجا صدایش می‌زند)
    // ==================================================================
    public boolean hasEnoughSunFor(PlantType type, CurrentGameData gameData) {
        return hud.hasEnoughSunFor(type, gameData);
    }

    public float remainingCooldownSeconds(PlantType type, CurrentGameData gameData) {
        return hud.remainingCooldownSeconds(type, gameData);
    }

    public boolean isPlantableNow(PlantType type, CurrentGameData gameData) {
        return hud.isPlantableNow(type, gameData);
    }

    // ==================================================================
    //  ابزارهای داخلی
    // ==================================================================

    // ردیف ۰ بالاترین ردیف صفحه است (محور y به سمت بالا)
    private float boardYForRow(int row) {
        return BOARD_Y0 + (ROWS - 1 - row) * TILE;
    }

    // stateTime هر موجودیت را جدا جلو می‌برد و با تعویض حالت منطقی، صفرش می‌کند
    private float nextStateTime(Object entity, String stateKey, float delta) {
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
        viewport.update(width, height, true); // stage هم روی همین viewport است و خودش به‌روز می‌شود
    }

    public void dispose() {
        hud.dispose();
        batch.dispose();
        shapeRenderer.dispose();
        whitePixel.dispose();
        if (backgroundTexture != null) backgroundTexture.dispose();
        if (shovelCursorTexture != null) shovelCursorTexture.dispose();
        if (plantFoodCursorTexture != null) plantFoodCursorTexture.dispose();
        stateTimes.clear();
        lastStates.clear();
    }
}
