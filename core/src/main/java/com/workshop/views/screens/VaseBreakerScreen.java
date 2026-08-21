package com.workshop.views.screens;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.InputMultiplexer;
import com.badlogic.gdx.Screen;
import com.badlogic.gdx.scenes.scene2d.InputEvent;
import com.badlogic.gdx.scenes.scene2d.ui.*;
import com.badlogic.gdx.scenes.scene2d.utils.ClickListener;
import com.badlogic.gdx.utils.Align;
import com.workshop.Main;
import com.workshop.controllers.GameEngine;
import com.workshop.controllers.menues.GameChaptersMenuController;
import com.workshop.controllers.menues.GameController;
import com.workshop.models.Game;
import com.workshop.models.gameChapters.AdventureManager;
import com.workshop.models.gameChapters.Chapter;
import com.workshop.models.gameModels.CurrentGameData;
import com.workshop.models.gameModels.enums.PlantType;
import com.workshop.views.GameChapterMenuView;
import com.workshop.views.GameView;
import com.workshop.views.Uimanager;
import com.workshop.views.inputHandlers.GameInputHandler;
import com.workshop.views.pam.CreatureAssets;
import com.workshop.views.pam.PamActor;
import com.workshop.views.pam.PamAssets;

import java.util.List;

public class VaseBreakerScreen implements Screen {

    private final Main mainGame;

    private CurrentGameData gameData;
    private GameController gameController;
    private GameEngine gameEngine;
    private GameView gameView;
    private GameInputHandler inputHandler;

    private Table vaseHandRow;
    private float handRefreshTimer = 0f;
    private static final float HAND_REFRESH_INTERVAL = 0.5f;

    // متغیرهای کنترل وضعیت
    private boolean paused = true;
    private boolean levelEnded = false;

    public VaseBreakerScreen(Main main) {
        mainGame = main;
    }

    @Override
    public void show() {
        gameData = CurrentGameData.getCurrentGameData();
        gameView = new GameView();
        gameController = new GameController();

        inputHandler = new GameInputHandler(gameController, gameView);
        gameView.setInputHandler(inputHandler);

        if (gameData != null && gameData.getCurrGame() != null) {
            gameEngine = new GameEngine(gameData.getCurrGame());
            gameController.setGameEngine(gameEngine);
        }

        InputMultiplexer multiplexer = new InputMultiplexer();
        multiplexer.addProcessor(gameView.getStage());
        multiplexer.addProcessor(inputHandler);
        Gdx.input.setInputProcessor(multiplexer);

        addVaseHandRow();
        addExitButton();

        // نمایش منوی شروع مرحله در زمان لود
        showLevelStartOverlay();
    }

    // ---------------- نوار «دست کوزه» (پایین صفحه) ----------------
    private void addVaseHandRow() {
        vaseHandRow = new Table();
        Table wrapper = new Table();
        wrapper.setFillParent(true);
        wrapper.bottom();
        wrapper.add(vaseHandRow).padBottom(14);
        gameView.getStage().addActor(wrapper);
        refreshVaseHandRow();
    }

    private void refreshVaseHandRow() {
        if (gameData == null) return;
        vaseHandRow.clearChildren();
        Skin skin = Uimanager.getSkin();
        List<PlantType> hand = gameData.getVaseHand();

        if (hand.isEmpty()) {
            Label emptyLabel = new Label("Break a green vase to find a plant!", skin, "secondary");
            vaseHandRow.add(emptyLabel);
            return;
        }

        for (PlantType plant : hand) {
            boolean selected = inputHandler.getMode() == GameInputHandler.Mode.VASE_HAND
                && inputHandler.getSelectedPlantType() == plant;

            Table card = new Table();
            card.setBackground(skin.getDrawable("image_ui_dialog_asset_inner_bkgd_10"));
            if (selected) {
                card.setColor(new com.badlogic.gdx.graphics.Color(0.8f, 1f, 0.8f, 1f));
            }

            CreatureAssets.PamRef ref = CreatureAssets.forPlant(plant);
            if (PamAssets.isEnabled() && ref != null) {
                card.add(new PamActor(ref.path, ref.clip)).size(48, 48);
            } else {
                Label l = new Label(plant.getPlantName(), skin, "default");
                l.setFontScale(0.55f);
                card.add(l).width(60);
            }
            card.addListener(new ClickListener() {
                @Override
                public void clicked(InputEvent event, float x, float y) {
                    if (!paused && !levelEnded) {
                        inputHandler.selectVaseHandPlant(plant);
                    }
                }
            });
            vaseHandRow.add(card).size(60, 60).pad(4);
        }
    }

