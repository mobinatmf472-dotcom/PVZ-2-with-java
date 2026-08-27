package com.workshop.views;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Screen;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.scenes.scene2d.Actor;
import com.badlogic.gdx.scenes.scene2d.InputEvent;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.scenes.scene2d.Touchable;
import com.badlogic.gdx.scenes.scene2d.ui.*;
import com.badlogic.gdx.scenes.scene2d.utils.ClickListener;
import com.badlogic.gdx.scenes.scene2d.utils.Drawable;
import com.badlogic.gdx.scenes.scene2d.utils.TextureRegionDrawable;
import com.badlogic.gdx.utils.Align;
import com.badlogic.gdx.utils.Scaling;
import com.badlogic.gdx.utils.viewport.ScreenViewport;
import com.workshop.controllers.menues.ShopMenuController;
import com.workshop.models.GeneralApp;
import com.workshop.models.Player;
import com.workshop.models.Product;
import com.workshop.models.gameModels.enums.PlantType;
import com.workshop.views.ui.UiAssets;
import com.workshop.views.ui.UiButton;

import java.util.ArrayList;
import java.util.List;
import com.workshop.views.ui.UiFonts;

import static com.workshop.views.GreenHouseMenuView.potRegion;

/**
 * ‫منوی فروشگاه با طراحیِ PvZ2: زبانه‌بندی (Featured / Daily / Plants / Upgrades)،‬
 * ‫کارتِ کالا با قابِ رریتی، نوارِ بالایی، سایه‌ی گیاه و شمارنده‌ی سکه/جواهر.‬
 *
 * <p>‫تمامِ تصویرها از پوشه‌ی Exports خوانده می‌شوند (به ویژه‌‬
 * {@code ATLASIMAGE_ATLAS_UI_STORE_768_00}) و اگر نبودند، اسکین جایشان را پر می‌کند.</p>
 */
public class ShopMenuView implements Screen {

    /** ‫اطلسِ اختصاصیِ فروشگاه.‬ */
    private static final String STORE = "ui_store_768";

    private static final int TAB_FEATURED = 0;
    private static final int TAB_DAILY = 1;
    private static final int TAB_PLANTS = 2;
    private static final int TAB_UPGRADES = 3;

    private static final float CARD_W = 224f;
    private static final float CARD_H = 300f;

    private final Stage stage;
    private final Skin skin;
    private final ShopMenuController controller = new ShopMenuController();

    private int activeTab = TAB_FEATURED;

    public ShopMenuView() {
        this.skin = Uimanager.getSkin();
        this.stage = new Stage(new ScreenViewport());
    }

    @Override
    public void show() {
        Gdx.input.setInputProcessor(stage);
        rebuild();
    }

    // --------------------------------------------------------------- structure

    private void rebuild() {
        stage.clear();

        // ‫لایه‌ی پشتی: پس‌زمینه‌ی فروشگاه و نورهای وسط.‬
        Table background = new Table();
        background.setFillParent(true);
        background.setTouchable(Touchable.disabled);
        Drawable backdrop = firstDrawable(new String[] {"overlay_bg", "MiniStore_BG"}, STORE);
        if (backdrop == null) backdrop = skinDrawable("image_ui_dialog_asset_inner_bkgd_10");
        if (backdrop != null) background.setBackground(backdrop);
        stage.addActor(background);

        Image rays = uiImage(STORE, "rays_img");
        if (rays != null) {
            rays.setScaling(Scaling.fit);
            rays.setColor(1f, 1f, 1f, 0.35f);
            rays.setTouchable(Touchable.disabled);
            Table raysHolder = new Table();
            raysHolder.setFillParent(true);
            raysHolder.setTouchable(Touchable.disabled);
            raysHolder.add(rays).size(760f, 760f);
            stage.addActor(raysHolder);
        }

        Table root = new Table();
        root.setFillParent(true);
        root.top();
        stage.addActor(root);

        root.add(buildHeader()).growX().padTop(10f).padLeft(14f).padRight(14f).row();
        root.add(buildTabRow()).padTop(10f).row();

        Image divider = uiImage(STORE, "divider");
        if (divider != null) {
            divider.setScaling(Scaling.stretch);
            root.add(divider).width(880f).height(10f).padTop(4f).padBottom(2f).row();
        }

        root.add(buildContent()).grow().padLeft(14f).padRight(14f).padBottom(8f).row();
        root.add(buildFooter()).growX().padBottom(8f).padLeft(14f).padRight(14f);
    }

