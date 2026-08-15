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
import com.workshop.controllers.menues.ShopMenuController;
import com.workshop.models.GeneralApp;
import com.workshop.models.Player;
import com.workshop.models.Product;
import com.workshop.models.gameModels.enums.PlantType;

import java.util.List;

/**
 * ‫منوی فروشگاه (فاز دو): طبق تصویر مرجع - فهرست افقی کالاها با نام، قیمت (سکه یا الماس) و‬
 * ‫دکمه خرید. برای «بذر انتخابی» یک SelectBox برای انتخاب گیاه از بین گیاهان بازشده اضافه شده.‬
 */
public class ShopMenuView implements Screen {

    private final Stage stage;
    private final Skin skin;
    private final ShopMenuController controller = new ShopMenuController();

    public ShopMenuView() {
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
        root.setBackground(skin.getDrawable("image_ui_dialog_asset_inner_bkgd_10"));
        root.top();
        stage.addActor(root);

        Table header = new Table();
        ImageButton backButton = new ImageButton(skin, "previous");
        backButton.addListener(clickHandler(() -> {
            controller.exit();
            Uimanager.setScreen(new MainMenuView());
        }));
        header.add(backButton).size(50).left().pad(10);
        header.add(Uimanager.buildTopBar(this::rebuild)).expandX().right().pad(10);
        root.add(header).fillX().row();

        root.add(new Label("SHOP", skin, "big_outline")).padTop(6).padBottom(20).row();

        Table productsTable = new Table();
        List<Product> products = controller.getPrimitiveProducts();
        for (Product product : products) {
            productsTable.add(createProductCard(product)).width(210).height(280).pad(12);
        }

        ScrollPane scrollPane = new ScrollPane(productsTable, skin);
        scrollPane.setScrollingDisabled(false, true);
        scrollPane.setFadeScrollBars(false);
        root.add(scrollPane).width(780).height(320).row();
    }

    private Table createProductCard(final Product product) {
        Table card = new Table();
//        card.setBackground(skin.getDrawable("image_ui_almanac_plant_card_10"));

        Label nameLabel = new Label(capitalize(product.getType()), skin, "medium");
        nameLabel.setFontScale(0.9f);
        nameLabel.setAlignment(Align.center);
        card.add(nameLabel).width(180).padTop(10).row();

        Label descLabel = new Label(product.getDescription(), skin, "secondary");
        descLabel.setWrap(true);
        descLabel.setAlignment(Align.center);
        card.add(descLabel).width(180).pad(8).row();

        String costText = "";
        if (product.getCoinCost() > 0) costText += product.getCoinCost() + " Coins ";
        if (product.getGemCost() > 0) costText += product.getGemCost() + " Gems";
        if (costText.isEmpty()) costText = "Free";
        Label costLabel = new Label("Cost: " + costText, skin, "medium");
        costLabel.setFontScale(0.8f);
        card.add(costLabel).padBottom(10).row();

        // «بذر انتخابی» به یک گیاه هدف نیاز دارد؛ برای بقیه‌ی کالاها نیازی نیست
        SelectBox<String> plantSelect = null;
        if ("chosen seed".equals(product.getType())) {
            plantSelect = new SelectBox<>(skin, "default");
            Player player = GeneralApp.getCurrentPlayer();
            com.badlogic.gdx.utils.Array<String> names = new com.badlogic.gdx.utils.Array<>();
            if (player != null) {
                for (PlantType plantType : player.getOpenedPlants()) {
                    names.add(plantType.getPlantName());
                }
            }
            if (names.isEmpty()) names.add("(no unlocked plants)");
            plantSelect.setItems(names);
            card.add(plantSelect).width(160).padBottom(8).row();
        }

        final SelectBox<String> finalPlantSelect = plantSelect;
        TextButton buyButton = new TextButton("BUY", skin, "green");
        buyButton.addListener(clickHandler(() -> {
            String targetPlant = finalPlantSelect != null ? finalPlantSelect.getSelected() : "";
            String resultMessage = controller.buyProduct(product.getId(), 1, targetPlant);
            Uimanager.showToast(stage, resultMessage, resultMessage.toLowerCase().contains("error")
                    || resultMessage.toLowerCase().contains("not enough")
                    || resultMessage.toLowerCase().contains("required"));
        }));
        card.add(buyButton).width(120).height(40).expandY().bottom().padBottom(10);

        return card;
    }

    private String capitalize(String text) {
        if (text == null || text.isEmpty()) return text;
        StringBuilder sb = new StringBuilder();
        for (String word : text.split(" ")) {
            if (word.isEmpty()) continue;
            sb.append(Character.toUpperCase(word.charAt(0))).append(word.substring(1)).append(" ");
        }
        return sb.toString().trim();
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
        Gdx.gl.glClearColor(0.08f, 0.08f, 0.1f, 1);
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
