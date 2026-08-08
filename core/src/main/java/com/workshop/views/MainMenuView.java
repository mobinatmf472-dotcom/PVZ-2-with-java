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
        rebuild();
    }

    private void rebuild() {
        stage.clear();

        Table root = new Table();
        root.setFillParent(true);
        root.top();
        stage.addActor(root);

        // ---------------- نوار بالا: سکه/الماس (طبق سند، در همه‌ی منوها) ----------------
        Table header = new Table();
        header.add(Uimanager.buildTopBar(this::rebuild)).expandX().right().pad(10);
        root.add(header).fillX().row();

        Label logoLabel = new Label("PLANTS VS ZOMBIES", skin, "title");
        root.add(logoLabel).padTop(10).row();

        // ---------------- بنر اخبار (شبیه‌سازی کاروسل بالای تصویر مرجع) ----------------
        java.util.List<String> allNews = newsController.getAllNews();
        int unreadCount = newsController.getUnreadNews() != null ? newsController.getUnreadNews().size() : 0;

        Table banner = new Table();
//        banner.setBackground(skin.getDrawable("panel-bg"));
        String bannerText = (allNews != null && !allNews.isEmpty()) ? allNews.get(0) : "No news at the moment.";
        Label bannerLabel = new Label(bannerText, skin);
        bannerLabel.setWrap(true);
        bannerLabel.setAlignment(Align.center);
        banner.add(bannerLabel).width(560).pad(20);
        banner.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                NewsMenuView.open(stage);
            }
        });
        root.add(banner).width(600).height(160).padTop(20).row();

        // ---------------- ردیف دسترسی سریع (کلکسیون / گلخانه / فروشگاه / مأموریت‌ها / پروفایل) ----------------
        Table navRow = new Table();
        navRow.add(navButton("Collection", () -> Uimanager.setScreen(new CollectionMenuView()))).pad(6);
        navRow.add(navButton("Green House", () -> Uimanager.setScreen(new GreenHouseMenuView()))).pad(6);
        navRow.add(navButton("Shop", () -> Uimanager.setScreen(new ShopMenuView()))).pad(6);
        navRow.add(navButton("Quests", () -> Uimanager.setScreen(new TravelLogMenuView()))).pad(6);
        navRow.add(navButton("Profile", () -> Uimanager.setScreen(new ProfileMenuView()))).pad(6);
        root.add(navRow).padTop(20).row();

        // ---------------- دکمه PLAY ----------------
        TextButton playButton = new TextButton("PLAY", skin, "green-btn");
        playButton.getLabel().setFontScale(1.3f);
        playButton.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                Uimanager.setScreen(new GameChapterMenuView());
            }
        });
        root.add(playButton).width(220).height(70).padTop(30).expandY().row();

        // ---------------- نوار پایین: خروج / اخبار (با نشان) / تنظیمات / جدول امتیازات ----------------
        Table bottomTable = new Table();

        TextButton logoutButton = new TextButton("Logout", skin, "red-btn");
        logoutButton.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                controller.logout();
                Uimanager.setScreen(new LoginMenuView());
            }
        });
        bottomTable.add(logoutButton).width(110).height(45).pad(10);

        // آیکون اخبار با نشان قرمز (badge) اگر خبر خوانده‌نشده وجود داشته باشد
        Stack newsStack = new Stack();
        TextButton newsButton = new TextButton("News", skin);
        newsButton.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                NewsMenuView.open(stage);
            }
        });
        newsStack.add(newsButton);
        if (unreadCount > 0) {
            Table badgeHolder = new Table();
//            badgeHolder.setBackground(skin.getDrawable("btn-red-up"));
            badgeHolder.add(new Label("!", skin, "error")).size(18);
            Table badgeCorner = new Table();
            badgeCorner.top().right();
            badgeCorner.add(badgeHolder).size(22).padTop(-4).padRight(-4);
            newsStack.add(badgeCorner);
        }
        bottomTable.add(newsStack).width(110).height(45).pad(10);

        TextButton settingsBtn = new TextButton("Settings", skin);
        settingsBtn.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                SettingMenuView.open(stage);
            }
        });
        bottomTable.add(settingsBtn).width(110).height(45).pad(10);

        TextButton leaderboardBtn = new TextButton("Trophy", skin, "green-btn");
        leaderboardBtn.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                showDialog("Leaderboard", controller.showLeaderboard());
            }
        });
        bottomTable.add(leaderboardBtn).width(110).height(45).pad(10);

        root.add(bottomTable).padTop(10).padBottom(20).row();
    }

    private TextButton navButton(String text, Runnable action) {
        TextButton button = new TextButton(text, skin);
        button.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                action.run();
            }
        });
        return button;
    }

    private void showDialog(String title, String message) {
        Dialog dialog = new Dialog(title, skin) {
            @Override
            protected void result(Object object) {
                hide();
            }
        };
        Label label = new Label(message, skin);
        label.setWrap(true);
        dialog.getContentTable().add(label).width(400).pad(10);
        dialog.button("OK", true);
        dialog.show(stage);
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
