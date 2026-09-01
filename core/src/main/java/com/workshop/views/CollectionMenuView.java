package com.workshop.views;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Screen;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.scenes.scene2d.Actor;
import com.badlogic.gdx.scenes.scene2d.InputEvent;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.scenes.scene2d.ui.*;
import com.badlogic.gdx.scenes.scene2d.utils.ClickListener;
import com.badlogic.gdx.scenes.scene2d.utils.Drawable;
import com.badlogic.gdx.utils.Align;
import com.badlogic.gdx.utils.viewport.ScreenViewport;
import com.workshop.controllers.menues.CollectionMenuController;
import com.workshop.models.GeneralApp;
import com.workshop.models.Player;
import com.workshop.models.gameModels.enums.PlantType;
import com.workshop.models.gameModels.enums.ZombieType;
import com.workshop.views.pam.PamAssets;
import com.workshop.views.ui.UiAssets;
import com.workshop.views.ui.UiFonts;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/**
 * ‫منوی کلکسیون (آلماناک) - بازسازیِ دقیقِ دو تصویر مرجع:‬
 * ‫۱) تب گیاهان: گریدِ ۱۰ستونی از کارت‌های کرم‌رنگ (plant_card) با آیکن خانواده گوشه‌ی بالا-چپ،‬
 * ‫   برچسب LVL n بالا-راست، انیمیشن PAM وسط، و نوارِ پیشرفتِ بذر (سکه + ۵۸/۲۰۰) پایین؛‬
 * ‫   کارت‌های قفل با قفلِ فلزی (lock_medium) رویشان.‬
 * ‫۲) تب زامبی‌ها: ردیف‌های کارتِ سرمه‌ای (zombie_card)؛ دیده‌شده‌ها تصویر دارند و بقیه خالی‌اند.‬
 * <p>
 * ‫همه‌ی اسپرایت‌ها از همان پوشه‌ی Exports خودت خوانده می‌شوند (از طریق UiAssets)؛ اگر پوشه‬
 * ‫لود نشود ویو می‌شکند نه، فقط به رنگ‌های ساده‌ی معادل برمی‌گردد.‬
 * <p>
 * ‫کارت‌ها در CollectionCardFactory و پاپ‌آپِ جزئیات در CollectionDetailsPopup ساخته می‌شوند.‬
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

    private final Stage stage;
    private final Skin skin;
    private final CollectionMenuController controller = new CollectionMenuController();
    private final List<Texture> ownedTextures = new ArrayList<>();
    private final CollectionDetailsPopup detailsPopup;
    private final CollectionCardFactory cards;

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
        this.detailsPopup = new CollectionDetailsPopup(stage, skin, controller, this::rebuild);
        this.cards = new CollectionCardFactory(skin, ownedTextures, detailsPopup);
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

        bar.add(buildCloseButton()).size(46f, 42f).padRight(8f);
        return bar;
    }

    private Actor buildCloseButton() {
        Actor close = imageAction(UiAssets.ALMANAC, "close_tab", this::exitToMainMenu);
        if (close != null) return close;
        TextButton fallback = new TextButton("X", skin, "brown");
        fallback.addListener(clickHandler(this::exitToMainMenu));
        return fallback;
    }

    private void exitToMainMenu() {
        controller.exit();
        Uimanager.setScreen(new MainMenuView());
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
        applyScrollStyle(scrollPane);

        body.add(scrollPane).grow().pad(8f);
        return body;
    }

    private void applyScrollStyle(ScrollPane scrollPane) {
        Drawable knob = UiAssets.ninePatch(UiAssets.ALMANAC, "scrollbar", 6, 6, 10, 10);
        Drawable track = UiAssets.ninePatch(UiAssets.ALMANAC, "scrollbar_bkgd", 5, 5, 8, 8);
        if (knob == null || track == null) return;
        ScrollPane.ScrollPaneStyle style = new ScrollPane.ScrollPaneStyle();
        style.vScrollKnob = knob;
        style.vScroll = track;
        scrollPane.setStyle(style);
    }

    /** ‫نوار پایینیِ کرم‌رنگ: دکمه‌ی فیلتر، دکمه‌ی مرتب‌سازی و شمارشِ راست.‬ */
    private Table buildBottomBar() {
        Table bar = new Table();
        bar.setBackground(orElse(
                UiAssets.ninePatch(UiAssets.ALMANAC_STATICONS, "almanac_stat_background", 26, 26, 26, 26),
                solid(0.94f, 0.90f, 0.76f, 1f)));
        bar.left().pad(4f);

        addFilterControls(bar);
        addSortControls(bar);

        countLabel = new Label("", skin, "secondary");
        countLabel.setColor(Color.BLACK);
        countLabel.setAlignment(Align.right);
        bar.add(countLabel).expandX().right().padRight(14f);

        return bar;
    }

    private void addFilterControls(Table bar) {
        filterLabel = new Label(filter.label, skin, "secondary");
        filterLabel.setColor(Color.BLACK);
        Actor filterButton = imageAction(UiAssets.ALMANAC, "filter_button_up", this::cycleFilter);
        if (filterButton != null) bar.add(filterButton).size(34f).padLeft(6f);
        bar.add(filterLabel).padLeft(6f);
        filterLabel.addListener(clickHandler(this::cycleFilter));
    }

    private void addSortControls(Table bar) {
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
    private Table tabButton(final Tab tab, String iconName) {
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
        if (activeTab == Tab.ZOMBIES) {
            refreshZombieGrid();
            return;
        }
        refreshPlantGrid();
    }

    private void refreshZombieGrid() {
        List<ZombieType> allZombies = controller.getAllGameZombies();
        List<ZombieType> seen = controller.getSeenZombies();
        countLabel.setText("Zombies Seen: " + seen.size() + " of " + allZombies.size());

        int count = 0;
        for (ZombieType zombie : allZombies) {
            boolean isSeen = seen.contains(zombie);
            if (filter == Filter.OWNED && !isSeen) continue;
            if (filter == Filter.LOCKED && isSeen) continue;
            gridTable.add(cards.buildZombieCard(zombie, isSeen)).size(ZOMBIE_CARD_W, ZOMBIE_CARD_H);
            if (++count % ZOMBIE_COLUMNS == 0) gridTable.row();
        }
    }

    private void refreshPlantGrid() {
        Player player = GeneralApp.getCurrentPlayer();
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
            gridTable.add(cards.buildPlantCard(plant, isOwned, level)).size(PLANT_CARD_W, PLANT_CARD_H);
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

    // ----------------------------------------------------------------- helpers

    /** ‫تصویرِ کلیک‌پذیر (دکمه‌های UI بازی اسپرایتِ تکی دارند، پس ImageButton لازم نیست).‬ */
    private Actor imageAction(String atlasHint, String name, Runnable action) {
        Image image = UiAssets.image(atlasHint, name);
        if (image == null) return null;
        image.addListener(clickHandler(action));
        return image;
    }

    private Drawable orElse(Drawable preferred, Drawable fallback) {
        return CollectionUiKit.orElse(preferred, fallback);
    }

    /** ‫رنگ ساده به‌عنوان Drawable جایگزین (وقتی پوشه‌ی Exports در دسترس نیست).‬ */
    private Drawable solid(float r, float g, float b, float a) {
        return CollectionUiKit.solid(ownedTextures, r, g, b, a);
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
