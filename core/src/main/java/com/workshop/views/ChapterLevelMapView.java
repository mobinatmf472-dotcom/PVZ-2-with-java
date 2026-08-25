package com.workshop.views;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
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
import com.badlogic.gdx.utils.Scaling;
import com.badlogic.gdx.utils.viewport.ScreenViewport;
import com.workshop.controllers.menues.GameChaptersMenuController;
import com.workshop.models.GeneralApp;
import com.workshop.models.Player;
import com.workshop.models.gameChapters.Chapter;
import com.workshop.views.pam.PamOrImage;
import com.workshop.views.pam.PamAssets;
import com.workshop.views.pam.WorldMapAssets;
import com.workshop.views.ui.UiAssets;
import com.workshop.views.ui.UiButton;
import com.workshop.views.ui.CurvedBand;

import java.util.ArrayList;
import java.util.List;
import com.workshop.views.ui.UiFonts;

/**
 * ‫نقشه‌ی مراحلِ یک فصل — بازسازیِ تصویرِ ۳ (مسیرِ جزیره‌های شناور در فضای تاریک).‬
 * <p>
 * ‫چیدمان از بالا به پایین:‬
 * <ul>
 *   <li>‫نوارِ بالا: چپ دکمه‌های HUD و دکمه‌ی بازگشت، راست جواهر/سکه/فروشگاه.‬</li>
 *   <li>‫وسط: گره‌های مرحله روی جزیره‌های شناور با شماره، با پرتوِ مسیر بینِ آن‌ها؛‬
 *       ‫مرحله‌ی وسط (غول‌آخر) بزرگ‌تر و برجسته.‬</li>
 *   <li>‫پایین: بنرِ رویداد با دکمه‌ی بنفش PLAY EVENT، تایمر، متن، و ردیفِ پینیاتا.‬</li>
 * </ul>
 * <p>
 * ‫دارایی‌های PAM که دقیقا همان لیستِ خودت است:‬
 * <ul>
 *   <li>WORLDMAP/&lt;world&gt;/ANIM* ← ‫جزیره‌های تزیینیِ چپ و راست‬</li>
 *   <li>LEVEL_NODE / ZOMBOSS_NODE_&lt;world&gt; / MAP_PATH ← ‫گره‌ها و پرتوِ مسیر‬</li>
 *   <li>GROWING_PLANT_SLOT ← ‫درخشِ زیرِ مرحله‌ی قابلِ‌بازی‬</li>
 *   <li>PLANT_POOF ← ‫پافِ روی مراحلِ تمام‌شده‬</li>
 *   <li>LOCK_ANIMS / SLOT_LOCK_SMALL / WORLD_LOCK ← ‫قفلِ مراحلِ بازنشده‬</li>
 *   <li>SPROUTDOOBER ← ‫شخصیتِ کوچکِ کنارِ بنرِ پایین‬</li>
 * </ul>
 * ‫هر انیمیشن روی یک PNG ثابتِ معادل می‌نشیند (PamOrImage)، پس اگر PAM لود نشود‬
 * ‫باز هم همه‌چیز دیده می‌شود (دقیقا مشکلِ «هیچ‌چیز نشان نمی‌داد»).‬
 */
public class ChapterLevelMapView implements Screen {

    private static final float NODE = 142f;
    private static final float BOSS_NODE = 200f;
    private static final float DECOR_W = 196f;
    private static final float DECOR_H = 158f;

    private final Chapter chapter;
    private final Stage stage;
    private final Skin skin;
    private final GameChaptersMenuController controller = new GameChaptersMenuController();
    private final List<Texture> ownedTextures = new ArrayList<>();

    public ChapterLevelMapView(Chapter chapter) {
        this.chapter = chapter;
        this.skin = Uimanager.getSkin();
        this.stage = new Stage(new ScreenViewport());
    }

    @Override
    public void show() {
        Gdx.input.setInputProcessor(stage);
        rebuild();
    }

    // ----------------------------------------------------------------- layout

