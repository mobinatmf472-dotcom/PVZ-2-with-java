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
import com.workshop.models.gameModels.entities.bowlingWallNut.BigWallNut;
import com.workshop.models.gameModels.entities.bowlingWallNut.BowlingWallNut;
import com.workshop.models.gameModels.entities.bowlingWallNut.ExplotionalWallNut;
import com.workshop.models.gameModels.enums.PlantType;
import com.workshop.models.gameStrategies.miniGames.WallNutBowling;
import com.workshop.views.GameChapterMenuView;
import com.workshop.views.GameView;
import com.workshop.views.Uimanager;
import com.workshop.views.inputHandlers.GameInputHandler;
import com.workshop.views.pam.CreatureAssets;
import com.workshop.views.pam.PamActor;
import com.workshop.views.pam.PamAssets;

import java.util.List;

public class WallNutBowlingScreen implements Screen {

    private Main mainGame;

    private CurrentGameData gameData;
    private GameController gameController;
    private GameEngine gameEngine;
    private GameView gameView;
    private GameInputHandler inputHandler;

    private Table conveyorBeltTable;
    private float conveyorRefreshTimer = 0f;
    private Skin skin;

    private boolean paused = true;   // توقف اولیه تا تایید منوی شروع
    private boolean levelEnded = false;

    // کانستراکتور با پشتیبانی از شیء Main
    public WallNutBowlingScreen(Main main) {
        this.mainGame = main;
    }

    // کانستراکتور بدون آرگومان برای سازگاری در صورت نیاز
    public WallNutBowlingScreen() {
    }

    @Override
    public void show() {
        gameData = CurrentGameData.getCurrentGameData();
        gameController = new GameController();
        gameView = new GameView();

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

        skin = Uimanager.getSkin();

        // اتصال دکمه‌ی استاندارد پاز در بازی
        gameView.setPauseClickListener(this::showPauseOverlay);

        addExitButton();
        addConveyorBelt();

        // نمایش منوی اهداف در شروع مینی‌گیم
        showLevelStartOverlay();
    }

