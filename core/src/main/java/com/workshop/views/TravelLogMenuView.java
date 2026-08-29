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
import com.workshop.controllers.menues.MiniGamePageController;
import com.workshop.controllers.menues.TravelLogMenuController;
import com.workshop.models.GeneralApp;
import com.workshop.models.Player;
import com.workshop.models.enums.QuestCategory;
import com.workshop.models.gameChapters.AdventureManager;
import com.workshop.models.gameChapters.Chapter;
import com.workshop.models.quests.Quest;
import com.workshop.models.quests.QuestManager;
import com.workshop.views.minigameViews.BeghouledView;
import com.workshop.views.minigameViews.IZombieView;
import com.workshop.views.minigameViews.WallNutBowlingView;
import com.workshop.views.screens.BeghouledScreen;
import com.workshop.views.screens.GameScreen;
import com.workshop.views.screens.IZombieScreen;
import com.workshop.views.screens.WallNutBowlingScreen;

import java.util.List;

/**
 * ‫منوی مأموریت‌ها / سفرنامه (فاز دو): هر کوئست به‌همراه نام، توضیح مختصر، جایزه و میزان پیشرفت،‬
 * ‫به ترتیب اولویت نمایش داده می‌شود. صفحه‌ی «پیشرفت» وضعیت کلی بازیکن رو هم نشون می‌ده.‬
 * ‫دسترسی به مینی‌گیم‌ها از همین منو (طبق سند) با یک دکمه فراهم شده؛ چون خود منوی مینی‌گیم‌ها هنوز‬
 * ‫به Screen تبدیل نشده (در دسته‌ی بعدی انجام می‌شود)، فعلا فقط پیام راهنما نشان می‌دهد.‬
 */
public class TravelLogMenuView implements Screen {

    private enum Tab { MAIN, DAILY, EPIC, PROGRESS }

    private final Stage stage;
    private final Skin skin;
    private final TravelLogMenuController controller = new TravelLogMenuController();

    private Table contentTable;
    private Tab activeTab = Tab.MAIN;

    public TravelLogMenuView() {
        this.skin = Uimanager.getSkin();
        this.stage = new Stage(new ScreenViewport());
    }

    @Override
    public void show() {
        Gdx.input.setInputProcessor(stage);
        Uimanager.setCurrentStage(stage);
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
        backButton.addListener(clickHandler(() -> {
            controller.exit();
            Uimanager.setScreen(new MainMenuView());
        }));
        header.add(backButton).size(50).left().pad(10);
        header.add(Uimanager.buildTopBar(this::rebuild)).expandX().right().pad(10);
        root.add(header).fillX().row();

        root.add(new Label("QUESTS / TRAVEL LOG", skin, "big_outline")).padTop(10).padBottom(10).row();

        // ---------------- تب‌ها ----------------
        Table tabs = new Table();
        tabs.add(tabButton("Main", Tab.MAIN)).pad(4);
        tabs.add(tabButton("Daily", Tab.DAILY)).pad(4);
        tabs.add(tabButton("Epic", Tab.EPIC)).pad(4);
        tabs.add(tabButton("Progress", Tab.PROGRESS)).pad(4);

        TextButton miniGamesButton = new TextButton("Mini Games ->", skin, "purple");
        miniGamesButton.addListener(clickHandler(this::showMiniGamesPicker));
        tabs.add(miniGamesButton).pad(4).padLeft(30);

        root.add(tabs).padBottom(20).row();

        // ---------------- محتوا ----------------
        contentTable = new Table();
        contentTable.top();
        ScrollPane scrollPane = new ScrollPane(contentTable, skin);
        scrollPane.setFadeScrollBars(false);
        root.add(scrollPane).width(750).height(420).row();

        refreshContent();
    }

    private TextButton tabButton(String text, Tab tab) {
        TextButton button = new TextButton(text, skin, activeTab == tab ? "green" : "brown");
        button.addListener(clickHandler(() -> {
            activeTab = tab;
            rebuild();
        }));
        return button;
    }

