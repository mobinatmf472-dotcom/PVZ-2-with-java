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
import com.workshop.models.gameChapters.AdventureManager;
import com.workshop.models.gameChapters.Chapter;
import com.workshop.views.pam.PamActor;
import com.workshop.views.pam.PamAssets;
import com.workshop.views.pam.WorldMapAssets;

/**
 * ‫منوی ماجراجویی (فاز دو): طبق تصویر مرجع - فهرست فصل‌های بازی به‌همراه نام، تعداد مراحل طی‌شده و‬
 * ‫وضعیت قفل/باز. با انتخاب هر فصل، وارد نقشه‌ی مراحل همان فصل ({@link ChapterLevelMapView}) می‌شویم.‬
 */
public class GameChapterMenuView implements Screen {

    private final Stage stage;
    private final Skin skin;
    private final GameChaptersMenuController controller = new GameChaptersMenuController();

    public GameChapterMenuView() {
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
        backButton.addListener(clickHandler(() -> Uimanager.setScreen(new MainMenuView())));
        header.add(backButton).size(50).left().pad(10);
        header.add(Uimanager.buildTopBar(this::rebuild)).expandX().right().pad(10);
        root.add(header).fillX().row();

        root.add(new Label("ADVENTURE", skin, "big_outline")).padTop(6).padBottom(16).row();

        Table chaptersRow = new Table();
        java.util.List<Chapter> chapters = AdventureManager.getInstance().getChapters();
        for (Chapter chapter : chapters) {
            chaptersRow.add(buildChapterCard(chapter)).width(260).height(320).pad(12);
        }
        ScrollPane scrollPane = new ScrollPane(chaptersRow, skin);
        scrollPane.setScrollingDisabled(false, true);
        scrollPane.setFadeScrollBars(false);
        root.add(scrollPane).width(800).height(360).row();

        // ---------------- نقطه‌های صفحه‌بندی (شبیه تصویر مرجع، زیر کاروسل) ----------------
        Table dots = new Table();
        for (int i = 0; i < chapters.size(); i++) {
            Label dot = new Label("•", skin, chapters.get(i).isUnlocked() ? "medium" : "secondary");
            dots.add(dot).pad(2);
        }
        root.add(dots).padTop(6).row();

        TextButton scoreGameBtn = new TextButton("Play Score Game (Endless)", skin, "purple");
        scoreGameBtn.addListener(clickHandler(() ->
                TerminalGameBridge.enterThenChoosePlants(stage, controller::enterScoreGame,
                        () -> new ChoosePlantView(null))));
        root.add(scoreGameBtn).width(280).height(45).padTop(20).row();
    }

    private Table buildChapterCard(Chapter chapter) {
        Table card = new Table();
//        card.setBackground(skin.getDrawable("image_ui_almanac_plant_card_10"));

        Label nameLabel = new Label(chapter.getChapterName(), skin, "medium");
        nameLabel.setWrap(true);
        nameLabel.setAlignment(Align.center);
        card.add(nameLabel).width(220).padTop(16).padBottom(6).row();

        // آیکون واقعی «گره خطر» همون دنیا، فقط برای تزیین کارت (مثل نماد جزیره‌ی هر فصل)
        if (PamAssets.isEnabled()) {
            String dangerPath = "768/" + (WorldMapAssets.worldKeyFor(chapter).equals("EGYPT") ? "INITIAL" : "FULL")
                    + "/WORLDMAP/DANGER_NODE_" + WorldMapAssets.worldKeyFor(chapter)
                    + "/DANGER_NODE_" + WorldMapAssets.worldKeyFor(chapter) + ".PAM";
            String clip = chapter.isUnlocked() ? "unlocked_idle" : "locked_idle";
            card.add(new PamActor(dangerPath, clip)).size(70, 70).padBottom(8).row();
        }

        if (!chapter.isUnlocked()) {
            Label lockLabel = new Label("LOCKED", skin, "medium");
            lockLabel.setColor(Color.SCARLET);
            card.add(lockLabel).row();
            Label hint = new Label("Finish the previous\nchapter to unlock.", skin, "secondary");
            hint.setAlignment(Align.center);
            card.add(hint).expand().top().padBottom(16).row();
            return card;
        }

        Label progressLabel = new Label(
                "Level " + chapter.getCurrentLevel() + " / " + Chapter.IMPLEMENTED_LEVELS, skin, "default");
        progressLabel.setColor(Color.GOLD);
        card.add(progressLabel).padBottom(4).row();

        Label completedLabel = new Label("Completed: " + chapter.getCompletedLevels(), skin, "secondary");
        card.add(completedLabel).expand().top().padBottom(12).row();

        TextButton enterBtn = new TextButton("ENTER", skin, "green");
        enterBtn.addListener(clickHandler(() -> Uimanager.setScreen(new ChapterLevelMapView(chapter))));
        card.add(enterBtn).width(160).height(45).padBottom(16).row();

        return card;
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
