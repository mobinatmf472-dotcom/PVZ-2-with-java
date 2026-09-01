package com.workshop.views;

import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.scenes.scene2d.Actor;
import com.badlogic.gdx.scenes.scene2d.Touchable;
import com.badlogic.gdx.scenes.scene2d.ui.Image;
import com.badlogic.gdx.scenes.scene2d.ui.Label;
import com.badlogic.gdx.scenes.scene2d.ui.SelectBox;
import com.badlogic.gdx.scenes.scene2d.ui.Skin;
import com.badlogic.gdx.scenes.scene2d.ui.Stack;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import com.badlogic.gdx.scenes.scene2d.ui.TextButton;
import com.badlogic.gdx.scenes.scene2d.utils.Drawable;
import com.badlogic.gdx.utils.Align;
import com.badlogic.gdx.utils.Scaling;
import com.workshop.models.GeneralApp;
import com.workshop.models.Player;
import com.workshop.models.Product;
import com.workshop.models.gameModels.enums.PlantType;
import com.workshop.views.ui.UiAssets;
import com.workshop.views.ui.UiButton;
import com.workshop.views.ui.UiFonts;

import static com.workshop.views.GreenHouseMenuView.potRegion;

/**
 * Builds the store product cards. Extracted from ShopMenuView so that the card
 * layout is split into small steps. The produced widget tree, ordering, sizes
 * and listeners are identical to the original productCard method.
 */
final class ShopProductCardFactory {

    private static final String STORE = "ui_store_768";

    static final float CARD_W = 224f;
    static final float CARD_H = 300f;

    /** Raised when the player taps BUY on a card. */
    interface PurchaseRequest {
        void request(Product product, String targetPlant);
    }

    private final Skin skin;
    private final PurchaseRequest purchaseRequest;

    ShopProductCardFactory(Skin skin, PurchaseRequest purchaseRequest) {
        this.skin = skin;
        this.purchaseRequest = purchaseRequest;
    }

    Actor productCard(final Product product, final boolean soldOut) {
        String rarity = rarityOf(product);

        Stack card = new Stack();
        addPromotedBackground(card, rarity);
        addCardFrame(card, rarity);

        Table body = new Table();
        body.top();
        body.add(buildBanner(product, rarity)).width(CARD_W - 40f).height(46f).padTop(10f).row();
        body.add(buildArt(product, rarity)).width(CARD_W - 52f).height(128f).padTop(6f).row();
        addCardDivider(body);
        body.add(buildDescription(product, rarity)).width(CARD_W - 52f).height(44f).padTop(6f).row();

        SelectBox<String> plantSelect = addPlantSelect(body, product);
        body.add(buildBuyRow(product, rarity, soldOut, plantSelect)).expandY().bottom().padBottom(14f);

        card.add(body);
        addCountBadge(card, product);
        addSaleMark(card, product);
        return card;
    }

    private void addPromotedBackground(Stack card, String rarity) {
        if (!"legendary".equals(rarity) && !"epic".equals(rarity)) return;
        Image promoted = ShopUiKit.uiImage(STORE, "card_promoted_background");
        if (promoted == null) return;
        promoted.setScaling(Scaling.stretch);
        promoted.setColor(1f, 1f, 1f, 0.9f);
        card.add(promoted);
    }

    private void addCardFrame(Stack card, String rarity) {
        Image frame = ShopUiKit.uiImage(STORE, rarity + "_card");
        if (frame == null) frame = ShopUiKit.uiImage(STORE, "general_card");
        if (frame != null) {
            frame.setScaling(Scaling.stretch);
            card.add(frame);
            return;
        }
        Table plain = new Table();
        Drawable fallback = ShopUiKit.skinDrawable(skin, "image_ui_dialog_asset_inner_bkgd_10");
        if (fallback != null) plain.setBackground(fallback);
        card.add(plain);
    }

    private Stack buildBanner(Product product, String rarity) {
        Stack banner = new Stack();
        Image bannerArt = ShopUiKit.uiImage(STORE, rarity + "_card_top_banner");
        if (bannerArt == null) bannerArt = ShopUiKit.uiImage(STORE, "regular_card_top_banner");
        if (bannerArt != null) {
            bannerArt.setScaling(Scaling.stretch);
            banner.add(bannerArt);
        }
        Table bannerText = new Table();
        Label name = new Label(ShopUiKit.capitalize(product.getType()), skin, "medium_outline");
        name.setFontScale(UiFonts.scale(0.32f));
        name.setAlignment(Align.center);
        bannerText.add(name).growX();
        banner.add(bannerText);
        return banner;
    }

    private Stack buildArt(Product product, String rarity) {
        Stack art = new Stack();
        Image innerBg = ShopUiKit.uiImage(STORE, "inner_plant_bg");
        if (innerBg == null) innerBg = ShopUiKit.uiImage(STORE, "plant_card_" + rarity + "_bg");
        if (innerBg != null) {
            innerBg.setScaling(Scaling.stretch);
            art.add(innerBg);
        }
        addArtShadow(art);
        addArtIcon(art, product);
        addArtSparkle(art, rarity);
        return art;
    }