    // ---------------- منوی شروع مرحله (اهداف) ----------------
    private void showLevelStartOverlay() {
        paused = true;

        String title = "Wall-nut Bowling";
        String objective = "Defeat all the zombies before they reach your house by rolling wall-nuts!";

        Uimanager.showOverlay(gameView.getStage(), "Level Objectives", 460, (content, close) -> {
            Label titleLabel = new Label(title, skin, "medium");
            titleLabel.setAlignment(Align.center);
            content.add(titleLabel).padBottom(14).row();

            Label objectiveLabel = new Label(objective, skin, "default");
            objectiveLabel.setWrap(true);
            objectiveLabel.setAlignment(Align.center);
            content.add(objectiveLabel).width(380).padBottom(20).row();

            TextButton continueBtn = new TextButton("START BOWLING", skin, "green");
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
            TextButton resumeBtn = new TextButton("RESUME", skin, "green");
            resumeBtn.addListener(new ClickListener() {
                @Override
                public void clicked(InputEvent event, float x, float y) {
                    close.run();
                    paused = false;
                }
            });
            TextButton restartBtn = new TextButton("RESTART", skin, "brown");
            restartBtn.addListener(new ClickListener() {
                @Override
                public void clicked(InputEvent event, float x, float y) {
                    close.run();
                    restartLevel();
                }
            });
            TextButton saveExitBtn = new TextButton("SAVE AND EXIT", skin, "purple");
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
        System.out.println(new GameChaptersMenuController().enterChapter(command));
        Uimanager.setScreen(new WallNutBowlingScreen(mainGame));
    }

    private void saveAndExit() {
        System.out.println(gameController.saveGame());
        System.out.println(gameController.exitGameMenu());
        Chapter chapter = AdventureManager.getInstance().getCurrentChapter();
        Uimanager.setScreen(chapter != null
            ? new com.workshop.views.ChapterLevelMapView(chapter)
            : new GameChapterMenuView());
    }

    // ---------------- منوی برد/باخت ----------------
    private void showEndOfLevelOverlay(boolean won) {
        levelEnded = true;
        paused = true;

        String title = won ? "BOWLING COMPLETE!" : "GAME OVER";
        String bodyText = won
            ? "You rolled your way to victory!"
            : "The zombies made it past the red line...";

        Uimanager.showOverlay(gameView.getStage(), title, 440, (content, close) -> {
            Label bodyLabel = new Label(bodyText, skin, "default");
            bodyLabel.setWrap(true);
            bodyLabel.setAlignment(Align.center);
            content.add(bodyLabel).width(380).padBottom(20).row();

            TextButton continueBtn = new TextButton(won ? "CONTINUE" : "BACK TO MAP", skin, "green");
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

            TextButton retryBtn = new TextButton("RETRY", skin, "brown");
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

    // ---------------- دکمه‌ی خروج + عنوان بازی (متصل به پاز) ----------------
    private void addExitButton() {
        Table wrapper = new Table();
        wrapper.setFillParent(true);
        wrapper.top();
        ImageButton exitButton = new ImageButton(skin, "previous");
        exitButton.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                // جای خروج مستقیم، منوی پاز را باز می‌کند تا روند یکدستی با صفحه اصلی داشته باشد
                showPauseOverlay();
            }
        });
        Table headerRow = new Table();
        headerRow.add(exitButton).size(56).left().pad(16);
        headerRow.add(new Label("WALL-NUT BOWLING", skin, "big_outline")).expandX().center();
        headerRow.add().width(56 + 32);
        wrapper.add(headerRow).fillX();
        gameView.getStage().addActor(wrapper);
    }

    // ---------------- نوار نقاله (پایین صفحه) ----------------
    private void addConveyorBelt() {
        conveyorBeltTable = new Table();
        Table wrapper = new Table();
        wrapper.setFillParent(true);
        wrapper.bottom().padBottom(15);
        wrapper.add(conveyorBeltTable);
        gameView.getStage().addActor(wrapper);
        refreshConveyorBelt();
    }

    private void refreshConveyorBelt() {
        conveyorBeltTable.clearChildren();
        if (gameData == null || gameData.getCurrGame() == null) return;
        if (!(gameData.getCurrGame().getGameStrategy() instanceof WallNutBowling)) return;

        WallNutBowling strategy = (WallNutBowling) gameData.getCurrGame().getGameStrategy();
        List<BowlingWallNut> conveyorBelt = strategy.getConveyorBelt();

        if (conveyorBelt.isEmpty()) {
            conveyorBeltTable.add(new Label("Conveyor belt is empty!", skin, "secondary")).pad(10);
            return;
        }

        for (int i = 0; i < conveyorBelt.size(); i++) {
            final int index = i;
            BowlingWallNut nut = conveyorBelt.get(i);
            boolean selected = inputHandler.getMode() == GameInputHandler.Mode.CONVEYOR_ITEM
                && inputHandler.getSelectedConveyorIndex() == index;

            Table card = new Table();
            // تغییر پس‌زمینه برای آیتم‌های انتخاب‌شده
            String bgDrawable = selected ? "image_ui_dialog_asset_inner_bkgd_10" : "image_ui_dialog_asset_inner_bkgd_10";
            card.setBackground(skin.getDrawable(bgDrawable));
            if (selected) card.setColor(0.8f, 1f, 0.8f, 1f);

            PlantType visualType = nut instanceof BigWallNut ? PlantType.TALL_NUT : PlantType.WALL_NUT;
            CreatureAssets.PamRef ref = CreatureAssets.forPlant(visualType);
            if (PamAssets.isEnabled() && ref != null) {
                PamActor actor = new PamActor(ref.path, ref.clip);
                if (nut instanceof ExplotionalWallNut) {
                    card.setColor(new com.badlogic.gdx.graphics.Color(1f, 0.55f, 0.35f, 1f));
                }
                card.add(actor).size(nut instanceof BigWallNut ? 60 : 48,
                    nut instanceof BigWallNut ? 60 : 48).row();
            } else {
                Label l = new Label(nut.getClass().getSimpleName().replace("Bowling", ""), skin, "default");
                l.setFontScale(0.55f);
                card.add(l).width(80).row();
            }

            if (nut instanceof ExplotionalWallNut) {
                card.add(new Label("BOOM!", skin, "secondary")).padTop(2);
            } else if (nut instanceof BigWallNut) {
                card.add(new Label("BIG", skin, "secondary")).padTop(2);
            }

            card.addListener(new ClickListener() {
                @Override
                public void clicked(InputEvent event, float x, float y) {
                    if (!paused && !levelEnded) {
                        inputHandler.selectConveyorItem(index);
                        refreshConveyorBelt();
                    }
                }
            });
            conveyorBeltTable.add(card).pad(5).width(90).height(100);
        }
    }

    @Override
    public void render(float delta) {
        float clampedDelta = Math.min(delta, 1 / 30f);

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

            conveyorRefreshTimer += clampedDelta;
            if (conveyorRefreshTimer >= 0.5f) {
                refreshConveyorBelt();
                conveyorRefreshTimer = 0f;
            }
        }

        float gameDelta = (paused || levelEnded) ? 0f : clampedDelta;

        if (paused || levelEnded) {
            gameView.getStage().act(clampedDelta);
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
