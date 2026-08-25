package com.workshop.views;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Screen;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.Pixmap;
import com.badlogic.gdx.graphics.Texture;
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
import com.badlogic.gdx.utils.viewport.ScreenViewport;
import com.workshop.controllers.menues.CollectionMenuController;
import com.workshop.models.GeneralApp;
import com.workshop.models.Player;
import com.workshop.models.gameModels.enums.PlantType;
import com.workshop.models.gameModels.enums.ZombieType;
import com.workshop.views.pam.CreatureAssets;
import com.workshop.views.pam.PamActor;
import com.workshop.views.pam.PamAssets;
import com.workshop.views.ui.CardFrameDrawable;
import com.workshop.views.ui.ProgressStrip;
import com.workshop.views.ui.UiAssets;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import com.workshop.views.ui.UiFonts;

/**
 * ‫منوی کلکسیون (آلماناک) - بازسازیِ دقیقِ دو تصویر مرجع:‬
 * ‫۱) تب گیاهان: گریدِ ۱۰ستونی از کارت‌های کرم‌رنگ (plant_card) با آیکن خانواده گوشه‌ی بالا-چپ،‬
 * ‫   برچسب LVL n بالا-راست، انیمیشن PAM وسط، و نوار پیشرفتِ بذر (سکه + ۵۸/۲۰۰) پایین؛‬
 * ‫   کارت‌های قفل با قفلِ فلزی (lock_medium) رویشان.‬
 * ‫۲) تب زامبی‌ها: ردیف‌های کارتِ سرمه‌ای (zombie_card)؛ دیده‌شده‌ها تصویر دارند و بقیه خالی‌اند.‬
 * <p>
 * ‫همه‌ی اسپرایت‌ها از همان پوشه‌ی Exports خودت خوانده می‌شوند (از طریق UiAssets)؛ اگر پوشه‬
 * ‫لود نشود ویو می‌شکند نه، فقط به رنگ‌های ساده‌ی معادل برمی‌گردد.‬
 */
public class CollectionMenuView implements Screen {

    private enum Tab {PLANTS, ZOMBIES, UPGRADES}

    private enum Filter {
        ALL("Show All Plants"), OWNED("Owned Only"), LOCKED("Locked Only");
        final String label;

        Filter(String label) {
            this.label = label;
        }
    }

    private enum Sort {
        DEFAULT("Default"), NAME("Name"), LEVEL("Level"), SUN("Sun Cost");
        final String label;

        Sort(String label) {
            this.label = label;
        }
    }

    // ‫اندازه‌ها طوری انتخاب شدند که در عرضِ پنل ۱۰ کارت (گیاه) و ۹ کارت (زامبی) جا شود، مثل تصویر.‬
    private static final int PLANT_COLUMNS = 10;
    private static final int ZOMBIE_COLUMNS = 9;
    private static final float PLANT_CARD_W = 92f;
    private static final float PLANT_CARD_H = 106f;
    private static final float ZOMBIE_CARD_W = 100f;
    private static final float ZOMBIE_CARD_H = 96f;

    /** ‫تعداد بذری که برای رفتن از هر سطح به سطح بعد لازم است (معادل نوار ۵۸/۲۰۰ در تصویر).‬ */
    private static final int[] SEEDS_FOR_LEVEL = {50, 200, 500, 0};

    private final Stage stage;
    private final Skin skin;
    private final CollectionMenuController controller = new CollectionMenuController();
    private final List<Texture> ownedTextures = new ArrayList<>();

    private Tab activeTab = Tab.PLANTS;
    private Filter filter = Filter.ALL;
    private Sort sort = Sort.DEFAULT;
    private boolean ascending = true;

    private Table gridTable;
    private Label countLabel;
    private Label filterLabel;
    private Label sortLabel;
    private Label coinLabel;
    private Label gemLabel;
    private Label sproutLabel;

    public CollectionMenuView() {
        this.skin = Uimanager.getSkin();
        this.stage = new Stage(new ScreenViewport());
    }

    @Override
    public void show() {
        Gdx.input.setInputProcessor(stage);
        rebuild();
    }

    // ------------------------------------------------------------------ layout