    private void rebuild() {
        stage.clear();

        Table root = new Table();
        root.setFillParent(true);
        root.setBackground(spaceGradient());
        stage.addActor(root);

        root.add(buildTopHud()).growX().padTop(6f).padLeft(8f).padRight(8f).row();
        root.add(buildMap()).grow().row();
        root.add(buildEventBanner()).growX().row();

        stage.addListener(new ClickListener() {
            @Override
            public boolean keyDown(InputEvent event, int keycode) {
                if (keycode == Input.Keys.ESCAPE) {
                    Uimanager.setScreen(new GameChapterMenuView());
                    return true;
                }
                return false;
            }
        });
    }

    // ---------------------------------------------------------------- top HUD

    private Table buildTopHud() {
        Table hud = new Table();
        hud.top();

        Table left = new Table();
        left.top().left();

        Table iconRow = new Table();
        iconRow.add(hudIcon("buttons_hud_menu", "MENU",
                () -> Uimanager.setScreen(new MainMenuView()))).size(56f, 54f).padRight(5f);
        iconRow.add(hudIcon("buttons_hud_almanac", "BOOK",
                () -> Uimanager.setScreen(new CollectionMenuView()))).size(56f, 54f).padRight(5f);
        iconRow.add(hudIcon("buttons_hud_social", "FRIENDS",
                () -> Uimanager.setScreen(new ProfileMenuView()))).size(56f, 54f);
        left.add(iconRow).left().row();

        // ‫دکمه‌ی بازگشت دقیقا مانندِ تصویر، کمی پایین‌تر و توکرفته.‬
        left.add(hudIcon("buttons_hud_back", "BACK",
                () -> Uimanager.setScreen(new GameChapterMenuView())))
                .size(56f, 54f).left().padTop(6f).padLeft(6f).row();

        hud.add(left).top().left();
        hud.add(chapterTitle()).expandX().top().padTop(4f);

        Player player = GeneralApp.getCurrentPlayer();
        Table right = new Table();
        right.top().right();

        Table walletRow = new Table();
        walletRow.add(counter("gem", String.valueOf(player == null ? 0 : player.getGem()))).padRight(12f);
        walletRow.add(counter("coin", String.valueOf(player == null ? 0 : player.getCoin()))).padRight(10f);

        Actor store = UiButton.imageButton(UiAssets.WORLDMAP_UI,
                "buttons_hud_store_normal", "buttons_hud_store_selected",
                () -> Uimanager.setScreen(new ShopMenuView()));
        if (store == null) {
            store = UiButton.textButton(skin, UiAssets.ALWAYS_LOADED_2,
                    "sm_purple_btn_normal", "sm_purple_btn_down", "STORE", "secondary", 0.5f, "brown",
                    () -> Uimanager.setScreen(new ShopMenuView()));
        }
        walletRow.add(store).size(62f, 62f);
        right.add(walletRow).right().row();

        Table earnRow = new Table();
        earnRow.add(UiButton.textButton(skin, UiAssets.ALWAYS_LOADED_2,
                "button_generic_currency_normal", "button_generic_currency_down",
                "EARN GEMS!", "secondary", 0.5f, "purple",
                () -> Uimanager.setScreen(new ShopMenuView()))).size(86f, 30f).padRight(10f);
        earnRow.add(UiButton.textButton(skin, UiAssets.ALWAYS_LOADED_2,
                "button_generic_currency_normal", "button_generic_currency_down",
                "EARN COINS!", "secondary", 0.5f, "purple",
                () -> Uimanager.setScreen(new ShopMenuView()))).size(86f, 30f).padRight(66f);
        right.add(earnRow).right().padTop(3f);

        hud.add(right).top().right();
        return hud;
    }

    private Table chapterTitle() {
        Table box = new Table();

        Label name = new Label(chapter.getChapterName(), skin, "big_outline");
        name.setFontScale(UiFonts.scale(0.62f));
        name.setAlignment(Align.center);
        box.add(name).row();

        // ‫شمارنده‌ی مراحل روی همان level_counter خودِ بازی.‬
        Stack counterStack = new Stack();
        Image plate = UiAssets.image(UiAssets.WORLDMAP_UI, "level_counter");
        if (plate != null) {
            plate.setScaling(Scaling.stretch);
            counterStack.add(plate);
        }
        Table textLayer = new Table();
        Label progress = new Label(chapter.getCompletedLevels() + "/" + Chapter.IMPLEMENTED_LEVELS,
                skin, "medium_outline");
        progress.setFontScale(UiFonts.scale(0.5f));
        progress.setAlignment(Align.center);
        textLayer.add(progress).expand().center();
        counterStack.add(textLayer);
        box.add(counterStack).size(78f, 34f).padTop(2f);

        return box;
    }

