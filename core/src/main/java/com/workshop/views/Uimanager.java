package com.workshop.views;


import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Screen;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.Pixmap;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.scenes.scene2d.InputEvent;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.scenes.scene2d.actions.Actions;
import com.badlogic.gdx.scenes.scene2d.ui.*;
import com.badlogic.gdx.scenes.scene2d.utils.ClickListener;
import com.badlogic.gdx.scenes.scene2d.utils.TextureRegionDrawable;
import com.badlogic.gdx.utils.Align;
import com.workshop.Main;
import com.workshop.models.GeneralApp;
import com.workshop.models.Player;
import com.workshop.views.audio.AudioManager;
import com.workshop.views.ui.CurrencyBox;
import com.workshop.views.ui.UiFonts;
import pvz.skin.PvzSkin;

/**
 * ‫اسکین واقعی PvZ2 (کتابخانه‌ی pizpizi:pvz-skin، از طریق JitPack) جایگزین اسکین دست‌ساز قبلی شد.‬
 * ‫این کلاس فقط دو کار اضافه انجام می‌دهد که خودِ آن اسکین ندارد: ۱) نوار سکه/الماس مشترک بین همه‌ی‬
 * ‫منوها ۲) اعلان موقت (toast) برای خطاها. برای این دو مورد، دو Drawable ساده و بدون رنگ اسکین‬
 * ‫(نوار تیره‌ی نیمه‌شفاف پشت پاپ‌آپ‌ها) به‌صورت برنامه‌ای اضافه می‌شود چون بخشی از دارایی‌های گرافیکی‬
 * ‫اسکین نیستند (فقط رنگ ساده‌اند، نه یک عنصر طراحی‌شده).‬
 *
 * ‫نام سبک‌های موجود در اسکین (از مستندات کتابخانه):‬
 * ‫TextButton: default, brown, purple, green, green_small‬
 * ‫Label: default, big, secondary, medium, big_outline, medium_outline‬
 * ‫ImageButton: default, generic_close, generic_close_circle, settings, almanac, hud_quests,‬
 * ‫             hud_minigames, ingame_pause, ingame_2x, ingame_shovel, plantfood, next, previous, hud_zg‬
 * ‫CheckBox / ScrollPane / SelectBox / TextField / Slider(default-horizontal) / ProgressBar(default-horizontal,‬
 * ‫xp_green, xp_teal, xp_fuschia, xp_yellow, ingame_progress) / List: default‬
 * ‫این اسکین Window/Dialog ندارد؛ برای پاپ‌آپ‌ها به‌جای کلاس Dialog از Table با پس‌زمینه‌ی‬
 * ‫"image_ui_dialog_asset_inner_bkgd_10" استفاده می‌کنیم.‬
 */
public class Uimanager {
    private static Main main;
    private static Skin skin;

    /**
     * استیج فعالِ فعلی. لازم است تا پیام‌های شبکه‌ای (مانند دعوت به بازی)
     * هر جای بازی که باشیم بتوانند پاپ‌آپ نشان دهند.
     */
    private static Stage currentStage;

    public static void setCurrentStage(Stage stage) {
        currentStage = stage;
    }

    public static Stage getCurrentStage() {
        return currentStage;
    }

    public static void init(Main main) {
        Uimanager.main = main;
        if (skin == null) {
            skin = buildSkin();
            UiFonts.apply(skin);
        }
    }

    public static Skin getSkin() {
        if (skin == null) {
            skin = buildSkin();
            // ‫فونتِ همهٔ متن‌های منوها یک‌بار برای همیشه بزرگ می‌شود (دکمه‌ها بیشتر از بقیه).‬
            UiFonts.apply(skin);
        }
        return skin;
    }

    public static void setScreen(Screen screen) {
        if (main == null) {
            throw new IllegalStateException("Uimanager.init(Main) must be called before setScreen(...)");
        }
        AudioManager.playMenuMusic();
        main.setScreen(screen);
    }

