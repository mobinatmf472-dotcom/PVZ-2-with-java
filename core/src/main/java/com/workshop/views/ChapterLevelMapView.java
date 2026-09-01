package com.workshop.views;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.Screen;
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

import java.util.ArrayList;
import java.util.List;
import com.workshop.views.ui.UiFonts;

public class ChapterLevelMapView implements Screen {

    private static final float NODE = ChapterMapNodeBuilder.NODE;
    private static final float BOSS_NODE = ChapterMapNodeBuilder.BOSS_NODE;
    private static final float DECOR_W = 196f;
    private static final float DECOR_H = 158f;

    private final Chapter chapter;
    private final Stage stage;
    private final Skin skin;
    private final GameChaptersMenuController controller = new GameChaptersMenuController();
    private final List<Texture> ownedTextures = new ArrayList<>();
    private final ChapterMapNodeBuilder nodes;

    public ChapterLevelMapView(Chapter chapter) {
        this.chapter = chapter;
        this.skin = Uimanager.getSkin();
        this.stage = new Stage(new ScreenViewport());
        this.nodes = new ChapterMapNodeBuilder(chapter, skin, stage, this::playLevel);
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


    private Table buildTopHud() {
        Table hud = new Table();
        hud.top();
        hud.add(buildHudLeft()).top().left();
        hud.add(chapterTitle()).expandX().top().padTop(4f);
        hud.add(buildHudRight()).top().right();
        return hud;
    }

    private Table buildHudLeft() {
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

        left.add(hudIcon("buttons_hud_back", "BACK",
                () -> Uimanager.setScreen(new GameChapterMenuView())))
                .size(56f, 54f).left().padTop(6f).padLeft(6f).row();

        return left;
    }

    private Table buildHudRight() {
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
        right.add(buildEarnRow()).right().padTop(3f);
        return right;
    }

    private Table buildEarnRow() {
        Table earnRow = new Table();
        earnRow.add(UiButton.textButton(skin, UiAssets.ALWAYS_LOADED_2,
                "button_generic_currency_normal", "button_generic_currency_down",
                "EARN GEMS!", "secondary", 0.5f, "purple",
                () -> Uimanager.setScreen(new ShopMenuView()))).size(86f, 30f).padRight(10f);
        earnRow.add(UiButton.textButton(skin, UiAssets.ALWAYS_LOADED_2,
                "button_generic_currency_normal", "button_generic_currency_down",
                "EARN COINS!", "secondary", 0.5f, "purple",
                () -> Uimanager.setScreen(new ShopMenuView()))).size(86f, 30f).padRight(66f);
        return earnRow;
    }

    private Table chapterTitle() {
        Table box = new Table();

        Label name = new Label(chapter.getChapterName(), skin, "big_outline");
        name.setFontScale(UiFonts.scale(0.62f));
        name.setAlignment(Align.center);
        box.add(name).row();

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

    private Actor hudIcon(String baseName, String fallbackText, Runnable action) {
        Actor button = UiButton.imageButton(UiAssets.WORLDMAP_UI,
                baseName + "_normal", baseName + "_selected", action);
        if (button == null) {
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

    private Table buildMap() {
        Table map = new Table();
        map.center();

        String[] decor = WorldMapAssets.decorPaths(chapter);
        String[] decorImages = WorldMapAssets.decorImageNames(chapter);
        String decorAtlas = WorldMapAssets.islandAtlasHint(chapter);

        addLeftDecor(map, decor, decorImages, decorAtlas);

        int total = Chapter.LEVELS_PER_CHAPTER;
        for (int level = 1; level <= total; level++) {
            boolean boss = level == total;
            float lift = (level % 2 == 0) ? 110f : 0f;

            Table holder = new Table();
            holder.add(buildLevelCell(level, boss, decor, decorImages, decorAtlas))
                    .size(boss ? BOSS_NODE : NODE * 1.5f, boss ? BOSS_NODE : NODE * 1.5f);
            map.add(holder).padTop(lift).padBottom(110f - lift);

            if (level < total) {
                map.add(nodes.pathBeam(level)).size(126f, 150f).padLeft(-14f).padRight(-14f);
            }
        }

        addRightDecor(map, decor, decorImages, decorAtlas);
        return map;
    }

    private Stack buildLevelCell(int level, boolean boss, String[] decor,
                                 String[] decorImages, String decorAtlas) {
        Stack cell = new Stack();

        Actor cluster = nodes.rockCluster(decor, decorImages, decorAtlas, level);
        if (cluster != null) cell.add(cluster);

        Actor surface = nodes.surfaceActor(decor, decorImages, decorAtlas, (level + 1) % 4);
        if (surface != null) {
            Table surfaceLayer = new Table();
            surfaceLayer.bottom();
            surfaceLayer.add(surface)
                    .size(boss ? BOSS_NODE * 1.34f : NODE * 1.48f, boss ? BOSS_NODE * 0.74f : NODE * 0.86f)
                    .padBottom(boss ? NODE * 0.22f : NODE * 0.30f);
            cell.add(surfaceLayer);
        }

        Table nodeCell = new Table();
        nodeCell.top();
        nodeCell.add(nodes.buildLevelNode(level, boss))
                .size(boss ? BOSS_NODE : NODE, boss ? BOSS_NODE : NODE)
                .padTop(boss ? 4f : 10f);
        cell.add(nodeCell);

        return cell;
    }

    private void addLeftDecor(Table map, String[] decor, String[] decorImages, String decorAtlas) {
        Actor farLeft = nodes.decorActor(decor, decorImages, decorAtlas, 0);
        if (farLeft != null) {
            map.add(farLeft).size(DECOR_W, DECOR_H).padRight(-18f).bottom().padBottom(24f);
        }
        Actor nearLeft = nodes.decorActor(decor, decorImages, decorAtlas, 1);
        if (nearLeft != null) {
            map.add(nearLeft).size(DECOR_W * 0.82f, DECOR_H * 0.82f).padRight(6f).bottom().padBottom(34f);
        }
    }

    private void addRightDecor(Table map, String[] decor, String[] decorImages, String decorAtlas) {
        Actor nearRight = nodes.decorActor(decor, decorImages, decorAtlas, 2);
        if (nearRight != null) {
            map.add(nearRight).size(DECOR_W * 0.72f, DECOR_H * 0.72f).padLeft(4f).bottom().padBottom(20f);
        }
        Actor farRight = nodes.decorActor(decor, decorImages, decorAtlas, 3);
        if (farRight != null) {
            map.add(farRight).size(DECOR_W * 0.9f, DECOR_H * 0.9f).padLeft(2f).top().padTop(40f);
        }
    }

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

        banner.add(buildEventTexts()).left().expandX();
        banner.add(buildPinataRow()).right();

        return banner;
    }

    private Table buildEventTexts() {
        Table texts = new Table();
        texts.left();
        Label line1 = new Label("The limited-time fall Food Fight is on!", skin, "medium");
        line1.setFontScale(UiFonts.scale(0.5f));
        line1.setColor(1f, 0.93f, 0.35f, 1f);
        Label line2 = new Label("Edibles on the attack. Prizes to win. Messes to make.", skin, "secondary");
        line2.setFontScale(UiFonts.scale(0.46f));
        texts.add(line1).left().row();
        texts.add(line2).left();
        return texts;
    }

    private Table buildPinataRow() {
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
        return pinatas;
    }

    private void playLevel(int level) {
        String command = "menu enter chapter -c " + chapter.getChapterName() + " -l " + level;
        controller.enterChapter(command);
        Uimanager.setScreen(new ChoosePlantView(chapter));
    }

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