    private void refreshContent() {
        contentTable.clearChildren();

        if (activeTab == Tab.PROGRESS) {
            buildProgressPage();
            return;
        }

        QuestCategory category;
        if (activeTab == Tab.DAILY) {
            category = QuestCategory.DAILY;
        } else if (activeTab == Tab.EPIC) {
            category = QuestCategory.EPIC;
        } else {
            category = QuestCategory.MAIN;
        }

        List<Quest> quests = QuestManager.getInstance().getByCategory(category);
        if (quests.isEmpty()) {
            contentTable.add(new Label("No quests in this page.", skin, "default")).pad(20);
            return;
        }

        for (Quest quest : quests) {
            contentTable.add(buildQuestCard(quest)).width(700).padBottom(10).row();
        }
    }

    private Table buildQuestCard(Quest quest) {
        Table card = new Table();
        card.setBackground(skin.getDrawable("image_ui_quests_panel_edge_to_edge_ten"));

        Label nameLabel = new Label(quest.getQuestName() + "  [" + quest.getPriority().getDisplayName() + "]", skin, "medium");
        nameLabel.setColor(priorityColor(quest.getPriority().getDisplayName()));
        Label descLabel = new Label(quest.getDescription(), skin, "secondary");
        descLabel.setWrap(true);
        Label rewardLabel = new Label("Reward: " + (quest.getReward() != null ? quest.getReward().describe() : "-"), skin, "default");

        ProgressBar progressBar = new ProgressBar(0, Math.max(1, quest.getTargetAmount()), 1, false, skin, "xp_green");
        progressBar.setValue(quest.getProgress());
        progressBar.setTouchable(com.badlogic.gdx.scenes.scene2d.Touchable.disabled);

        Label progressLabel = new Label(
                quest.isCompleted() ? "DONE" : quest.getProgress() + " / " + quest.getTargetAmount(), skin, "default");

        card.add(nameLabel).left().colspan(2).padBottom(6).row();
        card.add(descLabel).left().width(600).colspan(2).padBottom(6).row();
        card.add(rewardLabel).left().colspan(2).padBottom(8).row();
        card.add(progressBar).width(550).left();
        card.add(progressLabel).padLeft(10).row();

        card.pad(16);
        return card;
    }

    private Color priorityColor(String displayName) {
        if ("critical".equals(displayName)) return Color.SCARLET;
        if ("high".equals(displayName)) return Color.ORANGE;
        if ("medium".equals(displayName)) return Color.YELLOW;
        return Color.LIGHT_GRAY;
    }