    /**
     * ‫دکمه‌های HUD گوشه‌ی چپ‌بالا از اطلسِ ATLAS_UI_WORLDMAP خودِ بازی:‬
     * <ul>
     *   <li>buttons_hud_menu_normal / _selected</li>
     *   <li>buttons_hud_almanac_normal / _selected</li>
     *   <li>buttons_hud_social_normal / _selected</li>
     *   <li>buttons_hud_back_normal / _selected</li>
     * </ul>
     * ‫اگر اطلس روی دیسک نبود، دیگر مربعِ قهوه‌ایِ خالی نمی‌گذاریم؛ یک دکمه‌ی‬
     * ‫متنیِ کوتاه می‌گذاریم تا دست‌کم بفهمی کدام دکمه است.‬
     */
    private Actor hudIcon(String baseName, String fallbackText, Runnable action) {
        Actor button = UiButton.imageButton(UiAssets.WORLDMAP_UI,
                baseName + "_normal", baseName + "_selected", action);
        if (button == null) {
            // ‫بارِ دوم بدونِ hint (ممکن است اطلس با اسمِ دیگری در Exports باشد).‬
            button = UiButton.imageButton(null, baseName + "_normal", baseName + "_selected", action);
        }
        if (button == null) {
            TextButton fallback = new TextButton(fallbackText, skin, "brown");
            fallback.getLabel().setFontScale(UiFonts.scale(0.34f));
            fallback.addListener(clickHandler(action));
            button = fallback;
        }
        return button;
    }

    private Table counter(String iconName, String value) {
        Table box = new Table();
        Image icon = UiAssets.image(UiAssets.ALWAYS_LOADED_2, iconName);
        if (icon != null) {
            icon.setScaling(Scaling.fit);
            box.add(icon).size(26f, 24f).padRight(4f);
        }
        Label label = new Label(value, skin, "medium_outline");
        label.setFontScale(UiFonts.scale(0.55f));
        box.add(label);
        return box;
    }

    // -------------------------------------------------------------- level map

