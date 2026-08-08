package com.workshop.views;


import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Screen;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.Pixmap;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.scenes.scene2d.Actor;
import com.badlogic.gdx.scenes.scene2d.InputEvent;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.scenes.scene2d.actions.Actions;
import com.badlogic.gdx.scenes.scene2d.ui.*;
import com.badlogic.gdx.scenes.scene2d.utils.ClickListener;
import com.badlogic.gdx.scenes.scene2d.utils.SpriteDrawable;
import com.badlogic.gdx.scenes.scene2d.utils.TextureRegionDrawable;
import com.badlogic.gdx.utils.Align;
import com.workshop.Main;
import com.workshop.models.GeneralApp;
import com.workshop.models.Player;

/**
 * ‫نکته: این کلاس به‌جای اینکه هر Screen اسکین خودش رو جدا و دوباره بسازه (که باعث تکرار کد و مصرف حافظه‬
 * ‫اضافی می‌شد)، یک Skin مشترک بین همه منوها می‌سازه و همچنین مسئول جابه‌جایی واقعی بین صفحات (setScreen) است.‬
 * ‫رنگ‌بندی به سمت تم گرم/چوبی (شبیه PvZ) متمایل شده؛ اگر بعدا اسپرایت واقعی بازی را داشتید،‬
 * ‫فقط کافی است متد buildSharedSkin را با بارگذاری یک اسکین JSON/اتلس واقعی جایگزین کنید.‬
 */
public class Uimanager {
    private static Main main;
    public static Skin skin;

    public static void init(Main main) {
        Uimanager.main = main;
        if (skin == null) {
            skin = buildSharedSkin();
        }
    }

    public static Skin getSkin() {
        if (skin == null) {
            skin = buildSharedSkin();
        }
        return skin;
    }

    public static void setScreen(Screen screen) {
        if (main == null) {
            throw new IllegalStateException("Uimanager.init(Main) must be called before setScreen(...)");
        }
        main.setScreen(screen);
    }

