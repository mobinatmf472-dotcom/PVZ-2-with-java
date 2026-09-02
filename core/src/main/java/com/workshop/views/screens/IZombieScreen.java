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
import com.workshop.models.gameModels.enums.ZombieType;
import com.workshop.views.GameChapterMenuView;
import com.workshop.views.GameView;
import com.workshop.views.Uimanager;
import com.workshop.views.inputHandlers.GameInputHandler;
import com.workshop.views.pam.CreatureAssets;
import com.workshop.views.pam.PamActor;
import com.workshop.views.pam.PamAssets;
import com.workshop.views.ui.UiFonts;

public class IZombieScreen implements Screen {

    private final Main mainGame;

    private CurrentGameData gameData;
    private GameController gameController;
    private GameEngine gameEngine;
    private GameView gameView;
    private GameInputHandler inputHandler;

    private Table zombieHandRow;
    private float handRefreshTimer = 0f;
    private static final float HAND_REFRESH_INTERVAL = 0.5f;

    private boolean paused = true;
    private boolean levelEnded = false;

    public IZombieScreen(Main main) {
        mainGame = main;
    }

    @Override
    public void show() {
        gameData = CurrentGameData.getCurrentGameData();
        gameView = new GameView();
        gameController = new GameController();

        inputHandler = new GameInputHandler(gameController, gameView);
        gameView.setInputHandler(inputHandler);
        gameView.setIZombieZombieCursorFn(() ->
            inputHandler.getMode() == GameInputHandler.Mode.ZOMBIE_HAND
                ? inputHandler.getSelectedZombieType() : null);

        gameView.setPauseClickListener(this::showPauseOverlay);

        gameView.setToolButtonsVisible(false);
        gameView.setRedLineForced(true);

        if (gameData != null && gameData.getCurrGame() != null) {
            gameEngine = new GameEngine(gameData.getCurrGame());
            gameController.setGameEngine(gameEngine);
        }

        InputMultiplexer multiplexer = new InputMultiplexer();
        multiplexer.addProcessor(gameView.getStage());
        multiplexer.addProcessor(inputHandler);
        Gdx.input.setInputProcessor(multiplexer);

        Uimanager.setCurrentStage(gameView.getStage());

        addZombieHandRow();
        addExitButton();

        showLevelStartOverlay();
    }

    private void addZombieHandRow() {
        zombieHandRow = new Table();
        Table wrapper = new Table();
        wrapper.setFillParent(true);
        wrapper.bottom();
        wrapper.add(zombieHandRow).padBottom(14);
        gameView.getStage().addActor(wrapper);
        refreshZombieHandRow();
    }

    private void refreshZombieHandRow() {
        if (gameData == null) return;
        zombieHandRow.clearChildren();
        Skin skin = Uimanager.getSkin();

        ZombieType[] availableZombies = {
            ZombieType.DEFAULT, ZombieType.BUCKET_HEAD, ZombieType.ALLSTAR, ZombieType.KING, ZombieType.DODO
        };

        for (ZombieType zombie : availableZombies) {
            int price = com.workshop.models.gameStrategies.miniGames.IZombie.getZombiePrice(zombie);
            boolean selected = inputHandler.getMode() == GameInputHandler.Mode.ZOMBIE_HAND
                && inputHandler.getSelectedZombieType() == zombie;
            boolean affordable = gameData.getSunAmount() >= price;

            Table card = new Table();
            card.setBackground(skin.getDrawable(
                selected ? "image_ui_if_bundle_reward1_bg_10" : "image_ui_dialog_asset_inner_bkgd_10"));
            if (!affordable) card.setColor(new com.badlogic.gdx.graphics.Color(0.5f, 0.5f, 0.5f, 1f));

            CreatureAssets.PamRef ref = CreatureAssets.forZombie(zombie);
            if (PamAssets.isEnabled() && ref != null) {
                float iconSz = selected ? 68f : 48f;
                card.add(new PamActor(ref, "idle")).size(iconSz, iconSz).row();
            } else {
                Label l = new Label(zombie.name(), skin, "default");
                l.setFontScale(selected ? 0.72f : 0.55f);
                card.add(l).width(selected ? 80 : 60).row();
            }
            Label priceLabel = new Label(String.valueOf(price), skin, "secondary");
            card.add(priceLabel);

            card.addListener(new ClickListener() {
                @Override
                public void clicked(InputEvent event, float x, float y) {
                    if (!paused && !levelEnded) {
                        inputHandler.selectZombieHandZombie(zombie);
                    }
                }
            });
            zombieHandRow.add(card).size(selected ? 88 : 64, selected ? 102 : 76).pad(4);
        }
    }