    private void rebuild() {
        stage.clear();

        Table root = new Table();
        root.setFillParent(true);
        root.setBackground(solid(0.05f, 0.06f, 0.07f, 1f));
        stage.addActor(root);

        Table window = new Table();
        window.setBackground(orElse(
                UiAssets.ninePatch(UiAssets.ALWAYS_LOADED, "content_well", 34, 34, 34, 34),
                solid(0.30f, 0.17f, 0.08f, 1f)));
        root.add(window).grow().pad(8f);

        window.add(buildTopBar()).growX().height(64f).padTop(3f).padLeft(3f).padRight(3f).row();
        window.add(buildBody()).grow().padLeft(6f).padRight(6f).row();
        window.add(buildBottomBar()).growX().height(46f).pad(4f).row();

        refreshGrid();
    }

    /** ‫نوار بالا: سه تبِ آیکونی چپ، شمارنده‌های سکه/الماس/جوانه راست، و ضربدرِ قرمز انتها.‬ */
    private Table buildTopBar() {
        Table bar = new Table();
        bar.setBackground(solid(0.04f, 0.05f, 0.07f, 0.92f));
        bar.left();

        bar.add(tabButton(Tab.PLANTS, "plants")).size(74f, 58f).padLeft(6f);
        bar.add(tabButton(Tab.ZOMBIES, "zombies")).size(74f, 58f).padLeft(2f);
        bar.add(tabButton(Tab.UPGRADES, "upgrades")).size(74f, 58f).padLeft(2f);

        Player player = GeneralApp.getCurrentPlayer();
        sproutLabel = new Label(String.valueOf(player == null ? 0 : player.getPots()), skin, "secondary");
        gemLabel = new Label(formatAmount(player == null ? 0 : player.getDiamonds()), skin, "secondary");
        coinLabel = new Label(formatAmount(player == null ? 0 : player.getCoins()), skin, "secondary");

        bar.add().expandX();
        bar.add(counter(UiAssets.ALWAYS_LOADED, "sprout_icon", sproutLabel)).height(38f).padRight(8f);
        bar.add(counter(UiAssets.ALWAYS_LOADED_2, "gem", gemLabel)).height(38f).padRight(8f);
        bar.add(counter(UiAssets.ALWAYS_LOADED_2, "coin", coinLabel)).height(38f).padRight(10f);

        Actor close = imageAction(UiAssets.ALMANAC, "close_tab", () -> {
            controller.exit();
            Uimanager.setScreen(new MainMenuView());
        });
        if (close == null) {
            TextButton fallback = new TextButton("X", skin, "brown");
            fallback.addListener(clickHandler(() -> {
                controller.exit();
                Uimanager.setScreen(new MainMenuView());
            }));
            close = fallback;
        }
        bar.add(close).size(46f, 42f).padRight(8f);
        return bar;
    }

    /** ‫بدنه‌ی چوبی با گریدِ اسکرول‌شونده.‬ */
    private Table buildBody() {
        Table body = new Table();
        body.setBackground(orElse(
                UiAssets.tiled(UiAssets.UNCOMPRESSED, "dialogtexture"),
                solid(0.42f, 0.26f, 0.13f, 1f)));

        gridTable = new Table();
        gridTable.top().left();
        gridTable.defaults().pad(3f);

        ScrollPane scrollPane = new ScrollPane(gridTable);
        scrollPane.setFadeScrollBars(false);
        scrollPane.setScrollingDisabled(true, false);
        scrollPane.setOverscroll(false, false);

        Drawable knob = UiAssets.ninePatch(UiAssets.ALMANAC, "scrollbar", 6, 6, 10, 10);
        Drawable track = UiAssets.ninePatch(UiAssets.ALMANAC, "scrollbar_bkgd", 5, 5, 8, 8);
        if (knob != null && track != null) {
            ScrollPane.ScrollPaneStyle style = new ScrollPane.ScrollPaneStyle();
            style.vScrollKnob = knob;
            style.vScroll = track;
            scrollPane.setStyle(style);
        }

        body.add(scrollPane).grow().pad(8f);
        return body;
    }

