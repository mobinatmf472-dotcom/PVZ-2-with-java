package com.workshop.views;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.files.FileHandle;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.graphics.Pixmap;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.math.Matrix4;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.utils.viewport.FitViewport;
import com.badlogic.gdx.utils.viewport.Viewport;
import com.workshop.models.Game;
import com.workshop.models.gameModels.CurrentGameData;
import com.workshop.models.gameModels.entities.LawnMover;
import com.workshop.models.gameModels.entities.Barrel;
import com.workshop.models.gameModels.entities.Grave;
import com.workshop.models.gameModels.entities.Sun;
import com.workshop.models.gameModels.entities.PlantFoodDrop;
import com.workshop.models.gameModels.entities.bowlingWallNut.BigWallNut;
import com.workshop.models.gameModels.entities.bowlingWallNut.BowlingWallNut;
import com.workshop.models.gameModels.entities.bowlingWallNut.ExplotionalWallNut;
import com.workshop.models.gameModels.entities.plants.Plant;
import com.workshop.models.gameModels.entities.projectile.PlantProjectile;
import com.workshop.models.gameModels.entities.projectile.Projectile;
import com.workshop.models.gameModels.entities.projectile.ZombieProjectile;
import com.workshop.models.gameModels.entities.tiles.Tile;
import com.workshop.models.gameModels.entities.zombies.Zombie;
import com.workshop.models.gameChapters.AdventureManager;
import com.workshop.models.gameChapters.Chapter;
import java.util.function.IntSupplier;
import java.util.function.Supplier;
import com.workshop.models.gameModels.enums.PlantType;
import com.workshop.models.gameModels.enums.ZombieType;
import com.workshop.models.Vase;
import com.workshop.models.gameStrategies.miniGames.IZombie;
import com.workshop.services.HandleMapServices;
import com.workshop.services.SettingsService;
import com.workshop.views.animators.CollectibleAnimator;
import com.workshop.views.animators.LawnMoverAnimator;
import com.workshop.views.animators.ObstacleAnimator;
import com.workshop.views.animators.VaseAnimator;
import com.workshop.views.animators.PlantAnimator;
import com.workshop.views.animators.BoardAnimator;
import com.workshop.views.animators.ProjectileAnimator;
import com.workshop.views.animators.ZombieAnimator;
import com.workshop.views.animators.IceWindAnimator;
import com.workshop.models.gameModels.entities.IceWind;
import com.workshop.views.audio.AudioManager;
import com.workshop.views.hud.GameHud;
import com.workshop.views.inputHandlers.GameInputHandler;
import com.workshop.views.pam.CreatureAssets;
import com.workshop.views.pam.PamAssets;
import com.workshop.views.ui.UiAssets;
import pvz.libpvz.pam.PamPlayer;
import pvz.libpvz.textures.TextureBank;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import com.badlogic.gdx.math.Vector2;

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
    // اندازه‌ی واقعیِ دنیای مجازی که در ساختِ دوربین/HUD استفاده می‌شود؛ برابرِ اندازه‌ی
    // پیکسلیِ واقعیِ نقشه است (نه همیشه برابرِ WORLD_WIDTH/HEIGHT هاردکدشده)
    private float effectiveWorldWidth = WORLD_WIDTH;
    private float effectiveWorldHeight = WORLD_HEIGHT;

    // زامبی‌ها بلندتر از یک تایل‌اند و لنگر انیمیشن PAM تقریباً وسط اسپرایت است؛ با لنگرِ دقیقاً
    // وسط تایل، پاها وارد ردیف پایین می‌شد و زامبی «روی خط‌ها» راه می‌رفت. این آفست (به واحد
    // ارتفاع تایل) لنگر را بالا می‌برد تا زامبی داخل ردیف بنشیند — اگر روی نقشه‌ی شما هنوز کمی
    // بالا/پایین بود، فقط همین عدد را کم/زیاد کنید
    private static final float ZOMBIE_ANCHOR_LIFT_TILES = 0.25f;
    // محل فرود بصریِ فودافکت lobber روی بدن زامبی (واحد: ارتفاع تایل).
    // بزرگ‌تر = بالاتر به سمت سر | کوچک‌تر = پایین‌تر به سمت پا.
    // الان ۰.۵۵ حدود شانه است؛ برای سر حدود ۰.۷ تا ۰.۸ را امتحان کنید.
    private static final float LOBBER_FOOD_LANDING_LIFT_TILES = 0.85f;
    // شوت معمولی lobber: وقتی روی هدف می‌ایستد این مقدار از Y رسم کم می‌شود تا کمی پایین‌تر از قوس فرود بیاید.
    // بزرگ‌تر = فرود پایین‌تر. با آزمون‌وخطا عوض کنید (مثلاً 0.15 تا 0.35).
    private static final float NORMAL_LOB_LANDING_DROP_TILES = 0.3f;
    // جلوه‌ی گردباد طبق درخواستِ کاربر کمی بالاتر از لنگرِ معمولیِ زامبی رسم می‌شود؛ ۰.۵ یعنی
    // دقیقاً از اواسطِ تایلِ زامبی شروع می‌شود (نه از پایینش مثلِ ZOMBIE_ANCHOR_LIFT_TILES)
    private static final float TORNADO_EFFECT_ANCHOR_LIFT_TILES = 0.5f;
    // قبر: تصویر PAM قبر طوری لنگر می‌شود که لبه‌ی پایینِ آن روی خط پایین تایل می‌افتد،
    // نه وسط تایل؛ برای همین مثل زامبی، لنگرِ y کمی بالا برده می‌شود تا قبر داخل تایل بنشیند
    private static final float GRAVE_ANCHOR_LIFT_TILES = 0.15f;
    // کوزه هم مثل قبر کمی بالاتر از مرکز خانه می‌نشیند تا ته‌اش روی خطِ تایل نباشد
    private static final float VASE_ANCHOR_LIFT_TILES = 0.12f;
    // طبقِ درخواستِ کاربر: گیاه‌ها کمی پایین‌تر از وسطِ واقعیِ تایل دیده می‌شدند؛ این عدد (در واحدِ دنیای رسم، همانِ
    // مقیاسی که GRAVE_ANCHOR_LIFT_TILES بالا را جابه‌جا می‌کند) لنگرِ گیاه را بالا می‌برد تا دقیقاً وسطِ تایل
    // ننشیند؛ یک عددِ خالص دستی است — کاربر می‌تواند بعداً با آزمون و خطا همین‌جا عوضش کند
    private static final float PLANT_Y_OFFSET_PIXELS = 15f;

    // اندازه‌ی هر tile (طول/عرض) و نقطه‌ی شروع صفحه‌ی شطرنجی دیگر هاردکد نیستند؛ این‌ها هر بار با
    // بار کردن نقشه از روی مستطیل type="game play" محاسبه می‌شوند (نگاه کنید به HandleMapServices):
    // طول هر tile = عرض آن مستطیل / Game.PLAYABLE_COLS (۹) و عرض هر tile = ارتفاع آن مستطیل / Game.ROWS (۵)
    private final HandleMapServices mapServices = new HandleMapServices();

    // هر یک از ۴ فصل (چپتر) ماجراجویی نقشه‌ی Tiled خودش را دارد: assets/maps/<نام‌چپتر>.tmx
    // (طبق فرضِ داده‌شده نیازی به نوش��نِ خودِ فایل‌های نقشه نیست؛ فقط نامِ فایل باید دقیقاً برابرِ
    // Chapter.getChapterName() باشد، یعنی "Ancient Egypt.tmx"، "Frozen Caves.tmx"،
    // "Big Wave Beach.tmx" و "Dark Ages.tmx"؛ هرکدام باید یک مستطیل با پراپرتی type="game play"
    // داشته ب��شند - مستطیل‌های دیگر با type متفاوت نادیده گرفته می‌شوند، نگاه کنید به HandleMapServices)
    private static final String MAPS_FOLDER = "maps/";
    private static final String MAPS_FILE_EXTENSION = ".tmx";
    // اگر فصل جاری در AdventureManager هنوز مشخص نشده باشد از این فصل به‌عنوان جایگزین استفاده می‌شود
    private static final String FALLBACK_CHAPTER_NAME = "Ancient Egypt";

    // آدرس نقشه‌ی Tiled بازی امتیازی (Score Game)؛ این حالت هیچ Chapter‌ای ندارد، برای همین از
    // قرارداد assets/maps/<chapterName>.tmx مستقل است. سیستم مستطیل type="game play"، اندازه‌ی
    // تایل و نقطه‌ی شروع صفحه‌ی شطرنجی و... کاملاً مثل بقیه‌ی نقشه‌ها از همین فایل محاسبه می‌شود؛
    // فقط بک‌گراند این نقشه فرق دارد
    private static final String SCORE_GAME_MAP_PATH = "maps/score game.tmx"; //to do: آدرس فایل tmx بازی امتیازی را اینجا بگذارید

    // ------------------------------------------------------------------
    // مسیر اسیت‌های نماد کنار موس (اسکین این بخش را پوشش نمی‌دهد)
    //to do: آدرس فایل‌ها را با اسیت‌های خودتان پر کنید
    // ------------------------------------------------------------------
    private static final String SHOVEL_CURSOR_PATH = "Exports/shovel.png";       //to do — نماد بیلچه کنار موس
    private static final String PLANT_FOOD_CURSOR_PATH = "Exports/plantfood.png";   //to do — نماد برگ کنار موس

    // ------------------------------------------------------------------
    // مغزهای مینی‌گیم I, Zombie: یک مغز در لبه چپ هر ردیف. اگر مغز آن ردیف خورده شود
    // محو می‌شود و علامت ضربدر (red_X از اطلس DANGERROOM) رویش کشیده می‌شود.
    // ------------------------------------------------------------------
    private static final String BRAIN_IMAGE_PATH = "brain.png";
    private static final String RED_X_IMAGE_NAME = "red_X.png";
    private static final float BRAIN_SIZE_TILES = 0.9f;
    private static final float BRAIN_LEFT_OFFSET_FACTOR = 0.95f;
    private static final Color BRAIN_EATEN_TINT = new Color(1f, 1f, 1f, 0.35f);

    private final SpriteBatch batch;
    private final ShapeRenderer shapeRenderer;
    private final Texture whitePixel; // بافت ۱×۱ سفید برای فالبک نمادهای کنار موس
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
    // قبلاً هیچ‌جا ساخته نمی‌شد؛ به همین دلیل با اینکه موجودیتِ LawnMover در
    // CurrentGameData ثبت و آپدیت می‌شد، هیچ‌وقت روی صفحه دیده نمی‌شد
    private final LawnMoverAnimator lawnMoverAnimator;
    private final ObstacleAnimator obstacleAnimator;       // قبرها و بشکه‌ها (بعد از مرج برگردانده شد)
    // کوزه‌های مینی‌گیم Vase Breaker — قبلاً هیچ انیمیتوری برایشان نبود و برای همین رندر نمی‌شدند
    private final VaseAnimator vaseAnimator;
    // کلیاتِ صفحه (آبِ روی زمین/خطِ ساحلی در Big Wave Beach + انیمیشنِ تایل‌های خاص): GameView دیگر
    // مستقیماً با TileAnimator کاری ندارد — سیم‌کشی‌اش داخلِ BoardAnimator است
    private final BoardAnimator boardAnimator;
    // انیمیتورِ اختصاصیِ باد یخی (غارهای یخی)؛ رسمش در یک پاسِ جداگانه‌ی بالاترین لایه انجام می‌شود
    private final IceWindAnimator iceWindAnimator;

    // HUD اسکین‌دار (Scene2D): پاکت‌ها، دکمه‌ی بیل، دکمه‌ی غذا، پیام خطا
    private final GameHud hud;
    private final SettingsService settingsService = new SettingsService();
    private boolean redLineForced = false;
    private Supplier<PlantType>  couchPlantCursorFn;
    private Supplier<ZombieType> couchZombieCursorFn;
    private IntSupplier          couchZombieRowFn;
    private IntSupplier          couchZombieColFn;

    // هندلر ورودی — ویو فقط حالت تعامل را از آن می‌خواند (نشانگر موس و هایلایت)
    private GameInputHandler inputHandler;

    // stateTime جدا برای هر موجودیت تا انیمیشن‌ها با هم قاطی نشوند و هنگام تعویض حالت ریست شوند
    private final Map<Object, Float> stateTimes = new HashMap<>();
    private final Map<Object, String> lastStates = new HashMap<>();
    // stateTimeِ مستقلِ جلوه‌ی گردباد روی هر زامبی (جدا از stateTimeِ بدنه‌ی زامبی که در
    // renderRowZombies موقعِ isInTornado عمداً pause می‌شود؛ برای همین نمی‌تواند از همان نقشه‌ی
    // stateTimes با کلیدِ خودِ زامبی استفاده کند، چون کلیدها تصادم می‌کنند)
    private final Map<Zombie, Float> tornadoEffectStateTimes = new HashMap<>();

    // تکسچرهای نماد کنار موس (با فالبک امن اگر فایل هنوز گذاشته نشده باشد)
    private Texture shovelCursorTexture;
    private Texture plantFoodCursorTexture;

    // وضعیت مغز هر ردیف؛ null یعنی این بازی مغز ندارد و هیچ چیزی رسم نمی‌شود
    private boolean[] brainRowStates;
    private Texture brainTexture;
    private boolean brainTextureTried = false;

    private float cursorAnimTime = 0f;

    public GameView() {
        // موسیقیِ بازی: خودِ GameView (نه Main) مسئولِ این تصمیم است. هر بار این ویو ساخته‬
        // ‫می‌شود (یعنی واقعاً وارد بازی شده‌ایم)، موسیقیِ بازی جایگزینِ موسیقیِ پیش‌فرضِ منو‬
        // ‫می‌شود که Uimanager.setScreen پیش از ساختنِ همین GameView پخش کرده بود.‬
        AudioManager.playGameMusic();

        batch = new SpriteBatch();
        shapeRenderer = new ShapeRenderer();

        // ساخت بافت ۱×۱ سفید برای فالبک نمادهای کنار موس
        Pixmap pixmap = new Pixmap(1, 1, Pixmap.Format.RGBA8888);
        pixmap.setColor(Color.WHITE);
        pixmap.fill();
        whitePixel = new Texture(pixmap);
        pixmap.dispose();

        // نقشه را قبل از ساختِ دوربین لود می‌کنیم تا اندازه‌ی واقعیِ پیکسلیِ خودِ نقشه
        // (mapServices.getMapPixelWidth/Height) در دسترس باشد؛ قبلاً یک دنیای مجازیِ ثابتِ
        // ۱۶۰۰×۹۰۰ برای دوربین استفاده می‌شد که با اندازه‌ی واقعیِ نقشه یکی نبود، برای ��مین
        // FitViewport به‌جای چسباندنِ دقیقِ لبه‌ها به لبه‌های نقشه، فضای سبزِ اضافه‌ای دورِ
        // نقشه نشان می‌داد و دوربین گوشه‌های نقشه را درست تنظیم نمی‌کرد
        loadMap(resolveMapPathForCurrentChapter());

        effectiveWorldWidth = mapServices.getMapPixelWidth() > 0 ? mapServices.getMapPixelWidth() : WORLD_WIDTH;
        effectiveWorldHeight = mapServices.getMapPixelHeight() > 0 ? mapServices.getMapPixelHeight() : WORLD_HEIGHT;

        camera = new OrthographicCamera();
        // FitViewport: نسبت ابعاد حفظ می‌شود و کل جدول همیشه داخل کادر دید است؛ اندازه‌ی
        // دنیای مجازی حالا دقیقاً برابرِ اندازه‌ی پیکسلیِ خودِ نقشه است (نه یک عددِ هاردکدشده)
        viewport = new FitViewport(effectiveWorldWidth, effectiveWorldHeight, camera);
        viewport.apply(true);

        // --- راه‌اندازی libPVZ طبق README ---
        // بسته به کانفیگ اجرای پروژه، ریشه‌ی فایل‌های internal ممکن است خودِ پوشه‌ی assets
        // باشد (نه ریشه‌ی پروژه)؛ برای همین اول «assets» را امتحا�� می‌کنیم و اگر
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

        // mapServices هم به هرکدام پاس داده می‌شود تا خودِ هر انیمیتور اسکیلِ رسمِ موجودیت را
        // متناسب با اندازه‌ی واق����یِ تایل حساب کند (HandleMapServices.getEntityScaleX/Y) — دیگر
        // هیچ‌جای دیگری (GameView و غیره) عددِ ثابتِ ۱۰۰ را برای اسکیلِ بصریِ موجودیت‌ها نمی‌خواند
        plantAnimator = new PlantAnimator(pamPlayer, mapServices);
        zombieAnimator = new ZombieAnimator(pamPlayer, mapServices);
        // این دو انیمیتر قبلاً هیچ‌جا ساخته نمی‌شدند و به همین دلیل خورشید و تیر هرگز رندر
        // نمی‌شدند — باگ منطقیِ ناپدید����دن آن‌ها همین نبودِ سیم‌کشی بود (نه فقط مسیر PAM)
        collectibleAnimator = new CollectibleAnimator(pamPlayer, mapServices);
        projectileAnimator = new ProjectileAnimator(pamPlayer, mapServices);
        lawnMoverAnimator = new LawnMoverAnimator(pamPlayer, mapServices);
        obstacleAnimator = new ObstacleAnimator(pamPlayer, mapServices);
        vaseAnimator = new VaseAnimator(pamPlayer, mapServices);
        boardAnimator = new BoardAnimator(pamPlayer);
        iceWindAnimator = new IceWindAnimator(pamPlayer, mapServices);

        shovelCursorTexture = tryLoadTexture(SHOVEL_CURSOR_PATH);
        plantFoodCursorTexture = tryLoadTexture(PLANT_FOOD_CURSOR_PATH);

        // HUD روی همان viewport/batch دنیای مجازی سوار می‌شود تا مختصاتش با رندر زمین هم‌مقیاس باشد؛
        // اندازه‌ی دنیای مجازیِ واقعی (effectiveWorldWidth/Height) به آن پاس داده می‌شود تا با
        // دوربینِ بالا هماهنگ بماند، نه عددِ ثابتِ قدیمی
        // plantAnimator پاس داده می‌شود تا آیکون پاکت‌ها همان انیمیشن idle گیاه از فایل PAM باشد
        hud = new GameHud(viewport, batch, effectiveWorldWidth, effectiveWorldHeight, plantAnimator, collectibleAnimator);
    }

    public void setInputHandler(GameInputHandler inputHandler) {
        this.inputHandler = inputHandler;
        hud.setInputHandler(inputHandler);
    }

    // GameScreen از اینجا کلیک دکمه‌ی توقف (داخل GameHud) را به منطق خودش وصل می‌کند
    public void setPauseClickListener(Runnable onPauseClicked) {
        hud.setPauseClickListener(onPauseClicked);
    }

    // مینی‌گیم‌هایی که گیاه کاشته نمی‌شود (I, Zombie / Wall-nut Bowling) با این متد دکمه‌ی
    // بیل و غذای گیاه را از HUD برمی‌دارند
    public void setRedLineForced(boolean v)  { this.redLineForced = v; }
    public void setSunCounterVisible(boolean v) { hud.setSunCounterVisible(v); }
    public void setCouchPlayCursors(Supplier<PlantType>  plantFn,
                                    Supplier<ZombieType> zombieFn,
                                    IntSupplier rowFn, IntSupplier colFn) {
        couchPlantCursorFn  = plantFn;
        couchZombieCursorFn = zombieFn;
        couchZombieRowFn    = rowFn;
        couchZombieColFn    = colFn;
    }

    public void setToolButtonsVisible(boolean visible) {
        hud.setToolButtonsVisible(visible);
    }

    /**
     * مینی‌گیم I, Zombie وضعیت مغز هر ردیف را از اینجا می‌دهد (طول آرایه = تعداد ردیف‌ها).
     * اگر null بماند، ستون مغزها اصلا رسم نمی‌شود، پس بقیه بازی‌ها دست‌نخورده می‌مانند.
     */
    public void setBrainRowStates(boolean[] brainRowStates) {
        this.brainRowStates = brainRowStates;
    }

    // GameScreen این Stage را همراه GameInputHandler در InputMultiplexer ثبت می‌کند
    public Stage getStage() {
        return hud.getStage();
    }

    // دیالوگ NPCها (views.npc.NpcDialogueView) برای کشیدن انیمیشن پنی و کریزی دیو به همین
    // PamPlayer نیاز دارد؛ GameScreen آن را از اینجا می‌گیرد تا GameView شلوغ نشود
    public PamPlayer getPamPlayer() {
        return pamPlayer;
    }

    // جایی برای گذاشتن نقشه‌ی بازی (بک‌گرا��د + مستطیل type="game play")؛ با عوض‌کردن فصل این متد
    // را با مسیر نقشه‌�� همان فصل صدا بزنید. اندازه‌ی tile و نقطه‌ی شروع صفحه هم از همینجا (از روی
    // مستطیل داخل نقشه) دوباره محاسبه می‌شوند — دیگر هیچ عدد هاردکدی برای آن‌ها نیست.
    public void loadMap(String internalPath) {
        mapServices.loadMap(internalPath, batch);
    }

    // مسیرِ نقشه‌ی فصل جاری را طبق قرارداد assets/maps/<نام‌چپتر>.tmx می‌سازد؛ اگر فصل جاری در
    // AdventureManager در دسترس نبود، به اولین فصلِ موجود و در نهایت به FALLBACK_CHAPTER_NAME برمی‌گردد
    private String resolveMapPathForCurrentChapter() {
        // بازی امتیازی (Score Game) هیچ Chapter‌ای ندارد؛ اگر بازیِ جاری امتیازی باشد و آدرسِ
        // نقشه‌ی مخصوصش تنظیم شده باشد، همان به‌عنوان بک‌گراند بارگذاری می‌شود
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

    // اگر لازم بود در طول اجرا (مثلاً هنگام ورود به فصلِ بعدی) نقشه دوباره بر اساس فصلِ جاری عوض شود
    public void reloadMapForCurrentChapter() {
        loadMap(resolveMapPathForCurrentChapter());
        // اگر نقشه‌ی فصلِ جدید اندازه‌ی پیکسلیِ متفاوتی داشته باشد، دوربین هم باید دوباره
        // با همان اندازه‌ی جدید تنظیم شو�� تا دوباره فضای اضافه دورِ نقشه دیده نشود
        effectiveWorldWidth = mapServices.getMapPixelWidth() > 0 ? mapServices.getMapPixelWidth() : WORLD_WIDTH;
        effectiveWorldHeight = mapServices.getMapPixelHeight() > 0 ? mapServices.getMapPixelHeight() : WORLD_HEIGHT;
        viewport.setWorldSize(effectiveWorldWidth, effectiveWorldHeight);
        viewport.apply(true);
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

    private void renderTileBowlingWallNuts(Tile tile, CurrentGameData gameData, float delta) {
        if (tile.getBowlingWallNuts() == null) return;

        for (BowlingWallNut walnut : tile.getBowlingWallNuts()) {
            Vector2 position = walnut.getPosition();
            if (position == null) continue;

            // همون فرمول رسم زامبی‌ها (خط ۴۲۲ همین فایل): مختصات مدل (۱۰۰ واحد به‌ازای هر تایل)
            // رو به مختصات واقعی دنیای رندر تبدیل می‌کنیم - قبلاً اینجا مستقیم walnut.getPosition().x
            // به‌عنوان مختصات دنیا استفاده می‌شد که کاملاً غلط بود (گردو یه‌جای اشتباه رسم می‌شد).
            float x = mapServices.getBoardOriginX() + mapServices.scaleModelXToWorld(position.x);
            // مهم: گردوی بولینگ برخلاف زامبی/گیاه روی محور Y هم حرکت می‌کند، پس باید از فرمولِ
            // پیوسته (boardYForModelY) استفاده کند، نه از ترکیبِ «ردیفِ تایل + افستِ داخلِ تایل».
            float y = boardYForModelY(position.y);

            if (!PamAssets.isEnabled()) continue;

            // نوع گردو -> نزدیک‌ترین گیاه واقعی بازی (چون asset اختصاصی «گردوی بولینگ» وجود نداره):
            // معمولی=Wall-nut، بزرگ=Tall-nut، منفجرشونده=Wall-nut با رنگ قرمز/نارنجی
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

            // چرخش پیوسته با گذر زمان - همون حس «داره می‌غلته» که خواسته شده بود
            float rotationDegrees = (walnut.getPosition().x + walnut.getPosition().y) * 1.5f;

            Color oldColor = batch.getColor().cpy();
            if (walnut instanceof ExplotionalWallNut) {
                batch.setColor(1f, 0.55f, 0.35f, 1f);
            }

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

    public void showMessage(String text) {
        hud.showMessage(text);
    }

    public void showMessage(String text, Color color) {
        hud.showMessage(text, color);
    }

    // اعلان‌ها طبق داک فاز ۲ (مثل اعلامِ موج جدید) با همان مکانیزمِ پیام بالا نشان داده می‌شوند،
    // فقط وسط و بالای صفحه (نگاه کنید به GameHud.showAnnouncement)
    public void showAnnouncement(String text) {
        hud.showAnnouncement(text);
    }

    // توالیِ «Ready / Set / Plant!» درستِ وسطِ صفحه (نگاه کنید به GameHud.showReadySetPlant)
    public void showReadySetPlant() {
        hud.showReadySetPlant();
    }

    public void render(CurrentGameData gameData, float delta) {
        Gdx.gl.glClearColor(0f, 0f, 0f, 1f);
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
        renderRedLine();

        // الزامی طبق README کتابخانه: به‌روزرسانی صف لود بافت‌ها در هر فریم
        textureBank.update();

        batch.setProjectionMatrix(camera.combined);
        batch.begin();
        if (gameData != null) {
            boardAnimator.drawBoard(batch, gameData, mapServices, viewport, delta);
            renderBoard(gameData, delta);
            // طبق درخواستِ صریح: باد یخی و جلوه‌ی گردباد باید روی همه‌چیزِ دیگرِ صفحه (تایل‌ها،
            // گیاهان، زامبی‌ها، پرتابه‌ها، خورشیدها و...) کشیده شوند؛ برای همین این دو پاسِ رسم،
            // بعد از renderBoard و قبل از هر چیز دیگری (حتی نمادِ کنار موس) صدا زده می‌شوند
            renderIceWinds(gameData, delta);
            renderTornadoEffects(gameData, delta);
            // مغزهای مینی‌گیم I, Zombie (ستون سمت چپ زمین) + علامت ضربدر خورده‌شدن
            renderBrainColumn();
            renderCursorAttachment(delta);
            renderCouchPlayCursors(delta);
        }
        batch.end();

        // ویجت‌های Scene2D (پاکت‌ها، دکمه‌ی بیل، دکمه‌ی غذا، پیام) روی همان viewport رسم می‌شوند
        if (gameData != null) {
            hud.update(gameData, delta);
        }
        // ‫راهنمای مسیر گردوهای بولینگ: روی زمین و زیر HUD رسم می‌شود تا منطق حرکتشان دیده شود.‬
        if (gameData != null) renderBowlingGuides(gameData);
        hud.render(delta);
    }

    // رسم زمین: ردیف ۰ (بالای صفحه) اول کشیده می‌شود تا ردیف‌های پایین‌تر رویش بیفتند
    private void renderBoard(CurrentGameData gameData, float delta) {
        Tile[][] board = gameData.getGamePlay();

        // ‫قبل از حلقه‌ی ردیف‌ها، همه‌ی زامبی‌ها بر اساس موقعیت واقعی‌شان سطربندی می‌شوند تا هیچ
        //  زامبی‌ای از قلم نیفتد (توضیح کامل بالای groupZombiesByRenderRow).‬
        groupZombiesByRenderRow(gameData);

        for (int row = 0; row < Game.ROWS; row++) {
            // ۱) گیاهان این ردیف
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
                renderTileObstacles(tile, delta); // قبر و بشکه زیر گیاهان رسم می‌شوند
                renderTilePlants(tile, delta);
                renderTileBowlingWallNuts(tile, CurrentGameData.getCurrentGameData(), delta);
            }
            // ۲) زامبی‌های این ردیف (بعد از گیاهانِ همان ردیف و زیر موجودیت‌های ردیف پایین‌تر)
            renderRowZombies(gameData, row, delta);
            // ۲.۵) چمن‌زنِ این ردیف (روی زامبی‌ها رسم می‌شود، مثل بازیِ اصلی)
            renderRowLawnMower(gameData, row, delta);
            // ۳) تیرها و خورشیدهای این ردیف (روی گیاهان و زامبی‌ها رسم می‌شوند)
            renderRowProjectiles(gameData, row, delta);
            renderRowSuns(gameData, row, delta);
            renderRowPlantFood(gameData, row, delta);
        }
        // قوس lobber اختاپوس چند ردیف را از نظر بصری قطع می‌کند؛ اگر داخل حلقهٔ گسستهٔ ردیف
        // رسم شود، گیاهان ردیف بعدی روی مسیرش می‌افتند و حرکت تکه تکه دیده می‌شود.
        renderLobbedZombieProjectiles(gameData, delta);
    }

    private void renderRedLine() {
        if (!redLineForced) return;

        int redLineColumn = 3; // The line appears at the start of column 3

        Gdx.gl.glEnable(GL20.GL_BLEND);
        Gdx.gl.glBlendFunc(GL20.GL_SRC_ALPHA, GL20.GL_ONE_MINUS_SRC_ALPHA);
        shapeRenderer.setProjectionMatrix(camera.combined);
        shapeRenderer.begin(ShapeRenderer.ShapeType.Filled);

        // A semi-transparent red color
        shapeRenderer.setColor(1f, 0f, 0f, 0.6f);

        float lineX = redLineColumn * 100 + 400 - 30;
        float lineWidth = 4f; // Thickness of the line in pixels
        float boardHeight = 9 * 100 - 350;

        // Draw a rectangle to represent the line
//        shapeRenderer.rect(lineX - (lineWidth / 2f), 0, lineWidth, boardHeight);
        float cutFromBottom = 60f;

        // رسم مستطیل به عنوان خط عمودی
        // مختصات Y را به اندازه cutFromBottom بالا می‌بریم
        // و از ارتفاع کلی خط هم به همان اندازه کم می‌کنیم
        shapeRenderer.rect(
            lineX - (lineWidth / 2f),
            20 + cutFromBottom,
            lineWidth,
            boardHeight - cutFromBottom
        );

        shapeRenderer.end();
        Gdx.gl.glDisable(GL20.GL_BLEND);
    }

    // موانع ثابت تایل (قبر، بشکه و کوزه) — روی مرکز تایل و با همان سینک اندازه با تایل (مثل گیاهان)
    private void renderTileObstacles(Tile tile, float delta) {
        // مهم: کوزه هم در این شرط حساب می‌شود؛ قبلاً فقط قبر/بشکه چک می‌شد و در مینی‌گیم
        // Vase Breaker همین return اولیه باعث می‌شد هرگز به رسمِ کوزه نرسیم
        Vase vase = tile.getVase();
        if (!tile.hasGrave() && !tile.hasBarrel() && vase == null) return;

        float x = mapServices.xForCol(tile.getCol()) + mapServices.getTileWidth() / 2f;
        float y = boardYForRow(tile.getRow()) + mapServices.getTileHeight() / 2f;

        Grave grave = tile.getGrave();
        if (grave != null) {
            // فلشِ روشنِ ضربه‌خوردنِ قبر خودش آپدیت نمی‌شود (قبر در حلقه‌ی اصلی آپدیت نمی‌شود)، پس
            // همین‌جا هر فریم جلو برده می‌شود؛ کلیدِ stateTime هم همیشه ثابت "idle" است، بنابراین با
            // روشن‌شدنِ رنگ حینِ ضربه، تایمرِ انیمیشن هرگز صفر نمی‌شود (انیمیشن از اول پخش نمی‌شود)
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
        // کوزه‌ی مینی‌گیم Vase Breaker — روی قبر/بشکه‌ی همان خانه کشیده می‌شود
        if (vase != null) {
            float stateTime = nextStateTime(vase, "idle", delta);
            float vaseY = y + mapServices.getTileHeight() * VASE_ANCHOR_LIFT_TILES;
            vaseAnimator.drawVase(batch, vase, stateTime, x, vaseY);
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
        // سینک اندازه‌ی اسپرایت با اندازه‌ی واقعیِ تایل دیگر اینجا با Matrix4 دستی انجام نمی‌شود؛
        // خودِ PlantAnimator (که حالا mapServices را دارد) این اسکیل را مستقیماً به pamPlayer.draw
        // می‌دهد، همان‌طور که ZombieAnimator/ObstacleAnimator/CollectibleAnimator/ProjectileAnimator/
        // LawnMoverAnimator/IceWindAnimator هم همین‌کار را می‌کنند — این تنها راهِ مرکزیِ اسکیل است
        for (Plant plant : plants) {
            Tile drawTile = plant.getDisplayTile() != null ? plant.getDisplayTile() : tile;
            float x = mapServices.xForCol(drawTile.getCol()) + mapServices.getTileWidth() / 2f;
            float y = boardYForRow(drawTile.getRow()) + mapServices.getTileHeight() / 2f + PLANT_Y_OFFSET_PIXELS;
            // وقتی گیاه کاملاً یخ‌زده است (isFullyFrozen)، delta صفر داده می‌شود تا stateTime دیگر
            // جلو نرود — یعنی هر انیمیشنی که آن لحظه پخش می‌شد (idle/شلیک/...) دقیقاً روی همان
            // فریم متوقف (pause) می‌ماند، نه اینکه فقط دیده نشود یا کندتر اجرا شود
            float effectiveDelta = plant.isFullyFrozen() ? 0f : delta;
            // کلیدِ stateTime از resolveAnimStateKey گرفته می‌شود (نه مستقیم plant.getState())، چون
            // حینِ ضربه‌خوردن هم کلیپِ نمایشی idle است؛ اگر مستقیم "HIT" کلید می‌شد، تایمر با ورود/
            // خروج به HIT صفر می‌شد و انیمیشنِ idle از اول پخش می‌شد (خلافِ درخواستِ کاربر)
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

    // ==================================================================
    //  ‫سطربندی زامبی‌ها برای رسم.
    //
    //  باگی که کاربر دید: در حلقه‌ی رسم، شرط «zombie.getRow() != row» روی فیلدِ کش‌شده‌ی row
    //  کار می‌کرد. این فیلد فقط یک‌بار در سازنده/اسپاون از y ساخته می‌شود و بعد از هر جابه‌جایی
    //  ردیف، بازیابی سِیو یا اسپاونِ مینی‌گیم‌ها می‌توانست با position.y ناهمخوان شود. هر زامبی که
    //  فیلد row‌ش بیرون بازه‌ی ۰..۴ می‌افتاد یا با ردیف واقعی‌اش یکی نبود، در هیچ‌کدام از ۵ ردیف
    //  رسم نمی‌شد (بیشتر روی ردیف ۰ دیده می‌شد) و تازه نزدیک خط پایان که ردیفش دوباره سینک
    //  می‌شد، ناگهان ظاهر می‌شد.
    //
    //  حالا ردیفِ رسم از خودِ position.y گرفته می‌شود و اگر بیرون از زمین بود، به نزدیک‌ترین ردیف
    //  معتبر کلمپ می‌شود؛ پس هر زامبی دقیقاً یک‌بار و همیشه رسم می‌شود.‬
    // ==================================================================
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
                    + mapServices.getTileHeight() * ZOMBIE_ANCHOR_LIFT_TILES // بالا بردن لنگر تا زامبی داخل ردیف بنشیند، نه روی خط
                    + heightOffset;

            // زامبیِ یخ‌زده (isFrozenSolid) هم دقیقاً مثلِ گیاه: delta صفر می‌شود تا انیمیشنش
            // (راه‌رفتن/idle/...) روی همان فریمِ فعلی pause بماند، نه فقط کندتر شود؛ همین کار برای
            // زامبیِ داخلِ گردباد (isInTornado) هم انجام می‌شود چون آ�� هم موقتاً کاملا�� بی‌حرکت
            // است — جلوه‌ی گردباد خودش جدا و پیوسته در renderTornadoEffects رسم/پخش می‌شود
            float effectiveDelta = (zombie.isFrozenSolid() || zombie.isInTornado()) ? 0f : delta;
            // کلیدِ stateTime از resolveAnimStateKey گرفته می‌شود (نه مستقیم zombie.getZombieState())،
            // چون حینِ ضربه‌خوردن انیمیشنِ قبل از ضربه ادامه پید�� می‌کند؛ اگر مستقیم "HIT" کلید
            // می‌شد، تایمر با ورود/خروج به HIT صفر می‌شد و انیمیشن از اول پخش می‌شد
            float stateTime = nextStateTime(zombie, zombieAnimator.resolveAnimStateKey(zombie), effectiveDelta);
            zombieAnimator.drawZombie(batch, zombie, stateTime, x, y);
        }
    }

    // ==================================================================
    //  باد یخی (غارهای یخی) — طبق درخواستِ کاربر، روی کل صفحه و بالاترین لایه رسم می‌شود؛ به همین
    //  دلیل برخلافِ بقیه‌ی renderRowXxx، این متد به‌ازای هر ردیف صدا زده نمی‌شود، بلکه یک‌بار برای
    //  همه‌ی IceWindهای فعال، مستقیماً از render() (بعد از renderBoard) صدا می‌شود
    // ==================================================================
    private void renderIceWinds(CurrentGameData gameData, float delta) {
        for (IceWind iceWind : gameData.getIceWinds()) {
            if (iceWind == null || iceWind.isDestroyed()) continue;

            Vector2 position = iceWind.getPosition();
            if (position == null) continue;

            int row = iceWind.getRow();
            // برخلافِ نسخه‌ی قبلی (که ثابت وسطِ ردیف می‌ماند)، الان دقیقاً روی موقعیتِ لحظه‌ایِ
            // خودِ بادِ یخی رسم می‌شود — چون این جلوه با آن حرکت می‌کند، نه اینکه کشیده شود
            float x = mapServices.getBoardOriginX() + mapServices.scaleModelXToWorld(position.x);
            float y = boardYForRow(row) + mapServices.getTileHeight() / 2f;

            float stateTime = nextStateTime(iceWind, "moving", delta);
            iceWindAnimator.drawIceWind(batch, iceWind, stateTime, x, y);
        }
    }

    // ==================================================================
    //  گردباد (مصر باستان) — جلوه‌ای که روی زامبی‌های هنوز داخلِ تاخیرِ گردباد (Zombie.isInTornado)
    //  رسم می‌شود؛ همین‌طور طبق درخواستِ کاربر در بالاترین لایه، بعد از renderBoard، و برای همه‌ی
    //  ردیف‌ها یک‌جا (نه داخلِ حلقه‌ی هر ردیف) صدا زده می‌شود
    // ==================================================================
    private void renderTornadoEffects(CurrentGameData gameData, float delta) {
        Set<Zombie> stillInTornado = new HashSet<>();

        for (Zombie zombie : gameData.getZombies()) {
            if (!zombie.isInTornado()) continue;
            stillInTornado.add(zombie);

            Vector2 position = zombie.getPosition();
            if (position == null) continue;

            int row = zombie.getRow();
            float x = mapServices.getBoardOriginX() + mapServices.scaleModelXToWorld(position.x);
            float y = boardYForRow(row)
                    + mapServices.scaleModelYToWorld(position.y - row * HandleMapServices.MODEL_UNITS_PER_TILE)
                    + mapServices.getTileHeight() * TORNADO_EFFECT_ANCHOR_LIFT_TILES;

            // این stateTime عمداً از نقشه‌ی مشترکِ stateTimes/nextStateTime استفاده نمی‌کند (چون
            // کلیدش همان زامبی است که در renderRowZombies با یک stateKeyِ دیگر pause می‌شود)؛ اینجا
            // مستقل و پیوسته جلو می‌رود تا خودِ انیمیشنِ گردباد کامل پخش شود
            float stateTime = tornadoEffectStateTimes.getOrDefault(zombie, 0f) + delta;
            tornadoEffectStateTimes.put(zombie, stateTime);

            zombieAnimator.drawTornadoEffect(batch, stateTime, x, y);
        }

        // زامبی‌هایی که دیگر داخلِ گردباد نیستند از این نقشه حذف می‌شوند تا حافظه بی‌دلیل انباشته نشود
        tornadoEffectStateTimes.keySet().retainAll(stillInTornado);
    }

    // چمن‌زنِ این ردیف — قبلاً LawnMoverAnimator اصلاً در GameView ساخته و صدا زده نمی‌شد،
    // برای همین با اینکه موجودیتِ LawnMover در CurrentGameData ثبت/آپدیت می‌شد هیچ‌وقت رسم نمی‌شد
    private void renderRowLawnMower(CurrentGameData gameData, int row, float delta) {
        for (LawnMover lawnMover : gameData.getLawnMovers()) {
            if (lawnMover == null || lawnMover.getLine() != row) continue;
            Vector2 position = lawnMover.getPosition();
            if (position == null) continue;

            float x = mapServices.getBoardOriginX() + mapServices.scaleModelXToWorld(position.x);
            float y = boardYForRow(row) + mapServices.getTileHeight() / 2f;

            float stateTime = nextStateTime(lawnMover, lawnMover.getState().name(), delta);
            lawnMoverAnimator.drawLawnMower(batch, lawnMover, stateTime, x, y);
        }
    }

    // تیرهای (پرتابه‌های) این ردیف — موقعیت مدل با همان مقیاس تایل به دنیای رسم تبدیل می‌شود
    // (همان قرارداد رندر زامبی‌ها). قبلاً هیچ‌جا صدا زده نمی‌شد و تیرها نامرئی بودند
    private void renderRowProjectiles(CurrentGameData gameData, int row, float delta) {
        for (Projectile projectile : gameData.getProjectiles()) {
            Vector2 position = projectile.getPosition();
            if (position == null || projectile.getRow() != row) continue;
            if (isLobbedZombieProjectile(projectile)) continue;

            float x = mapServices.getBoardOriginX() + mapServices.scaleModelXToWorld(position.x);
            // فیکسِ باگ: قوسِ منجنیقیِ پرتابه‌های lobbed (کلم‌پرت و بقیه‌ی pult ها) قبلاً هیچ‌وقت
            // روی صفحه دیده نمی‌شد چون z (ارتفاعِ فرضی) فقط در فیزیکِ مدل حساب می‌شد ولی به رسم
            // راه پیدا نمی‌کرد؛ حالا با همان مقیاسِ scaleModelYToWorld، ارتفاعِ لحظه‌ای هم اضافه
            // می‌شود تا واقعاً بالا برود و درس�� روی هدف (نزدیکِ لبهٰی بالاییِ تایلش) فرود بیاید
            float heightOffset = mapServices.scaleModelYToWorld(projectile.getHeightAboveGround());
            float y;
            // ردیف ۰ بالای صفحه است، پس y مدلِ بزرگ‌تر باید پایین‌تر رسم شود. اگر با
            // boardYForRow گسسته جمع شود، وقتی تیر یک ردیف جابه‌جا می‌شود قوس تکه می‌شود.
            boolean bouncingPlantProjectile = projectile instanceof PlantProjectile
                    && ((PlantProjectile) projectile).isBouncing();
            boolean crossRowLob = projectile instanceof PlantProjectile
                    && ((PlantProjectile) projectile).isCrossRowLob();
            // Rotobaga/Starfruit (va Bowling Bulb-e monharef shode) hamishe bein-e chand
            // radif harekat mikonand; agar faghat ba boardYForRow-e gosaste rasm shavand
            // harekatshan tike-tike be nazar miresad, pas hamin masir-e rasm-e peyvaste
            // (mokhtasat-e motlagh-e model) barayeshan ham estefade mishavad
            boolean smoothMultiRowProjectile = projectile instanceof PlantProjectile
                    && ((PlantProjectile) projectile).isContinuousRowMovement();
            if (crossRowLob || bouncingPlantProjectile || smoothMultiRowProjectile) {
                // حبه‌های Grapeshot بین ردیف‌ها کمانه می‌کنند؛ y باید پیوسته و دقیقاً روی
                // لبه‌ی بالا/پایینِ زمین شطرنجی برگردد، نه با لیفتِ فرودِ lobber که هر دو
                // برخورد را بالاتر از مستطیلِ بازی نشان می‌داد.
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
            // گیاه به اندازه‌ی PLANT_Y_OFFSET_PIXELS بالاتر از مرکز تایل رسم می‌شود؛
            // پرتابه‌ی گیاه هم باید همان‌قدر بالا برود تا از دهنِ جابه‌جاشده خارج شود.
            // حبه‌های کمانه‌کننده‌ی Grapeshot از مرکز انفجار می‌آیند، نه از دهن گیاه؛
            // اگر همین آفست روی آن‌ها هم اعمال شود، برخورد بالا و پایین هر دو بالاتر از
            // لبه‌ی زمین شطرنجی دیده می‌شود.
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

    private void renderLobbedZombieProjectiles(CurrentGameData gameData, float delta) {
        for (Projectile projectile : gameData.getProjectiles()) {
            if (!isLobbedZombieProjectile(projectile)) continue;
            Vector2 position = projectile.getPosition();
            if (position == null) continue;

            float x = mapServices.getBoardOriginX() + mapServices.scaleModelXToWorld(position.x);
            float heightOffset = mapServices.scaleModelYToWorld(projectile.getHeightAboveGround());
            // مختصات پیوسته، بدون boardYForRow گسسته و بدون افت ناگهانی فرود
            float y = mapServices.getBoardOriginY()
                    + Game.ROWS * mapServices.getTileHeight()
                    - mapServices.scaleModelYToWorld(position.y)
                    + heightOffset
                    + PLANT_Y_OFFSET_PIXELS;

            float stateTime = nextStateTime(projectile, projectile.getProjectileState().name(), delta);
            projectileAnimator.drawProjectile(batch, projectile, stateTime, x, y);
        }
    }

    // خورشیدهای این ردیف — روی مرکز تایل. خورشید در‌حال‌سقوط: position.y مدل «مسافت طی‌شده از
    // آسمان» است (۰ تا row*100)، پس هرقدر کمتر افتاده باشد بالاتر رسم می‌شود تا دقیقاً روی مر��ز
    // تایل فرود بیاید؛ خورشیدِ تولیدشده توسط گل آفتابگردان مستقیم روی مرکز تایل ظاهر می‌شود
    private void renderRowSuns(CurrentGameData gameData, int row, float delta) {
        for (Sun sun : gameData.getSunsOnFloor()) {
            Tile tile = sun.getTile();
            Vector2 position = sun.getPosition();
            if (tile == null || position == null || tile.getRow() != row) continue;

            float x = mapServices.xForCol(tile.getCol()) + mapServices.getTileWidth() / 2f;
            float y = boardYForRow(row) + mapServices.getTileHeight() / 2f
                    + mapServices.scaleModelYToWorld(row * HandleMapServices.MODEL_UNITS_PER_TILE - position.y);

            float stateTime = nextStateTime(sun, sun.getSunState().name(), delta);
            collectibleAnimator.drawSun(batch, sun, stateTime, delta, x, y);
        }
    }

    // FIX: ghazaye giyahi-ye oftade rooye zamin (vaghti ghabr-e daraye PLANT_FOOD az bein
    // mire) ghablan hich ja render nemishod (halghe-ye render sedaash nemizad), baraye hamin
    // ham hich chizi rooye zamin nemioftad va ham click roosh chizi jam nemikard; in metod
    // daghighan ham-olgoo ba renderRowSuns bala ast
    private void renderRowPlantFood(CurrentGameData gameData, int row, float delta) {
        for (PlantFoodDrop food : gameData.getPlantFoodDrops()) {
            Tile tile = food.getTile();
            Vector2 position = food.getPosition();
            if (tile == null || position == null || tile.getRow() != row) continue;

            float x = mapServices.xForCol(tile.getCol()) + mapServices.getTileWidth() / 2f;
            float y = boardYForRow(row) + mapServices.getTileHeight() / 2f
                    + mapServices.scaleModelYToWorld(row * HandleMapServices.MODEL_UNITS_PER_TILE - position.y);

            float stateTime = nextStateTime(food, food.getState().name(), delta);
            collectibleAnimator.drawPlantFood(batch, food, stateTime, x, y);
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
        // ستونِ فرضیِ اسپاون (ستون دهم، اندیس Game.PLAYABLE_COLS) اصلاً قابل‌کاشت نیست؛
        // worldToTile فقط تا Game.TOTAL_COLS محدودیت دارد (چون برای منطق حرک��/اسپاونِ زامبی به
        // آن ستون هم نیاز هست)، پس اینجا جداگانه آن را از هایلایتِ روی صفحه خارج می‌کنیم
        if (col >= Game.PLAYABLE_COLS) return;

        Gdx.gl.glEnable(GL20.GL_BLEND);
        Gdx.gl.glBlendFunc(GL20.GL_SRC_ALPHA, GL20.GL_ONE_MINUS_SRC_ALPHA);
        shapeRenderer.setProjectionMatrix(camera.combined);
        shapeRenderer.begin(ShapeRenderer.ShapeType.Filled);

        // کل سطر و ستون خانه‌ی هدف، سفیدِ کم‌رنگ
        shapeRenderer.setColor(1f, 1f, 1f, 0.15f);
        // فقط داخل مستطیل اصلی ۹×۵ رسم می‌شود؛ ست��ن اسپاونِ فرضی جزو صفحه‌ی رسم‌شده نیست
        shapeRenderer.rect(mapServices.getBoardOriginX(), boardYForRow(row), mapServices.getBoardWidth(), mapServices.getTileHeight());        // سطر
        shapeRenderer.rect(mapServices.xForCol(col), mapServices.getBoardOriginY(), mapServices.getTileWidth(), mapServices.getBoardHeight());   // ستون

        // خودِ خانه‌ی هدف پررنگ‌تر
        shapeRenderer.setColor(1f, 1f, 1f, 0.35f);
        shapeRenderer.rect(mapServices.xForCol(col), boardYForRow(row), mapServices.getTileWidth(), mapServices.getTileHeight());

        shapeRenderer.end();
        Gdx.gl.glDisable(GL20.GL_BLEND);
    }

    // ==================================================================
    //  نماد کنار نشانگر موس (طبق داک):
    //  کاشت -> انیمیشن بیکار گیاه | برداشت -> نماد بیلچه | غذا -> نماد برگ
    // ==================================================================
    private void renderCouchPlayCursors(float delta) {
        if (couchPlantCursorFn == null) return;
        cursorAnimTime += delta;
        // P1: plant ghost follows mouse
        PlantType selPlant = couchPlantCursorFn.get();
        if (selPlant != null) {
            Vector2 mouse = screenToWorld(Gdx.input.getX(), Gdx.input.getY());
            plantAnimator.drawPlant(batch, selPlant, "idle", cursorAnimTime, mouse.x, mouse.y);
        }
        // P2: zombie ghost on keyboard-cursor tile
        ZombieType selZombie = couchZombieCursorFn != null ? couchZombieCursorFn.get() : null;
        if (selZombie != null && couchZombieRowFn != null) {
            int row = couchZombieRowFn.getAsInt();
            int col = couchZombieColFn.getAsInt();
            float tx = mapServices.xForCol(col) + mapServices.getTileWidth()  / 2f;
            float ty = boardYForRow(row)         + mapServices.getTileHeight() / 2f;
            zombieAnimator.drawZombie(batch, selZombie, "idle", cursorAnimTime, tx, ty);
        }
    }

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
                    // پی��‌نمایش گیاه دقیقاً روی نشانگر با همان ل��گرِ مرکزیِ رسم روی تایل؛
                    // آفست‌های هاردکدِ -50/-30 مربوط به تایلِ فرضیِ ۱۰۰ واحدی بودند و با
                    // اندازه‌ی واقعی تایل (خوانده‌شده از نقشه) سازگار نبودند
                    plantAnimator.drawPlant(batch, selected, "idle", cursorAnimTime,
                            mouse.x, mouse.y);
                }
                break;
            }
            // مینی‌گیم I, Zombie: وقتی زامبی انتخاب شده و داریم می‌کاریم، همان انیمیشن idleِ خودِ
            // زامبی کنار موس نشان داده می‌شود (دقیقاً مثل پیش‌نمایشِ گیاه در حالت PLANT).
            // قبلاً ZOMBIE_HAND به default می‌افتاد و هیچ چیزی کنار موس دیده نمی‌شد
            case ZOMBIE_HAND: {
                ZombieType selectedZombie = inputHandler.getSelectedZombieType();
                if (selectedZombie != null) {
                    zombieAnimator.drawZombie(batch, selectedZombie, "idle", cursorAnimTime,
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
    //
    // نکته‌ی مهم: قبلاً اینجا از کست مستقیم (int) استفاده می‌شد که برای مقادیر منفی به‌جای
    // گرد کردن به سمت پایین (floor)، به سمت صفر رند می‌کند (مثلاً (int)(-0.3) == 0، نه -1).
    // همین باعث م��‌شد کلیک‌های کمی پایین‌تر/چپ‌تر از لبه‌ی صفحه (یک tile کامل کمتر از عرض/
    // ارتفاع هر خانه) به‌اشتباه به آخرین ردیف/ستون�� معتبر نگاشت شوند و «بیرون از جدول»
    // تشخیص داده نشوند؛ چون کلیک‌بالای صفحه هیچ‌وقت مقدار منفی برای rowFromBottom نمی‌سازد،
    // این باگ فقط پایین/چپِ صفحه را نشان می‌داد، نه بالا را. MathUtils.floor همیشه به سمت
    // پایین گرد می‌کند و این عدم‌تقارن را برطرف می‌کند.
    public int[] worldToTile(float worldX, float worldY) {
        int col = MathUtils.floor((worldX - mapServices.getBoardOriginX()) / mapServices.getTileWidth());
        int rowFromBottom = MathUtils.floor((worldY - mapServices.getBoardOriginY()) / mapServices.getTileHeight());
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
    // ==================================================================
    //  ‫راهنمای بصری گردوهای بولینگ: یک خط‌چینِ رنگی در جهت حرکت هر گردو + هاله‌ای زیر آن.
    //  رنگ‌ها با کارت‌های نوار نقاله و کارتِ راهنمای مینی‌گیم یکی است:
    //    سفید = گردوی معمولی (اولین برخورد ۴۵ درجه، بعدی‌ها ۹۰ درجه)
    //    نارنجی = گردوی انفجاری (مستقیم، انفجار ۳×۳)
    //    زرد = گردوی بزرگ (همیشه مستقیم و لِه‌کننده)
    //  طولِ خط‌چین با تعداد برخوردها کم می‌شود تا «چند بار خورده» هم از روی صفحه معلوم باشد.‬
    // ==================================================================
    private void renderBowlingGuides(CurrentGameData gameData) {
        Tile[][] board = gameData.getGamePlay();
        if (board == null) return;

        List<BowlingWallNut> nuts = new ArrayList<>();
        List<Integer> nutRows = new ArrayList<>();
        for (int row = 0; row < board.length; row++) {
            for (int col = 0; col < board[row].length; col++) {
                Tile tile = board[row][col];
                if (tile == null || tile.getBowlingWallNuts() == null) continue;
                for (BowlingWallNut nut : tile.getBowlingWallNuts()) {
                    if (nut == null || nut.getPosition() == null) continue;
                    nuts.add(nut);
                    nutRows.add(tile.getRow()); // فقط برای دیباگ/ترتیب؛ مختصات رسم از خود position می‌آید
                }
            }
        }
        if (nuts.isEmpty()) return;

        float tileSize = mapServices.getTileWidth();

        Gdx.gl.glEnable(GL20.GL_BLEND);
        Gdx.gl.glBlendFunc(GL20.GL_SRC_ALPHA, GL20.GL_ONE_MINUS_SRC_ALPHA);
        shapeRenderer.setProjectionMatrix(camera.combined);
        shapeRenderer.begin(ShapeRenderer.ShapeType.Filled);

        for (int index = 0; index < nuts.size(); index++) {
            BowlingWallNut nut = nuts.get(index);
            Vector2 position = nut.getPosition();

            float centerX = mapServices.getBoardOriginX() + mapServices.scaleModelXToWorld(position.x) + tileSize / 2f;
            float centerY = boardYForModelY(position.y) + tileSize / 2f - 30f;

            Color guideColor;
            if (nut instanceof ExplotionalWallNut) {
                guideColor = new Color(1f, 0.55f, 0.3f, 1f);
            } else if (nut instanceof BigWallNut) {
                guideColor = new Color(1f, 0.86f, 0.35f, 1f);
            } else {
                guideColor = new Color(0.95f, 0.97f, 1f, 1f);
            }

            // هاله‌ی زیر گردو
            shapeRenderer.setColor(guideColor.r, guideColor.g, guideColor.b, 0.20f);
            shapeRenderer.circle(centerX, centerY - tileSize * 0.18f, tileSize * 0.30f, 24);

            float dirX = nut.getVelocityX();
            float dirY = nut.getVelocityY();
            float length = (float) Math.sqrt(dirX * dirX + dirY * dirY);
            if (length < 0.001f) continue;
            dirX /= length;
            dirY /= length;

            // خط‌چین جهت حرکت (در واحد دنیای رسم، مقیاسِ افقی و عمودی تایل جدا اعمال می‌شود)
            float stepX = mapServices.scaleModelXToWorld(dirX * 22f);
            // علامتِ منفی: در مدل، y بزرگتر = ردیفِ پایین‌تر، ولی در صفحه y بزرگتر = بالاتر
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

        shapeRenderer.end();
        Gdx.gl.glDisable(GL20.GL_BLEND);
    }

    private float boardYForRow(int row) {
        return mapServices.getBoardOriginY() + (Game.ROWS - 1 - row) * mapServices.getTileHeight();
    }

    /**
     * ‏��بدیلِ پیوسته‌ی مختصاتِ y در مدل (۱۰۰ واحد به‌ازای هر ردیف، ردیف ۰ بالا) به y دنیای رسم.
     *
     * فرمولِ قدیمی که برای موجودیت‌هایِ فقط-افقی استفاده می‌شود
     * (boardYForRow(row) + scale(y - row*100)) برای چیزی که روی محور Y حرکت می‌کند ناپیو��ته است:
     * داخلِ یک تایل، افزایشِ y روبه‌بالا جمع می‌شد اما با ردِ شدن از مرزِ ردیف، جمله‌ی ردیف
     * یک تایلِ کامل در جهتِ مخالف می‌پرید — دقیقاً همان «جهش به بالا، بعد سرازیری، باز جهش».
     * این فرمول در مرکزِ ردیف‌ها دقیقاً همان مقدارِ قبلی را می‌دهد، ولی کاملاً پیوسته است.
     */
    private float boardYForModelY(float modelY) {
        return mapServices.getBoardOriginY()
                + Game.ROWS * mapServices.getTileHeight()
                - mapServices.scaleModelYToWorld(modelY);
    }

    // stateTime هر موجودیت را جدا جلو می‌برد و با تعویض حالت منطقی، صفرش می‌ک��د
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

    // ------------------------------------------------------------------
    // ستون مغزها (فقط در I, Zombie): برای هر ردیف یک مغز در لبه چپ زمین؛ اگر خورده شده
    // باشد مغز کم‌رنگ می‌شود و علامت ضربدر روی آن کشیده می‌شود.
    // ------------------------------------------------------------------
    private void renderBrainColumn() {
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
            float y = boardYForRow(row) + (tileHeight - size) / 2f;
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

    // تصویر مغز فقط یک بار تلاش می‌شود (هر دو مسیر ممکن internal) تا هر فریم لود ناموفق تکرار نشود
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

    public void resize(int width, int height) {
        viewport.update(width, height, true); // stage هم روی همین viewport است و خودش به‌روز می‌شود
    }

    public void dispose() {
        hud.dispose();
        batch.dispose();
        shapeRenderer.dispose();
        whitePixel.dispose();
        mapServices.dispose();
        vaseAnimator.dispose();
        if (brainTexture != null) brainTexture.dispose();
        if (shovelCursorTexture != null) shovelCursorTexture.dispose();
        if (plantFoodCursorTexture != null) plantFoodCursorTexture.dispose();
        stateTimes.clear();
        lastStates.clear();
    }
}
