package com.workshop.views;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Screen;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.scenes.scene2d.InputEvent;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.scenes.scene2d.ui.*;
import com.badlogic.gdx.scenes.scene2d.utils.ClickListener;
import com.badlogic.gdx.utils.Align;
import com.badlogic.gdx.utils.viewport.ScreenViewport;
import com.workshop.controllers.menues.MainMenuController;
import com.workshop.controllers.menues.NewsMenuController;

/**
 * ‫منوی اصلی (فاز دو): طبق تصویر مرجع - بنر اخبار بالا، دکمه PLAY وسط، نوار پایین با آیکون‌های‬
 * ‫اخبار (همراه علامت اعلان اگر خبر خوانده‌نشده باشد)، تنظیمات و جدول امتیازات. دسترسی به بقیه‬
 * ‫منوها (گلخانه/فروشگاه/کلکسیون/پروفایل/مأموریت‌ها) هم از یک ردیف آیکون اضافه شده.‬
 */
public class MainMenuView implements Screen {

    private final Stage stage;
    private final Skin skin;
    private final MainMenuController controller = new MainMenuController();
    private final NewsMenuController newsController = new NewsMenuController();

    public MainMenuView() {
        this.skin = Uimanager.getSkin();
        this.stage = new Stage(new ScreenViewport());
    }

    @Override
    public void show() {
        Gdx.input.setInputProcessor(stage);
        Uimanager.setCurrentStage(stage);
        rebuild();
    }