    /** ‫نوار پایینیِ کرم‌رنگ: دکمه‌ی فیلتر، دکمه‌ی مرتب‌سازی و شمارشِ راست.‬ */
    private Table buildBottomBar() {
        Table bar = new Table();
        bar.setBackground(orElse(
                UiAssets.ninePatch(UiAssets.ALMANAC_STATICONS, "almanac_stat_background", 26, 26, 26, 26),
                solid(0.94f, 0.90f, 0.76f, 1f)));
        bar.left().pad(4f);

        filterLabel = new Label(filter.label, skin, "secondary");
        filterLabel.setColor(Color.BLACK);
        Actor filterButton = imageAction(UiAssets.ALMANAC, "filter_button_up", this::cycleFilter);
        if (filterButton != null) bar.add(filterButton).size(34f).padLeft(6f);
        bar.add(filterLabel).padLeft(6f);
        filterLabel.addListener(clickHandler(this::cycleFilter));

        sortLabel = new Label(sort.label, skin, "secondary");
        sortLabel.setColor(Color.BLACK);
        sortLabel.addListener(clickHandler(this::cycleSort));
        Actor sortButton = imageAction(UiAssets.ALMANAC, "sort_button_up", this::cycleSort);
        if (sortButton != null) bar.add(sortButton).size(34f).padLeft(24f);
        bar.add(sortLabel).padLeft(6f);

        Actor direction = imageAction(UiAssets.ALMANAC,
                ascending ? "sort_ascending_up" : "sort_descending_up", () -> {
                    ascending = !ascending;
                    rebuild();
                });
        if (direction != null) bar.add(direction).size(28f).padLeft(8f);

        countLabel = new Label("", skin, "secondary");
        countLabel.setColor(Color.BLACK);
        countLabel.setAlignment(Align.right);
        bar.add(countLabel).expandX().right().padRight(14f);

        return bar;
    }

    private void cycleFilter() {
        Filter[] values = Filter.values();
        filter = values[(filter.ordinal() + 1) % values.length];
        rebuild();
    }

    private void cycleSort() {
        Sort[] values = Sort.values();
        sort = values[(sort.ordinal() + 1) % values.length];
        rebuild();
    }

    /** ‫تبِ آیکونی: زمینه‌ی _active وقتی انتخاب است و _down وقتی نیست، دقیقا مانند آلماناکِ بازی.‬ */
    private Table tabButton(Tab tab, String iconName) {
        boolean selected = activeTab == tab;
        Table button = new Table();
        Drawable background = UiAssets.drawable(UiAssets.ALMANAC, iconName + (selected ? "_active" : "_down"));
        if (background != null) {
            button.setBackground(background);
        } else {
            button.setBackground(solid(selected ? 0.45f : 0.25f, selected ? 0.65f : 0.3f, 0.2f, 1f));
        }

        Image icon = UiAssets.image(UiAssets.COMMON_TABS, iconName);
        if (icon != null) {
            button.add(icon).size(42f).padTop(selected ? 2f : 0f);
        } else {
            Label fallback = new Label(iconName.substring(0, 1).toUpperCase(), skin, "medium");
            button.add(fallback);
        }

        button.addListener(clickHandler(() -> {
            activeTab = tab;
            rebuild();
        }));
        return button;
    }

    /** ‫شمارنده‌ی بالای صفحه: پیلِ مشکی (counter_bg) + آیکون + عدد.‬ */
    private Table counter(String atlasHint, String iconName, Label valueLabel) {
        Table counter = new Table();
        counter.setBackground(orElse(
                UiAssets.ninePatch(UiAssets.ALWAYS_LOADED_2, "counter_bg", 18, 18, 14, 14),
                solid(0f, 0f, 0f, 0.6f)));
        Image icon = UiAssets.image(atlasHint, iconName);
        if (icon != null) counter.add(icon).size(26f).padLeft(6f);
        valueLabel.setFontScale(UiFonts.scale(0.85f));
        counter.add(valueLabel).padLeft(6f).padRight(10f);
        return counter;
    }

    // -------------------------------------------------------------------- grid

