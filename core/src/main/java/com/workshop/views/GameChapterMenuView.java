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
import com.workshop.controllers.menues.GameChaptersMenuController;
import com.workshop.models.GeneralApp;
import com.workshop.models.Player;
import com.workshop.models.gameChapters.AdventureManager;
import com.workshop.models.gameChapters.Chapter;
import com.workshop.views.pam.PamActor;
import com.workshop.views.pam.PamAssets;
import com.workshop.views.pam.PamOrImage;
import com.workshop.views.pam.WorldMapAssets;
import com.workshop.views.ui.UiAssets;
import com.workshop.views.ui.UiButton;

import java.util.ArrayList;
import java.util.List;
import com.workshop.views.ui.UiFonts;

/**
 * ‫منوی ماجراجویی (انتخاب دنیا) - بازسازیِ تصویرِ مرجعِ خودِ بازی.‬
 * <p>
 * ‫دارایی‌های PAM که این ویو مستقیما از آن‌ها استفاده می‌کند (دقیقا همان پنج مسیری که دادی):‬
 * <ul>
 *   <li>‫BEACH/ANIM27 و DARK/ANIM22 ← جزیره‌های شناور‬</li>
 *   <li>‫INVASION_UNIVERSE_PORTAL ← پرتالِ پشتِ جزیره‌ی انتخاب‌شده‬</li>
 *   <li>‫WORLD_LOCK ← قفلِ دنیاهای بازنشده‬</li>
 *   <li>‫DIFFICULTY_METER ← نوارِ Difficulty زیرِ نامِ دنیا‬</li>
 * </ul>
 * ‫اگر PAM در دسترس نبود، همان دارایی در قالب PNG از دو زیپِ ورلدمپ (اطلس‌های‬
 * ‫WORLDMAP_BEACH / WORLDMAP_DARK / UI_UNIVERSE / UI_UNIVERSE_LOCK / UI_QUESTS) جایش می‌نشیند.‬
 */
public class GameChapterMenuView implements Screen {

    private static final float FOCUS_W = 250f;
    private static final float FOCUS_H = 320f;
    private static final float NEAR_W = 170f;
    private static final float NEAR_H = 235f;
    private static final float FAR_W = 120f;
    private static final float FAR_H = 175f;

    private final Stage stage;
    private final Skin skin;
    private final GameChaptersMenuController controller = new GameChaptersMenuController();
    private final List<Texture> ownedTextures = new ArrayList<>();

    private List<Chapter> chapters = new ArrayList<>();
    private int focusIndex = 0;

    public GameChapterMenuView() {
        this.skin = Uimanager.getSkin();
        this.stage = new Stage(new ScreenViewport());
    }

    @Override
    public void show() {
        Gdx.input.setInputProcessor(stage);
        chapters = new ArrayList<>(AdventureManager.getInstance().getChapters());

        // ‫پیش‌فرض روی آخرین دنیای بازشده می‌ایستیم، دقیقا مثل خودِ بازی.‬
        for (int index = 0; index < chapters.size(); index++) {
            if (chapters.get(index).isUnlocked()) focusIndex = index;
        }
        rebuild();
    }

    // ------------------------------------------------------------------ layout

    private void rebuild() {
        stage.clear();

        Table root = new Table();
        root.setFillParent(true);
        root.setBackground(oceanGradient());
        stage.addActor(root);

        root.add(buildTopHud()).growX().padTop(6f).padLeft(8f).padRight(8f).row();
        root.add(buildCarousel()).grow().row();
        root.add(buildBottomRow()).growX().padBottom(8f).row();

        stage.addListener(new ClickListener() {
            @Override
            public boolean keyDown(InputEvent event, int keycode) {
                if (keycode == com.badlogic.gdx.Input.Keys.LEFT) {
                    move(-1);
                    return true;
                }
                if (keycode == com.badlogic.gdx.Input.Keys.RIGHT) {
                    move(1);
                    return true;
                }
                if (keycode == com.badlogic.gdx.Input.Keys.ESCAPE) {
                    Uimanager.setScreen(new MainMenuView());
                    return true;
                }
                return false;
            }
        });
    }