    private void addExitButton() {
        Skin skin = Uimanager.getSkin();
        Table wrapper = new Table();
        wrapper.setFillParent(true);
        wrapper.top();
        ImageButton exitButton = new ImageButton(skin, "previous");
        exitButton.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                showPauseOverlay();
            }
        });
        Table headerRow = new Table();
        headerRow.add(exitButton).size(56).left().pad(16);
        headerRow.add(new Label("I, ZOMBIE", skin, "big_outline")).expandX().center();
        headerRow.add().width(56 + 32);
        wrapper.add(headerRow).fillX();
        gameView.getStage().addActor(wrapper);
    }

    private void showLevelStartOverlay() {
        paused = true;
        Chapter chapter = AdventureManager.getInstance().getCurrentChapter();
        Game currGame = gameData != null ? gameData.getCurrGame() : null;

        String title = (chapter != null)
            ? chapter.getChapterName() + " - Level "
              + (currGame != null ? currGame.getChapterLevel() : chapter.getCurrentLevel())
            : "I, ZOMBIE";

        Uimanager.showOverlay(gameView.getStage(), "Level Objectives", 460, false, (content, close) -> {
            Label titleLabel = new Label(title, skin(), "medium");
            titleLabel.setAlignment(Align.center);
            content.add(titleLabel).padBottom(14).row();

            String objective = "You are the Zombies! Place zombies using sun to destroy all plants "
                + "and eat the brains.";
            Label objectiveLabel = new Label(objective, skin(), "default");
            objectiveLabel.setWrap(true);
            objectiveLabel.setAlignment(Align.center);
            content.add(objectiveLabel).width(380).padBottom(20).row();

            TextButton continueBtn = new TextButton("START EATING", skin(), "green");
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

    private void showPauseOverlay() {
        if (levelEnded) return;
        paused = true;

        com.workshop.views.ui.PauseMenu.show(gameView.getStage(),
            "Plant the zombies and eat all the brains",
            () -> paused = false,
            this::restartLevel,
            this::saveAndExit);
    }

    private void restartLevel() {
        Chapter chapter = AdventureManager.getInstance().getCurrentChapter();
        Game currGame = gameData != null ? gameData.getCurrGame() : null;
        if (chapter == null || currGame == null) {
            Uimanager.setScreen(new GameChapterMenuView());
            return;
        }
        String command = "menu enter chapter -c " + chapter.getChapterName() + " -l " + currGame.getChapterLevel();
        String result = new GameChaptersMenuController().enterChapter(command);
        System.out.println(result);
        Uimanager.setScreen(new IZombieScreen(mainGame));
    }

    private void saveAndExit() {
        String result = gameController.saveGame();
        System.out.println(result);
        Chapter chapter = AdventureManager.getInstance().getCurrentChapter();
        Uimanager.setScreen(chapter != null
            ? new com.workshop.views.ChapterLevelMapView(chapter)
            : new GameChapterMenuView());
    }

    private void showEndOfLevelOverlay(boolean won) {
        levelEnded = true;
        paused = true;

        String title = won ? "LEVEL COMPLETE!" : "GAME OVER";
        String bodyText = won
            ? "You destroyed the plants and ate the brains!"
            : "You ran out of sun and zombies...";

        Uimanager.showOverlay(gameView.getStage(), title, 440, false, (content, close) -> {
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

        float gameDelta = (paused || levelEnded) ? 0f : clampedDelta;

        if (paused || levelEnded) {
            gameView.getStage().act(clampedDelta);
        }

        handRefreshTimer += gameDelta;
        if (handRefreshTimer >= HAND_REFRESH_INTERVAL) {
            handRefreshTimer = 0f;
            refreshZombieHandRow();
        }

        updateBrainIndicators();
        gameView.render(gameData, gameDelta);
    }

    private void updateBrainIndicators() {
        if (gameView == null || gameData == null || gameData.getCurrGame() == null) return;
        if (gameData.getCurrGame().getGameStrategy()
            instanceof com.workshop.models.gameStrategies.miniGames.IZombie strategy) {
            gameView.setBrainRowStates(strategy.getBrainsEaten());
        }
    }

    @Override
    public void resize(int width, int height) {
        if (gameView != null) gameView.resize(width, height);
    }

    @Override public void pause() {}
    @Override public void resume() {}

    @Override
    public void hide() {
        if (com.workshop.models.multiplayer.MatchSession.isInMatch()) {
            com.workshop.net.ServerApi.leaveMatch();
            com.workshop.models.multiplayer.MatchSession.clearCurrent();
        }
        Gdx.input.setInputProcessor(null);
    }

    @Override
    public void dispose() {
        if (gameView != null) gameView.dispose();
    }
}