    private void refreshGrid() {
        gridTable.clearChildren();
        Player player = GeneralApp.getCurrentPlayer();

        if (activeTab == Tab.ZOMBIES) {
            List<ZombieType> allZombies = controller.getAllGameZombies();
            List<ZombieType> seen = controller.getSeenZombies();
            countLabel.setText("Zombies Seen: " + seen.size() + " of " + allZombies.size());

            int count = 0;
            for (ZombieType zombie : allZombies) {
                boolean isSeen = seen.contains(zombie);
                if (filter == Filter.OWNED && !isSeen) continue;
                if (filter == Filter.LOCKED && isSeen) continue;
                gridTable.add(buildZombieCard(zombie, isSeen)).size(ZOMBIE_CARD_W, ZOMBIE_CARD_H);
                if (++count % ZOMBIE_COLUMNS == 0) gridTable.row();
            }
            return;
        }

        List<PlantType> allPlants = controller.getAllGamePlants();
        List<PlantType> owned = controller.getOwnedPlants();
        countLabel.setText("Plants Collected: " + owned.size() + " of " + allPlants.size());

        List<PlantType> plants = new ArrayList<>(allPlants);
        if (filter == Filter.OWNED) plants.removeIf(plant -> !owned.contains(plant));
        if (filter == Filter.LOCKED) plants.removeIf(owned::contains);
        sortPlants(plants, player, owned);

        int count = 0;
        for (PlantType plant : plants) {
            boolean isOwned = owned.contains(plant);
            int level = (player != null && isOwned) ? Math.max(1, player.getPlantLevel(plant)) : 0;
            gridTable.add(buildPlantCard(plant, isOwned, level)).size(PLANT_CARD_W, PLANT_CARD_H);
            if (++count % PLANT_COLUMNS == 0) gridTable.row();
        }
    }

    private void sortPlants(List<PlantType> plants, Player player, List<PlantType> owned) {
        Comparator<PlantType> comparator;
        switch (sort) {
            case NAME:
                comparator = Comparator.comparing(PlantType::getPlantName);
                break;
            case LEVEL:
                comparator = Comparator.comparingInt(plant ->
                        (player != null && owned.contains(plant)) ? player.getPlantLevel(plant) : 0);
                break;
            case SUN:
                comparator = Comparator.comparingInt(PlantType::getSunCost);
                break;
            default:
                if (!ascending) {
                    java.util.Collections.reverse(plants);
                }
                return;
        }
        plants.sort(ascending ? comparator : comparator.reversed());
    }

    /**
     * ‫کارتِ گیاه دقیقا مطابق تصویر مرجع: قاب plant_card، آیکون خانواده، LVL n، انیمیشن گیاه،‬
     * ‫و در پایین نوارِ پیشرفتِ بذر با سکه و متن "تعداد/لازم".‬
     */
    private Actor buildPlantCard(PlantType plant, boolean owned, int level) {
        Table card = new Table();
        card.setBackground(orElse(owned ? CardFrameDrawable.plant() : CardFrameDrawable.locked(),
                solid(0.15f, 0.23f, 0.36f, 1f)));
        card.pad(4f, 5f, 4f, 5f);

        Table header = new Table();
        Image family = UiAssets.image(UiAssets.ALMANAC_STATICONS, "almanac_stat_icon_family");
        if (family != null) {
            header.add(family).size(16f).left();
        } else {
            header.add().size(16f).left();
        }
        Label levelLabel = new Label(owned ? "LVL " + level : "", skin, "medium_outline");
        levelLabel.setFontScale(UiFonts.scale(0.45f));
        levelLabel.setColor(1f, 0.87f, 0.38f, 1f);
        header.add(levelLabel).expandX().right();
        if (owned && level >= 4) {
            Image star = UiAssets.image(UiAssets.ALWAYS_LOADED_2, "star-icon");
            if (star != null) header.add(star).size(14f).padLeft(2f);
        }
        card.add(header).growX().row();

        card.add(creatureActor(plant, owned)).grow().center().row();

        if (owned) {
            card.add(seedProgress(plant, level)).growX().height(15f);
        } else {
            card.add().height(15f);
        }

        Stack stack = new Stack();
        stack.add(card);
        if (!owned) {
            Table overlay = new Table();
            Image lock = UiAssets.image(UiAssets.UNCOMPRESSED, "lock_medium");
            if (lock == null) lock = UiAssets.image(UiAssets.ALWAYS_LOADED_2, "lock_small");
            if (lock != null) {
                overlay.add(lock).size(38f, 51f);
            } else {
                Label locked = new Label("LOCKED", skin, "secondary");
                locked.setFontScale(UiFonts.scale(0.6f));
                locked.setColor(Color.SCARLET);
                overlay.add(locked);
            }
            stack.add(overlay);
        }
        stack.addListener(clickHandler(() -> showPlantDetails(plant, owned, level)));
        return stack;
    }