    private void move(int delta) {
        int next = focusIndex + delta;
        if (next < 0 || next >= chapters.size()) return;
        focusIndex = next;
        rebuild();
    }

    // ----------------------------------------------------------------- top HUD

    /** ‫ردیفِ بالا: چپ دکمه‌های HUD و کاشی‌های رویداد، راست کیفِ پول و جعبه‌ی جایزه.‬ */
    private Table buildTopHud() {
        Table hud = new Table();
        hud.top();

        Table left = new Table();
        left.top().left();

        Table iconRow = new Table();
        iconRow.add(hudIcon("buttons_hud_menu", false,
                () -> Uimanager.setScreen(new MainMenuView()))).size(50f, 48f).padRight(5f);
        iconRow.add(hudIcon("buttons_hud_store", true,
                () -> Uimanager.setScreen(new ShopMenuView()))).size(50f, 48f).padRight(5f);
        iconRow.add(hudIcon("buttons_hud_almanac", false,
                () -> Uimanager.setScreen(new CollectionMenuView()))).size(50f, 48f).padRight(5f);
        iconRow.add(hudIcon("buttons_hud_social", false,
                () -> Uimanager.setScreen(new ProfileMenuView()))).size(50f, 48f);
        left.add(iconRow).left().row();

        Table eventRow = new Table();
        eventRow.add(eventTile(UiAssets.ALWAYS_LOADED, "lod_pinata", "0d 20h", true,
                () -> Uimanager.showToast(stage, "Event starts soon", false))).size(52f, 62f).padRight(6f);
        eventRow.add(eventTile(UiAssets.ALWAYS_LOADED, "sprout_icon", "Coming Soon", false,
                () -> Uimanager.setScreen(new GreenHouseMenuView()))).size(52f, 62f);
        left.add(eventRow).left().padTop(5f).row();

        hud.add(left).top().left();
        hud.add().expandX();

        Player player = GeneralApp.getCurrentPlayer();
        Table right = new Table();
        right.top().right();

        Table walletRow = new Table();
        walletRow.add(counter(UiAssets.ALWAYS_LOADED_2, "gem",
                String.valueOf(player == null ? 0 : player.getGem()))).padRight(14f);
        walletRow.add(counter(UiAssets.ALWAYS_LOADED_2, "coin",
                String.valueOf(player == null ? 0 : player.getCoin()))).padRight(12f);
        right.add(walletRow).right().row();

        Table earnRow = new Table();
        earnRow.add(UiButton.textButton(skin, UiAssets.ALWAYS_LOADED_2,
                "button_generic_currency_normal", "button_generic_currency_down",
                "EARN GEMS!", "secondary", 0.5f, "purple",
                () -> Uimanager.setScreen(new ShopMenuView()))).size(86f, 30f).padRight(10f);
        earnRow.add(UiButton.textButton(skin, UiAssets.ALWAYS_LOADED_2,
                "button_generic_currency_normal", "button_generic_currency_down",
                "EARN COINS!", "secondary", 0.5f, "purple",
                () -> Uimanager.setScreen(new ShopMenuView()))).size(86f, 30f).padRight(12f);
        right.add(earnRow).right().padTop(3f).row();

        hud.add(right).top().right();

        Actor rewardBox = UiButton.imageButton(UiAssets.WORLDMAP_UI,
                "free_coins_button_golden_90x90", null,
                () -> Uimanager.setScreen(new TravelLogMenuView()));
        if (rewardBox == null) {
            rewardBox = UiButton.textButton(skin, UiAssets.ALWAYS_LOADED_2,
                    "sm_purple_btn_normal", "sm_purple_btn_down", "REWARDS", "secondary", 0.5f, "brown",
                    () -> Uimanager.setScreen(new TravelLogMenuView()));
        }
        hud.add(withBadge(rewardBox, "1")).size(58f, 56f).top().padLeft(8f);

        return hud;
    }

    private Actor hudIcon(String baseName, boolean badge, Runnable action) {
        Actor button = UiButton.imageButton(UiAssets.WORLDMAP_UI,
                baseName + "_normal", baseName + "_selected", action);
        if (button == null) {
            TextButton fallback = new TextButton("", skin, "brown");
            fallback.addListener(clickHandler(action));
            button = fallback;
        }
        return badge ? withBadge(button, "1") : button;
    }

