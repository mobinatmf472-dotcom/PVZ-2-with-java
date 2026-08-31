package com.workshop.views.hud;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.Pixmap;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.Batch;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.scenes.scene2d.Actor;
import com.badlogic.gdx.scenes.scene2d.InputEvent;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.scenes.scene2d.ui.ImageButton;
import com.badlogic.gdx.scenes.scene2d.ui.Label;
import com.badlogic.gdx.scenes.scene2d.ui.ScrollPane;
import com.badlogic.gdx.scenes.scene2d.ui.Skin;
import com.badlogic.gdx.scenes.scene2d.ui.TextButton;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import com.badlogic.gdx.scenes.scene2d.utils.ClickListener;
import com.badlogic.gdx.scenes.scene2d.utils.Drawable;
import com.badlogic.gdx.scenes.scene2d.utils.TextureRegionDrawable;
import com.badlogic.gdx.utils.Align;
import com.badlogic.gdx.utils.viewport.Viewport;
import com.workshop.models.Game;
import com.workshop.models.gameModels.CurrentGameData;
import com.workshop.models.gameModels.enums.PlantType;
import com.workshop.models.gameModels.enums.SpecialLevelType;
import com.workshop.services.GameMechanismServices;
import com.workshop.services.SettingsService;
import com.workshop.views.animators.CollectibleAnimator;
import com.workshop.views.animators.PlantAnimator;
import com.workshop.views.Uimanager;
import com.workshop.views.inputHandlers.GameInputHandler;
import pvz.skin.PvzSkin;

import java.util.ArrayList;
import java.util.List;
import com.workshop.views.ui.UiFonts;

/**
 * HUD صفحه‌ی بازی — تمام UI اسکین‌دار (Scene2D) اینجا ساخته و مدیریت می‌شود تا
 * GameView فقط به رسم زمین و موجودیت‌ها برسد:
 *  - دکمه‌ی بیل        -> ImageButton با استایل آماده‌ی اسکین "ingame_shovel"
 *  - دکمه‌ی غذای گیاه  -> ImageButton با استایل آماده‌ی اسکین "plantfood" + Label تعداد
 *  - نوار پاکت گیاهان  -> SeedPacketWidget ها (کلاس جدا در همین پکیج)
 *  - پیام خطا/توست     -> Label با استایل "big_outline" اسکین
 *
 * اسکین از کتابخونه‌ی pvz-skin می‌آید (PvzSkin.get()) و طبق قرارداد پروژه در
 * Uimanager.skin نگه‌داری می‌شود تا بین ویوها مشترک بماند (پس اینجا dispose نمی‌شود).
 *
 * Stage روی همان viewport/batch دنیای مجازی‌ی GameView ساخته می‌شود تا مختصات
 * دکمه‌ها با بقیه‌ی رندر هم‌مقیاس باشد. GameScreen باید getStage() را همراه
 * GameInputHandler در یک InputMultiplexer ثبت کند (Stage اول، تا کلیک روی
 * ویجت‌ها زودتر مصرف شود).
 */
public class GameHud {

    // ------------------------------------------------------------------
    // ثابت‌های چیدمان و رنگ (بین HUD و ویجت پاکت مشترک‌اند)
    // ------------------------------------------------------------------
    public static final float SEED_PACKET_SIZE = 104f; // کمی بزرگ‌تر — با گپِ کمتر، تراکم کلی حفظ می‌شود
    public static final Color SELECTED_TINT = new Color(1f, 0.85f, 0.25f, 1f);
    // تینت تیره‌ی کول‌داون (DISABLED_TINT) حذف شد — به درخواست کاربر، وضعیت کول‌داون فقط با
    // عدد تایمر روی پاکت دیده می‌شود و پاکت تیره نمی‌شود

