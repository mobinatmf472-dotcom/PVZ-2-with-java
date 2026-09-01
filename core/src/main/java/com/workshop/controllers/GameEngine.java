package com.workshop.controllers;

import com.workshop.models.Game;
import com.workshop.models.GeneralApp;
import com.workshop.models.Player;
import com.workshop.models.enums.MenuMode;
import com.workshop.models.gameChapters.AdventureManager;
import com.workshop.models.gameChapters.Chapter;
import com.workshop.models.gameChapters.miniGameChapters.MiniGameManager;
import com.workshop.models.gameModels.CurrentGameData;
import com.workshop.models.gameStrategies.GameStrategy;
import com.workshop.models.gameModels.enums.SpecialLevelType;
import com.workshop.models.gameStrategies.miniGames.IZombie;
import com.workshop.services.*;

public class GameEngine {
    private Game game;
    private CollisionService collisionService;

    public GameEngine(Game game) {
        this.game = game;
    }

    public void setUpSurround() {
        // set up surround before the game once
        if (game != null && !game.isSurroundingSetUp()) {
            if (game.getGameStrategy() != null) {
                game.getGameStrategy().setUpSurrounding();
            }
            game.setSurroundingSetUp(true);
        }
    }

    public String update(float delta) {
        setUpSurround();
        GameStrategy gameStrategy = game.getGameStrategy();

        if (gameStrategy != null && gameStrategy.checkWining()) {
            String result = "you won\n" + QuestService.onLevelWon(game) + MioPointService.finalizeRun();
            finishLevelWithoutSavingGame();
            return result;
        }
        if (gameStrategy != null && !(gameStrategy instanceof IZombie)) {
            String loseReason = gameStrategy.checkLosing();
            if (loseReason != null) {
                String result = loseReason + "\nyou lose\n";
                com.workshop.services.QuestService.onLevelLost();
                result += MioPointService.finalizeRun();
                finishLevelWithoutSavingGame();
                return result;
            }
        }

        StringBuilder result = new StringBuilder();
        if (gameStrategy instanceof IZombie) {
            String zombieResult = checkIZombieResult((IZombie) gameStrategy, result);
            if (zombieResult != null) return zombieResult;
        }

        String stepResult = stepFrame(gameStrategy, delta);
        if (stepResult != null) {
            result.append(stepResult);
        }
        return result.toString();
    }

    public void setGame(Game game) { this.game = game; this.collisionService = new CollisionService(game); }

    public String consumeScoreAnnouncement() {
        return com.workshop.services.MioPointService.consumeAnnouncement();
    }

    private void finishLevelWithoutSavingGame() {
        try {
            Player player = GeneralApp.getCurrentPlayer();
            Chapter chapter = AdventureManager.getInstance().getCurrentChapter();
            if (game != null && game.isScoreGame()) {
                if (player != null) player.increaseGamesPlayed();
            }
            else if (player != null && chapter != null && game != null) {

                new PlayerSessionService().clearSavedGame(player, chapter.getChapterName(),
                    game.getChapterLevel(), false);
                player.increaseGamesPlayed();
                if (!game.isGameOver()) {
                    player.increaseLevelsPassed();

                    if (game.getChapter() > 100) {
                        com.workshop.models.gameChapters.miniGameChapters.MiniGameManager.getInstance()
                                .completeCurrentMiniGameLevel();
                    } else {

                        player.recordLevelCompletion(chapter.getChapterNumber(), game.getChapterLevel());
                        com.workshop.models.gameChapters.AdventureManager.getInstance().completeCurrentLevel();
                        new com.workshop.services.AdventureProgressService().saveAdventureProgressToPlayer();
                    }
                }
            }

            new PlayerSessionService().persistCurrentPlayerAsync();
        } catch (Exception exception) {
            System.err.println("[Warning] Failed to persist player after level finished: " + exception.getMessage());
        }

        if (GeneralApp.getInstance() != null) {
            GeneralApp.getInstance().setCurrentGameData(null);

        }
    }

    private String checkIZombieResult(IZombie iZombie, StringBuilder result) {
        if (((GameStrategy) iZombie).checkWining()) {
            result.append("you won\n");
            result.append(QuestService.onLevelWon(game));
            finishLevelWithoutSavingGame();
            return result.toString();
        }

        CurrentGameData gameData = (game != null) ? game.getCurrentGameData() : null;

        if (gameData != null) {

            String loseReason = ((GameStrategy) iZombie).checkLosing();
            if (loseReason != null) {
                result.append(loseReason).append("\n");
                result.append("you lose\n");
                com.workshop.services.QuestService.onLevelLost();
                finishLevelWithoutSavingGame();
                return result.toString();
            }
        }
        return null;
    }
    private void advanceElapsedTime(float delta) {

        CurrentGameData currentGameData = game.getCurrentGameData();
        if (currentGameData == null) return;
        currentGameData.cleanupDeadEntities();
        currentGameData.setElapsedTime(currentGameData.getElapsedTime() + delta);
    }

    private String stepFrame(GameStrategy gameStrategy, float delta) {
        StringBuilder frameSb = new StringBuilder();
        String waveAnnouncement = null;
        if (gameStrategy != null) {
            gameStrategy.sunMaking();
            gameStrategy.onTick(delta);
            gameStrategy.handleSurroundingEffect(delta);
            gameStrategy.spawnZombies();

            waveAnnouncement = gameStrategy.consumeWaveAnnouncement();
        }
        frameSb.append(CurrentGameData.drainMessages());
        game.update(delta);
        frameSb.append(CurrentGameData.drainMessages());
        if (collisionService == null) collisionService = new CollisionService(game);
        collisionService.updateCollisions();
        collisionService.updateLawnMowers();
        frameSb.append(CurrentGameData.drainMessages());
        if (game.isGameOver()) {
            frameSb.append("you lose\n");
            com.workshop.services.QuestService.onLevelLost();
            frameSb.append(MioPointService.finalizeRun());
            finishLevelWithoutSavingGame();
            return frameSb.toString();
        }
        advanceElapsedTime(delta);

        if (waveAnnouncement != null && !waveAnnouncement.isEmpty()) {
            return waveAnnouncement;
        }
        return null;
    }
}