    private Actor withBadge(Actor target, String text) {
        Stack stack = new Stack();
        stack.add(target);

        Table badgeLayer = new Table();
        badgeLayer.top().right();
        Stack badge = new Stack();

        Image dot = UiAssets.image(UiAssets.ALWAYS_LOADED_2, "store_red_dot");
        if (dot != null) {
            badge.add(dot);
        } else {
            Table circle = new Table();
            circle.setBackground(solid(0.85f, 0.13f, 0.13f, 1f));
            badge.add(circle);
        }
        Label count = new Label(text, skin, "secondary");
        count.setFontScale(UiFonts.scale(0.45f));
        count.setAlignment(Align.center);
        badge.add(count);

        badgeLayer.add(badge).size(17f);
        badgeLayer.setTouchable(Touchable.disabled);
        stack.add(badgeLayer);
        return stack;
    }

    private Actor eventTile(String atlasHint, String iconName, String timerText,
                            boolean urgent, Runnable action) {
        Table tile = new Table();

        Image icon = UiAssets.image(atlasHint, iconName);
        if (icon != null) {
            tile.add(icon).size(42f).row();
        } else {
            tile.add().size(42f).row();
        }

        Table timer = new Table();
        timer.setBackground(orElse(
                UiAssets.ninePatch(UiAssets.ALWAYS_LOADED, "timer_label", 16, 16, 12, 12),
                solid(0f, 0f, 0f, 0.55f)));
        Label timeLabel = new Label(timerText, skin, "secondary");
        timeLabel.setFontScale(UiFonts.scale(0.42f));
        timeLabel.setColor(urgent ? new Color(1f, 0.85f, 0.35f, 1f) : Color.WHITE);
        timer.add(timeLabel).pad(1f, 4f, 1f, 4f);
        tile.add(timer).height(16f).padTop(1f).row();

        tile.addListener(clickHandler(action));
        return tile;
    }

    private Table counter(String atlasHint, String iconName, String value) {
        Table counter = new Table();

        Image icon = UiAssets.image(atlasHint, iconName);
        if (icon != null) counter.add(icon).size(30f);

        Label label = new Label(value, skin, "secondary");
        label.setFontScale(UiFonts.scale(0.75f));
        label.setColor(Color.WHITE);
        counter.add(label).padLeft(5f);

        Image plus = UiAssets.image(UiAssets.ALWAYS_LOADED_2, "Arrow_Up_Green");
        if (plus != null) counter.add(plus).size(15f).padLeft(5f);

        counter.addListener(clickHandler(() -> Uimanager.setScreen(new ShopMenuView())));
        return counter;
    }

    // ---------------------------------------------------------------- carousel

    private Table buildCarousel() {
        Table row = new Table();
        row.center();

        row.add(navArrow(false)).size(40f, 54f).padRight(2f);

        for (int offset = -2; offset <= 2; offset++) {
            int index = focusIndex + offset;
            int distance = Math.abs(offset);
            float width = distance == 0 ? FOCUS_W : (distance == 1 ? NEAR_W : FAR_W);
            float height = distance == 0 ? FOCUS_H : (distance == 1 ? NEAR_H : FAR_H);

            if (index < 0 || index >= chapters.size()) {
                row.add().size(width, height);
                continue;
            }
            row.add(buildIsland(chapters.get(index), index, distance))
                    .size(width, height).padLeft(4f).padRight(4f);
        }

        row.add(navArrow(true)).size(40f, 54f).padLeft(2f);
        return row;
    }