    private static final float SEED_PACKET_GAP = 8f; // متراکم‌تر
    private static final float SEED_BAR_X = 25f;             // نوار پاکت‌ها سمت چپ صفحه
    private static final float SEED_BAR_TOP_MARGIN = 140f;   // فاصله‌ی بالای اولین پاکت از سقف
    private static final float SHOVEL_X_MARGIN = 145f;       // دکمه‌ی بیل: پایین سمت راست
    private static final float SHOVEL_Y = 25f;
    private static final float SHOVEL_SIZE = 110f;
    private static final float PLANT_FOOD_X = 25f;           // دکمه‌ی غذای گیاه: پایین سمت چپ
    private static final float PLANT_FOOD_Y = 25f;
    private static final float PLANT_FOOD_SIZE = 110f;
    // دکمه‌ی توقف (Pause): قبلاً داخل GameScreen ساخته می‌شد و بالا-چپ بود؛ طبق درخواست کاربر
    // حالا داخل HUD ساخته می‌شود (اصل تک‌مسئولیتی) و به بالا-راست منتقل شده؛ اندازه/پدینگ همان قبلی ماند
    private static final float PAUSE_SIZE = 56f;
    private static final float PAUSE_PAD = 16f;
    private static final float MESSAGE_WIDTH = 600f;
    // فیکسِ باگ: طولِ برخی پیام‌ها (مثلِ پاداشِ کوئست) از MESSAGE_WIDTH با فونتِ کاملِ اندازه‌ی
    // استایلِ "big_outline" بیرون می‌زد؛ MESSAGE_HEIGHT بزرگ‌تر شد (جا برای چند خط) و
    // MESSAGE_FONT_SCALE فونت را کمی کوچک‌تر می‌کند؛ wrap هم در buildMessageLabel فعال می‌شود
    private static final float MESSAGE_HEIGHT = 130f;
    private static final float MESSAGE_FONT_SCALE = 0.7f;
    private static final float MESSAGE_Y = 140f;
    private static final float MESSAGE_DURATION = 2.5f;
    // متنِ «Ready / Set / Plant!» درستِ وسطِ صفحه، بعدِ تمام‌شدنِ دیالوگِ NPC (یا بلافاصله اگر
    // مرحله دیالوگ ندارد)؛ با همان فونتِ سایرِ متن‌های وسطِ بازی (استایلِ "big_outline") ولی قرمز
    private static final float READY_SET_PLANT_WIDTH = 600f;
    private static final float READY_SET_PLANT_HEIGHT = 90f;
    private static final String[] READY_SET_PLANT_WORDS = {"Ready", "Set", "Plant!"};
    private static final float READY_SET_PLANT_WORD_SECONDS = 0.9f; // هر کلمه چند ثانیه دیده می‌شود
    private static final float READY_SET_PLANT_GAP_SECONDS = 0.25f; // فاصله‌ی خالیِ کوتاه بینِ کلمه‌ها
    // اعلان‌ها (طبق داک فاز ۲؛ مثل اعلامِ موج جدید) همان مکانیزم پیامِ بالا را دارند (استایل،
    // تایمر و مخفی‌شدنِ خودکار) ولی طبق درخواستِ کاربر وسط و بالای صفحه نشان داده می‌شوند
    private static final float ANNOUNCEMENT_WIDTH = 600f;
    private static final float ANNOUNCEMENT_HEIGHT = 60f;
    private static final float ANNOUNCEMENT_Y_FROM_TOP = 40f; //to do: فاصله از سقف صفحه؛ اگر لازم بود کم/زیاد کنید
    private static final float ANNOUNCEMENT_DURATION = 2.5f;
    // شمارنده‌ی مرحله‌ی خاصِ "Love Your Plants" (طبقِ درخواستِ کاربر): همان فونت/سیستمِ برچسب‌های
    // بالای صفحه (استایل "big_outline")، ولی برخلافِ announcementLabel که موقتی و خودکار مخفی می‌شود،
    // این یکی دائمی است (تا وقتی مرحله از نوعِ LOVE_YOUR_PLANTS است) و کمی پایین‌تر از آن جا گرفته
    // می‌شود تا با اعلان‌های موج جدید همپوشانی نداشته باشند
    private static final float LOVE_YOUR_PLANTS_LABEL_WIDTH = 600f;
    private static final float LOVE_YOUR_PLANTS_LABEL_HEIGHT = 50f;
    private static final float LOVE_YOUR_PLANTS_LABEL_Y_FROM_TOP = 105f; //to do: فاصله از سقف صفحه
    // شمارنده‌ی مرحله‌ی ویژه‌ی "Timed War" (همان الگوی loveYourPlantsLabel، دائمی و بالای صفحه):
    // «x/5 (you need to kill y zombies)» که x تعدادِ زامبیِ کشته‌شده در ۱۰ ثانیه‌ی اخیر (پنجره‌ی
    // رولینگ) است و هر لحظه می‌تواند کم/زیاد شود؛ وقتی ماموریت یک‌بار کامل شد، برای همیشه ثابت
    // (x=هدف, y=۰) و زرد می‌ماند
    private static final float TIMED_WAR_LABEL_WIDTH = 600f;
    private static final float TIMED_WAR_LABEL_HEIGHT = 50f;
    private static final float TIMED_WAR_LABEL_Y_FROM_TOP = 105f;
    private static final float SEED_BAR_BOTTOM_MARGIN = 150f;    // پایین نوار پاکت‌ها، بالای دکمه‌ی غذای گیاه
    private static final float SEED_BAR_SCROLLBAR_WIDTH = 14f;   // عرض اسکرول‌بار عمودی نوار پاکت‌ها

    // شمارنده‌ی خورشید: گوشه‌ی بالا-چپ، بالای نوار پاکت‌ها (مثل PvZ کلاسیک)
    private static final float SUN_ICON_SIZE = 72f;
    private static final float SUN_ICON_Y_FROM_TOP = 112f;
    private static final float SUN_COUNT_Y_FROM_TOP = 136f;
    //to do: اگر آیکون خورشید روی HUD کوچک/بزرگ بود، همین عدد را کم/زیاد کنید
    private static final float SUN_ICON_SCALE = 0.6f;

    // چیت‌های تست (به درخواست کاربر): دکمه‌های «+» بدون پس‌زمینه
    private static final int SUN_CHEAT_AMOUNT = 25;   //to do: هر کلیک روی چیت خورشید، این مقدار اضافه می‌شود
    private static final int FOOD_CHEAT_AMOUNT = 1;   //to do: هر کلیک روی چیت غذا، این مقدار اضافه می‌شود
    private static final float CHEAT_BUTTON_SIZE = 44f;

    // آیکون پاکت‌ها دیگر PNG لازم ندارد: انیمیشن idle خودِ گیاه از فایل PAM رسم می‌شود
    // (نگاه کنید به SeedPacketWidget و PlantAnimator.hasAnimationFor)

    private final Stage stage;
    private final Skin skin;
    private final PlantAnimator plantAnimator; // آیکون پاکت‌ها با انیمیشن PAM گیاهان رسم می‌شود
    private final CollectibleAnimator collectibleAnimator; // آیکون خورشیدِ HUD از PAM خورشید رسم می‌شود
    private final Texture whitePixel;              // بافت ۱×۱ سفید برای فالبک پس‌زمینه‌ی پاکت
    private final Drawable packetBackgroundFallback;
    private final float worldWidth;
    private final float worldHeight;

