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
import com.workshop.controllers.menues.TravelLogMenuController;
import com.workshop.models.GeneralApp;
import com.workshop.models.Player;
import com.workshop.models.enums.QuestCategory;
import com.workshop.models.gameChapters.AdventureManager;
import com.workshop.models.gameChapters.Chapter;
import com.workshop.models.quests.Quest;
import com.workshop.models.quests.QuestManager;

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
        backButton.addListener(clickHandler(() -> {
            controller.exit();
            Uimanager.setScreen(new MainMenuView());
        }));
        header.add(backButton).left().pad(10);
        header.add(Uimanager.buildTopBar(this::rebuild)).expandX().right().pad(10);
        root.add(header).fillX().row();

        root.add(new Label("QUESTS / TRAVEL LOG", skin, "title")).padTop(10).padBottom(10).row();

        // ---------------- تب‌ها ----------------
        Table tabs = new Table();
        tabs.add(tabButton("Main", Tab.MAIN)).pad(4);
        tabs.add(tabButton("Daily", Tab.DAILY)).pad(4);
        tabs.add(tabButton("Epic", Tab.EPIC)).pad(4);
        tabs.add(tabButton("Progress", Tab.PROGRESS)).pad(4);

        TextButton miniGamesButton = new TextButton("Mini Games ->", skin, "green-btn");
        miniGamesButton.addListener(clickHandler(() ->
                Uimanager.showToast(stage,
                        "Mini games menu is not converted to graphical UI yet.", true)));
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
        TextButton button = new TextButton(text, skin, activeTab == tab ? "green-btn" : "default");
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
            contentTable.add(new Label("No quests in this page.", skin)).pad(20);
            return;
        }

        for (Quest quest : quests) {
            contentTable.add(buildQuestCard(quest)).width(700).padBottom(10).row();
        }
    }

    private Table buildQuestCard(Quest quest) {
        Table card = new Table();
//        card.setBackground(skin.getDrawable("card-bg"));

        Label.LabelStyle priorityStyle = new Label.LabelStyle(skin.get("default", Label.LabelStyle.class));
        priorityStyle.fontColor = priorityColor(quest.getPriority().getDisplayName());

        Label nameLabel = new Label(quest.getQuestName() + "  [" + quest.getPriority().getDisplayName() + "]", skin, "title");
        Label descLabel = new Label(quest.getDescription(), skin);
        descLabel.setWrap(true);
        Label rewardLabel = new Label("Reward: " + (quest.getReward() != null ? quest.getReward().describe() : "-"), skin);

        ProgressBar progressBar = new ProgressBar(0, Math.max(1, quest.getTargetAmount()), 1, false, skin);
        progressBar.setValue(quest.getProgress());
        progressBar.setTouchable(com.badlogic.gdx.scenes.scene2d.Touchable.disabled);

        Label progressLabel = new Label(
                quest.isCompleted() ? "DONE" : quest.getProgress() + " / " + quest.getTargetAmount(), skin);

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
//        summary.setBackground(skin.getDrawable("card-bg"));
        if (current != null) {
            summary.add(new Label("Chapter: " + current.getChapterName() + " (chapter " + current.getChapterNumber() + ")", skin))
                    .left().row();
            summary.add(new Label("Current level: " + current.getCurrentLevel(), skin)).left().row();
            summary.add(new Label("Completed levels in this chapter: " + current.getCompletedLevels(), skin)).left().row();
        } else {
            summary.add(new Label("No adventure progress yet.", skin)).left().row();
        }
        if (player != null) {
            summary.add(new Label("Total levels passed: " + player.getLevelsPassed(), skin)).left().row();
        }
        summary.pad(16);
        contentTable.add(summary).width(700).padBottom(16).row();

        contentTable.add(new Label("Completed Quests", skin, "title")).left().padBottom(6).row();
        boolean anyCompleted = false;
        for (Quest quest : QuestManager.getInstance().getQuests()) {
            if (quest.isCompleted()) {
                contentTable.add(buildQuestCard(quest)).width(700).padBottom(10).row();
                anyCompleted = true;
            }
        }
        if (!anyCompleted) {
            contentTable.add(new Label("No completed quests yet.", skin)).left().padBottom(16).row();
        }

        contentTable.add(new Label("Quests In Progress", skin, "title")).left().padBottom(6).row();
        boolean anyInProgress = false;
        for (Quest quest : QuestManager.getInstance().getQuests()) {
            if (!quest.isCompleted() && quest.getProgress() > 0) {
                contentTable.add(buildQuestCard(quest)).width(700).padBottom(10).row();
                anyInProgress = true;
            }
        }
        if (!anyInProgress) {
            contentTable.add(new Label("No quests in progress.", skin)).left().row();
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
}