    /**
     * ‫مسیرِ مراحل: جزیره‌های تزیینی در دو طرف، گره‌های مرحله به شکلِ زیگ‌زاگِ‬
     * ‫تصویر، و مرحله‌ی آخر (غول‌آخر) بزرگ‌تر درست وسط.‬
     */
    private Table buildMap() {
        Table map = new Table();
        map.center();

        String[] decor = WorldMapAssets.decorPaths(chapter);
        String[] decorImages = WorldMapAssets.decorImageNames(chapter);
        String decorAtlas = WorldMapAssets.islandAtlasHint(chapter);

        // ‫جزیره‌ی تزیینیِ دورِ چپ (بی‌کلیک، فقط فضاسازی).‬
        // ‫دو تکه‌ی دورِ چپ (همان دو جزیره‌ی سمتِ چپِ اسکرین‌شات‌های خودت).‬
        Actor farLeft = decorActor(decor, decorImages, decorAtlas, 0);
        if (farLeft != null) {
            map.add(farLeft).size(DECOR_W, DECOR_H).padRight(-18f).bottom().padBottom(24f);
        }
        Actor nearLeft = decorActor(decor, decorImages, decorAtlas, 1);
        if (nearLeft != null) {
            map.add(nearLeft).size(DECOR_W * 0.82f, DECOR_H * 0.82f).padRight(6f).bottom().padBottom(34f);
        }

        int total = Chapter.LEVELS_PER_CHAPTER;
        for (int level = 1; level <= total; level++) {
            boolean boss = level == total;
            // ‫ا��تلافِ ارتفاعِ مراحل پررنگ‌تر شد (۴۶ ← ۱۱۰) تا بالا‌پایینیِ نقشه بیشتر باشد.‬
            float lift = (level % 2 == 0) ? 110f : 0f;

            // ‫دقیقا مانندِ تصویر: هر گرهِ آبی روی یک سطح/سکویِ ثابت می‌نشیند.‬
            // ‫سطح از همان PAM هایی که دادی ساخته می‌شود، ولی فریز می‌شود تا تکان نخورد.‬
            Table holder = new Table();
            Stack cell = new Stack();

            // ‫صخره‌هایِ پشتِ گره (شلوغ‌پلوغ، در چند اندازه و چند جا) — زیرِ همه‌ی لایه‌ها.‬
            Actor cluster = rockCluster(decor, decorImages, decorAtlas, level);
            if (cluster != null) cell.add(cluster);

            // ‫سطحِ اصلی که گرهِ آبی رویِ آن می‌نشیند؛ حالا بالاتر و بزرگتر از قبل.‬
            Actor surface = surfaceActor(decor, decorImages, decorAtlas, (level + 1) % 4);
            if (surface != null) {
                Table surfaceLayer = new Table();
                surfaceLayer.bottom();
                surfaceLayer.add(surface)
                        .size(boss ? BOSS_NODE * 1.34f : NODE * 1.48f, boss ? BOSS_NODE * 0.74f : NODE * 0.86f)
                        .padBottom(boss ? NODE * 0.22f : NODE * 0.30f);
                cell.add(surfaceLayer);
            }

            // ‫گره بالای سطح می‌نشیند (نه وسطِ سلول) تا روی سکو قرار بگیرد.‬
            Table nodeCell = new Table();
            nodeCell.top();
            nodeCell.add(buildLevelNode(level, boss))
                    .size(boss ? BOSS_NODE : NODE, boss ? BOSS_NODE : NODE)
                    .padTop(boss ? 4f : 10f);
            cell.add(nodeCell);

            holder.add(cell).size(boss ? BOSS_NODE : NODE * 1.5f, boss ? BOSS_NODE : NODE * 1.5f);
            map.add(holder).padTop(lift).padBottom(110f - lift);

            if (level < total) {
                // ‫نوارِ آبیِ منحنی باید فضای بیشتری داشته باشد تا انحناش دیده شود.‬
                map.add(pathBeam(level)).size(126f, 150f).padLeft(-14f).padRight(-14f);
            }
        }

        // ‫دو تکه‌ی سمتِ راست، بعد از گره‌ی غول‌آخر (مانندِ همان اسکرین‌شات‌ها).‬
        Actor nearRight = decorActor(decor, decorImages, decorAtlas, 2);
        if (nearRight != null) {
            map.add(nearRight).size(DECOR_W * 0.72f, DECOR_H * 0.72f).padLeft(4f).bottom().padBottom(20f);
        }
        Actor farRight = decorActor(decor, decorImages, decorAtlas, 3);
        if (farRight != null) {
            map.add(farRight).size(DECOR_W * 0.9f, DECOR_H * 0.9f).padLeft(2f).top().padTop(40f);
        }

        return map;
    }

    /**
     * ‫سطحِ زیرِ گرهِ آبی: همان PAM هایی که فرستادی، ولی فقط فریمِ اول‬
     * ‫(انیمیشن پخش نمی‌شود) تا سطح کاملا ثابت باشد.‬
     */
    private Actor surfaceActor(String[] pamPaths, String[] imageNames, String atlasHint, int index) {
        String pam = (pamPaths != null && index < pamPaths.length) ? pamPaths[index] : null;
        String png = (imageNames != null && index < imageNames.length) ? imageNames[index] : null;
        Actor actor = PamOrImage.stillOf(pam, WorldMapAssets.islandClip(), atlasHint, png);
        if (actor != null) {
            actor.setTouchable(Touchable.disabled);
        }
        return actor;
    }

