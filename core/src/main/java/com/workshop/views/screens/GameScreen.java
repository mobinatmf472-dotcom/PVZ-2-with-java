package com.workshop.views.screens;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.InputMultiplexer;
import com.badlogic.gdx.Screen;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.scenes.scene2d.InputEvent;
import com.badlogic.gdx.scenes.scene2d.ui.*;
import com.badlogic.gdx.scenes.scene2d.utils.ClickListener;
import com.badlogic.gdx.utils.Align;
import com.workshop.Main;
import com.workshop.controllers.GameEngine;
import com.workshop.controllers.NpcDialogueController;
import com.workshop.controllers.menues.GameChaptersMenuController;
import com.workshop.controllers.menues.GameController;
import com.workshop.models.Game;
import com.workshop.models.gameChapters.AdventureManager;
import com.workshop.models.gameChapters.Chapter;
import com.workshop.models.gameModels.CurrentGameData;
import com.workshop.models.gameModels.enums.PlantType;
import com.workshop.views.GameChapterMenuView;
import java.util.ArrayList;
import java.util.List;
import com.workshop.views.GameView;
import com.workshop.views.Uimanager;
import com.workshop.views.inputHandlers.GameInputHandler;
import com.workshop.views.npc.NpcDialogueView;


public class GameScreen implements Screen {

    private final Main mainGame;

    private CurrentGameData gameData;
    private GameController gameController;
    private GameEngine gameEngine;
    private GameView gameView;
    private GameInputHandler inputHandler;

    private boolean paused = true;
    private boolean levelEnded = false;



    private NpcDialogueView npcDialogueView;
    private NpcDialogueController npcDialogueController;

    public GameScreen(Main main) {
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



        npcDialogueView = new NpcDialogueView(gameView.getPamPlayer());
        npcDialogueController = new NpcDialogueController(npcDialogueView);



        npcDialogueController.setOnFinished(() -> {
            paused = false;
            gameView.showReadySetPlant();
        });




        InputMultiplexer multiplexer = new InputMultiplexer();
        multiplexer.addProcessor(npcDialogueController);
        multiplexer.addProcessor(gameView.getStage());
        multiplexer.addProcessor(inputHandler);
        Gdx.input.setInputProcessor(multiplexer);


        Uimanager.setCurrentStage(gameView.getStage());



        gameView.setPauseClickListener(this::showPauseOverlay);
        showLevelStartOverlay();
    }


    private void showLevelStartOverlay() {
        paused = true;
        Chapter chapter = AdventureManager.getInstance().getCurrentChapter();
        Game currGame = gameData != null ? gameData.getCurrGame() : null;

        String title = (chapter != null)
                ? chapter.getChapterName() + " - Level " + (currGame != null ? currGame.getChapterLevel() : chapter.getCurrentLevel())
                : "Score Game";

        Uimanager.showOverlay(gameView.getStage(), "Level Objectives", 460, false, (content, close) -> {
            Label titleLabel = new Label(title, skin(), "medium");
            titleLabel.setAlignment(Align.center);
            content.add(titleLabel).padBottom(14).row();


            String objective = (currGame != null && !currGame.getWaves().isEmpty())
                    ? "Defeat all zombies across " + currGame.getWaves().size() + " waves before they reach your house!"
                    : "Defeat all the zombies before they reach your house!";
            Label objectiveLabel = new Label(objective, skin(), "default");
            objectiveLabel.setWrap(true);
            objectiveLabel.setAlignment(Align.center);
            content.add(objectiveLabel).width(380).padBottom(20).row();

            TextButton continueBtn = new TextButton("CONTINUE", skin(), "green");
            continueBtn.addListener(new ClickListener() {
                @Override
                public void clicked(InputEvent event, float x, float y) {
                    close.run();



                    if (!npcDialogueController.startIfNeeded(gameData)) {
                        paused = false;

                        gameView.showReadySetPlant();
                    }
                }
            });
            content.add(continueBtn).width(220).height(50);
        });
    }


    private void showPauseOverlay() {
        if (levelEnded) return;
        paused = true;

        com.workshop.views.ui.PauseMenu.show(gameView.getStage(),
                "Don't let the zombies reach your house",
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





        List<PlantType> previouslyChosenPlants = gameData != null ? gameData.getChosenPlants() : null;




        int initialSunAmount = gameData != null ? gameData.getInitialSunAmount() : 50;

        String command = "menu enter chapter -c " + chapter.getChapterName() + " -l " + currGame.getChapterLevel();
        String result = new GameChaptersMenuController().enterChapter(command);
        System.out.println(result);

        CurrentGameData newGameData = CurrentGameData.getCurrentGameData();
        if (newGameData != null) {
            if (previouslyChosenPlants != null) {
                newGameData.setChosenPlants(new ArrayList<>(previouslyChosenPlants));
            }
            newGameData.setSunAmount(initialSunAmount);
            newGameData.setInitialSunAmount(initialSunAmount);
        }

        Uimanager.setScreen(new GameScreen(mainGame));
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
                ? "You defended your lawn and cleared this level!"
                : "The zombies made it to your house...";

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


        boolean simulationRunning = gameEngine != null && !paused && !levelEnded && !npcDialogueController.isDialogueActive();

        if (simulationRunning) {
            String frameMessages = gameEngine.update(clampedDelta);
            if (frameMessages != null && !frameMessages.isEmpty()) {
                gameView.showMessage(frameMessages.trim());
                String lower = frameMessages.toLowerCase();
                boolean isEndOfLevelMessage = lower.contains("you won") || lower.contains("you lose");
                if (isEndOfLevelMessage) {
                    gameView.showMessage(frameMessages.trim());
                } else {
                    gameView.showMessage(frameMessages.trim(), Color.RED);
                }
                if (lower.contains("you won")) {
                    showEndOfLevelOverlay(true);
                } else if (lower.contains("you lose")) {
                    showEndOfLevelOverlay(false);
                }
            }




            String scoreAnnouncement = gameEngine.consumeScoreAnnouncement();
            if (scoreAnnouncement != null && !scoreAnnouncement.isEmpty()) {
                gameView.showAnnouncement(scoreAnnouncement.trim());
            }




            if (com.workshop.models.gameModels.CurrentGameData.consumeCollectPlantFoodMessage()) {
                gameView.showMessage("Collect plantfood!", Color.WHITE);
            }
        }



        float gameDelta = (paused || levelEnded) ? 0f : clampedDelta;



        if (paused || levelEnded) {
            gameView.getStage().act(clampedDelta);
        }




        gameView.render(gameData, simulationRunning ? clampedDelta : 0f);


        npcDialogueView.render(clampedDelta);
    }


    @Override
    public void resize(int width, int height) {
        if (gameView != null) {
            gameView.resize(width, height);
        }
        if (npcDialogueView != null) {
            npcDialogueView.resize(width, height);
        }
    }

    @Override public void pause() {}
    @Override public void resume() {}

    @Override
    public void hide() {
        Gdx.input.setInputProcessor(null);
    }

    @Override
    public void dispose() {
        if (gameView != null) {
            gameView.dispose();
        }
        if (npcDialogueView != null) {
            npcDialogueView.dispose();
        }
    }
}