    private void rebuild() {
        stage.clear();

        Table root = new Table();
        root.setFillParent(true);
        root.setBackground(skin.getDrawable("image_ui_dialog_asset_inner_bkgd_10"));
        root.top();
        stage.addActor(root);

        // ---------------- نوار بالا: سکه/الماس (طبق سند، در همه‌ی منوها) ----------------
        Table header = new Table();
        header.add(Uimanager.buildTopBar(this::rebuild)).expandX().right().pad(10);
        root.add(header).fillX().row();

        Label logoLabel = new Label("PLANTS VS ZOMBIES", skin, "big_outline");
        root.add(logoLabel).padTop(6).row();

        // ---------------- بنر اخبار (شبیه‌سازی کاروسل بالای تصویر مرجع) ----------------
        java.util.List<String> allNews = newsController.getAllNews();
        int unreadCount = newsController.getUnreadNews() != null ? newsController.getUnreadNews().size() : 0;

        Table banner = new Table();
        banner.setBackground(skin.getDrawable("image_ui_quests_panel_edge_to_edge_ten"));
        String bannerText = (allNews != null && !allNews.isEmpty()) ? allNews.get(0) : "No news at the moment.";
        Label bannerLabel = new Label(bannerText, skin, "default");
        bannerLabel.setWrap(true);
        bannerLabel.setAlignment(Align.center);
        banner.add(bannerLabel).width(560).pad(20);
        banner.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                NewsMenuView.open(stage);
            }
        });
        root.add(banner).width(600).height(160).padTop(16).row();

        // ---------------- ردیف آیکون‌های واقعی (بالا چپ، مثل تصویر مرجع) ----------------
        Table iconRow = new Table();
        ImageButton almanacBtn = new ImageButton(skin, "almanac");
        almanacBtn.addListener(clickHandler(() -> Uimanager.setScreen(new CollectionMenuView())));
        ImageButton questsBtn = new ImageButton(skin, "hud_quests");
        questsBtn.addListener(clickHandler(() -> Uimanager.setScreen(new TravelLogMenuView())));
        iconRow.add(almanacBtn).size(56).pad(4);
        iconRow.add(questsBtn).size(56).pad(4);
        root.add(iconRow).left().padLeft(10).row();

        // ---------------- ردیف دسترسی سریع (گلخانه / فروشگاه / پروفایل) ----------------
        Table navRow = new Table();
        navRow.add(navButton("Green House", () -> Uimanager.setScreen(new GreenHouseMenuView()))).pad(4);
        navRow.add(navButton("Shop", () -> Uimanager.setScreen(new ShopMenuView()))).pad(4);
        navRow.add(navButton("Profile", () -> Uimanager.setScreen(new ProfileMenuView()))).pad(4);
        root.add(navRow).padTop(10).row();

        // ---------------- دکمه PLAY ----------------
        TextButton playButton = new TextButton("PLAY", skin, "green");
        playButton.getLabel().setFontScale(1.3f);
        playButton.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                Uimanager.setScreen(new GameChapterMenuView());
            }
        });
        root.add(playButton).width(220).height(70).padTop(24).expandY().row();

        // ---------------- نوار پایین: خروج / اخبار (با نشان) / تنظیمات / جدول امتیازات ----------------
        Table bottomTable = new Table();

        TextButton logoutButton = new TextButton("Logout", skin, "purple");
        logoutButton.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                controller.logout();
                Uimanager.setScreen(new LoginMenuView());
            }
        });
        bottomTable.add(logoutButton).width(110).height(45).pad(8);

        // آیکون اخبار با نشان قرمز (badge) اگر خبر خوانده‌نشده وجود داشته باشد
        Stack newsStack = new Stack();
        TextButton newsButton = new TextButton("News", skin, "brown");
        newsButton.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                NewsMenuView.open(stage);
            }
        });
        newsStack.add(newsButton);
        if (unreadCount > 0) {
            Table badgeCorner = new Table();
            badgeCorner.top().right();
            Label badge = new Label("!", skin, "big_outline");
            badge.setColor(Color.SCARLET);
            badgeCorner.add(badge).padTop(-6).padRight(-4);
            newsStack.add(badgeCorner);
        }
        bottomTable.add(newsStack).width(110).height(45).pad(8);

        ImageButton settingsIcon = new ImageButton(skin, "settings");
        settingsIcon.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                SettingMenuView.open(stage);
            }
        });
        bottomTable.add(settingsIcon).size(56).pad(8);

        TextButton leaderboardBtn = new TextButton("Trophy", skin, "green");
        leaderboardBtn.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                // عرض اورلی را از 460 به 720 افزایش دادیم تا جدول 96 کاراکتری به خوبی جا شود
                Uimanager.showOverlay(stage, "Leaderboard", 720, (content, close) -> {

                    // متغیرهای وضعیت برای سورت
                    final String[] fields = {"level", "score", "minigames", "daily-quests", "quests"};
                    final String[] displayNames = {"Level", "Score", "Minigames", "Daily Quests", "Other Quests"};
                    final int[] currentFieldIndex = {0};
                    final boolean[] isAscending = {false};

                    // لیبل نمایش دهنده جدول
                    Label boardLabel = new Label("", skin, "default");
                    // برای حفظ فرمت ستون‌ها، wrap را خاموش می‌کنیم
                    boardLabel.setWrap(false);
                    boardLabel.setAlignment(Align.topLeft);

                    // تابعی برای به‌روزرسانی محتوای جدول از سرور/کنترلر
                    Runnable updateBoard = () -> {
                        String f = fields[currentFieldIndex[0]];
                        String order = isAscending[0] ? "asc" : "desc";
                        String text = controller.sortLeaderboard(f, order);
                        boardLabel.setText(text);
                    };

                    // ردیف دکمه‌های کنترل سورت
                    Table controlsRow = new Table();

                    // دکمه تغییر فیلد (چرخشی)
                    TextButton fieldBtn = new TextButton("Sort: " + displayNames[0], skin, "brown");
                    fieldBtn.getLabel().setFontScale(0.9f);
                    fieldBtn.addListener(new ClickListener() {
                        @Override
                        public void clicked(InputEvent event, float x, float y) {
                            currentFieldIndex[0] = (currentFieldIndex[0] + 1) % fields.length;
                            fieldBtn.setText("Sort: " + displayNames[currentFieldIndex[0]]);
                            updateBoard.run();
                        }
                    });

                    // دکمه تغییر ترتیب (صعودی/نزولی)
                    TextButton orderBtn = new TextButton("Order: Desc", skin, "brown");
                    orderBtn.getLabel().setFontScale(0.9f);
                    orderBtn.addListener(new ClickListener() {
                        @Override
                        public void clicked(InputEvent event, float x, float y) {
                            isAscending[0] = !isAscending[0];
                            orderBtn.setText(isAscending[0] ? "Order: Asc" : "Order: Desc");
                            updateBoard.run();
                        }
                    });

                    controlsRow.add(fieldBtn).width(180).height(45).padRight(10);
                    controlsRow.add(orderBtn).width(140).height(45);

                    // فراخوانی اولیه برای لود کردن دیتا
                    updateBoard.run();

                    // اضافه کردن دکمه‌ها به بالای منو
                    content.add(controlsRow).padBottom(15).row();

                    // قرار دادن جدول در یک اسکرول پن (در صورتی که تعداد بازیکنان زیاد شد)
                    ScrollPane scrollPane = new ScrollPane(boardLabel, skin);
                    scrollPane.setFadeScrollBars(false);
                    // اضافه کردن اسکرول‌پن به کانتنت
                    content.add(scrollPane).width(680).height(350).pad(10);
                });
            }
        });
        bottomTable.add(leaderboardBtn).width(110).height(45).pad(8);

        root.add(bottomTable).padTop(6).padBottom(16).row();
    }

    private TextButton navButton(String text, Runnable action) {
        TextButton button = new TextButton(text, skin, "brown");
        button.getLabel().setFontScale(0.85f);
        button.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                action.run();
            }
        });
        return button;
    }

    private ClickListener clickHandler(Runnable action) {
        return new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                action.run();
            }
        };
    }

    @Override
    public void render(float delta) {
        Gdx.gl.glClearColor(0.05f, 0.15f, 0.25f, 1);
        Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT);
        stage.act(Math.min(Gdx.graphics.getDeltaTime(), 1 / 30f));
        stage.draw();
    }

    @Override
    public void resize(int width, int height) {
        stage.getViewport().update(width, height, true);
    }

    @Override public void pause() {}
    @Override public void resume() {}
    @Override public void hide() {}

    @Override
    public void dispose() {
        stage.dispose();
    }
}