    // برای محاسبه‌ی وضعیت کول‌داون/خورشید پاکت‌ها (فقط خواندنی)
    private final GameMechanismServices service = new GameMechanismServices();
    // تشخیصِ فعال‌بودنِ حالتِ دیباگ برای نمایش/مخفی‌کردنِ دکمه‌های چیت (sunCheatButton/plantFoodCheatButton)
    private final SettingsService settingsService = new SettingsService();
    // وضعیتِ فعلیِ قابلیتِ نمایشِ دکمه‌های بیل/غذای گیاه (setToolButtonsVisible) — در
    // مینی‌گیم‌هایی مثل I,Zombie/Bowling فالس می‌شود؛ دکمه‌ِ چیتِ غذای گیاه باید همانجا
    // مخفی بماند حتی اگر حالتِ دیباگ فعال است.
    private boolean toolButtonsVisible = true;

    private final List<com.workshop.views.hud.SeedPacketWidget> seedPacketWidgets = new ArrayList<>();
    private List<PlantType> builtSeedBarTypes = new ArrayList<>();

    // نوار پاکت‌ها داخل یک ScrollPane است تا با زیادشدن تعداد گیاهان قابل‌اسکرول باشد
    private Table seedPacketTable;
    private ScrollPane seedPacketScrollPane;

    private ImageButton shovelButton;
    private ImageButton plantFoodButton;
    private ImageButton pauseButton;
    private Runnable onPauseClicked; // GameScreen اینجا showPauseOverlay خودرا وصل می‌کند
    private Label plantFoodCountLabel;
    private Label messageLabel;
    private Label announcementLabel;      // اعلان‌های وسط و بالای صفحه (طبق داک فاز ۲)
    private Label loveYourPlantsLabel;    // شمارنده‌ی دائمیِ تعدادِ گیاهانی که هنوز می‌توان ازدست داد (فقط مرحله‌ی LOVE_YOUR_PLANTS)
    private Label timedWarLabel;          // شمارنده‌ی دائمیِ ماموریتِ Timed War (فقط مرحله‌ی TIMED_WAR)
    private Label sunCountLabel;          // تعداد خورشید، زیر آیکون خورشید
    private SunIconActor sunIconActor;    // آیکون متحرک خورشید (بالا-چپ)
    private float sunIconAnimTime = 0f;
    private TextButton sunCheatButton;        // چیت +۲۵ خورشید (کنار شمارنده‌ی خورشید)
    private TextButton plantFoodCheatButton;  // چیت +۱ غذای گیاه (کنار دکمه‌ی غذا)

    // هندلر ورودی — HUD حالت تعامل را از آن می‌خواند (رنگ دکمه‌های فعال و پاکت انتخاب‌شده)
    private GameInputHandler inputHandler;

    private float messageTimer = 0f;
    private float announcementTimer = 0f;
    // وضعیتِ نمایشِ متوالیِ «Ready / Set / Plant!» — دقیقاً وسطِ صفحه، بعدِ دیالوگِ NPC
    private Label readySetPlantLabel;
    private int readySetPlantWordIndex = -1;   // ‎-1 یعنی غیرفعال
    private boolean readySetPlantInGap = false;
    private float readySetPlantTimer = 0f;

    public GameHud(Viewport viewport, SpriteBatch batch, float worldWidth, float worldHeight,
                   PlantAnimator plantAnimator, CollectibleAnimator collectibleAnimator) {
        this.worldWidth = worldWidth;
        this.worldHeight = worldHeight;
        this.plantAnimator = plantAnimator;
        this.collectibleAnimator = collectibleAnimator;

        // بافت ۱×۱ سفید و درا‌ویبل فالبک برای وقتی‌که کلید TenPatch در اطلس اسکین نباشد
        Pixmap pixmap = new Pixmap(1, 1, Pixmap.Format.RGBA8888);
        pixmap.setColor(Color.WHITE);
        pixmap.fill();
        whitePixel = new Texture(pixmap);
        pixmap.dispose();
        packetBackgroundFallback = new TextureRegionDrawable(new TextureRegion(whitePixel))
                .tint(new Color(0.15f, 0.15f, 0.15f, 0.85f));

        // اسکین pvz-skin — مشترک در Uimanager نگه‌داری می‌شود
//        if (Uimanager.getSkin() == null) {
//            Uimanager.getSkin() = PvzSkin.get();
//        }
        skin = Uimanager.getSkin();

        stage = new Stage(viewport, batch);
        buildShovelButton();
        buildPlantFoodButton();
        buildPauseButton();
        buildMessageLabel();
        buildAnnouncementLabel();
        buildReadySetPlantLabel();
        buildLoveYourPlantsLabel();
        buildTimedWarLabel();
        buildSeedBar();
        buildSunCounter();
        buildCheatButtons();
    }

    // نوار پاکت گیاهان (سمت چپ، عمودی) — یک ستون Table داخل ScrollPane تا با زیادشدن تعداد
    // گیاهان قابل‌اسکرول باشد؛ چون pvz-skin استایل ScrollPane ندارد، ریل و دستگیره با همان
    // بافت ۱×۱ سفید و تینت ساخته می‌شوند (بدون نیاز به فایل جدید در اسکین)
    private void buildSeedBar() {
        seedPacketTable = new Table();
        seedPacketTable.top();

        ScrollPane.ScrollPaneStyle scrollStyle = new ScrollPane.ScrollPaneStyle();
        TextureRegionDrawable trackDrawable = new TextureRegionDrawable(new TextureRegion(whitePixel));
        trackDrawable.setMinWidth(SEED_BAR_SCROLLBAR_WIDTH - 4f);
        scrollStyle.vScroll = trackDrawable.tint(new Color(0f, 0f, 0f, 0.45f));
        TextureRegionDrawable knobDrawable = new TextureRegionDrawable(new TextureRegion(whitePixel));
        knobDrawable.setMinWidth(SEED_BAR_SCROLLBAR_WIDTH - 4f);
        knobDrawable.setMinHeight(36f);
        scrollStyle.vScrollKnob = knobDrawable.tint(new Color(1f, 1f, 1f, 0.75f));

        seedPacketScrollPane = new ScrollPane(seedPacketTable, scrollStyle);
        seedPacketScrollPane.setScrollingDisabled(true, false); // فقط اسکرول عمودی
        seedPacketScrollPane.setFadeScrollBars(false);          // اسکرول‌بار همیشه دیده شود
        seedPacketScrollPane.setScrollbarsVisible(true);
        seedPacketScrollPane.setForceScroll(false, true);
        seedPacketScrollPane.setOverscroll(false, false);
        seedPacketScrollPane.setScrollBarPositions(false, true); // اسکرول‌بار سمت راست نوار

        float barWidth = SEED_PACKET_SIZE + SEED_BAR_SCROLLBAR_WIDTH + 8f;
        float barHeight = worldHeight - SEED_BAR_TOP_MARGIN - SEED_BAR_BOTTOM_MARGIN;
        seedPacketScrollPane.setBounds(SEED_BAR_X, worldHeight - SEED_BAR_TOP_MARGIN - barHeight,
                barWidth, barHeight);
        stage.addActor(seedPacketScrollPane);
    }

