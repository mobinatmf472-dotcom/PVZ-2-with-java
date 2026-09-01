package com.workshop.views;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Screen;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.scenes.scene2d.Actor;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.scenes.scene2d.Touchable;
import com.badlogic.gdx.scenes.scene2d.ui.*;
import com.badlogic.gdx.scenes.scene2d.utils.Drawable;
import com.badlogic.gdx.utils.Align;
import com.badlogic.gdx.utils.Scaling;
import com.badlogic.gdx.utils.viewport.ScreenViewport;
import com.workshop.controllers.menues.ShopMenuController;
import com.workshop.models.GeneralApp;
import com.workshop.models.Player;
import com.workshop.models.Product;
import com.workshop.views.ui.UiAssets;
import com.workshop.views.ui.UiButton;
import com.workshop.views.ui.UiFonts;

import java.util.ArrayList;
import java.util.List;

public class ShopMenuView implements Screen {
    private static final String STORE = "ui_store_768";

    private static final int TAB_FEATURED = 0;
    private static final int TAB_DAILY = 1;
    private static final int TAB_PLANTS = 2;
    private static final int TAB_UPGRADES = 3;

    private static final float CARD_W = ShopProductCardFactory.CARD_W;
    private static final float CARD_H = ShopProductCardFactory.CARD_H;

    private final Stage stage;
    private final Skin skin;
    private final ShopMenuController controller = new ShopMenuController();
    private final ShopProductCardFactory cardFactory;

    private int activeTab = TAB_FEATURED;

    public ShopMenuView() {
        this.skin = Uimanager.getSkin();
        this.stage = new Stage(new ScreenViewport());
        this.cardFactory = new ShopProductCardFactory(skin, new ShopProductCardFactory.PurchaseRequest() {
            @Override
            public void request(Product product, String targetPlant) {
                showPurchaseConfirmation(product, targetPlant);
            }
        });
    }

    @Override
    public void show() {
        Gdx.input.setInputProcessor(stage);
        rebuild();
    }

    private void rebuild() {
        stage.clear();
        addBackdrop();
        addRays();

        Table root = new Table();
        root.setFillParent(true);
        root.top();
        stage.addActor(root);

        root.add(buildHeader()).growX().padTop(10f).padLeft(14f).padRight(14f).row();
        root.add(buildTabRow()).padTop(10f).row();

        Image divider = ShopUiKit.uiImage(STORE, "divider");
        if (divider != null) {
            divider.setScaling(Scaling.stretch);
            root.add(divider).width(880f).height(10f).padTop(4f).padBottom(2f).row();
        }

        root.add(buildContent()).grow().padLeft(14f).padRight(14f).padBottom(8f).row();
        root.add(buildFooter()).growX().padBottom(8f).padLeft(14f).padRight(14f);
    }

    private void addBackdrop() {
        Table background = new Table();
        background.setFillParent(true);
        background.setTouchable(Touchable.disabled);
        Drawable backdrop = ShopUiKit.firstDrawable(new String[] {"overlay_bg", "MiniStore_BG"}, STORE);
        if (backdrop == null) backdrop = ShopUiKit.skinDrawable(skin, "image_ui_dialog_asset_inner_bkgd_10");
        if (backdrop != null) background.setBackground(backdrop);
        stage.addActor(background);
    }

    private void addRays() {
        Image rays = ShopUiKit.uiImage(STORE, "rays_img");
        if (rays == null) return;
        rays.setScaling(Scaling.fit);
        rays.setColor(1f, 1f, 1f, 0.35f);
        rays.setTouchable(Touchable.disabled);
        Table raysHolder = new Table();
        raysHolder.setFillParent(true);
        raysHolder.setTouchable(Touchable.disabled);
        raysHolder.add(rays).size(760f, 760f);
        stage.addActor(raysHolder);
    }

