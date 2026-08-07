package com.workshop.views;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Screen;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.scenes.scene2d.Actor;
import com.badlogic.gdx.scenes.scene2d.InputEvent;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.scenes.scene2d.ui.*;
import com.badlogic.gdx.scenes.scene2d.utils.ClickListener;
import com.badlogic.gdx.utils.Align;
import com.badlogic.gdx.utils.viewport.ScreenViewport;
import com.workshop.controllers.menues.CollectionMenuController;
import com.workshop.models.gameModels.enums.PlantType;
import com.workshop.models.gameModels.enums.ZombieType;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.Pixmap;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.BitmapFont;

import java.util.List;

public class CollectionMenuView implements Screen {

    private Stage stage;
    private Skin skin;
    private CollectionMenuController controller;

    private ScrollPane scrollPane;
    private Table plantsTable;
    private Table zombiesTable;
    private Label detailsLabel;

    public CollectionMenuView() {
        this.controller = new CollectionMenuController();
        this.stage = new Stage(new ScreenViewport());

        // نکته: اسکین خود را در اینجا لود کنید (فونت‌ها، استایل دکمه‌ها و پس‌زمینه)
        // این اسکین باید دارای استایل‌های "default" برای Label، TextButton و ScrollPane باشد
        this.skin = new Skin();

// 1. ساخت فونت پیش‌فرض
        skin.add("default-font", new BitmapFont());

// 2. ساخت تکسچرهای ساده با رنگ برای پس‌زمینه دکمه‌ها
        Pixmap pixmap = new Pixmap(1, 1, Pixmap.Format.RGBA8888);
        pixmap.setColor(Color.DARK_GRAY);
        pixmap.fill();
        skin.add("btn-up", new Texture(pixmap));

        pixmap.setColor(Color.LIGHT_GRAY);
        pixmap.fill();
        skin.add("btn-hover", new Texture(pixmap));

        pixmap.setColor(Color.BLACK);
        pixmap.fill();
        skin.add("default-pane", new Texture(pixmap)); // برای پس‌زمینه پنل اطلاعات

// 3. استایل لیبل (Label)
        Label.LabelStyle labelStyle = new Label.LabelStyle();
        labelStyle.font = skin.getFont("default-font");
        labelStyle.fontColor = Color.WHITE;
        skin.add("default", labelStyle);

// 4. استایل دکمه (TextButton)
        TextButton.TextButtonStyle textButtonStyle = new TextButton.TextButtonStyle();
        textButtonStyle.up = skin.newDrawable("btn-up");
        textButtonStyle.over = skin.newDrawable("btn-hover"); // حالت Hover موس
        textButtonStyle.down = skin.newDrawable("btn-up", Color.GRAY);
        textButtonStyle.font = skin.getFont("default-font");
        skin.add("default", textButtonStyle);

// 5. استایل اسکرول‌پن (ScrollPane)
        ScrollPane.ScrollPaneStyle scrollStyle = new ScrollPane.ScrollPaneStyle();
        skin.add("default", scrollStyle);
    }