    // ---------------- دکمه‌ی خروج + عنوان بازی ----------------
    private void addExitButton() {
        Skin skin = Uimanager.getSkin();
        Table wrapper = new Table();
        wrapper.setFillParent(true);
        wrapper.top();
        ImageButton exitButton = new ImageButton(skin, "previous");
        exitButton.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                // نمایش منوی Pause به جای خروج ناگهانی
                showPauseOverlay();
            }
        });
        Table headerRow = new Table();
        headerRow.add(exitButton).size(56).left().pad(16);
        headerRow.add(new Label("VASE BREAKER", skin, "big_outline")).expandX().center();
        headerRow.add().width(56 + 32);
        wrapper.add(headerRow).fillX();
        gameView.getStage().addActor(wrapper);
    }

    // ---------------- منوی شروع مرحله ----------------
    private void showLevelStartOverlay() {
        paused = true;
        Chapter chapter = AdventureManager.getInstance().getCurrentChapter();
        Game currGame = gameData != null ? gameData.getCurrGame() : null;

        String title = (chapter != null)
            ? chapter.getChapterName() + " - Level " + (currGame != null ? currGame.getChapterLevel() : chapter.getCurrentLevel())
            : "VASE BREAKER";

        Uimanager.showOverlay(gameView.getStage(), "Level Objectives", 460, (content, close) -> {
            Label titleLabel = new Label(title, skin(), "medium");
            titleLabel.setAlignment(Align.center);
            content.add(titleLabel).padBottom(14).row();

            String objective = "Break all the vases! Green vases contain plants, but normal vases might contain Zombies. Defeat them all to win.";
            Label objectiveLabel = new Label(objective, skin(), "default");
            objectiveLabel.setWrap(true);
            objectiveLabel.setAlignment(Align.center);
            content.add(objectiveLabel).width(380).padBottom(20).row();

            TextButton continueBtn = new TextButton("SMASH VASES", skin(), "green");
            continueBtn.addListener(new ClickListener() {
                @Override
                public void clicked(InputEvent event, float x, float y) {
                    close.run();
                    paused = false;
                }
            });
            content.add(continueBtn).width(240).height(50);
        });
    }

    // ---------------- منوی توقف (Pause) ----------------
    private void showPauseOverlay() {
        if (levelEnded) return;
        paused = true;
        Uimanager.showOverlay(gameView.getStage(), "GAME PAUSED", 420, (content, close) -> {
            TextButton resumeBtn = new TextButton("RESUME", skin(), "green");
            resumeBtn.addListener(new ClickListener() {
                @Override
                public void clicked(InputEvent event, float x, float y) {
                    close.run();
                    paused = false;
                }
            });
            TextButton restartBtn = new TextButton("RESTART", skin(), "brown");
            restartBtn.addListener(new ClickListener() {
                @Override
                public void clicked(InputEvent event, float x, float y) {
                    close.run();
                    restartLevel();
                }
            });
            TextButton saveExitBtn = new TextButton("SAVE AND EXIT", skin(), "purple");
            saveExitBtn.addListener(new ClickListener() {
                @Override
                public void clicked(InputEvent event, float x, float y) {
                    close.run();
                    saveAndExit();
                }
            });

            content.add(resumeBtn).width(260).height(48).padBottom(10).row();
            content.add(restartBtn).width(260).height(48).padBottom(10).row();
            content.add(saveExitBtn).width(260).height(48);
        });
    }

    private void restartLevel() {
        Chapter chapter = AdventureManager.getInstance().getCurrentChapter();
        Game currGame = gameData != null ? gameData.getCurrGame() : null;
        if (chapter == null || currGame == null) {
            Uimanager.setScreen(new GameChapterMenuView());
            return;
        }
        String command = "menu enter chapter -c " + chapter.getChapterName() + " -l " + currGame.getChapterLevel();
        new GameChaptersMenuController().enterChapter(command);
        Uimanager.setScreen(new VaseBreakerScreen(mainGame));
    }

    private void saveAndExit() {
        gameController.saveGame();
        Chapter chapter = AdventureManager.getInstance().getCurrentChapter();
        Uimanager.setScreen(chapter != null
            ? new com.workshop.views.ChapterLevelMapView(chapter)
            : new GameChapterMenuView());
    }

    // ---------------- منوی پایان بازی (برد/باخت) ----------------
    private void showEndOfLevelOverlay(boolean won) {
        levelEnded = true;
        paused = true;

        String title = won ? "LEVEL COMPLETE!" : "GAME OVER";
        String bodyText = won
            ? "All vases are broken and zombies defeated!"
            : "The zombies ate your brains!";

        Uimanager.showOverlay(gameView.getStage(), title, 440, (content, close) -> {
            Label bodyLabel = new Label(bodyText, skin(), "default");
            bodyLabel.setWrap(true);
            bodyLabel.setAlignment(Align.center);
            content.add(bodyLabel).width(380).padBottom(20).row();

            TextButton continueBtn = new TextButton(won ? "CONTINUE" : "BACK TO MAP", skin(), "green");
            continueBtn.addListener(new ClickListener() {
                @Override
                public void clicked(InputEvent event, float x, float y) {
                    close.run();
                    Chapter chapter = AdventureManager.getInstance().getCurrentChapter();
                    Uimanager.setScreen(chapter != null
                        ? new com.workshop.views.ChapterLevelMapView(chapter)
                        : new GameChapterMenuView());
                }
            });
            content.add(continueBtn).width(240).height(50).row();

            TextButton retryBtn = new TextButton("RETRY", skin(), "brown");
            retryBtn.addListener(new ClickListener() {
                @Override
                public void clicked(InputEvent event, float x, float y) {
                    close.run();
                    restartLevel();
                }
            });
            content.add(retryBtn).width(240).height(46).padTop(10);
        });
    }

    private Skin skin() {
        return Uimanager.getSkin();
    }

    @Override
    public void render(float delta) {
        float clampedDelta = Math.min(delta, 1 / 30f);

        // اجرای منطق اصلی بازی فقط زمانی که Pause یا پایان‌یافته نیست
        if (gameEngine != null && !paused && !levelEnded) {
            String frameMessages = gameEngine.update(clampedDelta);
            if (frameMessages != null && !frameMessages.isEmpty()) {
                gameView.showMessage(frameMessages.trim());
                String lower = frameMessages.toLowerCase();
                if (lower.contains("you won")) {
                    showEndOfLevelOverlay(true);
                } else if (lower.contains("you lose")) {
                    showEndOfLevelOverlay(false);
                }
            }
        }

        // متوقف کردن انیمیشن‌های داخلی و اکشن‌ها هنگام پاز
        float gameDelta = (paused || levelEnded) ? 0f : clampedDelta;

        // Stage همچنان آپدیت می‌شود تا دکمه‌های منو کار کنند
        if (paused || levelEnded) {
            gameView.getStage().act(clampedDelta);
        }

        handRefreshTimer += gameDelta;
        if (handRefreshTimer >= HAND_REFRESH_INTERVAL) {
            handRefreshTimer = 0f;
            refreshVaseHandRow();
        }

        gameView.render(gameData, gameDelta);
    }

    @Override
    public void resize(int width, int height) {
        if (gameView != null) gameView.resize(width, height);
    }

    @Override public void pause() {}
    @Override public void resume() {}

    @Override
    public void hide() {
        Gdx.input.setInputProcessor(null);
    }

    @Override
    public void dispose() {
        if (gameView != null) gameView.dispose();
    }
}