    private Actor navArrow(boolean forward) {
        boolean usable = forward ? focusIndex < chapters.size() - 1 : focusIndex > 0;
        Actor arrow = UiButton.imageButton(UiAssets.ALWAYS_LOADED_2,
                forward ? "button_arrow_right" : "button_arrow_left", null,
                () -> move(forward ? 1 : -1));
        if (arrow == null) {
            arrow = UiButton.imageButton(UiAssets.ALWAYS_LOADED,
                    "button_arrow_left", null, () -> move(forward ? 1 : -1));
        }
        if (arrow == null) {
            TextButton fallback = new TextButton(forward ? ">" : "<", skin, "brown");
            fallback.addListener(clickHandler(() -> move(forward ? 1 : -1)));
            arrow = fallback;
        }
        arrow.getColor().a = usable ? 1f : 0.25f;
        return arrow;
    }

    /**
     * ‫یک جزیره‌ی دنیا. جزیره‌ی انتخاب‌شده (distance = 0) پرتالِ پشت، نام، مترِ سختی،‬
     * ‫شمارنده‌ی مراحل و دکمه‌ی ورود را هم نشان می‌دهد؛ دنیای قفل رویِ WORLD_LOCK دارد.‬
     */
    private Actor buildIsland(Chapter chapter, int index, int distance) {
        boolean focused = distance == 0;
        boolean unlocked = chapter.isUnlocked();

        Table island = new Table();
        island.center();
        island.add(islandStack(chapter, focused, unlocked)).grow().row();

        if (!focused) {
            Label sideName = new Label(shortName(chapter), skin, "secondary");
            sideName.setFontScale(UiFonts.scale(0.5f));
            sideName.setAlignment(Align.center);
            sideName.setColor(0.78f, 0.85f, 0.92f, 0.9f);
            island.add(sideName).padTop(2f).row();
            island.addListener(clickHandler(() -> {
                focusIndex = index;
                rebuild();
            }));
            return island;
        }

        Label name = new Label(chapter.getChapterName(), skin, "big_outline");
        name.setFontScale(UiFonts.scale(0.72f));
        name.setAlignment(Align.center);
        island.add(name).padTop(2f).row();

        if (unlocked) {
            island.add(difficultyRow(chapter)).padTop(2f).row();
            island.add(progressBadge(chapter)).padTop(3f).row();
            island.add(UiButton.textButton(skin, UiAssets.ALWAYS_LOADED_2,
                    "PurpleButton", "PurpleButton_Down",
                    chapter.getCompletedLevels() >= Chapter.IMPLEMENTED_LEVELS ? "REVIEW" : "PLAY",
                    "medium", 0.5f, "purple",
                    () -> Uimanager.setScreen(new ChapterLevelMapView(chapter))))
                    .size(118f, 38f).padTop(5f).row();
        } else {
            Label locked = new Label("Coming Soon", skin, "secondary");
            locked.setFontScale(UiFonts.scale(0.55f));
            locked.setColor(0.85f, 0.88f, 0.92f, 1f);
            island.add(locked).padTop(4f).row();

            Label hint = new Label("Finish the previous world to unlock", skin, "secondary");
            hint.setFontScale(UiFonts.scale(0.42f));
            hint.setColor(0.70f, 0.76f, 0.82f, 1f);
            island.add(hint).padTop(2f).row();
        }

        return island;
    }

    /**
     * ‫لایه‌های جزیره: پرتال (فقط زی��ِ جزیره‌ی وسط) ← خودِ جزیره ← قفل (اگر باز نشده).‬
     */
    private Actor islandStack(Chapter chapter, boolean focused, boolean unlocked) {
        Stack stack = new Stack();

        if (focused) {
            Actor portal = portalActor();
            if (portal != null) {
                portal.getColor().a = 0.85f;
                stack.add(portal);
            }
        }

        Actor art = islandArt(chapter, focused);
        if (!unlocked) {
            art.setColor(0.45f, 0.52f, 0.60f, 1f);
        } else if (!focused) {
            art.setColor(0.75f, 0.80f, 0.85f, 0.85f);
        }
        stack.add(art);

        if (!unlocked) {
            Actor lock = lockActor();
            if (lock != null) {
                Table lockLayer = new Table();
                lockLayer.center();
                lockLayer.add(lock).size(focused ? 90f : 55f);
                lockLayer.setTouchable(Touchable.disabled);
                stack.add(lockLayer);
            }
        }
        return stack;
    }