    /**
     * ‫خروارِ صخره‌ی دورِ هر گره: چند تکه‌ی کوچک و بزرگ در چند جای مختلف،‬
     * ‫تا مانندِ نقشه‌ی خودِ بازی شلوغ و طبیعی به نظر برسد. هم�� ثابت و غیرِقابلِکلیک‌اند،‬
     * ‫و هر مرحله ترکیبِ خودش را دارد (وابسته به شماره‌ی مرحله) تا تکراری نشود.‬
     */
    private Actor rockCluster(String[] pamPaths, String[] imageNames, String atlasHint, int level) {
        int count = pamPaths == null ? 0 : pamPaths.length;
        if (count == 0) return null;

        Stack cluster = new Stack();
        boolean any = false;

        // ‫چهار تکه‌ی پراکنده: پایین‌چپ، بالا‌راست، بالا‌چپ، پایین‌راست.‬
        float[] widths = {0.72f, 0.54f, 0.46f, 0.62f};
        float[] heights = {0.52f, 0.40f, 0.34f, 0.46f};
        int[] aligns = {Align.bottomLeft, Align.topRight, Align.topLeft, Align.bottomRight};
        float[] padX = {-34f, 30f, 22f, -26f};
        float[] padY = {18f, -26f, -14f, 12f};

        for (int i = 0; i < aligns.length; i++) {
            Actor rock = surfaceActor(pamPaths, imageNames, atlasHint, (level + i) % count);
            if (rock == null) continue;
            // ‫تکه‌های دور کمی محوترند تا عمق حس شود.‬
            rock.setColor(0.82f, 0.87f, 0.94f, 0.85f);
            Table layer = new Table();
            layer.align(aligns[i]);
            layer.add(rock)
                    .size(NODE * widths[i], NODE * heights[i])
                    .padLeft(padX[i]).padTop(padY[i]);
            cluster.add(layer);
            any = true;
        }

        if (!any) return null;
        cluster.setTouchable(Touchable.disabled);
        return cluster;
    }

    /** ‫جزیره‌ی تزیینیِ شماره‌ی index از لیستِ ANIM های همان دنیا.‬ */
    private Actor decorActor(String[] pamPaths, String[] imageNames, String atlasHint, int index) {
        String pam = (pamPaths != null && index < pamPaths.length) ? pamPaths[index] : null;
        String png = (imageNames != null && index < imageNames.length) ? imageNames[index] : null;
        Actor actor = PamOrImage.of(pam, WorldMapAssets.islandClip(), atlasHint, png);
        if (actor != null) {
            actor.setColor(0.78f, 0.84f, 0.92f, 0.9f);
            actor.setTouchable(Touchable.disabled);
        }
        return actor;
    }