    /**
     * ‫سند فاز دو: «در تمامی منوها (حتی در حین بازی)، تعداد سکه‌ها و الماس‌های کاربر قابل مشاهده است.‬
     * ‫همچنین در صورت فعال بودن حالت دیباگ، گزینه‌ای برای افزایش آن‌ها وجود دارد.»‬
     */
    public static Table buildTopBar(Runnable onChanged) {
        Skin skin = getSkin();
        Table bar = new Table();
        bar.left();

        // ‫درخواستِ کاربر: در همهٔ منوها همان باکسِ گرافیکیِ منوی ادونچر دیده شود،‬
        // ‫نه نوشتهٔ خالیِ «Coins: 0 / Gems: 0». پس همان ویجتِ CurrencyBox بازسازی می‌شود.‬
        Table walletHolder = new Table();

        Runnable refresh = () -> {
            Player current = GeneralApp.getCurrentPlayer();
            walletHolder.clearChildren();
            walletHolder.add(CurrencyBox.wallet(skin,
                    current != null ? current.getDiamonds() : 0,
                    current != null ? current.getCoins() : 0,
                    () -> setScreen(new ShopMenuView())));
        };
        refresh.run();

        bar.add(walletHolder).padRight(16);

        Player player = GeneralApp.getCurrentPlayer();
        boolean debugOn = player != null && player.getRamApp() != null && player.getRamApp().isDebugMode();
        if (debugOn) {
            TextButton addCoins = new TextButton("+100 Coins", skin, "green_small");
            addCoins.addListener(new ClickListener() {
                @Override
                public void clicked(InputEvent event, float x, float y) {
                    Player currentPlayer = GeneralApp.getCurrentPlayer();
                    if (currentPlayer != null) currentPlayer.setCoins(currentPlayer.getCoins() + 100);
                    refresh.run();
                    if (onChanged != null) onChanged.run();
                }
            });
            TextButton addDiamonds = new TextButton("+10 Gems", skin, "green_small");
            addDiamonds.addListener(new ClickListener() {
                @Override
                public void clicked(InputEvent event, float x, float y) {
                    Player currentPlayer = GeneralApp.getCurrentPlayer();
                    if (currentPlayer != null) currentPlayer.setDiamonds(currentPlayer.getDiamonds() + 10);
                    refresh.run();
                    if (onChanged != null) onChanged.run();
                }
            });
            bar.add(addCoins).padRight(10);
            bar.add(addDiamonds);
        }

        return bar;
    }

    /**
     * ‫سند فاز دو: «پیشنهاد می‌شود برای نمایش خطاها (در تمامی منوها) از اعلان‌های موقت استفاده کنید.»‬
     */
    public static void showToast(Stage stage, String message, boolean isError) {
        setCurrentStage(stage);
        Skin skin = getSkin();
        Label label = new Label(message, skin, "default");
        label.setColor(isError ? Color.SCARLET : Color.WHITE);
        label.setAlignment(Align.center);
        label.setWrap(true);

        Table container = new Table();
        container.setBackground(skin.getDrawable("image_ui_dialog_asset_inner_bkgd_10"));
        container.add(label).width(Math.min(500, stage.getViewport().getWorldWidth() - 40)).pad(16);
        container.pack();
        container.setPosition(
                (stage.getViewport().getWorldWidth() - container.getWidth()) / 2f,
                stage.getViewport().getWorldHeight() * 0.78f
        );

        stage.addActor(container);
        container.addAction(Actions.sequence(
                Actions.delay(2.2f),
                Actions.fadeOut(0.6f),
                Actions.removeActor()
        ));
    }

    /** پس‌زمینه‌ی نیمه‌شفاف پشتِ پاپ‌آپ‌ها (تنظیمات/اخبار) - بخشی از اسکین گرافیکی نیست، فقط یک رنگ ساده است. */
    public static com.badlogic.gdx.scenes.scene2d.utils.Drawable dim() {
        return solid(new Color(0f, 0f, 0f, 0.55f));
    }

    /**
     * ‫پاپ‌آپ عمومی روی Stage فعلی (این اسکین کلاس Dialog/Window ندارد، پس همه‌جا از این استفاده می‌شود‬
     * ‫به‌جای new Dialog(...)). محتوا را contentBuilder می‌سازد و می‌تواند با فراخوانی close آن را ببندد.‬
     */
    public interface OverlayContent {
        void build(Table content, Runnable close);
    }

    public static void showOverlay(Stage stage, String title, float width, OverlayContent contentBuilder) {
        showOverlay(stage, title, width, true, contentBuilder);
    }

    /**
     * ‫نسخه‌ی کامل با کنترل «بستن با کلیک بیرون / دکمه‌ی ضربدر».‬
     * ‫dismissible=false برای پاپ‌آپ‌هایی که بستنِ بدونِ دکمه‌شان بازی را در حالت توقف گیر می‌اندازد‬
     * ‫(اهداف مرحله، منوی توقف، پایان مرحله، دعوت و شروع مسابقه)؛ با این حالت کاربر مجبور است‬
     * ‫یکی از دکمه‌ها را بزند تا منطقِ مربوط به آن (مثل paused=false) حتماً اجرا شود.‬
     */
    public static void showOverlay(Stage stage, String title, float width, boolean dismissible, OverlayContent contentBuilder) {
        setCurrentStage(stage);
        Skin skin = getSkin();

        Table dimTable = new Table();
        dimTable.setFillParent(true);
        dimTable.setBackground(dim());
        stage.addActor(dimTable);

        Table panel = new Table();
        panel.setBackground(skin.getDrawable("image_ui_dialog_asset_inner_bkgd_10"));
        panel.pad(20);

        Table wrapper = new Table();
        wrapper.setFillParent(true);
        wrapper.add(panel).width(width);
        stage.addActor(wrapper);

        Runnable close = () -> {
            dimTable.remove();
            wrapper.remove();
        };

        if (title != null && !title.isEmpty()) {
            Table header = new Table();
            Label titleLabel = new Label(title, skin, "big");
            header.add(titleLabel).expandX().center();
            if (dismissible) {
                ImageButton closeBtn = new ImageButton(skin, "generic_close");
                closeBtn.addListener(new ClickListener() {
                    @Override
                    public void clicked(InputEvent event, float x, float y) {
                        close.run();
                    }
                });
                header.add(closeBtn).size(36).right();
            }
            panel.add(header).fillX().padBottom(16).row();
        }

        Table content = new Table();
        panel.add(content).row();
        contentBuilder.build(content, close);

        if (dismissible) {
            dimTable.addListener(new ClickListener() {
                @Override
                public void clicked(InputEvent event, float x, float y) {
                    close.run();
                }
            });
        }
    }