    /** ‫پرتالِ چرخان (INVASION_UNIVERSE_PORTAL.PAM)؛ در غیابِ PAM همان تصویرِ پرتال.‬ */
    private Actor portalActor() {
        // ‫تصویرِ ثابت زیر، انیمیشن روی آن → اگر PAM لود نشد صفحه خالی نمی‌ماند.‬
        return PamOrImage.of(WorldMapAssets.UNIVERSE_PORTAL, WorldMapAssets.islandClip(),
                UiAssets.UNIVERSE, WorldMapAssets.portalImageName());
    }

    /** ‫قفلِ دنیا (WORLD_LOCK.PAM)؛ در غیابِ PAM از اطلس UI_UNIVERSE_LOCK.‬ */
    private Actor lockActor() {
        return PamOrImage.of(WorldMapAssets.WORLD_LOCK, WorldMapAssets.islandClip(),
                UiAssets.UNIVERSE_LOCK, WorldMapAssets.lockImageName());
    }

    /**
     * ‫خودِ جزیره: BEACH ← ANIM27 ، DARK ← ANIM22 (همان دو PAM که دادی). برای دنیاهایی که PAM‬
     * ‫ندارند، تصویرِ islandِ اطلسِ همان دنیا و سپس آیکونِ UI_UNIVERSE استفاده می‌شود.‬
     */
    private Actor islandArt(Chapter chapter, boolean focused) {
        String pamPath = WorldMapAssets.islandPath(chapter);
        Actor island = PamOrImage.of(pamPath, WorldMapAssets.islandClip(),
                WorldMapAssets.islandAtlasHint(chapter), WorldMapAssets.islandImageName(chapter));
        if (island != null) return island;

        Image universeIcon = UiAssets.image(UiAssets.UNIVERSE, WorldMapAssets.universeIconName(chapter));
        if (universeIcon != null) return universeIcon;

        Image trophy = UiAssets.image(UiAssets.COLLECTABLE_UNIQUE, WorldMapAssets.trophyName(chapter));
        if (trophy != null) return trophy;

        Label fallback = new Label(shortName(chapter), skin, focused ? "medium" : "secondary");
        fallback.setAlignment(Align.center);
        return fallback;
    }

    /**
     * ‫نوارِ Difficulty: اول DIFFICULTY_METER.PAM، وگرنه تیکه‌های difficulty_tier*_fill از اطلسِ‬
     * ‫UI_QUESTS، و در نهایت پنج فلفلِ jalapeno.‬
     */
    private Table difficultyRow(Chapter chapter) {
        Table row = new Table();

        Label caption = new Label("Difficulty", skin, "secondary");
        caption.setFontScale(UiFonts.scale(0.48f));
        caption.setColor(0.92f, 0.94f, 0.98f, 1f);
        row.add(caption).padRight(5f);

        int tier = Math.max(1, Math.min(5, chapter.getChapterNumber() + 1));

        Actor meter = PamOrImage.of(WorldMapAssets.DIFFICULTY_METER, WorldMapAssets.islandClip(),
                UiAssets.QUESTS, WorldMapAssets.difficultyMeterImageName(tier));
        if (meter != null) {
            row.add(meter).size(96f, 24f);
            return row;
        }

        for (int i = 0; i < 5; i++) {
            Image pepper = UiAssets.image(UiAssets.ALWAYS_LOADED_2,
                    i < tier ? "jalapeno_difficulty_icon" : "jalapeno_difficulty_icon_bg");
            if (pepper != null) {
                if (i >= tier) pepper.setColor(1f, 1f, 1f, 0.35f);
                row.add(pepper).size(11f, 17f).padRight(1f);
            } else {
                Label star = new Label(i < tier ? "*" : ".", skin, "secondary");
                star.setFontScale(UiFonts.scale(0.5f));
                row.add(star).padRight(1f);
            }
        }
        return row;
    }