    private void buildProgressPage() {
        Player player = GeneralApp.getCurrentPlayer();
        Chapter current = (player != null && player.getCurrChapter() != null)
                ? player.getCurrChapter()
                : AdventureManager.getInstance().getCurrentChapter();

        Table summary = new Table();
        summary.setBackground(skin.getDrawable("image_ui_quests_panel_edge_to_edge_ten"));
        if (current != null) {
            summary.add(new Label("Chapter: " + current.getChapterName() + " (chapter " + current.getChapterNumber() + ")", skin, "default"))
                    .left().row();
            summary.add(new Label("Current level: " + current.getCurrentLevel(), skin, "default")).left().row();
            summary.add(new Label("Completed levels in this chapter: " + current.getCompletedLevels(), skin, "default")).left().row();
        } else {
            summary.add(new Label("No adventure progress yet.", skin, "default")).left().row();
        }
        if (player != null) {
            summary.add(new Label("Total levels passed: " + player.getLevelsPassed(), skin, "default")).left().row();
        }
        summary.pad(16);
        contentTable.add(summary).width(700).padBottom(16).row();

        contentTable.add(new Label("Completed Quests", skin, "big")).left().padBottom(6).row();
        boolean anyCompleted = false;
        for (Quest quest : QuestManager.getInstance().getQuests()) {
            if (quest.isCompleted()) {
                contentTable.add(buildQuestCard(quest)).width(700).padBottom(10).row();
                anyCompleted = true;
            }
        }
        if (!anyCompleted) {
            contentTable.add(new Label("No completed quests yet.", skin, "default")).left().padBottom(16).row();
        }

        contentTable.add(new Label("Quests In Progress", skin, "big")).left().padBottom(6).row();
        boolean anyInProgress = false;
        for (Quest quest : QuestManager.getInstance().getQuests()) {
            if (!quest.isCompleted() && quest.getProgress() > 0) {
                contentTable.add(buildQuestCard(quest)).width(700).padBottom(10).row();
                anyInProgress = true;
            }
        }
        if (!anyInProgress) {
            contentTable.add(new Label("No quests in progress.", skin, "default")).left().row();
        }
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

    /** فعلاً فقط Vase Breaker گرافیکی شده؛ بقیه هنوز دستوری‌ان و به‌زودی اضافه می‌شن. */
    private void showMiniGamesPicker() {
        Uimanager.showOverlay(stage, "Mini Games", 420, (content, close) -> {
            TextButton vaseBreakerBtn = new TextButton("Vase Breaker", skin, "green");
            vaseBreakerBtn.addListener(clickHandler(() -> {
                String result = new MiniGamePageController().startVaseBreakerMiniGame(1);
                System.out.println(result);
                close.run();
                Uimanager.setScreen(new com.workshop.views.screens.VaseBreakerScreen(Uimanager.getMain()));
            }));
            content.add(vaseBreakerBtn).width(280).height(45).padBottom(10).row();
            TextButton IZombieBtn = new TextButton("I, Zombie", skin, "green");
            IZombieBtn.addListener(clickHandler(() -> {
                // طبق فاز ۳: این مینی‌گیم دونفره است؛ اول رقیب انتخاب می‌شود
                // (رقیب مشخص یا صف انتطار) و بعد با تایید طرف مقابل بازی شروع می‌شود
                close.run();
                com.workshop.views.multiplayer.OpponentPickerOverlay.show(stage);
            }));
            content.add(IZombieBtn).width(280).height(45).padBottom(10).row();
            TextButton wallnutBowlingBtn = new TextButton("Wall-nut Bowling", skin, "green");
            wallnutBowlingBtn.addListener(clickHandler(() -> {
                String result = new MiniGamePageController().startWallNutBowlingGame(1);
                System.out.println(result);
                close.run();
                Uimanager.setScreen(new WallNutBowlingScreen());
            }));
            content.add(wallnutBowlingBtn).width(280).height(45).padBottom(10).row();
            TextButton beghouledBtn = new TextButton("Beghouled", skin, "green");
            beghouledBtn.addListener(clickHandler(() -> {
                String result = new MiniGamePageController().startBeghouled(1);
                System.out.println(result);
                close.run();
                Uimanager.setScreen(new BeghouledScreen(Uimanager.getMain()));
            }));
            content.add(beghouledBtn).width(280).height(45).padBottom(10).row();

            TextButton zombotanyBtn = new TextButton("Zombotany", skin, "green");
            zombotanyBtn.addListener(clickHandler(() -> {
                String result = new MiniGamePageController().startZombotany(1);
                System.out.println(result);
                close.run();
                Uimanager.setScreen(new ChoosePlantView(null));
            }));
            content.add(zombotanyBtn).width(280).height(45).padBottom(10).row();

            // ---- Couch Play ----
            com.badlogic.gdx.scenes.scene2d.ui.TextButton couchBtn =
                new com.badlogic.gdx.scenes.scene2d.ui.TextButton("Couch Play (2P Local)", skin, "purple");
            couchBtn.addListener(clickHandler(() -> {
                close.run();
                Uimanager.setScreen(new com.workshop.views.screens.CouchPlayScreen(Uimanager.getMain()));
            }));
            content.add(couchBtn).width(280).height(45).padBottom(10).row();
        });
    }
}