    // شمارنده‌ی خورشید بالای نوار پاکت‌ها: آیکون متحرک خورشید (کلیپ idle از PAM) + لیبل تعداد زیرش
    private void buildSunCounter() {
        sunIconActor = new SunIconActor();
        sunIconActor.setBounds(SEED_BAR_X, worldHeight - SUN_ICON_Y_FROM_TOP, SUN_ICON_SIZE, SUN_ICON_SIZE);
        stage.addActor(sunIconActor);

        sunCountLabel = new Label("0", skin, "medium_outline");
        sunCountLabel.setAlignment(Align.center);
        sunCountLabel.setBounds(SEED_BAR_X - 14f, worldHeight - SUN_COUNT_Y_FROM_TOP,
                SUN_ICON_SIZE + 28f, 24f);
        stage.addActor(sunCountLabel);
    }

    // آیکون متحرک خورشید در HUD — با همان PAM خورشید از CollectibleAnimator رسم می‌شود
    private class SunIconActor extends Actor {
        @Override
        public void draw(Batch batch, float parentAlpha) {
            if (collectibleAnimator == null) return;
            collectibleAnimator.drawSunIcon(batch, sunIconAnimTime,
                    getX() + getWidth() / 2f, getY() + getHeight() / 2f, SUN_ICON_SCALE);
        }
    }