    private Table buildHeader() {
        Table header = new Table();
        header.add(buildBackButton()).size(60f, 58f).left();

        Label title = new Label("STORE", skin, "big_outline");
        title.setAlignment(Align.center);
        header.add(title).expandX().center();

        Table wallet = new Table();
        Player player = GeneralApp.getCurrentPlayer();
        wallet.add(counter("coin", player == null ? 0 : player.getCoins())).padRight(10f);
        wallet.add(counter("gem", player == null ? 0 : player.getDiamonds()));
        header.add(wallet).right();

        return header;
    }

    private Actor buildBackButton() {
        Runnable exit = new Runnable() {
            @Override
            public void run() {
                controller.exit();
                Uimanager.setScreen(new MainMenuView());
            }
        };
        Actor back = UiButton.imageButton(UiAssets.WORLDMAP_UI,
                "buttons_hud_back_normal", "buttons_hud_back_selected", exit);
        if (back == null) {
            back = UiButton.imageButton(STORE, "close_btn", "close_down", exit);
        }
        if (back == null) {
            TextButton fallback = new TextButton("BACK", skin, "brown");
            fallback.getLabel().setFontScale(UiFonts.scale(0.34f));
            fallback.addListener(ShopUiKit.clickHandler(exit));
            back = fallback;
        }
        return back;
    }

    private Table counter(String iconName, int amount) {
        Table pill = new Table();
        Drawable frame = ShopUiKit.firstDrawable(
                new String[] {"button_generic_currency_normal", "pulls_status_bg"}, STORE);
        if (frame != null) pill.setBackground(frame);

        Image icon = ShopUiKit.uiImage(UiAssets.ALWAYS_LOADED_2, iconName);
        if (icon != null) {
            icon.setScaling(Scaling.fit);
            pill.add(icon).size(30f, 28f).padLeft(8f).padRight(4f);
        }
        Label value = new Label(String.valueOf(amount), skin, "medium_outline");
        value.setFontScale(UiFonts.scale(0.42f));
        pill.add(value).padRight(12f).padLeft(icon == null ? 12f : 0f);
        return pill;
    }

    private Table buildTabRow() {
        Table tabs = new Table();
        tabs.add(tab("featuredtab", "FEATURED", TAB_FEATURED)).padRight(6f);
        tabs.add(tab("eventstab", "DAILY", TAB_DAILY)).padRight(6f);
        tabs.add(tab("plantstab", "PLANTS", TAB_PLANTS)).padRight(6f);
        tabs.add(tab("upgradestab", "UPGRADES", TAB_UPGRADES));
        return tabs;
    }

    private Actor tab(String spriteBase, String text, final int index) {
        final boolean selected = activeTab == index;
        String normal = selected ? spriteBase + "_active" : spriteBase + "_down";
        String down = selected ? spriteBase + "_down" : spriteBase + "_active";

        Runnable action = new Runnable() {
            @Override
            public void run() {
                activeTab = index;
                rebuild();
            }
        };

        Actor button = UiButton.textButton(skin, STORE, normal, down, text,
            selected ? "medium_outline" : "medium", 0.34f, "brown", action);
        if (button == null) {
            TextButton fallback = new TextButton(text, skin, selected ? "green" : "brown");
            fallback.getLabel().setFontScale(UiFonts.scale(0.34f));
            fallback.addListener(ShopUiKit.clickHandler(action));
            button = fallback;
        }
        Table cell = new Table();
        cell.add(button).size(178f, selected ? 62f : 54f);
        return cell;
    }

    private Actor buildContent() {
        if (activeTab == TAB_DAILY) return buildDailyTab();

        Table row = new Table();
        row.top();
        for (Product product : productsForTab(activeTab)) {
            row.add(cardFactory.productCard(product, false)).size(CARD_W, CARD_H).pad(10f);
        }
        if (row.getCells().size == 0) {
            row.add(emptyNotice("Nothing here yet"));
        }

        ScrollPane scroll = new ScrollPane(row, skin);
        scroll.setScrollingDisabled(false, true);
        scroll.setFadeScrollBars(false);
        scroll.setOverscroll(false, false);
        return scroll;
    }