    /**
     * ‫یک گره‌ی مرحله: جزیره‌ی زیر، گره، درخش/پاف/قفل، و شماره‌ی مرحله روی آن.‬
     */
    private Actor buildLevelNode(int level, boolean boss) {
        boolean notImplemented = level > Chapter.IMPLEMENTED_LEVELS;
        boolean completed = level <= chapter.getCompletedLevels();
        boolean unlocked = !notImplemented && chapter.isLevelUnlocked(level);

        Stack stack = new Stack();

        // (1) ‫سکویِ زیرِ گره دیگر اینجا ساخته نمی‌شود؛ buildMap یک سطحِ ثابت‬
        // ‫(surfaceActor) زیرِ هر گره می‌گذارد تا گرهِ آبی دقیقا مانندِ تصویر رویِ آن بنشیند.‬

        // (2) ‫درخشِ زیرِ مرحله‌ی قابلِ‌بازی (GROWING_PLANT_SLOT).‬
        if (unlocked && !completed) {
            Actor glow = PamOrImage.of(WorldMapAssets.GROWING_PLANT_SLOT,
                    WorldMapAssets.islandClip(), UiAssets.WORLDMAP_SPINE, "level_node_203x211");
            if (glow != null) {
                glow.setColor(0.65f, 1f, 0.65f, 0.75f);
                glow.setTouchable(Touchable.disabled);
                stack.add(glow);
            }
        }

        // (3) ‫خودِ گره. مهم: تصاویر/PAM مربوط به زامباس فقط و فقط روی مرحله‌ی ۴‬
        // ‫(مرحله‌ی آخرِ چپتر) می‌آید؛ مراحلِ ۱ تا ۳ همیشه LEVEL_NODE هستند.‬
        boolean zomboss = boss && level == Chapter.LEVELS_PER_CHAPTER;
        String nodePam = zomboss ? WorldMapAssets.zombossNodePath(chapter) : WorldMapAssets.LEVEL_NODE;
        String nodeClip;
        if (zomboss) {
            nodeClip = completed ? "defeated" : WorldMapAssets.zombossActiveClip(chapter);
        } else if (completed) {
            nodeClip = "finished";
        } else if (unlocked) {
            nodeClip = "unlocked_animation";
        } else {
            nodeClip = "locked_idle";
        }
        Actor node = PamOrImage.of(nodePam, nodeClip, UiAssets.WORLDMAP_SPINE,
                WorldMapAssets.levelNodeImageName(zomboss));
        Table nodeLayer = new Table();
        if (node != null) {
            nodeLayer.add(node).size(boss ? BOSS_NODE * 0.8f : NODE * 0.72f).center();
        } else {
            // ‫آخرین خطِ دفاع: دکمه‌ی متنی تا هر مرحله در هر حالت قابلِ دیدن و کلیک باشد.‬
            TextButton fallback = new TextButton(String.valueOf(level), skin, unlocked ? "green" : "brown");
            fallback.getLabel().setAlignment(Align.center);
            nodeLayer.add(fallback).size(boss ? 96f : 76f).center();
        }
        stack.add(nodeLayer);

        // (4) ‫پافِ دود روی مراحلِ تمام‌شده (PLANT_POOF).‬
        if (completed) {
            Actor poof = PamOrImage.of(WorldMapAssets.PLANT_POOF, WorldMapAssets.islandClip(),
                    UiAssets.WORLDMAP_SPINE, "level_node_97x71");
            if (poof != null) {
                poof.setColor(1f, 1f, 1f, 0.55f);
                poof.setTouchable(Touchable.disabled);
                stack.add(poof);
            }
        }

        // (5) ‫قفل: مراحلِ بسته LOCK_ANIMS ، مراحلِ پیاده‌نشده SLOT_LOCK_SMALL.‬
        if (!unlocked) {
            String lockPam = notImplemented ? WorldMapAssets.SLOT_LOCK_SMALL : WorldMapAssets.LOCK_ANIMS;
            Actor lock = PamOrImage.of(lockPam, WorldMapAssets.islandClip(),
                    UiAssets.ALWAYS_LOADED, WorldMapAssets.smallLockImageName());
            if (lock == null) {
                lock = PamOrImage.of(WorldMapAssets.WORLD_LOCK, WorldMapAssets.islandClip(),
                        UiAssets.UNIVERSE_LOCK, WorldMapAssets.lockImageName());
            }
            if (lock != null) {
                lock.setTouchable(Touchable.disabled);
                Table lockLayer = new Table();
                lockLayer.add(lock).size(boss ? 70f : 46f).center();
                stack.add(lockLayer);
            }
        }

        // (6) ‫شماره‌ی مرحله دقیقا مانندِ تصویر، روی گره.‬
        Table numberLayer = new Table();
        numberLayer.center();
        Label number = new Label(String.valueOf(level), skin, "medium_outline");
        number.setFontScale(boss ? 0.72f : 0.58f);
        number.setAlignment(Align.center);
        if (!unlocked) number.setColor(0.75f, 0.78f, 0.82f, 1f);
        numberLayer.add(number).padTop(boss ? 24f : 16f);
        numberLayer.setTouchable(Touchable.disabled);
        stack.add(numberLayer);

        // ‫کلیکِ کلِ گره (نه فقط خودِ انیمیشن) تا زدنِ مرحله راحت باشد.‬
        if (unlocked) {
            stack.addListener(clickHandler(() -> playLevel(level)));
        } else {
            stack.addListener(clickHandler(() -> Uimanager.showToast(stage,
                    notImplemented ? "This level is coming soon" : "Finish the previous level first", false)));
        }
        return stack;
    }

    /**
     * ‫مسیرِ بینِ دو گره: هاله‌ی زیگ‌زاگِ سفید (همان خطِ دستیِ خودت) روی پرتوِ MAP_PATH.‬
     * ‫زیگ‌زاگ حتما دیده می‌شود چون خودمان رسمش می‌کنیم و به asset وابسته نیست.‬
     */
    private Actor pathBeam(int fromLevel) {
        boolean lit = fromLevel < Chapter.IMPLEMENTED_LEVELS && chapter.isLevelUnlocked(fromLevel + 1);

        Stack stack = new Stack();

        // ‫گره‌های زوج بالاترند؛ پس نوار از ۱→۲ بالا می‌رود، از ۲→۳ پایین می‌آید.‬
        boolean risesRight = fromLevel % 2 == 1;
        // ‫انحنا همیشه رو به بالایِ مسیر است تا مانندِ پلِ قوسی دیده شود.‬
        Table bandLayer = new Table();
        bandLayer.add(new CurvedBand(7f, lit, risesRight, true)).grow();
        stack.add(bandLayer);

        stack.setTouchable(Touchable.disabled);
        return stack;
    }

