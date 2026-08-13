package com.workshop.views;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Screen;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.Pixmap;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.scenes.scene2d.InputEvent;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.scenes.scene2d.ui.*;
import com.badlogic.gdx.scenes.scene2d.utils.ClickListener;
import com.badlogic.gdx.scenes.scene2d.utils.TextureRegionDrawable;
import com.badlogic.gdx.utils.Align;
import com.badlogic.gdx.utils.viewport.ScreenViewport;
import com.workshop.controllers.menues.GreenHouseController;
import com.workshop.models.Pot;

public class GreenHouseMenuView implements Screen {

    private Stage stage;
    private Skin skin;
//    private final Object game; // نوع این آبجکت را به کلاس Main بازی خود (مثل GameMain) تغییر دهید

    public GreenHouseMenuView() {
//        this.game = game;

        // در صورتی که کنترلر هنوز ساخته نشده و لیست خالی است، یک بار آن را مقداردهی می‌کنیم
        if (GreenHouseController.pots.isEmpty()) {
            new GreenHouseController();
        }
    }

    @Override
    public void show() {
        stage = new Stage(new ScreenViewport());
        Gdx.input.setInputProcessor(stage);

        createBasicSkin();

        // ۳. ساخت لایوت اصلی
        Table rootTable = new Table();
        rootTable.setFillParent(true);
        stage.addActor(rootTable);

        // عنوان صفحه
        Label title = new Label("--- Green House ---", skin);
        title.setFontScale(1.5f);
        rootTable.add(title).padBottom(20).colspan(5).row();

        // ۴. ساخت جدول (گرید) گلدان‌ها
        Table gridTable = new Table();
        // در کنترلر شما y از ۱ تا ۴ و x از ۱ تا ۵ است
        for (int y = 1; y <= 4; y++) {
            for (int x = 1; x <= 5; x++) {
                PotWidget potWidget = new PotWidget(x, y, skin);
                gridTable.add(potWidget).width(140).height(120).pad(5);
            }
            gridTable.row();
        }

        // قرار دادن گرید در یک ScrollPane (در صورت کوچک بودن صفحه نمایش)
        ScrollPane scrollPane = new ScrollPane(gridTable, skin);
        rootTable.add(scrollPane).expand().fill().row();

        // ۵. دکمه‌های ناوبری پایین صفحه
        Table navTable = new Table();
        TextButton btnShop = new TextButton("Go to Shop", skin);
        TextButton btnBack = new TextButton("Back to Menu", skin);

        btnShop.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                // TODO: انتقال به صفحه فروشگاه
                // ((GameMain)game).setScreen(new ShopMenuScreen(game));
            }
        });

        btnBack.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                // TODO: انتقال به منوی اصلی
            }
        });

        navTable.add(btnShop).width(150).height(50).pad(10);
        navTable.add(btnBack).width(150).height(50).pad(10);
        rootTable.add(navTable).padTop(10);
    }

    private void createBasicSkin() {
        skin = new Skin();
        skin.add("default", new BitmapFont());

        // ساخت پس‌زمینه کارت
        Pixmap pixmap = new Pixmap(1, 1, Pixmap.Format.RGBA8888);
        pixmap.setColor(0.2f, 0.2f, 0.2f, 1); // رنگ خاکستری تیره
        pixmap.fill();
        skin.add("card-bg", new TextureRegionDrawable(new Texture(pixmap)));

        // استایل لیبل
        Label.LabelStyle labelStyle = new Label.LabelStyle();
        labelStyle.font = skin.getFont("default");
        labelStyle.fontColor = Color.WHITE;
        skin.add("default", labelStyle);

        // پس‌زمینه دکمه
        Pixmap btnPixmap = new Pixmap(1, 1, Pixmap.Format.RGBA8888);
        btnPixmap.setColor(0.4f, 0.6f, 0.4f, 1);
        btnPixmap.fill();

        // استایل دکمه
        TextButton.TextButtonStyle textButtonStyle = new TextButton.TextButtonStyle();
        textButtonStyle.up = new TextureRegionDrawable(new Texture(btnPixmap));
        textButtonStyle.font = skin.getFont("default");
        skin.add("default", textButtonStyle);

        // استایل ScrollPane
        ScrollPane.ScrollPaneStyle scrollStyle = new ScrollPane.ScrollPaneStyle();
        skin.add("default", scrollStyle);

        Pixmap pixmap1 = new Pixmap(1, 1, Pixmap.Format.RGBA8888);
        pixmap1.setColor(0.2f, 0.2f, 0.2f, 1); // رنگ خاکستری تیره برای پس‌زمینه کارت
        pixmap1.fill();
        skin.add("card-bg", new com.badlogic.gdx.scenes.scene2d.utils.TextureRegionDrawable(new com.badlogic.gdx.graphics.Texture(pixmap1)));
    }


    /**
     * یک ویجت سفارشی که وضعیت یک گلدان خاص را نشان می‌دهد و در هر فریم خودش را آپدیت می‌کند.
     */
    private class PotWidget extends Table {
        private final int xPos, yPos;
        private final Label statusLabel;
        private final TextButton actionBtn;

        public PotWidget(int x, int y, Skin skin) {
            super(skin);
            this.xPos = x;
            this.yPos = y;
//            setBackground("pot-bg");

            Label coordsLabel = new Label("Pot (" + x + "," + y + ")", skin);
            coordsLabel.setColor(Color.LIGHT_GRAY);

            statusLabel = new Label("Checking...", skin);
            statusLabel.setAlignment(Align.center);

            actionBtn = new TextButton("Action", skin);

            add(coordsLabel).padTop(5).row();
            add(statusLabel).expand().fill().pad(5).row();
            add(actionBtn).width(100).padBottom(5).row();

            // مدیریت کلیک روی دکمه گلدان
            actionBtn.addListener(new ClickListener() {
                @Override
                public void clicked(InputEvent event, float x, float y) {
                    handleAction();
                }
            });
        }

        // متد act در LibGDX در هر فریم (۶۰ بار در ثانیه) فراخوانی می‌شود
        @Override
        public void act(float delta) {
            super.act(delta);
            updatePotUI(); // به‌روزرسانی لحظه‌ای تایمر و دکمه‌ها
        }

        private void updatePotUI() {
            int index = (yPos - 1) * 5 + (xPos - 1);
            Pot pot = GreenHouseController.pots.get(index);

            if (!pot.isActive()) {
                statusLabel.setText("LOCKED");
                statusLabel.setColor(Color.RED);
                actionBtn.setVisible(false);
            } else if (pot.getPlantName() == null) {
                statusLabel.setText("EMPTY");
                statusLabel.setColor(Color.WHITE);
                actionBtn.setVisible(true);
                actionBtn.setText("Plant");
            } else {
                long currentTimeSeconds = System.currentTimeMillis() / 1000;
                long totalPeriod = pot.getPlantName().equalsIgnoreCase("Marigold") ? 7200 : 28800;
                long secondsLeft = totalPeriod - (currentTimeSeconds - pot.getLastTakeIn());

                if (secondsLeft <= 0) {
                    statusLabel.setText(pot.getPlantName() + "\nREADY!");
                    statusLabel.setColor(Color.YELLOW);
                    actionBtn.setVisible(true);
                    actionBtn.setText("Collect");
                } else {
                    long h = secondsLeft / 3600;
                    long m = (secondsLeft % 3600) / 60;
                    long s = secondsLeft % 60;
                    statusLabel.setText(pot.getPlantName() + "\n" + String.format("%02d:%02d:%02d", h, m, s));
                    statusLabel.setColor(Color.CYAN);
                    actionBtn.setVisible(true);
                    actionBtn.setText("Grow (Gem)");
                }
            }
        }

        private void handleAction() {
            String btnText = actionBtn.getText().toString();
            String resultMessage = "";

            if (btnText.equals("Plant")) {
                resultMessage = GreenHouseController.doThePlant(xPos, yPos);
            } else if (btnText.equals("Collect")) {
                resultMessage = GreenHouseController.collect(xPos, yPos);
            } else if (btnText.equals("Grow (Gem)")) {
                resultMessage = GreenHouseController.grow(xPos, yPos);
            }

            // نمایش پیام موفقیت یا خطا با دیالوگ LibGDX
            Dialog dialog = new Dialog("Notice", skin);
            dialog.text(resultMessage);
            dialog.button("OK");
            dialog.show(stage);
        }
    }

    @Override
    public void render(float delta) {
        Gdx.gl.glClearColor(0.1f, 0.1f, 0.1f, 1);
        Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT);

        stage.act(delta);
        stage.draw();
    }

    @Override
    public void resize(int width, int height) { stage.getViewport().update(width, height, true); }
    @Override
    public void pause() {}
    @Override
    public void resume() {}
    @Override
    public void hide() {}
    @Override
    public void dispose() { stage.dispose(); }
}