    private void addArtShadow(Stack art) {
        Image shadow = ShopUiKit.uiImage(STORE, "plantshadow");
        if (shadow == null) return;
        shadow.setScaling(Scaling.fit);
        shadow.setColor(1f, 1f, 1f, 0.5f);
        Table shadowHolder = new Table();
        shadowHolder.add(shadow).size(110f, 34f).expand().bottom().padBottom(8f);
        art.add(shadowHolder);
    }

    private void addArtIcon(Stack art, Product product) {
        Image icon = productIcon(product);
        if (icon == null) return;
        icon.setScaling(Scaling.fit);
        Table iconHolder = new Table();
        iconHolder.add(icon).size(104f, 104f).expand().center();
        art.add(iconHolder);
    }

    private void addArtSparkle(Stack art, String rarity) {
        if (!"legendary".equals(rarity) && !"epic".equals(rarity)) return;
        Image sparkle = ShopUiKit.uiImage(STORE, "card_sparkle_104x104");
        if (sparkle == null) return;
        sparkle.setScaling(Scaling.fit);
        sparkle.setColor(1f, 1f, 1f, 0.85f);
        Table sparkleHolder = new Table();
        sparkleHolder.add(sparkle).size(66f, 66f).expand().top().right().pad(6f);
        art.add(sparkleHolder);
    }

    private void addCardDivider(Table body) {
        Image cardDivider = ShopUiKit.uiImage(STORE, "divider");
        if (cardDivider == null) return;
        cardDivider.setScaling(Scaling.stretch);
        cardDivider.setColor(1f, 1f, 1f, 0.8f);
        body.add(cardDivider).width(CARD_W - 66f).height(8f).padTop(4f).row();
    }

    private Stack buildDescription(Product product, String rarity) {
        Stack textRow = new Stack();
        Image textBg = ShopUiKit.uiImage(STORE, rarity + "_seed_packet_text_bg");
        if (textBg == null) textBg = ShopUiKit.uiImage(STORE, "general_seed_packet_text_bg");
        if (textBg != null) {
            textBg.setScaling(Scaling.stretch);
            textRow.add(textBg);
        }
        Table textHolder = new Table();
        Label description = new Label(product.getDescription(), skin, "secondary");
        description.setWrap(true);
        description.setFontScale(UiFonts.scale(0.85f));
        description.setAlignment(Align.center);
        textHolder.add(description).width(CARD_W - 74f).pad(4f);
        textRow.add(textHolder);
        return textRow;
    }

    private SelectBox<String> addPlantSelect(Table body, Product product) {
        if (!"chosen seed".equals(product.getType())) return null;
        SelectBox<String> plantSelect = new SelectBox<String>(skin, "default");
        Player player = GeneralApp.getCurrentPlayer();
        com.badlogic.gdx.utils.Array<String> names = new com.badlogic.gdx.utils.Array<String>();
        if (player != null && player.getOpenedPlants() != null) {
            for (PlantType plantType : player.getOpenedPlants()) names.add(plantType.getPlantName());
        }
        if (names.isEmpty()) names.add("(no unlocked plants)");
        plantSelect.setItems(names);
        body.add(plantSelect).width(CARD_W - 70f).padTop(6f).row();
        return plantSelect;
    }

    private Table buildBuyRow(final Product product, String rarity, boolean soldOut,
                              final SelectBox<String> plantSelect) {
        Table buyRow = new Table();
        if (soldOut) {
            addSoldOut(buyRow);
            return buyRow;
        }
        buyRow.add(buildPriceRow(product, rarity)).width(CARD_W - 76f).height(38f).row();

        Runnable buy = new Runnable() {
            @Override
            public void run() {
                String target = plantSelect != null ? plantSelect.getSelected() : "";
                purchaseRequest.request(product, target);
            }
        };
        Actor buyButton = UiButton.textButton(skin, STORE,
                "brandconnectbutton_golden", "brandconnectbutton_golden_down",
                "BUY", "medium_outline", 0.34f, "green", buy);
        if (buyButton == null) {
            TextButton fallback = new TextButton("BUY", skin, "green");
            fallback.getLabel().setFontScale(UiFonts.scale(0.34f));
            fallback.addListener(ShopUiKit.clickHandler(buy));
            buyButton = fallback;
        }
        buyRow.add(buyButton).size(140f, 52f).padTop(4f);
        return buyRow;
    }

    private void addSoldOut(Table buyRow) {
        Label sold = new Label("SOLD OUT", skin, "medium_outline");
        sold.setFontScale(UiFonts.scale(0.34f));
        buyRow.add(sold);
        Image lock = ShopUiKit.uiImage(UiAssets.UNCOMPRESSED, "lock_medium");
        if (lock != null) {
            lock.setScaling(Scaling.fit);
            buyRow.add(lock).size(28f, 38f).padLeft(6f);
        }
    }