    @Override
    public void show() {
        Gdx.input.setInputProcessor(stage);

        Table mainTable = new Table();
        mainTable.setFillParent(true);
        stage.addActor(mainTable);

        // --- بخش بالایی: تب‌ها و دکمه خروج ---
        Table topMenu = new Table();
        TextButton btnPlants = new TextButton("Plants", skin);
        TextButton btnZombies = new TextButton("Zombies", skin);
        TextButton btnExit = new TextButton("Exit", skin);

        topMenu.add(btnPlants).width(150).height(50).pad(10);
        topMenu.add(btnZombies).width(150).height(50).pad(10);
        topMenu.add(btnExit).width(100).height(50).pad(10);

        // --- بخش جزئیات (نمایش با Hover) ---
        detailsLabel = new Label("Hover over a plant or zombie to see details", skin);
        detailsLabel.setWrap(true);
        detailsLabel.setAlignment(Align.topLeft);

        Container<Label> detailsContainer = new Container<>(detailsLabel);
        detailsContainer.width(300).height(400).pad(20);
        detailsContainer.background(skin.getDrawable("default-pane")); // یک پس‌زمینه تیره برای خوانایی بهتر

        // --- ساخت گرید (Grid) گیاهان و زامبی‌ها ---
        plantsTable = buildPlantsTable();
        zombiesTable = buildZombiesTable();

        // اسکرول پن، به صورت پیش‌فرض گیاهان را نشان می‌دهد
        scrollPane = new ScrollPane(plantsTable, skin);
        scrollPane.setFadeScrollBars(false);

        // چیدمان اصلی صفحه
        mainTable.add(topMenu).colspan(2).fillX().row();
        mainTable.add(scrollPane).expand().fill().pad(20);
        mainTable.add(detailsContainer).width(350).expandY().fillY().pad(20).row();

        // --- رویدادهای دکمه‌ها ---
        btnPlants.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                scrollPane.setActor(plantsTable); // تغییر محتوا به گیاهان
            }
        });

        btnZombies.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                scrollPane.setActor(zombiesTable); // تغییر محتوا به زامبی‌ها
            }
        });

        btnExit.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                controller.exit();
                // در اینجا باید اسکرین را به MainMenu تغییر دهید
                // game.setScreen(new MainMenuScreen(game));
            }
        });
    }

    private Table buildPlantsTable() {
        Table table = new Table();
        table.top().left();
        List<PlantType> allPlants = controller.getAllGamePlants();

        int columns = 4; // تعداد ستون‌ها در هر ردیف
        int currentCount = 0;

        for (PlantType plant : allPlants) {
            // ساخت یک دکمه/مستطیل برای هر گیاه
            // اگر آیکون گیاه را دارید: ImageButton btn = new ImageButton(skin.getDrawable(plant.name()));
            TextButton plantBtn = new TextButton(plant.getPlantName(), skin);

            // مدیریت رویداد Hover (وارد شدن و خارج شدن موس)
            plantBtn.addListener(new ClickListener() {
                @Override
                public void enter(InputEvent event, float x, float y, int pointer, Actor fromActor) {
                    super.enter(event, x, y, pointer, fromActor);
                    // آپدیت متنِ بخش جزئیات
                    String details = controller.getPlantDetails(plant.getPlantName());
                    // می‌توانید اطلاعات را سفارشی‌سازی کنید
                    detailsLabel.setText("Name: " + plant.getPlantName() +
                        "\nCost: " + plant.getSunCost() +
                        "\nHP: " + plant.getFirstHp() +
                        "\nFamily: " + plant.getFamily() +
                        "\n\nInfo:\n" + details);
                }

                @Override
                public void exit(InputEvent event, float x, float y, int pointer, Actor toActor) {
                    super.exit(event, x, y, pointer, toActor);
                    // پاک کردن یا بازگرداندن به حالت دیفالت
                    detailsLabel.setText("Hover over a plant or zombie to see details");
                }
            });

            table.add(plantBtn).width(120).height(120).pad(10);

            currentCount++;
            if (currentCount % columns == 0) {
                table.row(); // رفتن به خط بعد
            }
        }
        return table;
    }

    private Table buildZombiesTable() {
        Table table = new Table();
        table.top().left();
        List<ZombieType> allZombies = controller.getAllGameZombies();

        int columns = 4;
        int currentCount = 0;

        for (ZombieType zombie : allZombies) {
            TextButton zombieBtn = new TextButton(zombie.getZombieName(), skin);

            // مدیریت رویداد Hover
            zombieBtn.addListener(new ClickListener() {
                @Override
                public void enter(InputEvent event, float x, float y, int pointer, Actor fromActor) {
                    super.enter(event, x, y, pointer, fromActor);
                    String details = controller.getZombieDetails(zombie.getZombieName());
                    detailsLabel.setText("Name: " + zombie.getZombieName() +
                        "\nHP: " + zombie.getFirstHp() +
                        "\nDPS: " + zombie.getEatDps() +
                        "\n\nInfo:\n" + details);
                }

                @Override
                public void exit(InputEvent event, float x, float y, int pointer, Actor toActor) {
                    super.exit(event, x, y, pointer, toActor);
                    detailsLabel.setText("Hover over a plant or zombie to see details");
                }
            });

            table.add(zombieBtn).width(120).height(120).pad(10);

            currentCount++;
            if (currentCount % columns == 0) {
                table.row();
            }
        }
        return table;
    }

    @Override
    public void render(float delta) {
        // پاک کردن صفحه
        Gdx.gl.glClearColor(0.2f, 0.2f, 0.2f, 1);
        Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT);

        // آپدیت و رسم UI
        stage.act(Math.min(Gdx.graphics.getDeltaTime(), 1 / 30f));
        stage.draw();
    }

    @Override
    public void resize(int width, int height) {
        stage.getViewport().update(width, height, true);
    }

    @Override
    public void pause() {}

    @Override
    public void resume() {}

    @Override
    public void hide() {}

    @Override
    public void dispose() {
        stage.dispose();
        // skin.dispose(); // اگر اسکین به صورت گلوبال در AssetManager نیست، دیسپوز کنید
    }
}
