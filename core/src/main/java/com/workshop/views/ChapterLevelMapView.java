package com.workshop.views;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Screen;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.scenes.scene2d.Actor;
import com.badlogic.gdx.scenes.scene2d.InputEvent;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.scenes.scene2d.ui.*;
import com.badlogic.gdx.scenes.scene2d.utils.ClickListener;
import com.badlogic.gdx.utils.Align;
import com.badlogic.gdx.utils.viewport.ScreenViewport;
import com.workshop.controllers.menues.GameChaptersMenuController;
import com.workshop.models.gameChapters.Chapter;
import com.workshop.views.pam.PamActor;
import com.workshop.views.pam.PamAssets;
import com.workshop.views.pam.WorldMapAssets;

/**
 * ‫نقشه‌ی مراحل یک فصل (فاز دو): طبق تصویر مرجع - مسیری از گره‌های مرحله که به ترتیب باز می‌شوند.‬
 * ‫اینجا از اسپرایت‌های واقعی خودِ بازی برای نقشه استفاده شده: LEVEL_NODE (با حالت قفل/باز/تمام‌شده)‬
 * ‫برای مراحل عادی، ZOMBOSS_NODE_<دنیا> برای آخرین مرحله (شبیه غول‌آخر فصل)، و MAP_PATH برای پرتوی‬
 * ‫اتصال بین گره‌ها. با کلیک روی مرحله‌ی قابل‌بازی، بازی (طبق درخواست) در کنسول شروع می‌شود.‬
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
        root.setBackground(skin.getDrawable("image_ui_dialog_asset_inner_bkgd_10"));
        root.top();
        stage.addActor(root);

        Table header = new Table();
        ImageButton backButton = new ImageButton(skin, "previous");
        backButton.addListener(clickHandler(() -> Uimanager.setScreen(new GameChapterMenuView())));
        header.add(backButton).size(50).left().pad(10);
        header.add(Uimanager.buildTopBar(this::rebuild)).expandX().right().pad(10);
        root.add(header).fillX().row();

        root.add(new Label(chapter.getChapterName(), skin, "big_outline")).padTop(6).padBottom(6).row();
        root.add(new Label("Completed levels: " + chapter.getCompletedLevels()
                + " / " + Chapter.IMPLEMENTED_LEVELS, skin, "secondary")).padBottom(30).row();

        // ---------------- مسیر مراحل (زیگزاگ، با اسپرایت‌های واقعی LEVEL_NODE/MAP_PATH) ----------------
        Table path = new Table();
        for (int level = 1; level <= Chapter.LEVELS_PER_CHAPTER; level++) {
            float yOffset = (level % 2 == 0) ? -30f : 30f;
            Table nodeHolder = new Table();
            nodeHolder.add(buildLevelNode(level)).size(170, 170);
            path.add(nodeHolder).padTop(30 + yOffset).padBottom(30 - yOffset);
            if (level < Chapter.LEVELS_PER_CHAPTER) {
                path.add(buildPathBeam(level)).size(50, 30);
            }
        }
        root.add(path).padBottom(20).row();
    }

    private Table buildLevelNode(int level) {
        Table node = new Table();

        boolean notImplemented = level > Chapter.IMPLEMENTED_LEVELS;
        boolean completed = level <= chapter.getCompletedLevels();
        boolean unlocked = !notImplemented && chapter.isLevelUnlocked(level);
        boolean isBossLevel = level == Chapter.IMPLEMENTED_LEVELS; // آخرین مرحله‌ی قابل‌بازی = «غول‌آخر»

        Stack stack = new Stack();

        // ---- لایه‌ی پس‌زمینه: صخره/سکوی شناور با انیمیشن بالا-پایین (بزرگ‌تر، از پشت بیرون می‌زنه) ----
        if (PamAssets.isEnabled()) {
            PamActor rock = new PamActor(WorldMapAssets.backgroundRockPath(chapter), "idle");
            stack.add(rock);
        }

        // ---- لایه‌ی جلو: خودِ گره‌ی مرحله (کوچیک‌تر از صخره، وسط‌چین) ----
        Table nodeCenterer = new Table();
        nodeCenterer.add(node).size(115, 115);
        stack.add(nodeCenterer);

        if (PamAssets.isEnabled()) {
            String pamPath = isBossLevel ? WorldMapAssets.zombossNodePath(chapter) : WorldMapAssets.LEVEL_NODE;
            String clip;
            if (isBossLevel) {
                clip = completed ? "defeated" : WorldMapAssets.zombossActiveClip(chapter);
            } else if (completed) {
                clip = "finished";
            } else if (unlocked) {
                clip = "unlocked_animation";
            } else {
                clip = "locked_idle";
            }
            PamActor actor = new PamActor(pamPath, clip);
            node.add(actor).grow();
            if (unlocked) {
                actor.addListener(clickHandler(() -> playLevel(level)));
            }
        } else {
            // نسخه‌ی جایگزین متنی وقتی asset ها فعال نیستن
            String style = (completed || unlocked) ? "green" : "brown";
            String label = notImplemented ? ("Level " + level + "\n(Soon)")
                    : completed ? ("Level " + level + "\nDONE")
                    : unlocked ? ("Level " + level + "\nPLAY")
                    : ("Level " + level + "\nLOCKED");
            if (unlocked) {
                TextButton button = new TextButton(label, skin, style);
                button.getLabel().setAlignment(Align.center);
                button.addListener(clickHandler(() -> playLevel(level)));
                node.add(button).grow();
            } else {
                node.setBackground(skin.getDrawable("image_ui_dialog_asset_inner_bkgd_10"));
                Label lbl = new Label(label, skin, "default");
                lbl.setAlignment(Align.center);
                lbl.setColor(notImplemented ? Color.GRAY : Color.LIGHT_GRAY);
                node.add(lbl).expand();
            }
        }

        // شماره‌ی مرحله رو همیشه (حتی رو انیمیشن) به‌عنوان لیبل کوچیک نشون می‌دیم تا خونا باشه
        Table numberBadge = new Table();
        numberBadge.top().left();
        Label numLabel = new Label(String.valueOf(level), skin, "medium");
        numberBadge.add(numLabel).pad(2);
        stack.add(numberBadge);

        Table wrapper = new Table();
        wrapper.add(stack).grow();
        return wrapper;
    }

    /** پرتوی اتصال واقعی بازی بین دو گره - روشن اگه مرحله‌ی بعدی باز باشه، خاموش در غیر این صورت. */
    private Actor buildPathBeam(int fromLevel) {
        boolean segmentUnlocked = fromLevel < Chapter.IMPLEMENTED_LEVELS
                ? chapter.isLevelUnlocked(fromLevel + 1)
                : false;
        if (PamAssets.isEnabled()) {
            String clip = segmentUnlocked ? "beam_path_on" : "beam_path_off";
            return new PamActor(WorldMapAssets.MAP_PATH, clip);
        }
        Table connector = new Table();
        connector.setBackground(Uimanager.connectorLine());
        return connector;
    }

    private void playLevel(int level) {
        // اجرای دستور منطقی در کنترلر برای تنظیم مرحله در بک‌اند
        String command = "menu enter chapter -c " + chapter.getChapterName() + " -l " + level;
        controller.enterChapter(command);

        // مستقیماً به صفحه انتخاب گیاه بروید (بدون واسطه ترمینال)
        Uimanager.setScreen(new ChoosePlantView(chapter));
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