    /** ‫نوارِ بالا: دکمه‌ی بازگشت، عنوان و کیفِ پول.‬ */
    private Table buildHeader() {
        Table header = new Table();

        Actor back = UiButton.imageButton(UiAssets.WORLDMAP_UI,
                "buttons_hud_back_normal", "buttons_hud_back_selected",
                new Runnable() {
                    @Override
                    public void run() {
                        controller.exit();
                        Uimanager.setScreen(new MainMenuView());
                    }
                });
        if (back == null) {
            back = UiButton.imageButton(STORE, "close_btn", "close_down", new Runnable() {
                @Override
                public void run() {
                    controller.exit();
                    Uimanager.setScreen(new MainMenuView());
                }
            });
        }
        if (back == null) {
            TextButton fallback = new TextButton("BACK", skin, "brown");
            fallback.getLabel().setFontScale(UiFonts.scale(0.34f));
            fallback.addListener(clickHandler(new Runnable() {
                @Override
                public void run() {
                    controller.exit();
                    Uimanager.setScreen(new MainMenuView());
                }
            }));
            back = fallback;
        }
        header.add(back).size(60f, 58f).left();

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

    /** ‫شمارنده‌ی سکه/جواهر روی قابِ ارز.‬ */
    private Table counter(String iconName, int amount) {
        Table pill = new Table();
        Drawable frame = firstDrawable(new String[] {"button_generic_currency_normal", "pulls_status_bg"}, STORE);
        if (frame != null) pill.setBackground(frame);

        Image icon = uiImage(UiAssets.ALWAYS_LOADED_2, iconName);
        if (icon != null) {
            icon.setScaling(Scaling.fit);
            pill.add(icon).size(30f, 28f).padLeft(8f).padRight(4f);
        }
        Label value = new Label(String.valueOf(amount), skin, "medium_outline");
        value.setFontScale(UiFonts.scale(0.42f));
        pill.add(value).padRight(12f).padLeft(icon == null ? 12f : 0f);
        return pill;
    }

    /** ‫زبانه‌های فروشگاه با اسپرایتِ tab_active / tab_down.‬ */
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
            fallback.addListener(clickHandler(action));
            button = fallback;
        }
        Table cell = new Table();
        cell.add(button).size(178f, selected ? 62f : 54f);
        return cell;
    }

    /** ‫محتوای زبانه‌ی فعال.‬ */
    private Actor buildContent() {
        if (activeTab == TAB_DAILY) return buildDailyTab();

        Table row = new Table();
        row.top();
        for (Product product : productsForTab(activeTab)) {
            row.add(productCard(product, false)).size(CARD_W, CARD_H).pad(10f);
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

    /** ‫فهرستِ کالای هر زبانه.‬ */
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

    /** ‫زبانه‌ی دیلی: پیشنهادِ ویژه‌ی امروز به علاوه‌ی صندوق‌های جایزه.‬ */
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
            daily.add(productCard(offer, bought)).size(CARD_W + 40f, CARD_H + 20f);
        }
        daily.add(right).size(200f, 250f).padLeft(10f);

        return daily;
    }

    /** ‫کاشیِ صندوقِ گنج کنارِ پیشنهادِ روزانه.‬ */
    private Table chestTile(String sprite, String title, String hint) {
        Table tile = new Table();
        Drawable frame = firstDrawable(new String[] {"general_card", "card_promoted_background"}, STORE);
        if (frame != null) tile.setBackground(frame);

        Label label = new Label(title, skin, "medium_outline");
        label.setFontScale(UiFonts.scale(0.34f));
        label.setAlignment(Align.center);
        tile.add(label).growX().padTop(14f).row();

        Image chest = uiImage(STORE, sprite);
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
        Drawable frame = firstDrawable(new String[] {"general_card"}, STORE);
        if (frame != null) notice.setBackground(frame);
        Label label = new Label(text, skin, "secondary");
        label.setAlignment(Align.center);
        label.setWrap(true);
        notice.add(label).width(180f);
        return notice;
    }

    // ------------------------------------------------------------------- cards

    /**
     * ‫کارتِ کالا: قابِ رریتی + نوارِ بالایی + آیکن روی زمینه‌ی گیاه + قیمت + دکمه.‬
     */
    private Actor productCard(final Product product, final boolean soldOut) {
        String rarity = rarityOf(product);

        Stack card = new Stack();

        // ‫هاله‌ی کارتِ ویژه پشتِ قاب (فقط epic/legendary).‬
        if ("legendary".equals(rarity) || "epic".equals(rarity)) {
            Image promoted = uiImage(STORE, "card_promoted_background");
            if (promoted != null) {
                promoted.setScaling(Scaling.stretch);
                promoted.setColor(1f, 1f, 1f, 0.9f);
                card.add(promoted);
            }
        }

        Image frame = uiImage(STORE, rarity + "_card");
        if (frame == null) frame = uiImage(STORE, "general_card");
        if (frame != null) {
            frame.setScaling(Scaling.stretch);
            card.add(frame);
        } else {
            Table plain = new Table();
            Drawable fallback = skinDrawable("image_ui_dialog_asset_inner_bkgd_10");
            if (fallback != null) plain.setBackground(fallback);
            card.add(plain);
        }

        Table body = new Table();
        body.top();

        // ‫نوارِ بالایی با اسمِ کالا.‬
        Stack banner = new Stack();
        Image bannerArt = uiImage(STORE, rarity + "_card_top_banner");
        if (bannerArt == null) bannerArt = uiImage(STORE, "regular_card_top_banner");
        if (bannerArt != null) {
            bannerArt.setScaling(Scaling.stretch);
            banner.add(bannerArt);
        }
        Table bannerText = new Table();
        Label name = new Label(capitalize(product.getType()), skin, "medium_outline");
        name.setFontScale(UiFonts.scale(0.32f));
        name.setAlignment(Align.center);
        bannerText.add(name).growX();
        banner.add(bannerText);
        body.add(banner).width(CARD_W - 40f).height(46f).padTop(10f).row();

        // ‫تصویرِ کالا روی زمینه‌ی گیاه و سایه.‬
        Stack art = new Stack();
        Image innerBg = uiImage(STORE, "inner_plant_bg");
        if (innerBg == null) innerBg = uiImage(STORE, "plant_card_" + rarity + "_bg");
        if (innerBg != null) {
            innerBg.setScaling(Scaling.stretch);
            art.add(innerBg);
        }
        Image shadow = uiImage(STORE, "plantshadow");
        if (shadow != null) {
            shadow.setScaling(Scaling.fit);
            shadow.setColor(1f, 1f, 1f, 0.5f);
            Table shadowHolder = new Table();
            shadowHolder.add(shadow).size(110f, 34f).expand().bottom().padBottom(8f);
            art.add(shadowHolder);
        }
        Image icon = productIcon(product);
        if (icon != null) {
            icon.setScaling(Scaling.fit);
            Table iconHolder = new Table();
            iconHolder.add(icon).size(104f, 104f).expand().center();
            art.add(iconHolder);
        }
        if ("legendary".equals(rarity) || "epic".equals(rarity)) {
            Image sparkle = uiImage(STORE, "card_sparkle_104x104");
            if (sparkle != null) {
                sparkle.setScaling(Scaling.fit);
                sparkle.setColor(1f, 1f, 1f, 0.85f);
                Table sparkleHolder = new Table();
                sparkleHolder.add(sparkle).size(66f, 66f).expand().top().right().pad(6f);
                art.add(sparkleHolder);
            }
        }
        body.add(art).width(CARD_W - 52f).height(128f).padTop(6f).row();

        // ‫خطِ جداکننده‌ی درونِ کارت.‬
        Image cardDivider = uiImage(STORE, "divider");
        if (cardDivider != null) {
            cardDivider.setScaling(Scaling.stretch);
            cardDivider.setColor(1f, 1f, 1f, 0.8f);
            body.add(cardDivider).width(CARD_W - 66f).height(8f).padTop(4f).row();
        }

        // ‫توضیحِ کالا روی نوارِ متن.‬
        Stack textRow = new Stack();
        Image textBg = uiImage(STORE, rarity + "_seed_packet_text_bg");
        if (textBg == null) textBg = uiImage(STORE, "general_seed_packet_text_bg");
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
        body.add(textRow).width(CARD_W - 52f).height(44f).padTop(6f).row();

        // ‫قیمت و دکمه‌ی خرید.‬
        SelectBox<String> plantSelect = null;
        if ("chosen seed".equals(product.getType())) {
            plantSelect = new SelectBox<String>(skin, "default");
            Player player = GeneralApp.getCurrentPlayer();
            com.badlogic.gdx.utils.Array<String> names = new com.badlogic.gdx.utils.Array<String>();
            if (player != null && player.getOpenedPlants() != null) {
                for (PlantType plantType : player.getOpenedPlants()) names.add(plantType.getPlantName());
            }
            if (names.isEmpty()) names.add("(no unlocked plants)");
            plantSelect.setItems(names);
            body.add(plantSelect).width(CARD_W - 70f).padTop(6f).row();
        }

        final SelectBox<String> finalSelect = plantSelect;
        Table buyRow = new Table();
        if (soldOut) {
            Label sold = new Label("SOLD OUT", skin, "medium_outline");
            sold.setFontScale(UiFonts.scale(0.34f));
            buyRow.add(sold);
            Image lock = uiImage(UiAssets.UNCOMPRESSED, "lock_medium");
            if (lock != null) {
                lock.setScaling(Scaling.fit);
                buyRow.add(lock).size(28f, 38f).padLeft(6f);
            }
        } else {
            Table price = new Table();
            if (product.getCoinCost() > 0) price.add(priceChip("coin", product.getCoinCost())).padRight(6f);
            if (product.getGemCost() > 0) price.add(priceChip("gem", product.getGemCost()));
            if (product.getCoinCost() <= 0 && product.getGemCost() <= 0) {
                Label free = new Label("FREE", skin, "medium_outline");
                free.setFontScale(UiFonts.scale(0.32f));
                price.add(free);
            }
            // ‫قیمت روی نوارِ وضعیت.‬
            Stack priceRow = new Stack();
            Image priceBg = uiImage(STORE, rarity + "_pulls_text_bg");
            if (priceBg == null) priceBg = uiImage(STORE, "pulls_status_bg");
            if (priceBg != null) {
                priceBg.setScaling(Scaling.stretch);
                priceRow.add(priceBg);
            }
            Table priceHolder = new Table();
            priceHolder.add(price).expand().center();
            priceRow.add(priceHolder);
            buyRow.add(priceRow).width(CARD_W - 76f).height(38f).row();

            Runnable buy = new Runnable() {
                @Override
                public void run() {
                    String target = finalSelect != null ? finalSelect.getSelected() : "";
                    showPurchaseConfirmation(product, target);
                }
            };
            Actor buyButton = UiButton.textButton(skin, STORE,
                    "brandconnectbutton_golden", "brandconnectbutton_golden_down",
                    "BUY", "medium_outline", 0.34f, "green", buy);
            if (buyButton == null) {
                TextButton fallback = new TextButton("BUY", skin, "green");
                fallback.getLabel().setFontScale(UiFonts.scale(0.34f));
                fallback.addListener(clickHandler(buy));
                buyButton = fallback;
            }
            buyRow.add(buyButton).size(140f, 52f).padTop(4f);
        }
        body.add(buyRow).expandY().bottom().padBottom(14f);

        card.add(body);

        // ‫برچسبِ تعدادِ کالا (مانندِ x5) روی گوشه‌ی کارت.‬
        if (product.getCountOfProducts() > 1) {
            Stack badge = new Stack();
            Image badgeArt = uiImage(STORE, "sku_banner_yellow");
            if (badgeArt == null) badgeArt = uiImage(STORE, "sku_banner_blue");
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

        // ‫برچسبِ تخفیف برای پیشنهادِ روزانه.‬
        if ("daily offer".equals(product.getType())) {
            Image mark = uiImage(STORE, "earmark_sale_static");
            if (mark == null) mark = uiImage(STORE, "earmark_basic_white");
            if (mark != null) {
                mark.setScaling(Scaling.fit);
                Table markHolder = new Table();
                markHolder.setTouchable(Touchable.disabled);
                markHolder.add(mark).size(96f, 60f).expand().top().left().pad(2f);
                card.add(markHolder);
            }
        }

        return card;
    }

    /** ‫حبابِ کوچکِ قیمت با آیکنِ ارز.‬ */
    private Table priceChip(String iconName, int amount) {
        Table chip = new Table();
        Image icon = uiImage(UiAssets.ALWAYS_LOADED_2, iconName);
        if (icon != null) {
            icon.setScaling(Scaling.fit);
            chip.add(icon).size(24f, 22f).padRight(4f);
        }
        Label label = new Label(String.valueOf(amount), skin, "medium_outline");
        label.setFontScale(UiFonts.scale(0.32f));
        chip.add(label);
        return chip;
    }

    /** ‫رریتیِ هر کالا که رنگِ قاب را تعیین می‌کند.‬ */
    private String rarityOf(Product product) {
        String type = product.getType();
        if ("daily offer".equals(type)) return "legendary";
        if ("chosen seed".equals(type)) return "epic";
        if ("random seed".equals(type) || "plant food".equals(type)) return "rare";
        return "general";
    }

    /** ‫آیکنِ کالا از اطلس‌های مختلف.‬ */
    private Image productIcon(Product product) {
        String type = product.getType();
        if ("pot".equals(type)) {
            TextureRegion potR = potRegion();
            if (potR != null) return new Image(potR);
            return firstImage(new String[] {"content_well", "sprout_icon"}, null);
        }
        if ("plant food".equals(type)) {
            return firstImage(new String[] {"plantfood_icon", "plantfood_powerup", "plantfood", "sprout_icon"}, null);
        }
        if ("random seed".equals(type)) {
            com.badlogic.gdx.graphics.g2d.TextureRegion pR = peanutRegion();
            if (pR != null) return new Image(pR);
            return firstImage(new String[] {"GP_Plant_card", "chooser_plant_card", "plant_card"}, STORE);
        }
        if ("chosen seed".equals(type)) {
            com.badlogic.gdx.graphics.g2d.TextureRegion pC = peanutRegion();
            if (pC != null) return new Image(pC);
            return firstImage(new String[] {"plant_card", "chooser_plant_card"}, UiAssets.UNCOMPRESSED);
        }
        if ("exchange".equals(type)) return firstImage(new String[] {"coin", "gem"}, UiAssets.ALWAYS_LOADED_2);
        if ("daily offer".equals(type)) return firstImage(new String[] {"epic_reward_pinata", "lod_pinata", "sunflower"}, null);
        return firstImage(new String[] {"sprout_icon"}, null);
    }

    /** ‫پایینِ صفحه: دکمه‌ی سکه‌ی مجانی و نوارِ دیباگ.‬ */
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

    // ------------------------------------------------------------- confirmation

    /** ‫لایه‌ی تاییدِ خرید.‬ */
    private void showPurchaseConfirmation(final Product product, final String targetPlant) {
        final Table overlay = new Table();
        overlay.setFillParent(true);
        overlay.setTouchable(Touchable.enabled);
        overlay.setBackground(solid(new Color(0f, 0f, 0f, 0.55f)));

        Table dialogBox = new Table();
        Drawable dialogBg = firstDrawable(new String[] {"card_promoted_background", "general_card"}, STORE);
        if (dialogBg == null) dialogBg = skinDrawable("image_ui_dialog_asset_inner_bkgd_10");
        if (dialogBg != null) dialogBox.setBackground(dialogBg);
        dialogBox.pad(30f);

        String itemName = capitalize(product.getType());
        if ("chosen seed".equals(product.getType()) && targetPlant != null && !targetPlant.isEmpty()
                && !targetPlant.contains("(no unlocked plants)")) {
            itemName = targetPlant + " Seeds";
        }

        String costText = "";
        if (product.getCoinCost() > 0) costText += product.getCoinCost() + " Coins";
        if (product.getGemCost() > 0) costText += (costText.isEmpty() ? "" : " and ") + product.getGemCost() + " Gems";
        if (costText.isEmpty()) costText = "Free";

        Label titleLabel = new Label("CONFIRM PURCHASE", skin, "medium_outline");
        titleLabel.setFontScale(UiFonts.scale(0.4f));
        titleLabel.setAlignment(Align.center);
        dialogBox.add(titleLabel).padBottom(18f).row();

        Label questionLabel = new Label("Buy " + itemName + "\nfor " + costText + "?", skin, "secondary");
        questionLabel.setAlignment(Align.center);
        dialogBox.add(questionLabel).padBottom(26f).row();

        Table buttonTable = new Table();
        Runnable confirm = new Runnable() {
            @Override
            public void run() {
                String resultMessage = controller.buyProduct(product.getId(), 1, targetPlant);
                String lower = resultMessage.toLowerCase();
                Uimanager.showToast(stage, resultMessage, lower.contains("error")
                        || lower.contains("not enough")
                        || lower.contains("required"));
                overlay.remove();
                rebuild();
            }
        };
        Actor yesButton = UiButton.textButton(skin, STORE,
                "brandconnectbutton_golden", "brandconnectbutton_golden_down",
                "YES", "medium_outline", 0.34f, "green", confirm);
        if (yesButton == null) {
            TextButton fallback = new TextButton("YES", skin, "green");
            fallback.addListener(clickHandler(confirm));
            yesButton = fallback;
        }
        Runnable cancel = new Runnable() {
            @Override
            public void run() {
                overlay.remove();
            }
        };
        Actor noButton = UiButton.textButton(skin, STORE,
                "brandconnectbutton_blue", "brandconnectbutton_blue_down",
                "NO", "medium_outline", 0.34f, "brown", cancel);
        if (noButton == null) {
            TextButton fallback = new TextButton("NO", skin, "brown");
            fallback.addListener(clickHandler(cancel));
            noButton = fallback;
        }

        buttonTable.add(yesButton).size(140f, 54f).pad(8f);
        buttonTable.add(noButton).size(140f, 54f).pad(8f);
        dialogBox.add(buttonTable);

        overlay.add(dialogBox).minWidth(460f).minHeight(250f);
        stage.addActor(overlay);
    }

    // -------------------------------------------------------------- asset utils

    /** ‫اولین تصویری که روی دیسک پیدا شود.‬ */
    private Image firstImage(String[] names, String atlasHint) {
        for (String name : names) {
            Image image = uiImage(atlasHint, name);
            if (image != null) return image;
        }
        return null;
    }

    private Drawable firstDrawable(String[] names, String atlasHint) {
        for (String name : names) {
            TextureRegion region = atlasHint == null ? UiAssets.region(name) : UiAssets.region(atlasHint, name);
            if (region != null) return new TextureRegionDrawable(region);
        }
        return null;
    }

    private Image uiImage(String atlasHint, String name) {
        TextureRegion region = atlasHint == null ? UiAssets.region(name) : UiAssets.region(atlasHint, name);
        return region == null ? null : new Image(region);
    }

    private Drawable skinDrawable(String name) {
        try {
            return skin.getDrawable(name);
        } catch (Exception ignored) {
            return null;
        }
    }

    /** ‫پرده‌ی تک‌رنگ برای تاریک‌کردنِ پشتِ دیالوگ.‬ */
    private Drawable solid(Color color) {
        com.badlogic.gdx.graphics.Pixmap pixmap =
                new com.badlogic.gdx.graphics.Pixmap(1, 1, com.badlogic.gdx.graphics.Pixmap.Format.RGBA8888);
        pixmap.setColor(color);
        pixmap.fill();
        com.badlogic.gdx.graphics.Texture texture = new com.badlogic.gdx.graphics.Texture(pixmap);
        pixmap.dispose();
        return new TextureRegionDrawable(new TextureRegion(texture));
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

    private ClickListener clickHandler(final Runnable action) {
        return new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                action.run();
            }
        };
    }

    // ------------------------------------------------------------------ screen

    @Override
    public void render(float delta) {
        Gdx.gl.glClearColor(0.05f, 0.07f, 0.12f, 1f);
        Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT);
        stage.act(Math.min(Gdx.graphics.getDeltaTime(), 1f / 30f));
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

    private static boolean peanutLoadTried = false;
    private static com.badlogic.gdx.graphics.Texture peanutTexture = null;

    private static com.badlogic.gdx.graphics.g2d.TextureRegion peanutRegion() {
        if (peanutTexture == null && !peanutLoadTried) {
            peanutLoadTried = true;
            String[] candidates = {
                "peanut.png", "assets/peanut.png", "assets/assets/peanut.png",
                "assets/Exports/peanut.png", "core/assets/peanut.png",
                "lwjgl3/assets/peanut.png", "../assets/peanut.png"
            };
            for (String p : candidates) {
                try {
                    com.badlogic.gdx.files.FileHandle h = com.badlogic.gdx.Gdx.files.internal(p);
                    if (!h.exists()) h = com.badlogic.gdx.Gdx.files.local(p);
                    if (h.exists()) {
                        peanutTexture = new com.badlogic.gdx.graphics.Texture(h);
                        peanutTexture.setFilter(com.badlogic.gdx.graphics.Texture.TextureFilter.Linear,
                                               com.badlogic.gdx.graphics.Texture.TextureFilter.Linear);
                        System.out.println("ShopMenu: peanut art loaded from " + h);
                        break;
                    }
                } catch (Exception ignored) {}
            }
        }
        return peanutTexture == null ? null : new com.badlogic.gdx.graphics.g2d.TextureRegion(peanutTexture);
    }

    }
