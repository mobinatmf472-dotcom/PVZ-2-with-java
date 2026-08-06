package com.workshop.views;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.ScreenAdapter;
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
import com.badlogic.gdx.utils.viewport.ScreenViewport;
import com.workshop.controllers.menues.ShopMenuController;
import com.workshop.models.Product;

import java.util.List;

public class ShopMenuView extends ScreenAdapter {

    private Stage stage;
    private Skin skin;
    private ShopMenuController controller;

    // Label برای نمایش پیام‌های خرید (مثلا موفقیت یا عدم موجودی)
    private Label messageLabel;

    public ShopMenuView() {
        this.controller = new ShopMenuController();
    }

    @Override
    public void show() {
        stage = new Stage(new ScreenViewport());
        Gdx.input.setInputProcessor(stage);

        createBasicSkin(); // ساخت اسکین برنامه‌نویسی شده (می‌توانید با فایل JSON خود جایگزین کنید)

        Table rootTable = new Table();
        rootTable.setFillParent(true);
        stage.addActor(rootTable);

        // 1. عنوان صفحه
        Label titleLabel = new Label("--- SHOP MENU ---", skin);
        rootTable.add(titleLabel).pad(20).row();

        // 2. ساخت جدول افقی محصولات
        Table productsTable = new Table();
        // دریافت لیست محصولات (باید متدی در کنترلر برای گرفتن لیست اضافه کنید یا فیلد را پابلیک کنید)
        // برای مثال در اینجا فرض می‌کنیم متد getPrimitiveProducts() در کنترلر وجود دارد
        List<Product> products = controller.getPrimitiveProducts();

        for (Product product : products) {
            // اضافه کردن کارت محصول به جدول (بدون زدن row. تا کنار هم قرار بگیرند)
            productsTable.add(createProductCard(product)).width(200).height(250).pad(15);
        }

        // 3. قرار دادن جدول محصولات داخل ScrollPane افقی
        ScrollPane scrollPane = new ScrollPane(productsTable, skin);
        scrollPane.setScrollingDisabled(false, true); // اسکرول عمودی خاموش، افقی روشن
        scrollPane.setFadeScrollBars(false); // نوار اسکرول همیشه محو نشود

        rootTable.add(scrollPane).expandX().fillX().height(300).row();

        // 4. بخش پیام‌ها
        messageLabel = new Label("Welcome to the Shop! Select an item to buy.", skin);
        rootTable.add(messageLabel).pad(20).row();

        // 5. دکمه خروج
        TextButton backButton = new TextButton("Back to Main Menu", skin);
        backButton.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                // برگشت به منوی قبلی
                // game.setScreen(new MainMenuScreen());
            }
        });
        rootTable.add(backButton).pad(20).bottom();
    }

    // متد ساخت ظاهر هر یک از محصولات (کارت محصول)
    private Table createProductCard(final Product product) {
        Table card = new Table(skin);
//        card.setBackground(skin.getDrawable("card-bg")); // پس‌زمینه کارت

        // نام/نوع محصول
        Label nameLabel = new Label(product.getType().toUpperCase(), skin);
        card.add(nameLabel).pad(10).row();

        // توضیحات
        Label descLabel = new Label(product.getDescription(), skin);
        descLabel.setWrap(true);
        card.add(descLabel).width(180).pad(5).row();

        // قیمت
        String costText = "";
        if (product.getCoinCost() > 0) costText += product.getCoinCost() + " Coins ";
        if (product.getGemCost() > 0) costText += product.getGemCost() + " Gems";
        Label costLabel = new Label("Cost: " + costText, skin);
        costLabel.setColor(Color.YELLOW);
        card.add(costLabel).pad(5).row();

        // دکمه خرید
        TextButton buyButton = new TextButton("BUY", skin);
        buyButton.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                // فراخوانی لاجیک خرید از کنترلر (مثلا خرید ۱ عدد)
                // برای Chosen Seed نیاز به انتخاب گیاه است که اینجا برای سادگی "Peashooter" فرض شده
                String resultMessage = controller.buyProduct(product.getId(), 1, "Peashooter");
                messageLabel.setText(resultMessage);
            }
        });

        card.add(buyButton).expandY().bottom().pad(10);

        return card;
    }

    // ساخت اسکین ساده درون کد برای جلوگیری از خطای نبودن فایل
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

    @Override
    public void render(float delta) {
        Gdx.gl.glClearColor(0.1f, 0.1f, 0.1f, 1);
        Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT);

        stage.act(delta);
        stage.draw();
    }

    @Override
    public void resize(int width, int height) {
        stage.getViewport().update(width, height, true);
    }

    @Override
    public void dispose() {
        stage.dispose();
        skin.dispose();
    }
}