    // دکمه‌های چیت (تست): «+» طلایی کنار شمارنده‌ی خورشید (+۲۵ در هر کلیک) و «+» سبز کنار
    // دکمه‌ی غذای گیاه (+۱ ��ر هر کلیک)؛ استایل TextButton برنامه‌ای ساخته می‌شود و عمداً هیچ
    // drawableای برای پس‌زمینه (up/down/over) تنظیم نمی‌شود — طبق درخواست، دکمه بدون پس‌زمینه است
    private void buildCheatButtons() {
        Label.LabelStyle labelStyle = skin.get("medium_outline", Label.LabelStyle.class);

        TextButton.TextButtonStyle sunStyle = new TextButton.TextButtonStyle();
        sunStyle.font = labelStyle.font;
        sunStyle.fontColor = new Color(1f, 0.85f, 0.2f, 1f);   // طلایی برای خورشید
        sunStyle.overFontColor = Color.WHITE;
        sunStyle.downFontColor = new Color(1f, 0.6f, 0.1f, 1f);

        sunCheatButton = new TextButton("+", sunStyle);
        sunCheatButton.getLabel().setFontScale(UiFonts.scale(1.8f));
        sunCheatButton.setBounds(SEED_BAR_X + SUN_ICON_SIZE + 5.0f,
                worldHeight - SUN_ICON_Y_FROM_TOP + 14f, CHEAT_BUTTON_SIZE, CHEAT_BUTTON_SIZE);
        sunCheatButton.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                CurrentGameData gameData = CurrentGameData.getCurrentGameData();
                if (gameData != null) {
                    gameData.setSunAmount(gameData.getSunAmount() + SUN_CHEAT_AMOUNT);
                }
            }
        });
        stage.addActor(sunCheatButton);

        TextButton.TextButtonStyle foodStyle = new TextButton.TextButtonStyle();
        foodStyle.font = labelStyle.font;
        foodStyle.fontColor = new Color(0.4f, 1f, 0.4f, 1f);   // سبز برای غذای گیاه
        foodStyle.overFontColor = Color.WHITE;
        foodStyle.downFontColor = new Color(0.2f, 0.8f, 0.2f, 1f);

        plantFoodCheatButton = new TextButton("+", foodStyle);
        plantFoodCheatButton.getLabel().setFontScale(UiFonts.scale(1.8f));
        plantFoodCheatButton.setBounds(PLANT_FOOD_X + PLANT_FOOD_SIZE + 8f,
                PLANT_FOOD_Y + 26f, CHEAT_BUTTON_SIZE, CHEAT_BUTTON_SIZE);
        plantFoodCheatButton.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                CurrentGameData gameData = CurrentGameData.getCurrentGameData();
                if (gameData != null) {
                    gameData.setPlantFoodCount(gameData.getPlantFoodCount() + FOOD_CHEAT_AMOUNT);
                }
            }
        });
        stage.addActor(plantFoodCheatButton);

        // طبقِ درخواستِ کاربر: این دکمه‌های چیت فقط وقتی حالتِ دیباگ فعال است باید دیده شوند؛
        // وضعیتِ اولیه اینجا ست می‌شود، ولی چون دیباگ‌مد ممکن است حینِ بازی از منوی تنظیمات عوض کند،
        // هر فریم درون update(...) هم دوباره با مقدارِ زنده‌ِ isDebugMode هم‌راستِ می‌شود.
        applyCheatButtonVisibility();
    }

    // همیشه هر دو شرط را با هم حساب می‌کند: دکمه‌ی چیتِ خورشید فقط به حالتِ دیباگ، ولی
    // دکمه‌ی چیتِ غذای گیاه همزمان به وضعیتِ toolButtonsVisible (مینی‌گیم‌ها) هم نیاز دارد
    private void applyCheatButtonVisibility() {
        boolean debugMode = settingsService.isDebugMode();
        sunCheatButton.setVisible(debugMode);
        sunCheatButton.setTouchable(debugMode ? com.badlogic.gdx.scenes.scene2d.Touchable.enabled : com.badlogic.gdx.scenes.scene2d.Touchable.disabled);

        boolean showPlantFoodCheat = debugMode && toolButtonsVisible;
        plantFoodCheatButton.setVisible(showPlantFoodCheat);
        plantFoodCheatButton.setTouchable(showPlantFoodCheat ? com.badlogic.gdx.scenes.scene2d.Touchable.enabled : com.badlogic.gdx.scenes.scene2d.Touchable.disabled);
    }

    // ==================================================================
    //  ساخت ویجت‌ها
    // ==================================================================

    // دکم��‌ی بیل (پایین سمت راست) — استایل آماده‌ی "ingame_shovel" از اسکین
    private void buildShovelButton() {
        shovelButton = new ImageButton(skin, "ingame_shovel");
        shovelButton.setPosition(worldWidth - SHOVEL_X_MARGIN, SHOVEL_Y);
        shovelButton.setSize(SHOVEL_SIZE, SHOVEL_SIZE);
        shovelButton.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                if (inputHandler != null) inputHandler.toggleShovel();
            }
        });
        stage.addActor(shovelButton);
    }

    // دکمه‌ی غذای گیاه (پایین سمت چپ) — استایل آماده‌ی "plantfood" از اسکین + Label تعداد
    private void buildPlantFoodButton() {
        plantFoodButton = new ImageButton(skin, "plantfood");
        plantFoodButton.setPosition(PLANT_FOOD_X, PLANT_FOOD_Y);
        plantFoodButton.setSize(PLANT_FOOD_SIZE, PLANT_FOOD_SIZE);
        plantFoodButton.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                if (inputHandler != null) inputHandler.togglePlantFood();
            }
        });
        stage.addActor(plantFoodButton);

        // تعداد غذای گیاه موجود، گوشه‌ی دکمه (Label با استایل اسکین)
        plantFoodCountLabel = new Label("x0", skin, "medium_outline");
        plantFoodCountLabel.setPosition(PLANT_FOOD_X + PLANT_FOOD_SIZE - 42f, PLANT_FOOD_Y + 4f);
        stage.addActor(plantFoodCountLabel);
    }

    // دکمه‌ی توقف (بالا سمت راست) — قبلاً داخل GameScreen.addPauseButton() با همین اندازه/پدینگ
    // ولی بالا سمت چپ ساخته می‌شد؛ فقط طرفش (چپ -> راست) عوض شده و بقیه بدون تغییر
    private void buildPauseButton() {
        Table wrapper = new Table();
        wrapper.setFillParent(true);
        wrapper.top().right();
        pauseButton = new ImageButton(skin, "ingame_pause");
        pauseButton.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                if (onPauseClicked != null) onPauseClicked.run();
            }
        });
        wrapper.add(pauseButton).size(PAUSE_SIZE).pad(PAUSE_PAD);
        stage.addActor(wrapper);
    }

    // برچسب پیام خطا/توست — استایل "big_outline" اسکین تا روی زمین بازی خوانا باشد
    private void buildMessageLabel() {
        messageLabel = new Label("", skin, "big_outline");
        messageLabel.setAlignment(Align.center);
        // فیکسِ باگ: فونتِ کمی کوچک‌تر + wrap فعال، تا پیام‌های بلند (مثلِ پاداشِ کوئست) به‌جای
        // بیرون‌زدن از عرضِ صفحه، خودشان را به خطِ بعد بشکنند
        messageLabel.setFontScale(MESSAGE_FONT_SCALE);
        messageLabel.setWrap(true);
        messageLabel.setBounds(worldWidth / 2f - MESSAGE_WIDTH / 2f, MESSAGE_Y, MESSAGE_WIDTH, MESSAGE_HEIGHT);
        messageLabel.setVisible(false);
        stage.addActor(messageLabel);
    }

    // برچسبِ «Ready / Set / Plant!» — دقیقاً وسطِ صفحه (نه پایین مثلِ messageLabel، نه بالا مثلِ
    // announcementLabel)، با همان استایلِ فونتِ سایرِ متن‌های وسطِ بازی ("big_outline") ولی قرمز
    private void buildReadySetPlantLabel() {
        readySetPlantLabel = new Label("", skin, "big_outline");
        readySetPlantLabel.setAlignment(Align.center);
        readySetPlantLabel.setColor(Color.RED);
        readySetPlantLabel.setBounds(worldWidth / 2f - READY_SET_PLANT_WIDTH / 2f,
                worldHeight / 2f - READY_SET_PLANT_HEIGHT / 2f,
                READY_SET_PLANT_WIDTH, READY_SET_PLANT_HEIGHT);
        readySetPlantLabel.setVisible(false);
        stage.addActor(readySetPlantLabel);
    }

    // GameScreen این را بعدِ تمام‌شدنِ دیالوگِ NPC (یا بلافاصله اگر مرحله دیالوگ نداشته باشد) صدا
    // می‌زند تا توالیِ سه‌کلمه‌ایِ Ready -> Set -> Plant! با فاصله‌ی کوتاهِ خالی بینِ هرکدام شروع شود
    public void showReadySetPlant() {
        readySetPlantWordIndex = 0;
        readySetPlantInGap = false;
        readySetPlantTimer = READY_SET_PLANT_WORD_SECONDS;
        readySetPlantLabel.setText(READY_SET_PLANT_WORDS[0]);
        readySetPlantLabel.setVisible(true);
    }

    // برچسبِ اعلان‌ها (طبق داک فاز ۲؛ مثل اعلامِ موج جدید) — همان استایل «big_outline»، ولی
    // وسط و بالای صفحه (نه پایین مثل messageLabel)
    private void buildAnnouncementLabel() {
        announcementLabel = new Label("", skin, "big_outline");
        announcementLabel.setAlignment(Align.center);
        announcementLabel.setBounds(worldWidth / 2f - ANNOUNCEMENT_WIDTH / 2f,
                worldHeight - ANNOUNCEMENT_Y_FROM_TOP - ANNOUNCEMENT_HEIGHT,
                ANNOUNCEMENT_WIDTH, ANNOUNCEMENT_HEIGHT);
        announcementLabel.setVisible(false);
        stage.addActor(announcementLabel);
    }

    // برچسب‌ی دائمیِ مرحله‌ی "Love Your Plants" (بالای صفحه، همان استایل "big_outline")؛
    // برخلافِ announcementLabel خودکار مخفی نمی‌شود، وضعیتش هر فریم در update() از رویِ
    // SpecialLevelType تعیین می‌شود
    private void buildLoveYourPlantsLabel() {
        loveYourPlantsLabel = new Label("", skin, "big_outline");
        loveYourPlantsLabel.setAlignment(Align.center);
        loveYourPlantsLabel.setBounds(worldWidth / 2f - LOVE_YOUR_PLANTS_LABEL_WIDTH / 2f,
                worldHeight - LOVE_YOUR_PLANTS_LABEL_Y_FROM_TOP - LOVE_YOUR_PLANTS_LABEL_HEIGHT,
                LOVE_YOUR_PLANTS_LABEL_WIDTH, LOVE_YOUR_PLANTS_LABEL_HEIGHT);
        loveYourPlantsLabel.setVisible(false);
        stage.addActor(loveYourPlantsLabel);
    }

    // برچسب‌ی دائمیِ مرحله‌ی "Timed War" (بالای صفحه، همان استایل "big_outline")؛ برخلافِ
    // announcementLabel خودکار مخفی نمی‌شود، وضعیتش هر فریم در update() از رویِ SpecialLevelType
    // تعیین می‌شود
    private void buildTimedWarLabel() {
        timedWarLabel = new Label("", skin, "big_outline");
        timedWarLabel.setAlignment(Align.center);
        timedWarLabel.setBounds(worldWidth / 2f - TIMED_WAR_LABEL_WIDTH / 2f,
                worldHeight - TIMED_WAR_LABEL_Y_FROM_TOP - TIMED_WAR_LABEL_HEIGHT,
                TIMED_WAR_LABEL_WIDTH, TIMED_WAR_LABEL_HEIGHT);
        timedWarLabel.setVisible(false);
        stage.addActor(timedWarLabel);
    }

    // اگر لیست گیاهان انتخاب‌شده عوض شده باشد، محتوای جدول پاکت‌ها از نو ساخته می‌شود؛
    // چیدمان دیگر دستی نیست — Table داخل ScrollPane خودش پاکت‌ها را زیر هم می‌چیند
    private void ensureSeedBarBuilt(CurrentGameData gameData) {
        List<PlantType> chosen = gameData.getChosenPlants();
        if (chosen == null) chosen = new ArrayList<>();
        if (chosen.equals(builtSeedBarTypes)) return;

        seedPacketTable.clear();
        seedPacketWidgets.clear();
        builtSeedBarTypes = new ArrayList<>(chosen);

        for (int i = 0; i < chosen.size(); i++) {
            SeedPacketWidget widget = new SeedPacketWidget(chosen.get(i), this);
            seedPacketWidgets.add(widget);
            seedPacketTable.add(widget)
                    .size(SEED_PACKET_SIZE, SEED_PACKET_SIZE)
                    .padBottom(SEED_PACKET_GAP)
                    .row();
        }
        seedPacketScrollPane.setScrollY(0); // بعد از بازسازی، به بالای لیست برگرد
    }

    // ==================================================================
    //  به‌روزرسانی و رسم فریم‌به‌فریم
    // ==================================================================

    // وضعیت ظاهری ویجت‌ها (رنگ حالت فعال، تعداد غذا، ساخت/به‌روزرسانی ��وار پاکت، تایمر توست)
    public void update(CurrentGameData gameData, float delta) {
        ensureSeedBarBuilt(gameData);

        GameInputHandler.Mode mode = inputHandler != null ? inputHandler.getMode() : GameInputHandler.Mode.NONE;

        // رنگ زرد وقتی حالت برداشت یا غذا فعال است (استایل‌های اسکین حالت checked ندارند)
        shovelButton.setColor(mode == GameInputHandler.Mode.SHOVEL ? SELECTED_TINT : Color.WHITE);
        plantFoodButton.setColor(mode == GameInputHandler.Mode.PLANT_FOOD ? SELECTED_TINT : Color.WHITE);
        // فیکسِ باگ: ImageButton زیرِ پوست خودش یک دکمه‌ی toggle است — با هر کلیکِ مستقیمِ روی
        // دکمه (جدا از رنگی که بالا ست می‌کنیم)، isChecked داخلی‌اش عوض می‌شود. وقتی حالت با یک
        // اکشنِ برنامه‌ای (اعمال‌شدنِ غذای گیاه روی گیاه، یا کلیک بیرون از زمین برای لغو) از
        // PLANT_FOOD/SHOVEL خارج می‌شود، آن isChecked داخلی هم‌قدم نمی‌آمد و دکمه تا کلیکِ دستیِ
        // بعدی تیره/فعال باقی می‌ماند. این‌جا هر فریم isChecked را دقیقاً هم‌راستا با mode واقعی
        // نگه می‌داریم تا هیچ‌وقت گیر نکند.
        shovelButton.setChecked(mode == GameInputHandler.Mode.SHOVEL);
        plantFoodButton.setChecked(mode == GameInputHandler.Mode.PLANT_FOOD);

        plantFoodCountLabel.setText("x" + gameData.getPlantFoodCount());

        // هر فریم وضعیتِ دکمه‌های چیت را با حالتِ فعلیِ دیباگ هم‌راست نگه می‌داریم تا اگر بازیکن از منوی
        // توقف/تنظیمات حالتِ دیباگ را عوض کند، دکمه‌ها بدون نیاز به ریستارتِ بازی فوراً ظاهر/مخفی شوند
        applyCheatButtonVisibility();

        // شمارنده‌ی خورشید: انیمیشن جلو می‌رود و عدد زیر آیکون هر فریم تازه می‌شود
        sunIconAnimTime += delta;
        sunCountLabel.setText(String.valueOf(gameData.getSunAmount()));

        if (messageTimer > 0f) {
            messageTimer -= delta;
            if (messageTimer <= 0f) {
                messageLabel.setVisible(false);
            }
        }

        if (announcementTimer > 0f) {
            announcementTimer -= delta;
            if (announcementTimer <= 0f) {
                announcementLabel.setVisible(false);
            }
        }

        updateReadySetPlant(delta);
        updateLoveYourPlantsLabel(gameData);
        updateTimedWarLabel(gameData);
    }

    // هر فریم توالیِ Ready -> (فاصله) -> Set -> (فاصله) -> Plant! -> مخفی را جلو می‌برد؛ فقط وقتی
    // showReadySetPlant صدا زده شده باشد فعال می‌شود (readySetPlantWordIndex >= 0)
    private void updateReadySetPlant(float delta) {
        if (readySetPlantWordIndex < 0) return;

        readySetPlantTimer -= delta;
        if (readySetPlantTimer > 0f) return;

        if (readySetPlantInGap) {
            readySetPlantWordIndex++;
            if (readySetPlantWordIndex >= READY_SET_PLANT_WORDS.length) {
                readySetPlantWordIndex = -1;
                readySetPlantLabel.setVisible(false);
                return;
            }
            readySetPlantInGap = false;
            readySetPlantLabel.setText(READY_SET_PLANT_WORDS[readySetPlantWordIndex]);
            readySetPlantLabel.setVisible(true);
            readySetPlantTimer = READY_SET_PLANT_WORD_SECONDS;
        } else {
            readySetPlantInGap = true;
            readySetPlantLabel.setVisible(false);
            readySetPlantTimer = READY_SET_PLANT_GAP_SECONDS;
        }
    }

    // فقط در مرحله‌ی LOVE_YOUR_PLANTS فعال می‌شود: تعدادِ قابل‌قبولِ باقی‌مانده‌ی ازدست
    // دادنِ گیاه (maxPlantLosses منهای plantsLostCount) هر فریم دوباره محاسبه و روی
    // برچسب‌ی دائمی نوشته می‌شود
    private void updateLoveYourPlantsLabel(CurrentGameData gameData) {
        Game currentGame = gameData.getCurrGame();
        if (currentGame == null || currentGame.getSpecialLevelType() != SpecialLevelType.LOVE_YOUR_PLANTS) {
            loveYourPlantsLabel.setVisible(false);
            return;
        }

        int remaining = Math.max(0, currentGame.getMaxPlantLosses() - gameData.getPlantsLostCount());
        loveYourPlantsLabel.setText("Plants you can still lose: " + remaining);
        loveYourPlantsLabel.setVisible(true);
    }

    // فقط در مرحله‌ی TIMED_WAR فعال می‌شود: هر فریم تعدادِ زامبیِ کشته‌شده در پنجره‌ی رولینگِ
    // اخیر (مثلاً ۱۰ ثانیه) دوباره حساب و روی برچسبِ دائمی نوشته می‌شود («x/هدف
    // (you need to kill y zombies)»). وقتی ماموریت یک‌بار کامل شد، برای همیشه روی
    // هدف/صفر ثابت می‌ماند و رنگش زرد می‌شود (SELECTED_TINT).
    private void updateTimedWarLabel(CurrentGameData gameData) {
        Game currentGame = gameData.getCurrGame();
        if (currentGame == null || currentGame.getSpecialLevelType() != SpecialLevelType.TIMED_WAR) {
            timedWarLabel.setVisible(false);
            return;
        }

        int target = currentGame.getTimedWarTargetKills();
        boolean missionCompleted = gameData.isTimedWarMissionCompleted();
        int recentKills = missionCompleted
                ? target
                : Math.min(target, gameData.getZombiesKilledInLastSeconds(currentGame.getTimedWarDurationSeconds()));
        int remaining = target - recentKills;

        timedWarLabel.setText(recentKills + "/" + target + " (you need to kill " + remaining + " zombies)");
        timedWarLabel.setColor(missionCompleted ? SELECTED_TINT : Color.WHITE);
        timedWarLabel.setVisible(true);
    }

    public void render(float delta) {
        stage.act(delta);
        stage.draw();
        // باگ رنگ صفحه: پاکت‌ها (SeedPacketWidget) و دکمه‌های بیل/غذا رنگ خودشان را با
        // setColor روی همین Batch مشترک با GameView تغییر می‌دهند (تیره=کول‌داون، زرد=انتخاب).
        // چون این Batch بین Stage این HUD و رسم دنیای بازی در GameView مشترک ��ست، هر رنگی
        // که آخرین ویجت رسم‌شده باقی گذاشته برای فریم بعد هم باقی می‌ماند و پس‌زمینه/زمین/گیاه‌ها
        // را ناخواسته تیره یا رنگی می‌کند. برای همین بعد از رسم HUD رنگ Batch را صریحاً به سفید برمی‌گردانیم.
        stage.getBatch().setColor(Color.WHITE);
    }

    // ==================================================================
    //  تعامل با GameView / GameInputHandler / SeedPacketWidget
    // ==================================================================

    public Stage getStage() {
        return stage;
    }

    public Skin getSkin() {
        return skin;
    }

    // انیمیتور مشترک گیاهان — SeedPacketWidget از آن برای رسم آیکون متحرک PAM استفاده می‌کند
    public PlantAnimator getPlantAnimator() {
        return plantAnimator;
    }

    public Drawable getPacketBackgroundFallback() {
        return packetBackgroundFallback;
    }

    public GameInputHandler getInputHandler() {
        return inputHandler;
    }

    public void setInputHandler(GameInputHandler inputHandler) {
        this.inputHandler = inputHandler;
    }

    // GameScreen اینجا منطقش خودش (showPauseOverlay) را وصل می‌کند؛ دکمه خودش همچنان داخل HUD می‌ماند
    public void setPauseClickListener(Runnable onPauseClicked) {
        this.onPauseClicked = onPauseClicked;
    }

    /**
     * ‏نمایش/مخفی‌کردنِ ابزارهایِ باغبانی (بیل و غذای گیاه + شمارنده‌اش و دکمه‌ی چیتِ غذا).
     *
     * در مینی‌گیم‌هایی مثل I, Zombie و Wall-nut Bowling اصلاً گیاهی کاشته نمی‌شود که بخواهیم با بیل
     * بکنیم یا بهش غذای گیاه بدهیم، پس این دو دکمه فقط جا می‌گرفتند و گمراه‌کننده بودند.
     */
    public void setSunCounterVisible(boolean visible) {
        if (sunIconActor   != null) sunIconActor.setVisible(visible);
        if (sunCountLabel  != null) sunCountLabel.setVisible(visible);
        if (sunCheatButton != null) sunCheatButton.setVisible(visible);
    }

    public void setToolButtonsVisible(boolean visible) {
        if (shovelButton != null) shovelButton.setVisible(visible);
        if (plantFoodButton != null) plantFoodButton.setVisible(visible);
        if (plantFoodCountLabel != null) plantFoodCountLabel.setVisible(visible);
        this.toolButtonsVisible = visible;
        // FIX: قبلاً اینجا plantFoodCheatButton بدون توجّه به حالتِ دیباگ visible می‌شد (یعنی با خروج از یک مینی‌گیم دکمه‌ی
        // چیت حتی بدون دیباگ دوباره ظاهر می‌شد)؛ حالا هم با وضعیتِ فعلیِ دیباگ هم‌راست می‌شود
        applyCheatButtonVisibility();
    }

    // توسط ClickListener ویجت پاکت صدا زده می‌شود
    public void notifySeedPacketClicked(PlantType type) {
        if (inputHandler != null) inputHandler.selectPlant(type);
    }

    public void showMessage(String text) {
        showMessage(text, Color.WHITE);
    }

    // اعلان‌های «موج/زامبی داره میاد» با رنگِ دلخواه (طبق درخواستِ کاربر: قرمز) نشان داده
    // می‌شوند؛ سایرِ پیام‌ها همچنان با رنگِ پیش‌فرض (سفید) نشان داده می‌شوند
    public void showMessage(String text, Color color) {
        if (text == null || text.isEmpty()) return;
        messageTimer = MESSAGE_DURATION;
        messageLabel.setText(text);
        messageLabel.setColor(color);
        messageLabel.setVisible(true);
    }

    // اعلان‌ها طبق داک فاز ۲ (مثل اعلامِ موج جدید) — همان مکانیزمِ showMessage، فقط روی برچسبِ
    // وسط-بالای صفحه
    public void showAnnouncement(String text) {
        if (text == null || text.isEmpty()) return;
        announcementTimer = ANNOUNCEMENT_DURATION;
        announcementLabel.setText(text);
        announcementLabel.setVisible(true);
    }

    // ==================================================================
    //  وضعیت قابل‌کاشت‌بودن (برای تیره‌کردن پاکت و پیام خطا)
    // ==================================================================
    public boolean hasEnoughSunFor(PlantType type, CurrentGameData gameData) {
        return service.hasEnoughSun(gameData.getSunAmount(), seedPacketSunCost(type, gameData));
    }

    public float remainingCooldownSeconds(PlantType type, CurrentGameData gameData) {
        float lastPlanted = gameData.getLastPlantingTimes().getOrDefault(type.getPlantName(), -100000f);
        PlantType rechargeType = seedPacketDisplayType(type, gameData);
        return service.getRemainingCooldownSeconds(gameData.getElapsedTime(), lastPlanted,
                service.effectiveRechargeSeconds(rechargeType, gameData));
    }

    public PlantType seedPacketDisplayType(PlantType type, CurrentGameData gameData) {
        if (type == PlantType.IMITATER && gameData != null && gameData.getImitaterCopiedType() != null) {
            return gameData.getImitaterCopiedType();
        }
        return type;
    }

    public int seedPacketSunCost(PlantType type, CurrentGameData gameData) {
        return seedPacketDisplayType(type, gameData).getSunCost();
    }

    public boolean isPlantableNow(PlantType type, CurrentGameData gameData) {
        return hasEnoughSunFor(type, gameData) && remainingCooldownSeconds(type, gameData) <= 0f;
    }

    // ==================================================================
    //  ابزارهای داخلی
    // ==================================================================
    public void dispose() {
        stage.dispose();
        // توجه: skin اینجا dispose نمی‌شود چون مشترک است و در Uimanager.skin نگه‌داری می‌شود
        whitePixel.dispose();
        seedPacketWidgets.clear();
    }
}