    /** خط اتصال ساده بین گره‌های سطح در نقشه‌ی مراحل - رنگ ساده، نه دارایی گرافیکی اسکین. */
    public static com.badlogic.gdx.scenes.scene2d.utils.Drawable connectorLine() {
        return solid(new Color(0.9f, 0.75f, 0.2f, 1f));
    }

    /**
     * ‫جایگزین موقت CheckBox (چون هنوز مطمئن نیستیم اسم استایل واقعی‌اش تو نسخه‌ی release چیه) -‬
     * ‫یک دکمه‌ی دوحالته با استایل‌های سبز/قهوه‌ای که مطمئناً تو اسکین هستند.‬
     */
    public static TextButton toggleButton(String label, boolean initial, java.util.function.Consumer<Boolean> onChange) {
        Skin skin = getSkin();
        boolean[] state = {initial};
        TextButton button = new TextButton(label + (state[0] ? ": ON" : ": OFF"), skin, state[0] ? "green" : "brown");
        button.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                state[0] = !state[0];
                button.setText(label + (state[0] ? ": ON" : ": OFF"));
                button.setStyle(skin.get(state[0] ? "green" : "brown", TextButton.TextButtonStyle.class));
                onChange.accept(state[0]);
            }
        });
        return button;
    }

    private static TextureRegionDrawable solid(Color color) {
        Pixmap pixmap = new Pixmap(4, 4, Pixmap.Format.RGBA8888);
        pixmap.setColor(color);
        pixmap.fill();
        TextureRegionDrawable drawable = new TextureRegionDrawable(new Texture(pixmap));
        pixmap.dispose();
        return drawable;
    }

    public static void dispose() {
        if (skin != null) {
            skin.dispose();
            skin = null;
        }
    }

    private static Skin buildSkin() {
        Skin skin1 = PvzSkin.get();
        Pixmap bgPixmap = new Pixmap(1, 1, Pixmap.Format.RGBA8888);
        bgPixmap.setColor(Color.DARK_GRAY);
        bgPixmap.fill();
        TextureRegionDrawable bgDrawable = new TextureRegionDrawable(new TextureRegion(new Texture(bgPixmap)));

        Pixmap listBgPixmap = new Pixmap(1, 1, Pixmap.Format.RGBA8888);
        listBgPixmap.setColor(Color.GRAY);
        listBgPixmap.fill();
        TextureRegionDrawable listBgDrawable = new TextureRegionDrawable(new TextureRegion(new Texture(listBgPixmap)));

// پاکسازی مموری Pixmap ها
        bgPixmap.dispose();
        listBgPixmap.dispose();

// ۲. ساخت استایل لیست (آیتم‌های داخل کشو)
        List.ListStyle listStyle = new List.ListStyle();
        listStyle.font = skin1.getFont("ASHLEYSCRIPTMTSTD"); // استفاده از فونتی که در JSON شماست
        listStyle.fontColorSelected = Color.WHITE;
        listStyle.fontColorUnselected = Color.LIGHT_GRAY;
        listStyle.selection = bgDrawable; // رنگ پس‌زمینه وقتی م��س روی آیتم می‌رود
        listStyle.background = listBgDrawable; // رنگ پس‌زمینه کل لیست

// ۳. ساخت استایل اسکرول
        ScrollPane.ScrollPaneStyle scrollStyle = new ScrollPane.ScrollPaneStyle();
        scrollStyle.background = listBgDrawable;

// ۴. ساخت استایل نهایی SelectBox
        SelectBox.SelectBoxStyle selectBoxStyle = new SelectBox.SelectBoxStyle();
        selectBoxStyle.font = skin1.getFont("ASHLEYSCRIPTMTSTD");
        selectBoxStyle.fontColor = Color.WHITE;
        selectBoxStyle.background = bgDrawable; // رنگ پس‌زمینه خود دکمه کشویی
        selectBoxStyle.scrollStyle = scrollStyle;
        selectBoxStyle.listStyle = listStyle;

        skin1.add("default", selectBoxStyle);
        return skin1;
    }

    public static Main getMain() {
        return main;
    }
}