    /** ‫شمارنده‌ی مراحلِ طی‌شده روی اسپرایتِ level_counter (مثل 29/34 در تصویر).‬ */
    private Table progressBadge(Chapter chapter) {
        Table badge = new Table();
        badge.setBackground(orElse(
                UiAssets.ninePatch(UiAssets.WORLDMAP_UI, "level_counter", 22, 22, 14, 14),
                solid(0f, 0f, 0f, 0.45f)));

        Image icon = UiAssets.image(UiAssets.WORLDMAP_UI, "worldkey");
        if (icon != null) badge.add(icon).size(14f, 18f).padLeft(4f);

        Label progress = new Label(
                chapter.getCompletedLevels() + "/" + Chapter.IMPLEMENTED_LEVELS, skin, "secondary");
        progress.setFontScale(UiFonts.scale(0.55f));
        progress.setColor(Color.WHITE);
        badge.add(progress).padLeft(4f).padRight(8f);
        return badge;
    }

    // --------------------------------------------------------------- bottom row

    private Table buildBottomRow() {
        Table row = new Table();

        Table dots = new Table();
        for (int index = 0; index < chapters.size(); index++) {
            final int target = index;
            boolean active = index == focusIndex;
            Image dot = UiAssets.image(UiAssets.ALWAYS_LOADED_2, active ? "navdot_fill" : "navdot");
            if (dot != null) {
                if (!active) dot.setColor(1f, 1f, 1f, 0.5f);
                dot.addListener(clickHandler(() -> {
                    focusIndex = target;
                    rebuild();
                }));
                dots.add(dot).size(11f).padLeft(3f).padRight(3f);
            } else {
                Label bullet = new Label(active ? "o" : ".", skin, "secondary");
                bullet.setFontScale(UiFonts.scale(0.6f));
                dots.add(bullet).padLeft(3f).padRight(3f);
            }
        }

        row.add().width(120f);
        row.add(dots).expandX().center();

        Actor endless = UiButton.textButton(skin, UiAssets.ALWAYS_LOADED_2,
                "sm_purple_btn_normal", "sm_purple_btn_down", "ENDLESS", "secondary", 0.5f, "purple",
                () -> TerminalGameBridge.enterThenChoosePlants(stage, controller::enterScoreGame,
                        () -> new ChoosePlantView(null)));
        row.add(endless).size(96f, 30f).right().padRight(10f);
        return row;
    }

    // -------------------------------------------------------------- ‫کمکی‌ها‬

    private String shortName(Chapter chapter) {
        String name = chapter.getChapterName();
        return name == null ? "" : name;
    }

    /** ‫گرادیانِ فیروزه‌ایِ پس‌زمینه: روشن در وسط، تیره در لبه‌ها (مثل تصویر).‬ */
    private Drawable oceanGradient() {
        int height = 160;
        Pixmap pixmap = new Pixmap(4, height, Pixmap.Format.RGBA8888);
        for (int y = 0; y < height; y++) {
            float t = y / (float) (height - 1);
            float center = 1f - Math.abs(t - 0.45f) * 1.7f;
            if (center < 0f) center = 0f;
            pixmap.setColor(0.03f + 0.09f * center, 0.13f + 0.16f * center, 0.17f + 0.16f * center, 1f);
            pixmap.drawLine(0, y, 3, y);
        }
        Texture texture = new Texture(pixmap);
        texture.setFilter(Texture.TextureFilter.Linear, Texture.TextureFilter.Linear);
        pixmap.dispose();
        ownedTextures.add(texture);
        return new TextureRegionDrawable(new TextureRegion(texture));
    }

    private Drawable orElse(Drawable preferred, Drawable fallback) {
        return preferred != null ? preferred : fallback;
    }

    private Drawable solid(float r, float g, float b, float a) {
        Pixmap pixmap = new Pixmap(1, 1, Pixmap.Format.RGBA8888);
        pixmap.setColor(r, g, b, a);
        pixmap.fill();
        Texture texture = new Texture(pixmap);
        pixmap.dispose();
        ownedTextures.add(texture);
        return new TextureRegionDrawable(new TextureRegion(texture));
    }

    private ClickListener clickHandler(final Runnable action) {
        return new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                if (action != null) action.run();
            }
        };
    }

    // ------------------------------------------------------------------ screen

    @Override
    public void render(float delta) {
        PamAssets.update();
        Gdx.gl.glClearColor(0.03f, 0.10f, 0.13f, 1f);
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