    private Stack buildPriceRow(Product product, String rarity) {
        Table price = new Table();
        if (product.getCoinCost() > 0) price.add(priceChip("coin", product.getCoinCost())).padRight(6f);
        if (product.getGemCost() > 0) price.add(priceChip("gem", product.getGemCost()));
        if (product.getCoinCost() <= 0 && product.getGemCost() <= 0) {
            Label free = new Label("FREE", skin, "medium_outline");
            free.setFontScale(UiFonts.scale(0.32f));
            price.add(free);
        }
        Stack priceRow = new Stack();
        Image priceBg = ShopUiKit.uiImage(STORE, rarity + "_pulls_text_bg");
        if (priceBg == null) priceBg = ShopUiKit.uiImage(STORE, "pulls_status_bg");
        if (priceBg != null) {
            priceBg.setScaling(Scaling.stretch);
            priceRow.add(priceBg);
        }
        Table priceHolder = new Table();
        priceHolder.add(price).expand().center();
        priceRow.add(priceHolder);
        return priceRow;
    }

    private void addCountBadge(Stack card, Product product) {
        if (product.getCountOfProducts() <= 1) return;
        Stack badge = new Stack();
        Image badgeArt = ShopUiKit.uiImage(STORE, "sku_banner_yellow");
        if (badgeArt == null) badgeArt = ShopUiKit.uiImage(STORE, "sku_banner_blue");
        if (badgeArt != null) {
            badgeArt.setScaling(Scaling.stretch);
            badge.add(badgeArt);
        }
        Table badgeText = new Table();
        Label count = new Label("x" + product.getCountOfProducts(), skin, "medium_outline");
        count.setFontScale(UiFonts.scale(0.3f));
        count.setAlignment(Align.center);
        badgeText.add(count).grow();
        badge.add(badgeText);

        Table badgeHolder = new Table();
        badgeHolder.setTouchable(Touchable.disabled);
        badgeHolder.add(badge).size(86f, 42f).expand().top().right().padTop(52f).padRight(8f);
        card.add(badgeHolder);
    }

    private void addSaleMark(Stack card, Product product) {
        if (!"daily offer".equals(product.getType())) return;
        Image mark = ShopUiKit.uiImage(STORE, "earmark_sale_static");
        if (mark == null) mark = ShopUiKit.uiImage(STORE, "earmark_basic_white");
        if (mark == null) return;
        mark.setScaling(Scaling.fit);
        Table markHolder = new Table();
        markHolder.setTouchable(Touchable.disabled);
        markHolder.add(mark).size(96f, 60f).expand().top().left().pad(2f);
        card.add(markHolder);
    }

    private Table priceChip(String iconName, int amount) {
        Table chip = new Table();
        Image icon = ShopUiKit.uiImage(UiAssets.ALWAYS_LOADED_2, iconName);
        if (icon != null) {
            icon.setScaling(Scaling.fit);
            chip.add(icon).size(24f, 22f).padRight(4f);
        }
        Label label = new Label(String.valueOf(amount), skin, "medium_outline");
        label.setFontScale(UiFonts.scale(0.32f));
        chip.add(label);
        return chip;
    }

    private String rarityOf(Product product) {
        String type = product.getType();
        if ("daily offer".equals(type)) return "legendary";
        if ("chosen seed".equals(type)) return "epic";
        if ("random seed".equals(type) || "plant food".equals(type)) return "rare";
        return "general";
    }

    private Image productIcon(Product product) {
        String type = product.getType();
        if ("pot".equals(type)) {
            TextureRegion potR = potRegion();
            if (potR != null) return new Image(potR);
            return ShopUiKit.firstImage(new String[] {"content_well", "sprout_icon"}, null);
        }
        if ("plant food".equals(type)) {
            return ShopUiKit.firstImage(
                    new String[] {"plantfood_icon", "plantfood_powerup", "plantfood", "sprout_icon"}, null);
        }
        if ("random seed".equals(type)) {
            TextureRegion pR = ShopUiKit.peanutRegion();
            if (pR != null) return new Image(pR);
            return ShopUiKit.firstImage(
                    new String[] {"GP_Plant_card", "chooser_plant_card", "plant_card"}, STORE);
        }
        if ("chosen seed".equals(type)) {
            TextureRegion pC = ShopUiKit.peanutRegion();
            if (pC != null) return new Image(pC);
            return ShopUiKit.firstImage(
                    new String[] {"plant_card", "chooser_plant_card"}, UiAssets.UNCOMPRESSED);
        }
        if ("exchange".equals(type)) {
            return ShopUiKit.firstImage(new String[] {"coin", "gem"}, UiAssets.ALWAYS_LOADED_2);
        }
        if ("daily offer".equals(type)) {
            return ShopUiKit.firstImage(
                    new String[] {"epic_reward_pinata", "lod_pinata", "sunflower"}, null);
        }
        return ShopUiKit.firstImage(new String[] {"sprout_icon"}, null);
    }
}