    private List<Product> productsForTab(int tab) {
        List<Product> all = controller.getPrimitiveProducts();
        List<Product> result = new ArrayList<Product>();
        for (Product product : all) {
            String type = product.getType();
            boolean isPlant = "random seed".equals(type) || "chosen seed".equals(type);
            if (tab == TAB_FEATURED) result.add(product);
            else if (tab == TAB_PLANTS && isPlant) result.add(product);
            else if (tab == TAB_UPGRADES && !isPlant) result.add(product);
        }
        return result;
    }

    private Actor buildDailyTab() {
        Table daily = new Table();
        daily.top();

        Label heading = new Label("DAILY DEALS", skin, "big_outline");
        heading.setFontScale(UiFonts.scale(0.62f));
        daily.add(heading).colspan(3).padTop(4f).padBottom(2f).row();

        Label subtitle = new Label("Resets every day - come back tomorrow!", skin, "secondary");
        subtitle.setFontScale(UiFonts.scale(0.9f));
        daily.add(subtitle).colspan(3).padBottom(10f).row();

        Product offer = controller.getDailyOffer();
        boolean bought = controller.isDailyOfferBought();

        Table left = chestTile("offerwall_treasure_chest_coins", "COINS", "Play levels to earn");
        Table right = chestTile("offerwall_treasure_chest_gems", "GEMS", "Win Zomboss to earn");

        daily.add(left).size(200f, 250f).padRight(10f);
        if (offer == null) {
            daily.add(emptyNotice("No daily offer today")).size(CARD_W + 40f, CARD_H + 20f);
        } else {
            daily.add(cardFactory.productCard(offer, bought)).size(CARD_W + 40f, CARD_H + 20f);
        }
        daily.add(right).size(200f, 250f).padLeft(10f);

        return daily;
    }

    private Table chestTile(String sprite, String title, String hint) {
        Table tile = new Table();
        Drawable frame = ShopUiKit.firstDrawable(
                new String[] {"general_card", "card_promoted_background"}, STORE);
        if (frame != null) tile.setBackground(frame);

        Label label = new Label(title, skin, "medium_outline");
        label.setFontScale(UiFonts.scale(0.34f));
        label.setAlignment(Align.center);
        tile.add(label).growX().padTop(14f).row();

        Image chest = ShopUiKit.uiImage(STORE, sprite);
        if (chest != null) {
            chest.setScaling(Scaling.fit);
            tile.add(chest).size(140f, 130f).padTop(6f).row();
        } else {
            tile.add(new Actor()).height(130f).row();
        }

        Label note = new Label(hint, skin, "secondary");
        note.setWrap(true);
        note.setFontScale(UiFonts.scale(0.85f));
        note.setAlignment(Align.center);
        tile.add(note).width(160f).expandY().bottom().padBottom(16f);
        return tile;
    }

    private Table emptyNotice(String text) {
        Table notice = new Table();
        Drawable frame = ShopUiKit.firstDrawable(new String[] {"general_card"}, STORE);
        if (frame != null) notice.setBackground(frame);
        Label label = new Label(text, skin, "secondary");
        label.setAlignment(Align.center);
        label.setWrap(true);
        notice.add(label).width(180f);
        return notice;
    }

    private Table buildFooter() {
        Table footer = new Table();

        Actor freeCoins = UiButton.textButton(skin, STORE,
                "free_coins_button_large_golden_505x130", "free_coins_button_large_golden_505x130_2",
                "FREE COINS!", "medium_outline", 0.34f, "green", new Runnable() {
                    @Override
                    public void run() {
                        Uimanager.showToast(stage, "Free coins arrive tomorrow!", false);
                    }
                });
        if (freeCoins != null) footer.add(freeCoins).size(250f, 66f).left();

        return footer;
    }