    /** ‫نوار بذر زیر هر کارت: زمینه + پرشدگی سبز + سکه و عدد روی آن.‬ */
    private Actor seedProgress(PlantType plant, int level) {
        Player player = GeneralApp.getCurrentPlayer();
        int seeds = player == null ? 0 : player.countSeedPackets(plant);
        int needed = SEEDS_FOR_LEVEL[Math.max(0, Math.min(SEEDS_FOR_LEVEL.length - 1, level - 1))];

        boolean maxed = needed <= 0;
        float value = maxed ? 1f : Math.min(1f, seeds / (float) needed);

        ProgressStrip strip = new ProgressStrip(
                orElse(UiAssets.ninePatch(UiAssets.ALMANAC, "plant_fuelbar", 5, 5, 4, 4),
                        solid(0.12f, 0.16f, 0.24f, 1f)),
                orElse(UiAssets.ninePatch(UiAssets.ALMANAC, "fuelbar_fill", 5, 5, 4, 4),
                        solid(1f, 0.82f, 0.24f, 1f)),
                value);
        strip.setPadding(2f, 2f);
        strip.setTouchable(Touchable.disabled);

        Table front = new Table();
        Image coin = UiAssets.image(UiAssets.ALWAYS_LOADED_2, "coin_icon_small");
        if (coin == null) coin = UiAssets.image(UiAssets.ALWAYS_LOADED_2, "coin");
        if (coin != null) front.add(coin).size(13f).padLeft(2f);

        Label text = new Label(maxed ? "MAX" : seeds + "/" + needed, skin, "secondary");
        text.setFontScale(UiFonts.scale(0.5f));
        text.setColor(1f, 1f, 1f, 1f);
        text.setAlignment(Align.center);
        front.add(text).expandX().center().padRight(4f);
        front.setTouchable(Touchable.disabled);

        Stack stack = new Stack();
        stack.add(strip);
        stack.add(front);
        return stack;
    }

    /** ‫کارتِ زامبی: دیده‌شده‌ها تصویر دارند، بقیه دقیقا مانند تصویر مرجع کاملا خالی‌اند.‬ */
    private Actor buildZombieCard(ZombieType zombie, boolean seen) {
        Table card = new Table();
        card.setBackground(orElse(seen ? CardFrameDrawable.zombie() : CardFrameDrawable.locked(),
                solid(0.36f, 0.42f, 0.51f, 1f)));
        card.pad(4f);

        if (seen) {
            CreatureAssets.PamRef ref = CreatureAssets.forZombie(zombie);
            if (PamAssets.isEnabled() && ref != null) {
                card.add(new PamActor(ref.path, ref.clip)).grow().row();
            } else {
                Label nameLabel = new Label(zombie.getZombieName(), skin, "secondary");
                nameLabel.setWrap(true);
                nameLabel.setFontScale(UiFonts.scale(0.6f));
                nameLabel.setAlignment(Align.center);
                nameLabel.setColor(0.92f, 0.94f, 0.98f, 1f);
                card.add(nameLabel).grow().row();
            }
        } else {
            card.add().grow().row();
        }

        card.addListener(clickHandler(() -> showZombieDetails(zombie, seen)));
        return card;
    }

    private Actor creatureActor(PlantType plant, boolean owned) {
        CreatureAssets.PamRef ref = CreatureAssets.forPlant(plant);
        if (owned && PamAssets.isEnabled() && ref != null) {
            return new PamActor(ref.path, ref.clip);
        }
        Label nameLabel = new Label(plant.getPlantName(), skin, "secondary");
        nameLabel.setWrap(true);
        nameLabel.setFontScale(UiFonts.scale(0.55f));
        nameLabel.setAlignment(Align.center);
        nameLabel.setColor(0.92f, 0.94f, 0.98f, 1f);
        return nameLabel;
    }

    // ------------------------------------------------------- ‫پاپ‌آپ جزئیات‬