    /**
     * ‫سند فاز دو: «در تمامی منوها (حتی در حین بازی)، تعداد سکه‌ها و الماس‌های کاربر قابل مشاهده است.‬
     * ‫همچنین در صورت فعال بودن حالت دیباگ، گزینه‌ای برای افزایش آن‌ها وجود دارد.»‬
     * ‫چون این نوار در همه‌ی منوها تکرار می‌شود، اینجا یک بار پیاده‌سازی شده تا کد تکراری نداشته باشیم.‬
     */
    public static Table buildTopBar(Runnable onChanged) {
        Skin skin = getSkin();
        Table bar = new Table();
        bar.left();

        Label coinsLabel = new Label("", skin, "gold-value");
        Label diamondsLabel = new Label("", skin, "gold-value");

        Runnable refresh = () -> {
            Player player = GeneralApp.getCurrentPlayer();
            coinsLabel.setText("Coins: " + (player != null ? player.getCoins() : 0));
            diamondsLabel.setText("Diamonds: " + (player != null ? player.getDiamonds() : 0));
        };
        refresh.run();

        bar.add(coinsLabel).padRight(20);
        bar.add(diamondsLabel).padRight(20);

        Player player = GeneralApp.getCurrentPlayer();
        boolean debugOn = player != null && player.getRamApp() != null && player.getRamApp().isDebugMode();
        if (debugOn) {
            TextButton addCoins = new TextButton("+100 Coins (Debug)", skin, "green-btn");
            addCoins.addListener(new ClickListener() {
                @Override
                public void clicked(InputEvent event, float x, float y) {
                    Player currentPlayer = GeneralApp.getCurrentPlayer();
                    if (currentPlayer != null) currentPlayer.setCoins(currentPlayer.getCoins() + 100);
                    refresh.run();
                    if (onChanged != null) onChanged.run();
                }
            });
            TextButton addDiamonds = new TextButton("+10 Diamonds (Debug)", skin, "green-btn");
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
     * ‫یک نوشته وسط صفحه می‌آید و بعد از چند ثانیه محو می‌شود. در همه‌ی منوها استفاده مجدد می‌شود.‬
     */
    public static void showToast(Stage stage, String message, boolean isError) {
        Skin skin = getSkin();
        Label.LabelStyle style = skin.get(isError ? "error" : "default", Label.LabelStyle.class);
        Label label = new Label(message, style);
        label.setAlignment(Align.center);
        label.setWrap(true);

        Table container = new Table();
//        container.setBackground(skin.getDrawable("panel-bg"));
        container.add(label).width(Math.min(500, stage.getViewport().getWorldWidth() - 40)).pad(16);
        container.pack();
        container.setPosition(
                (stage.getViewport().getWorldWidth() - container.getWidth()) / 2f,
                stage.getViewport().getWorldHeight() * 0.78f
        );

        stage.addActor(container);
        container.addAction(Actions.sequence(
                Actions.delay(2f),
                Actions.fadeOut(0.6f),
                Actions.removeActor()
        ));
    }

    public static void dispose() {
        if (skin != null) {
            skin.dispose();
            skin = null;
        }
    }

    private static TextureRegionDrawable solid(Color color) {
        Pixmap pixmap = new Pixmap(4, 4, Pixmap.Format.RGBA8888);
        pixmap.setColor(color);
        pixmap.fill();
        TextureRegionDrawable drawable = new TextureRegionDrawable(new Texture(pixmap));
        pixmap.dispose();
        return drawable;
    }

    private static Skin buildSharedSkin() {
        Skin skin = new Skin();
        BitmapFont font = new BitmapFont();
        skin.add("default-font", font);

        // ---------------- رنگ‌بندی گرم/چوبی (تقریب برنامه‌ای از تم PvZ، بدون اسپرایت واقعی) ----------------
        skin.add("white", solid(Color.WHITE));
        skin.add("panel-bg", solid(new Color(0.24f, 0.16f, 0.09f, 0.95f)));       // چوب تیره
        skin.add("card-bg", solid(new Color(0.42f, 0.30f, 0.16f, 1f)));            // چوب روشن‌تر
        skin.add("card-bg-hover", solid(new Color(0.52f, 0.38f, 0.20f, 1f)));
        skin.add("btn-up", solid(new Color(0.55f, 0.38f, 0.18f, 1f)));
        skin.add("btn-down", solid(new Color(0.35f, 0.24f, 0.11f, 1f)));
        skin.add("btn-red-up", solid(Color.FIREBRICK));
        skin.add("btn-green-up", solid(new Color(0.30f, 0.58f, 0.20f, 1f)));
        skin.add("progress-bg", solid(new Color(0.18f, 0.12f, 0.06f, 1f)));
        skin.add("progress-fill", solid(new Color(0.95f, 0.75f, 0.15f, 1f)));       // طلایی (سکه)
        skin.add("dim-bg", solid(new Color(0f, 0f, 0f, 0.55f)));                    // برای تیره کردن پشت دیالوگ‌ها

        Label.LabelStyle labelStyle = new Label.LabelStyle();
        labelStyle.font = font;
        labelStyle.fontColor = Color.WHITE;
        skin.add("default", labelStyle);

        Label.LabelStyle titleStyle = new Label.LabelStyle();
        titleStyle.font = font;
        titleStyle.fontColor = Color.GOLD;
        skin.add("title", titleStyle);

        Label.LabelStyle errorStyle = new Label.LabelStyle();
        errorStyle.font = font;
        errorStyle.fontColor = Color.SALMON;
        skin.add("error", errorStyle);

        Label.LabelStyle goldValueStyle = new Label.LabelStyle();
        goldValueStyle.font = font;
        goldValueStyle.fontColor = new Color(1f, 0.85f, 0.2f, 1f);
        skin.add("gold-value", goldValueStyle);

        TextButton.TextButtonStyle buttonStyle = new TextButton.TextButtonStyle();
//        buttonStyle.up = skin.getDrawable("btn-up");
//        buttonStyle.down = skin.getDrawable("btn-down");
//        buttonStyle.over = skin.getDrawable("card-bg-hover");
        buttonStyle.font = font;
        skin.add("default", buttonStyle);

        TextButton.TextButtonStyle redButtonStyle = new TextButton.TextButtonStyle();
//        redButtonStyle.up = skin.getDrawable("btn-red-up");
//        redButtonStyle.down = skin.getDrawable("btn-down");
        redButtonStyle.font = font;
        skin.add("red-btn", redButtonStyle);

        TextButton.TextButtonStyle greenButtonStyle = new TextButton.TextButtonStyle();
//        greenButtonStyle.up = skin.getDrawable("btn-green-up");
//        greenButtonStyle.down = skin.getDrawable("btn-down");
        greenButtonStyle.font = font;
        skin.add("green-btn", greenButtonStyle);

        TextField.TextFieldStyle textFieldStyle = new TextField.TextFieldStyle();
        textFieldStyle.font = font;
        textFieldStyle.fontColor = Color.BLACK;
//        textFieldStyle.background = skin.getDrawable("white");
//        textFieldStyle.cursor = skin.getDrawable("card-bg");
        textFieldStyle.selection = solid(Color.ROYAL);
        skin.add("default", textFieldStyle);

        CheckBox.CheckBoxStyle checkBoxStyle = new CheckBox.CheckBoxStyle();
        checkBoxStyle.font = font;
        checkBoxStyle.fontColor = Color.WHITE;
//        checkBoxStyle.checkboxOff = skin.getDrawable("btn-up");
//        checkBoxStyle.checkboxOn = skin.getDrawable("btn-green-up");
        skin.add("default", checkBoxStyle);

        ScrollPane.ScrollPaneStyle scrollStyle = new ScrollPane.ScrollPaneStyle();
        skin.add("default", scrollStyle);

        ProgressBar.ProgressBarStyle progressBarStyle = new ProgressBar.ProgressBarStyle();
//        progressBarStyle.background = skin.getDrawable("progress-bg");
//        progressBarStyle.knobBefore = skin.getDrawable("progress-fill");
        skin.add("default-horizontal", progressBarStyle);

        // Slider.SliderStyle یک تایپ جدای Java از ProgressBar.ProgressBarStyle است، هرچند اسم یکسانی
        // دارند - Skin منابع را با جفت (اسم، تایپ) ذخیره می‌کند پس تداخلی پیش نمی‌آید.
        Slider.SliderStyle sliderStyle = new Slider.SliderStyle();
//        sliderStyle.background = skin.getDrawable("progress-bg");
//        sliderStyle.knob = skin.getDrawable("btn-green-up");
        skin.add("default-horizontal", sliderStyle);

        Window.WindowStyle windowStyle = new Window.WindowStyle();
        windowStyle.titleFont = font;
        windowStyle.titleFontColor = Color.WHITE;
//        windowStyle.background = skin.getDrawable("panel-bg");
        skin.add("default", windowStyle);

        List.ListStyle listStyle = new List.ListStyle();
        listStyle.font = font;
        listStyle.fontColorSelected = Color.WHITE;
        listStyle.fontColorUnselected = Color.LIGHT_GRAY;
//        listStyle.selection = skin.getDrawable("card-bg-hover");
        listStyle.selection = new SpriteDrawable();
        skin.add("default", listStyle);

        SelectBox.SelectBoxStyle selectBoxStyle = new SelectBox.SelectBoxStyle();
        selectBoxStyle.font = font;
        selectBoxStyle.fontColor = Color.WHITE;
//        selectBoxStyle.background = skin.getDrawable("btn-up");
        selectBoxStyle.scrollStyle = new ScrollPane.ScrollPaneStyle();
        selectBoxStyle.listStyle = listStyle;
        skin.add("default", selectBoxStyle);

        return skin;
    }
}
