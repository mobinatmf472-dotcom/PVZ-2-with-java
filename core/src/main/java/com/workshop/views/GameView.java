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
import com.badlogic.gdx.math.Matrix4;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.utils.viewport.FitViewport;
import com.badlogic.gdx.utils.viewport.Viewport;
import com.workshop.models.Game;
import com.workshop.models.gameModels.CurrentGameData;
import com.workshop.models.gameModels.Vec2;
import com.workshop.models.gameModels.entities.LawnMover;
import com.workshop.models.gameModels.entities.Sun;
import com.workshop.models.gameModels.entities.plants.Plant;
import com.workshop.models.gameModels.entities.projectile.Projectile;
import com.workshop.models.gameModels.entities.tiles.Tile;
import com.workshop.models.gameModels.entities.zombies.Zombie;
import com.workshop.models.gameChapters.AdventureManager;
import com.workshop.models.gameChapters.Chapter;
import com.workshop.models.gameModels.enums.PlantType;
import com.workshop.services.HandleMapServices;
import com.workshop.views.animators.CollectibleAnimator;
import com.workshop.views.animators.LawnMoverAnimator;
import com.workshop.views.animators.PlantAnimator;
import com.workshop.views.animators.ProjectileAnimator;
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
    // این دو دیگر ثابت هاردکد نیستند: بعد از لود شدن نقشه، دقیقاً با اندازه‌ی واقعی (پیکسلی) خودِ
    // نقشه‌ی Tiled یکسان می‌شوند تا دوربین همیشه دقیقاً روی لبه‌های نقشه بماند و هیچ فضای خارج از
    // نقشه (مثلاً رنگ پس‌زمینه‌ی خالی) نشان داده نشود. اگر نقشه فاقد پراپرتی‌های استاندارد
    // width/height/tilewidth/tileheight بود (نباید پیش بیاید)، به این مقادیر پیش‌فرض برمی‌گردیم
    private static final float DEFAULT_WORLD_WIDTH = 1600f;
    private static final float DEFAULT_WORLD_HEIGHT = 900f;

    // زامبی‌ها بلندتر از یک تایل‌اند و لنگر انیمیشن PAM تقریباً وسط اسپرایت است؛ با لنگرِ دقیقاً
    // وسط تایل، پاها وارد ردیف پایین می‌شد و زامبی «روی خط‌ها» راه می‌رفت. این آفست (به واحد
    // ارتفاع تایل) لنگر را بالا می‌برد تا زامبی داخل ردیف بنشیند — اگر روی نقشه‌ی شما هنوز کمی
    // بالا/پایین بود، فقط همین عدد را کم/زیاد کنید
    private static final float ZOMBIE_ANCHOR_LIFT_TILES = 0.35f;

    // اندازه‌ی هر tile (طول/عرض) و نقطه‌ی شروع صفحه‌ی شطرنجی دیگر هاردکد نیستند؛ این‌ها هر بار با
    // بار کردن نقشه از روی مستطیل type="game play" محاسبه می‌شوند (نگاه کنید به HandleMapServices):
    // طول هر tile = عرض آن مستطیل / Game.PLAYABLE_COLS (۹) و عرض هر tile = ارتفاع آن مستطیل / Game.ROWS (۵)
    private final HandleMapServices mapServices = new HandleMapServices();

    // هر یک از ۴ فصل (چپتر) ماجراجویی نقشه‌ی Tiled خودش را دارد: assets/maps/<نام‌چپتر>.tmx
    // (طبق فرضِ داده‌شده نیازی به نوشتنِ خودِ فایل‌های نقشه نیست؛ فقط نامِ فایل باید دقیقاً برابرِ
    // Chapter.getChapterName() باشد، یعنی "Ancient Egypt.tmx"، "Frozen Caves.tmx"،
    // "Big Wave Beach.tmx" و "Dark Ages.tmx"؛ هرکدام باید یک مستطیل با پراپرتی type="game play"
    // داشته باشند - مستطیل‌های دیگر با type ��تفاوت نادیده گرفته می‌شوند، نگاه کنید به HandleMapServices)
    private static final String MAPS_FOLDER = "maps/";
    private static final String MAPS_FILE_EXTENSION = ".tmx";
    // اگر فصل جاری در AdventureManager هنوز مشخص نشده باشد از این فصل به‌عنوان جایگزین استفاده می‌شود
    private static final String FALLBACK_CHAPTER_NAME = "Ancient Egypt";

    // ------------------------------------------------------------------
    // مسیر اسیت‌های نماد کنار موس (اسکین این بخش را پوشش نمی‌دهد)
    //to do: آدرس فایل‌ها را با اسیت‌های خودتان پر کنید
    // ------------------------------------------------------------------
    private static final String SHOVEL_CURSOR_PATH = "Exports/shove.png";       //to do — نماد بیلچه کنار موس
    private static final String PLANT_FOOD_CURSOR_PATH = "Exports/plantfood.png";   //to do — نماد برگ کنار موس

    private final SpriteBatch batch;
    private final ShapeRenderer shapeRenderer;
    private final Texture whitePixel; // بافت ۱×۱ سفید برای فالبک نمادهای کنار موس
    // اندازه‌ی فعلیِ دنیای مجازی؛ در سازنده و هر بار reloadMapForCurrentChapter با ابعادِ واقعیِ
    // پیکسلیِ نقشه‌ی تازه‌لودشده پر می‌شود (نگاه کنید resizeWorldToLoadedMap)
    private float worldWidth = DEFAULT_WORLD_WIDTH;
    private float worldHeight = DEFAULT_WORLD_HEIGHT;
    private final OrthographicCamera camera;
    private final Viewport viewport;

    // ------------------------------------------------------------------
    // libPVZ
    // ------------------------------------------------------------------
    private final TextureBank textureBank;
    private final PamPlayer pamPlayer;
    private final PlantAnimator plantAnimator;
    private final ZombieAnimator zombieAnimator;
    private final CollectibleAnimator collectibleAnimator; // خورشیدها (و غذای گیاه)
    private final ProjectileAnimator projectileAnimator;   // تیرها (پرتابه‌ها)
    private final LawnMoverAnimator lawnMoverAnimator;      // چمن‌زن‌ها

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
        // این دو انیمیتر قبلاً هیچ‌جا ساخته نمی‌شدند و به همین دلیل خورشید و تیر هرگز ر��در
        // نمی‌شدند — باگ منطقیِ نا��دیدشدن آن‌ها همین نبودِ سیم‌کشی بود (نه فقط مسیر PAM)
        collectibleAnimator = new CollectibleAnimator(pamPlayer);
        projectileAnimator = new ProjectileAnimator(pamPlayer);
        lawnMoverAnimator = new LawnMoverAnimator(pamPlayer);

        shovelCursorTexture = tryLoadTexture(SHOVEL_CURSOR_PATH);
        plantFoodCursorTexture = tryLoadTexture(PLANT_FOOD_CURSOR_PATH);

        // نقشه باید قبل از ساختن دوربین/viewport لود شود: دوربین بعداً دقیقاً با ابعادِ پیکسلیِ
        // همین نقشه ساخته می‌شود تا هیچ‌وقت فضای خارج از نقشه را نشان ندهد
        loadMap(resolveMapPathForCurrentChapter());

        float mapPixelWidth = mapServices.getMapPixelWidth();
        float mapPixelHeight = mapServices.getMapPixelHeight();
        if (mapPixelWidth > 0f && mapPixelHeight > 0f) {
            worldWidth = mapPixelWidth;
            worldHeight = mapPixelHeight;
        } // اگر نقشه پراپرتی‌های استاندارد را نداشت، پیش‌فرض (DEFAULT_WORLD_WIDTH/HEIGHT) می‌ماند

        camera = new OrthographicCamera();
        // دنیای مجازی دیگر عددِ ثابتِ ۱۶۰۰×۹۰۰ نیست؛ دقیقاً برابرِ اندازه‌ی واقعیِ خودِ نقشه است، پس
        // دوربین همیشه فقط و فقط خودِ نقشه را نشان می‌دهد و هیچ فضای خارج از لبه‌های آن دیده نمی‌شود
        viewport = new FitViewport(worldWidth, worldHeight, camera);
        viewport.apply(true);

        // HUD روی همان viewport/batch دنیای مجازی سوار می‌شود تا مختصاتش با رندر زمین هم‌مقیاس باشد
        hud = new GameHud(viewport, batch, worldWidth, worldHeight);
    }

    public void setInputHandler(GameInputHandler inputHandler) {
        this.inputHandler = inputHandler;
        hud.setInputHandler(inputHandler);
    }

    // GameScreen این Stage را همراه GameInputHandler در InputMultiplexer ثبت می‌کند
    public Stage getStage() {
        return hud.getStage();
    }

    // جایی برای گذاشتن نقشه‌ی بازی (بک‌گراند + مستطیل type="game play")؛ با عوض‌کردن فصل این متد
    // را ��ا مسیر نقشه‌ی همان فصل صدا بزنید. اندازه‌ی tile و نقطه‌ی شروع صفحه هم از همینجا (از روی
    // مستطیل داخل نقشه) دوباره محاسبه می‌شوند — دیگر هیچ عدد هاردکدی برای آن‌ها نیست.
    public void loadMap(String internalPath) {
        mapServices.loadMap(internalPath, batch);
    }

    // مسیرِ نقشه‌ی فصل جاری را طبق قرارداد assets/maps/<نام‌چپتر>.tmx می‌سازد؛ اگر فصل جاری در
    // AdventureManager در دسترس نبود، به اولین فصلِ موجود و در نهایت به FALLBACK_CHAPTER_NAME برمی‌گردد
    private String resolveMapPathForCurrentChapter() {
        Chapter chapter = AdventureManager.getInstance().getCurrentChapter();
        if (chapter == null && !AdventureManager.getInstance().getChapters().isEmpty()) {
            chapter = AdventureManager.getInstance().getChapters().get(0);
        }
        String chapterName = (chapter != null) ? chapter.getChapterName() : FALLBACK_CHAPTER_NAME;
        return MAPS_FOLDER + chapterName + MAPS_FILE_EXTENSION;
    }

    // اگر لازم بود در طول اجرا (مثلاً هنگام ورود به فصلِ بعدی) نقشه دوباره بر اساس فصلِ جاری عوض شود
    public void reloadMapForCurrentChapter() {
        loadMap(resolveMapPathForCurrentChapter());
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
        return null;
    }

    public void showMessage(String text) {
        hud.showMessage(text);
    }

    public void render(CurrentGameData gameData, float delta) {
        Gdx.gl.glClearColor(0.15f, 0.35f, 0.15f, 1f);
        Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT);

        // دفاعی: batch بین این کلاس و Stage کلاس GameHud مشترک است؛ اگر فریم قبل رنگ آن
        // (مثلاً به‌خاطر تیره‌کردن پاکت گیاه در حال کول‌داون) سفید نمانده باشد، بدون این خط
        // پس‌زمینه و کل زمین بازی هم با همان رنگ باقی‌مانده و ناخواسته تیره/کدر رسم می‌شوند.
        batch.setColor(Color.WHITE);

        // پس‌زمینه دیگر یک Texture مستقیم نیست؛ حالا بخشی از نقشه‌ی Tiled است و با همان دوربین
        // دنیای مجازی (camera) رسم می‌شود تا هم‌مقیاس با جدول و موجودیت‌ها بماند
        mapServices.getRenderer().setView(camera);
        mapServices.getRenderer().render();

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

        // ویجت‌های Scene2D (پاکت‌ها، دکمه‌ی بیل، دکمه‌ی غذا، پیام) روی هما�� viewport رسم می‌شوند
        if (gameData != null) {
            hud.update(gameData, delta);
        }
        hud.render(delta);
    }

    // رسم زمین: ردیف ۰ (بالای صفحه) اول کشیده می‌شود تا ردیف‌های پایین‌تر رویش بیفتند
    private void renderBoard(CurrentGameData gameData, float delta) {
        Tile[][] board = gameData.getGamePlay();

        for (int row = 0; row < Game.ROWS; row++) {
            // ۱) گیاهان این ردیف
            for (int col = 0; col < Game.TOTAL_COLS; col++) {
                Tile tile = board[row][col];
                if (tile == null) continue;
                renderTilePlants(tile, delta);
            }
            // ۲) زامبی‌های این ردیف (بعد از گیاهانِ همان ردیف و زیر موجودیت‌های ردیف پایین‌تر)
            renderRowZombies(gameData, row, delta);
            // ۳) چمن‌زنِ این ردیف — روی زامبی‌ها رسم می‌شود چون وقتی حرکت می‌کند از رویشان رد می‌شود
            renderRowLawnMower(gameData, row, delta);
            // ۴) تیرها و خورشیدهای این ردیف (روی گیاهان و زامبی‌ها رسم می‌شوند)
            renderRowProjectiles(gameData, row, delta);
            renderRowSuns(gameData, row, delta);
        }
    }

    // گیاهانِ روی‌هم‌افتاده‌ی یک خانه با ترتیب درست: لیلی‌پد زیر همه، کدو روی همه
    private void renderTilePlants(Tile tile, float delta) {
        List<Plant> plants = new ArrayList<>(tile.getPlants());
        if (plants.isEmpty()) return;

        plants.sort(Comparator.comparingInt(this::stackPriority));

        // لنگر رسم گیاه = مرکز دقیق تایل است؛ قبلاً گوشه‌ی پایین-چپ تایل پاس داده می‌شد و
        // تصویر گیاه روی مرکز تایل نمی‌نشست. این همان قراردادِ مرکزِ تایل است که زامبی‌ها
        // با موقعیتِ «col*100 + 50» در واحد مدل دارند و این‌جا با نصف‌کردن طول/عرض تایل
        // در واحد دنیای رسم اعمال می‌شود
        float x = mapServices.xForCol(tile.getCol()) + mapServices.getTileWidth() / 2f;
        float y = boardYForRow(tile.getRow()) + mapServices.getTileHeight() / 2f;

        // سینک اندازه‌ی اسپرایت با منطق تایل‌بندی: واحد داخلی مدل ۱۰۰ به‌ازای هر تایل است
        // (HandleMapServices.MODEL_UNITS_PER_TILE)؛ اگر اندازه‌ی واقعی تایل روی نقشه با این
        // قرارداد فرق داشته باشد، گیاه به همان نسبت دورِ مرکز تایل بزرگ/کوچک می‌شود تا همیشه
        // متناسب با تایل دیده شود (همان تکنیک مقیاس‌دهی CollectibleAnimator)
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

        for (Plant plant : plants) {
            float stateTime = nextStateTime(plant, plant.getState().name(), delta);
            plantAnimator.drawPlant(batch, plant, stateTime, x, y);
        }

        if (needsScale) {
            batch.setTransformMatrix(oldTransform);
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

            float x = mapServices.getBoardOriginX() + mapServices.scaleModelXToWorld(position.x);
            float y = boardYForRow(row)
                    + mapServices.scaleModelYToWorld(position.y - row * HandleMapServices.MODEL_UNITS_PER_TILE)
                    + mapServices.getTileHeight() * ZOMBIE_ANCHOR_LIFT_TILES; // بالا بردن لنگر تا زامبی داخل ردیف بنشیند، نه روی خط

            float stateTime = nextStateTime(zombie, zombie.getZombieState().name(), delta);
            zombieAnimator.drawZombie(batch, zombie, stateTime, x, y);
        }
    }

    // چمن‌زنِ این ردیف: طبق مدلِ LawnMover فقط یک چمن‌زن به‌ازای هر ردیف وجود دارد (اگر ثابت/در حال
    // حرکت باشد و هنوز نابود/خارج نشده باشد)؛ لنگرِ رسم مثلِ زامبی‌ها روی مرکزِ ارتفاعِ همان ردیف است
    private void renderRowLawnMower(CurrentGameData gameData, int row, float delta) {
        for (LawnMover mower : gameData.getLawnMovers()) {
            if (mower.getLine() != row) continue;
            Vec2 position = mower.getPosition();
            if (position == null) continue;

            // موقعیتِ x مثلِ زامبی‌ها با scaleModelXToWorld از واحدِ مدل (۱۰۰ = یک tile) به پیکسلِ
            // دنیای رسم تبدیل می‌شود؛ y همیشه دقیقاً وسطِ همان ردیف است چون چمن‌زن فقط روی محورِ x حرکت می‌کند
            float x = mapServices.getBoardOriginX() + mapServices.scaleModelXToWorld(position.x);
            float y = boardYForRow(row) + mapServices.getTileHeight() / 2f;

            float stateTime = nextStateTime(mower, mower.getState().name(), delta);
            lawnMoverAnimator.drawLawnMower(batch, mower, stateTime, x, y);
        }
    }

    // تیرهای (پرتابه‌های) این ردیف — موقعیت مدل با همان مقیاس تایل به دنیای رسم تبدیل می‌شود
    // (همان قرارداد رندر زامبی‌ها). قبلاً هیچ‌جا صدا زده نمی‌شد و تیرها نامرئی بودند
    private void renderRowProjectiles(CurrentGameData gameData, int row, float delta) {
        for (Projectile projectile : gameData.getProjectiles()) {
            Vec2 position = projectile.getPosition();
            if (position == null || projectile.getRow() != row) continue;

            float x = mapServices.getBoardOriginX() + mapServices.scaleModelXToWorld(position.x);
            float y = boardYForRow(row)
                    + mapServices.scaleModelYToWorld(position.y - row * HandleMapServices.MODEL_UNITS_PER_TILE);

            float stateTime = nextStateTime(projectile, projectile.getProjectileState().name(), delta);
            projectileAnimator.drawProjectile(batch, projectile, stateTime, x, y);
        }
    }

    // خورشیدهای این ردیف — روی مرکز تایل. خورشید در‌حال‌سقوط: position.y مدل «مسافت طی‌شده از
    // آسمان» است (۰ تا row*100)، پس هرقدر کمتر افتاده باشد بالاتر رسم می‌شود تا دقیقاً روی مرکز
    // تایل فرود بیاید؛ خورشیدِ تولیدشده توسط گل آفتابگردان مستقیم روی مرکز تایل ظاهر می‌شود
    private void renderRowSuns(CurrentGameData gameData, int row, float delta) {
        for (Sun sun : gameData.getSunsOnFloor()) {
            Tile tile = sun.getTile();
            Vec2 position = sun.getPosition();
            if (tile == null || position == null || tile.getRow() != row) continue;

            float x = mapServices.xForCol(tile.getCol()) + mapServices.getTileWidth() / 2f;
            float y = boardYForRow(row) + mapServices.getTileHeight() / 2f
                    + mapServices.scaleModelYToWorld(row * HandleMapServices.MODEL_UNITS_PER_TILE - position.y);

            float stateTime = nextStateTime(sun, sun.getSunState().name(), delta);
            collectibleAnimator.drawSun(batch, sun, stateTime, delta, x, y);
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

        float rowX = mapServices.getBoardOriginX();
        float rowY = boardYForRow(row);
        float rowW = mapServices.getBoardWidth();
        float rowH = mapServices.getTileHeight();

        float colX = mapServices.xForCol(col);
        float colY = mapServices.getBoardOriginY();
        float colW = mapServices.getTileWidth();
        float colH = mapServices.getBoardHeight();

        Gdx.gl.glEnable(GL20.GL_BLEND);
        Gdx.gl.glBlendFunc(GL20.GL_SRC_ALPHA, GL20.GL_ONE_MINUS_SRC_ALPHA);
        shapeRenderer.setProjectionMatrix(camera.combined);

        // کل سطر و ستون خانه‌ی هدف، هر دو با یک آلفای کاملاً یکسان (سفیدِ کم‌رنگ)
        shapeRenderer.begin(ShapeRenderer.ShapeType.Filled);
        shapeRenderer.setColor(1f, 1f, 1f, 0.18f);
        shapeRenderer.rect(rowX, rowY, rowW, rowH); // سطر — فقط داخل مستطیل اصلی ۹×۵
        shapeRenderer.rect(colX, colY, colW, colH); // ستون — همین مستطیل

        // خودِ خانه‌ی هدف (تقاطعِ سطر/ستون)، پررنگ‌تر از هر دو
        shapeRenderer.setColor(1f, 1f, 1f, 0.4f);
        shapeRenderer.rect(colX, rowY, colW, rowH);
        shapeRenderer.end();

        // یک دورِ خطِ روشن هم دورِ کلِ نوارِ سطر و کلِ نوارِ ستون رسم می‌شود؛ نوارِ ستون چون فقط یک
        // tile عرض دارد (در برابرِ نوارِ سطر که کل عرضِ صفحه‌ست) با تکیه‌ی صرف به پُرشدگیِ سطحی کم‌رنگ/نامحسوس به‌نظر برسد
        // این خط‌ها با هر اندازه‌ی tile هم به‌وضوح دیده می‌شوند و تضمین می‌کنند سطر و ستون همیشه هر دو به‌طور یکسان قابل‌تشخیص باشند
        shapeRenderer.begin(ShapeRenderer.ShapeType.Line);
        shapeRenderer.setColor(1f, 1f, 1f, 0.9f);
        shapeRenderer.rect(rowX, rowY, rowW, rowH);
        shapeRenderer.rect(colX, colY, colW, colH);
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
                    // پیش‌نمایش گیاه دقیقاً روی نشانگر با همان لنگرِ مرکزیِ رسم روی تایل؛
                    // آفست‌های هاردکدِ -50/-30 مربوط به تایلِ فرضیِ ۱۰۰ واحدی بودند و با
                    // اندازه‌ی واقعی تایل (خوانده‌شده از نقشه) سازگار نبودند
                    plantAnimator.drawPlant(batch, selected, "idle", cursorAnimTime,
                            mouse.x, mouse.y);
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
        int col = (int) ((worldX - mapServices.getBoardOriginX()) / mapServices.getTileWidth());
        int rowFromBottom = (int) ((worldY - mapServices.getBoardOriginY()) / mapServices.getTileHeight());
        int row = Game.ROWS - 1 - rowFromBottom; // ردیف ۰ بالای صفحه است
        if (row < 0 || row >= Game.ROWS || col < 0 || col >= Game.TOTAL_COLS) return null;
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
        return mapServices.getBoardOriginY() + (Game.ROWS - 1 - row) * mapServices.getTileHeight();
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
        mapServices.dispose();
        if (shovelCursorTexture != null) shovelCursorTexture.dispose();
        if (plantFoodCursorTexture != null) plantFoodCursorTexture.dispose();
        stateTimes.clear();
        lastStates.clear();
    }
}