    private void showPlantDetails(PlantType plant, boolean owned, int level) {
        List<PlantType> allPlants = controller.getAllGamePlants();
        int index = allPlants.indexOf(plant);

        Uimanager.showOverlay(stage, plant.getPlantName(), 440, (content, close) -> {
            CreatureAssets.PamRef ref = CreatureAssets.forPlant(plant);
            if (PamAssets.isEnabled() && ref != null && owned) {
                content.add(new PamActor(ref.path, ref.clip)).size(150, 150).padBottom(8).colspan(2).row();
            }

            if (owned) {
                content.add(new Label("Level " + level + " / 4", skin, "medium")).colspan(2).padBottom(14).row();
            } else {
                Label notUnlocked = new Label("Not unlocked yet", skin, "default");
                notUnlocked.setColor(Color.SCARLET);
                content.add(notUnlocked).colspan(2).padBottom(14).row();
            }

            Table statsGrid = new Table();
            addStatCell(statsGrid, "SUN COST", String.valueOf(plant.getSunCost()));
            addStatCell(statsGrid, "RECHARGE", plant.getRechargeSeconds() + "s");
            statsGrid.row();
            addStatCell(statsGrid, "TOUGHNESS", String.valueOf(plant.getFirstHp()));
            addStatCell(statsGrid, "FAMILY", plant.getFamily().name());
            statsGrid.row();
            content.add(statsGrid).colspan(2).padBottom(14).row();

            if (owned && level < 4) {
                TextButton upgradeBtn = new TextButton("Upgrade", skin, "green");
                upgradeBtn.addListener(clickHandler(() -> {
                    String result = controller.upgradePlant(plant.getPlantName());
                    close.run();
                    Uimanager.showToast(stage, result, result.toLowerCase().contains("error"));
                    rebuild();
                }));
                content.add(upgradeBtn).colspan(2).padTop(4).width(200).height(45).row();
            } else if (!owned) {
                TextButton buyBtn = new TextButton("Purchase (2000 coins)", skin, "green");
                buyBtn.addListener(clickHandler(() -> {
                    String result = controller.purchasePlant(plant.getPlantName());
                    close.run();
                    Uimanager.showToast(stage, result, result.toLowerCase().contains("error"));
                    rebuild();
                }));
                content.add(buyBtn).colspan(2).padTop(4).width(260).height(45).row();
            }

            if (!allPlants.isEmpty()) {
                Table navRow = new Table();
                ImageButton prevBtn = new ImageButton(skin, "previous");
                ImageButton nextBtn = new ImageButton(skin, "next");
                prevBtn.addListener(clickHandler(() -> {
                    close.run();
                    int prevIndex = (index - 1 + allPlants.size()) % allPlants.size();
                    PlantType prevPlant = allPlants.get(prevIndex);
                    boolean prevOwned = controller.getOwnedPlants().contains(prevPlant);
                    Player p = GeneralApp.getCurrentPlayer();
                    int prevLevel = (p != null && prevOwned) ? Math.max(1, p.getPlantLevel(prevPlant)) : 0;
                    showPlantDetails(prevPlant, prevOwned, prevLevel);
                }));
                nextBtn.addListener(clickHandler(() -> {
                    close.run();
                    int nextIndex = (index + 1) % allPlants.size();
                    PlantType nextPlant = allPlants.get(nextIndex);
                    boolean nextOwned = controller.getOwnedPlants().contains(nextPlant);
                    Player p = GeneralApp.getCurrentPlayer();
                    int nextLevel = (p != null && nextOwned) ? Math.max(1, p.getPlantLevel(nextPlant)) : 0;
                    showPlantDetails(nextPlant, nextOwned, nextLevel);
                }));
                navRow.add(prevBtn).size(40).expandX().left();
                navRow.add(nextBtn).size(40).right();
                content.add(navRow).colspan(2).fillX().padTop(10).row();
            }
        });
    }

