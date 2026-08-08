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
import com.workshop.controllers.menues.GameChaptersMenuController;
import com.workshop.models.gameChapters.Chapter;

/**
 * ‫نقشه‌ی مراحل یک فصل (فاز دو): طبق تصویر مرجع - مسیری از گره‌های مرحله که به ترتیب باز می‌شوند.‬
 * ‫با کلیک روی مرحله‌ی قابل‌بازی، وارد آن مرحله شده و بازی (طبق درخواست) در کنسول/ترمینال به‌صورت‬
 * ‫دستوری شروع می‌شود - دقیقا مثل قبل از تبدیل شدن این بخش به رابط گرافیکی.‬
 */
public class ChapterLevelMapView implements Screen {

    private final Chapter chapter;
    private final Stage stage;
    private final Skin skin;
    private final GameChaptersMenuController controller = new GameChaptersMenuController();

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

    private void rebuild() {
        stage.clear();

        Table root = new Table();
        root.setFillParent(true);
        root.top();
        stage.addActor(root);

        Table header = new Table();
        TextButton backButton = new TextButton("< Back", skin);
        backButton.addListener(clickHandler(() -> Uimanager.setScreen(new GameChapterMenuView())));
        header.add(backButton).left().pad(10);
        header.add(Uimanager.buildTopBar(this::rebuild)).expandX().right().pad(10);
        root.add(header).fillX().row();

        root.add(new Label(chapter.getChapterName(), skin, "title")).padTop(6).padBottom(6).row();
        root.add(new Label("Completed levels: " + chapter.getCompletedLevels()
                + " / " + Chapter.IMPLEMENTED_LEVELS, skin)).padBottom(30).row();

        // ---------------- مسیر مراحل (شبیه تصویر مرجع: گره‌های پیاپی روی یک مسیر) ----------------
        Table path = new Table();
        for (int level = 1; level <= Chapter.LEVELS_PER_CHAPTER; level++) {
            path.add(buildLevelNode(level)).size(120, 120).pad(10);
            if (level < Chapter.LEVELS_PER_CHAPTER) {
                Table connector = new Table();
//                connector.setBackground(skin.getDrawable("progress-fill"));
                path.add(connector).width(40).height(6);
            }
        }
        root.add(path).padBottom(30).row();
    }

    private Table buildLevelNode(int level) {
        Table node = new Table();

        boolean notImplemented = level > Chapter.IMPLEMENTED_LEVELS;
        boolean completed = level <= chapter.getCompletedLevels();
        boolean unlocked = !notImplemented && chapter.isLevelUnlocked(level);

        String style;
        String label;
        if (notImplemented) {
            style = "btn-up"; // فقط رنگ خنثی؛ این استایل روی دکمه استفاده نمی‌شود، فقط پس‌زمینه Label
            label = "Level " + level + "\n(Soon)";
        } else if (completed) {
            style = "green-btn";
            label = "Level " + level + "\nDONE";
        } else if (unlocked) {
            style = "green-btn";
            label = "Level " + level + "\nPLAY";
        } else {
            style = "btn-up";
            label = "Level " + level + "\nLOCKED";
        }

        if (unlocked) {
            TextButton button = new TextButton(label, skin, style);
            button.getLabel().setAlignment(Align.center);
            button.addListener(clickHandler(() -> playLevel(level)));
            node.add(button).grow();
        } else {
//            node.setBackground(skin.getDrawable("progress-bg"));
            Label lbl = new Label(label, skin);
            lbl.setAlignment(Align.center);
            lbl.setColor(notImplemented ? Color.GRAY : Color.LIGHT_GRAY);
            node.add(lbl).expand();
        }

        return node;
    }

    private void playLevel(int level) {
        String command = "menu enter chapter -c " + chapter.getChapterName() + " -l " + level;
        TerminalGameBridge.enterAndPlay(
                stage,
                () -> controller.enterChapter(command),
                () -> new ChapterLevelMapView(chapter)
        );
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