    private void showPurchaseConfirmation(final Product product, final String targetPlant) {
        final Table overlay = new Table();
        overlay.setFillParent(true);
        overlay.setTouchable(Touchable.enabled);
        overlay.setBackground(ShopUiKit.solid(new Color(0f, 0f, 0f, 0.55f)));

        Table dialogBox = new Table();
        Drawable dialogBg = ShopUiKit.firstDrawable(
                new String[] {"card_promoted_background", "general_card"}, STORE);
        if (dialogBg == null) dialogBg = ShopUiKit.skinDrawable(skin, "image_ui_dialog_asset_inner_bkgd_10");
        if (dialogBg != null) dialogBox.setBackground(dialogBg);
        dialogBox.pad(30f);

        Label titleLabel = new Label("CONFIRM PURCHASE", skin, "medium_outline");
        titleLabel.setFontScale(UiFonts.scale(0.4f));
        titleLabel.setAlignment(Align.center);
        dialogBox.add(titleLabel).padBottom(18f).row();

        String question = "Buy " + purchaseItemName(product, targetPlant)
                + "\nfor " + purchaseCostText(product) + "?";
        Label questionLabel = new Label(question, skin, "secondary");
        questionLabel.setAlignment(Align.center);
        dialogBox.add(questionLabel).padBottom(26f).row();

        dialogBox.add(buildConfirmButtons(product, targetPlant, overlay));
        overlay.add(dialogBox).minWidth(460f).minHeight(250f);
        stage.addActor(overlay);
    }

    private String purchaseItemName(Product product, String targetPlant) {
        String itemName = ShopUiKit.capitalize(product.getType());
        if ("chosen seed".equals(product.getType()) && targetPlant != null && !targetPlant.isEmpty()
                && !targetPlant.contains("(no unlocked plants)")) {
            itemName = targetPlant + " Seeds";
        }
        return itemName;
    }

    private String purchaseCostText(Product product) {
        String costText = "";
        if (product.getCoinCost() > 0) costText += product.getCoinCost() + " Coins";
        if (product.getGemCost() > 0) {
            costText += (costText.isEmpty() ? "" : " and ") + product.getGemCost() + " Gems";
        }
        if (costText.isEmpty()) costText = "Free";
        return costText;
    }

    private Table buildConfirmButtons(final Product product, final String targetPlant, final Table overlay) {
        Runnable confirm = new Runnable() {
            @Override
            public void run() {
                String resultMessage = controller.buyProduct(product.getId(), 1, targetPlant);
                String lower = resultMessage.toLowerCase();
                Uimanager.showToast(stage, resultMessage, lower.contains("error")
                        || lower.contains("not enough") || lower.contains("required"));
                overlay.remove();
                rebuild();
            }
        };
        Runnable cancel = new Runnable() {
            @Override
            public void run() {
                overlay.remove();
            }
        };

        Table buttonTable = new Table();
        buttonTable.add(confirmButton("YES", "brandconnectbutton_golden",
                "brandconnectbutton_golden_down", "green", confirm)).size(140f, 54f).pad(8f);
        buttonTable.add(confirmButton("NO", "brandconnectbutton_blue",
                "brandconnectbutton_blue_down", "brown", cancel)).size(140f, 54f).pad(8f);
        return buttonTable;
    }

    private Actor confirmButton(String text, String normal, String down, String style, Runnable action) {
        Actor button = UiButton.textButton(skin, STORE, normal, down,
                text, "medium_outline", 0.34f, style, action);
        if (button == null) {
            TextButton fallback = new TextButton(text, skin, style);
            fallback.addListener(ShopUiKit.clickHandler(action));
            button = fallback;
        }
        return button;
    }

    @Override
    public void render(float delta) {
        Gdx.gl.glClearColor(0.05f, 0.07f, 0.12f, 1f);
        Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT);
        stage.act(Math.min(Gdx.graphics.getDeltaTime(), 1f / 30f));
        stage.draw();
    }

    @Override public void resize(int width, int height) {
        stage.getViewport().update(width, height, true);
    }
    @Override public void pause() {}
    @Override public void resume() {}
    @Override public void hide() {}
    @Override public void dispose() {
        stage.dispose();
    }
}