    private void showZombieDetails(ZombieType zombie, boolean seen) {
        List<ZombieType> allZombies = controller.getAllGameZombies();
        int index = allZombies.indexOf(zombie);

        if (!seen) {
            Uimanager.showOverlay(stage, "???", 380, (content, close) ->
                    content.add(new Label("You haven't encountered this zombie yet.", skin, "default"))
                            .width(320).padTop(8).row());
            return;
        }

        Uimanager.showOverlay(stage, zombie.getZombieName(), 440, (content, close) -> {
            CreatureAssets.PamRef ref = CreatureAssets.forZombie(zombie);
            if (PamAssets.isEnabled() && ref != null) {
                content.add(new PamActor(ref.path, ref.clip)).size(150, 150).padBottom(10).colspan(2).row();
            }

            Table statsGrid = new Table();
            addStatCell(statsGrid, "TOUGHNESS", String.valueOf(zombie.getFirstHp()));
            addStatCell(statsGrid, "EAT DPS", String.valueOf(zombie.getEatDps()));
            statsGrid.row();
            addStatCell(statsGrid, "WAVE COST", String.valueOf(zombie.getWaveCost()));
            statsGrid.row();
            content.add(statsGrid).colspan(2).padBottom(14).row();

            if (!allZombies.isEmpty()) {
                Table navRow = new Table();
                ImageButton prevBtn = new ImageButton(skin, "previous");
                ImageButton nextBtn = new ImageButton(skin, "next");
                prevBtn.addListener(clickHandler(() -> {
                    close.run();
                    int prevIndex = (index - 1 + allZombies.size()) % allZombies.size();
                    ZombieType prevZombie = allZombies.get(prevIndex);
                    showZombieDetails(prevZombie, controller.getSeenZombies().contains(prevZombie));
                }));
                nextBtn.addListener(clickHandler(() -> {
                    close.run();
                    int nextIndex = (index + 1) % allZombies.size();
                    ZombieType nextZombie = allZombies.get(nextIndex);
                    showZombieDetails(nextZombie, controller.getSeenZombies().contains(nextZombie));
                }));
                navRow.add(prevBtn).size(40).expandX().left();
                navRow.add(nextBtn).size(40).right();
                content.add(navRow).colspan(2).fillX().padTop(6).row();
            }
        });
    }

    /** ‫یک خانه‌ی آمار تو شبکه‌ی دوستونه (اسم کوچیک بالا + مقدار درشت‌تر پایین).‬ */
    private void addStatCell(Table grid, String label, String value) {
        Table cell = new Table();
        Label labelWidget = new Label(label, skin, "secondary");
        labelWidget.setFontScale(UiFonts.scale(0.8f));
        Label valueWidget = new Label(value, skin, "medium");
        cell.add(labelWidget).row();
        cell.add(valueWidget).row();
        grid.add(cell).width(190).pad(6);
    }

    // ----------------------------------------------------------------- helpers

    /** ‫تصویرِ کلیک‌پذیر (دکمه‌های UI بازی اسپرایتِ تکی دارند، پس ImageButton لازم نیست).‬ */
    private Actor imageAction(String atlasHint, String name, Runnable action) {
        Image image = UiAssets.image(atlasHint, name);
        if (image == null) return null;
        image.addListener(clickHandler(action));
        return image;
    }

    private Drawable orElse(Drawable preferred, Drawable fallback) {
        return preferred != null ? preferred : fallback;
    }

    /** ‫رنگ ساده به‌عنوان Drawable جایگزین (وقتی پوشه‌ی Exports در دسترس نیست).‬ */
    private Drawable solid(float r, float g, float b, float a) {
        Pixmap pixmap = new Pixmap(1, 1, Pixmap.Format.RGBA8888);
        pixmap.setColor(r, g, b, a);
        pixmap.fill();
        Texture texture = new Texture(pixmap);
        pixmap.dispose();
        ownedTextures.add(texture);
        return new TextureRegionDrawable(new TextureRegion(texture));
    }

    private String formatAmount(int amount) {
        return String.format("%,d", amount);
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
        PamAssets.update();
        Gdx.gl.glClearColor(0.05f, 0.05f, 0.07f, 1);
        Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT);
        stage.act(Math.min(Gdx.graphics.getDeltaTime(), 1 / 30f));
        stage.draw();
    }

    @Override
    public void resize(int width, int height) {
        stage.getViewport().update(width, height, true);
    }

    @Override
    public void pause() {
    }

    @Override
    public void resume() {
    }

    @Override
    public void hide() {
    }

    @Override
    public void dispose() {
        stage.dispose();
        for (Texture texture : ownedTextures) {
            texture.dispose();
        }
        ownedTextures.clear();
    }
}