    // ---------------------------------------------------------- event banner

    /** ‫بنرِ پایین: تایمر، دکمه‌ی بنفش، دو خط متن، و ردیفِ پینیاتای راست.‬ */
    private Table buildEventBanner() {
        Table banner = new Table();
        banner.setBackground(solid(0.24f, 0.16f, 0.08f, 0.94f));
        banner.pad(6f, 10f, 6f, 10f);

        Actor sprout = PamOrImage.of(WorldMapAssets.SPROUTDOOBER, WorldMapAssets.islandClip(),
                UiAssets.ALWAYS_LOADED, "sprout_icon");
        if (sprout != null) {
            sprout.setTouchable(Touchable.disabled);
            banner.add(sprout).size(46f, 52f).padRight(6f);
        }

        Label timer = new Label("11h 33m 11s", skin, "medium_outline");
        timer.setFontScale(UiFonts.scale(0.52f));
        banner.add(timer).padRight(10f);

        banner.add(UiButton.textButton(skin, UiAssets.ALWAYS_LOADED_2,
                "PurpleButton", "PurpleButton_Down", "PLAY EVENT", "secondary", 0.55f, "purple",
                () -> Uimanager.showToast(stage, "Event starts soon", false)))
                .size(118f, 44f).padRight(12f);

        Table texts = new Table();
        texts.left();
        Label line1 = new Label("The limited-time fall Food Fight is on!", skin, "medium");
        line1.setFontScale(UiFonts.scale(0.5f));
        line1.setColor(1f, 0.93f, 0.35f, 1f);
        Label line2 = new Label("Edibles on the attack. Prizes to win. Messes to make.", skin, "secondary");
        line2.setFontScale(UiFonts.scale(0.46f));
        texts.add(line1).left().row();
        texts.add(line2).left();
        banner.add(texts).left().expandX();

        Table pinatas = new Table();
        for (int i = 0; i < 3; i++) {
            Image pinata = UiAssets.image(UiAssets.ALWAYS_LOADED, "lod_pinata");
            if (pinata == null) pinata = UiAssets.image(UiAssets.ALWAYS_LOADED_2, "epic_reward_pinata");
            if (pinata != null) {
                pinata.setScaling(Scaling.fit);
                pinatas.add(pinata).size(34f, 40f).padRight(4f);
            }
        }
        Actor questsButton = UiButton.imageButton(UiAssets.ALWAYS_LOADED_2,
                "sm_purple_btn_normal", "sm_purple_btn_down",
                () -> Uimanager.showToast(stage, "Quests are coming soon", false));
        if (questsButton != null) {
            pinatas.add(questsButton).size(38f, 40f).padLeft(4f);
        }
        banner.add(pinatas).right();

        return banner;
    }

    // --------------------------------------------------------------- helpers

    private void playLevel(int level) {
        String command = "menu enter chapter -c " + chapter.getChapterName() + " -l " + level;
        controller.enterChapter(command);
        Uimanager.setScreen(new ChoosePlantView(chapter));
    }

    /** ‫پس‌زمینه‌ی فضاییِ تاریک مانندِ تصویر (سبز-مشکی در بالا، بنفشِ تیره در پایین).‬ */
    private Drawable spaceGradient() {
        int height = 128;
        Pixmap pixmap = new Pixmap(1, height, Pixmap.Format.RGBA8888);
        for (int y = 0; y < height; y++) {
            float t = y / (float) (height - 1);
            float r = 0.05f + 0.06f * t;
            float g = 0.12f - 0.05f * t;
            float b = 0.14f + 0.06f * t;
            pixmap.setColor(r, g, b, 1f);
            pixmap.drawPixel(0, y);
        }
        Texture texture = new Texture(pixmap);
        pixmap.dispose();
        ownedTextures.add(texture);
        return new TextureRegionDrawable(new TextureRegion(texture));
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
        Gdx.gl.glClearColor(0.04f, 0.09f, 0.12f, 1f);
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
        for (Texture texture : ownedTextures) {
            texture.dispose();
        }
        ownedTextures.clear();
    }
}
