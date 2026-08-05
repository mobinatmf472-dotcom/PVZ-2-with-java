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
    private int tick;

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

    public String run() {
        StringBuilder result = new StringBuilder();
        while (tick > 0) {
            setUpSurround();
            GameStrategy gameStrategy = game.getGameStrategy();
            // do we win
            if (gameStrategy != null && gameStrategy.checkWining()) {
                result.append("you won\n");
                result.append(QuestService.onLevelWon(game));
                result.append(MioPointService.finalizeRun());
                finishLevelWithoutSavingGame();
                return result.toString();
            }
            // losing condition in special levels
            if (gameStrategy != null && !(gameStrategy instanceof IZombie)) {
                String loseReason = gameStrategy.checkLosing();
                if (loseReason != null) {
                    result.append(loseReason).append("\n");
                    result.append("you lose\n");
                    com.workshop.services.QuestService.onLevelLost();
                    result.append(MioPointService.finalizeRun());
                    finishLevelWithoutSavingGame();
                    return result.toString();
                }
            }
            // timer of the timed war
            if (game.getSpecialLevelType() == SpecialLevelType.TIMED_WAR) {
                result.append(getTimedWarStatus());
            }
            // check the winning or losing in IZombie minigame
            if (gameStrategy instanceof IZombie) {
                String zombieResult = checkIZombieResult((IZombie) gameStrategy, result);
                if (zombieResult != null) return zombieResult;
            }
            // update the game according to its strategies
            String tickResult = runOneTick(gameStrategy);
            if (tickResult != null) { result.append(tickResult); return result.toString(); }
            tick--;
            tick--;
        }
        return result.toString();
    }

    public int getTick() { return tick; }
    public void setTick(int tick) { this.tick = tick; }
    public void setGame(Game game) { this.game = game; this.collisionService = new CollisionService(game); }

    private void finishLevelWithoutSavingGame() {
        try {
            Player player = GeneralApp.getCurrentPlayer();
            Chapter chapter = AdventureManager.getInstance().getCurrentChapter();
            // Score game: no adventure progress - only games-played and the MioPoint record are persisted
            if (game != null && game.isScoreGame()) {
                if (player != null) player.increaseGamesPlayed();
            }
            else if (player != null && chapter != null && game != null) {
                new PlayerSessionService().clearSavedGame(player, chapter.getChapterName(), game.getChapterLevel());
                player.increaseGamesPlayed();
                if (!game.isGameOver()) {
                    player.increaseLevelsPassed();

                    // if over 100 -> minigame
                    if (game.getChapter() > 100) {
                        com.workshop.models.gameChapters.miniGameChapters.MiniGameManager.getInstance()
                                .completeCurrentMiniGameLevel();
                    } else {
                        // update the progress in main game
                        player.recordLevelCompletion(chapter.getChapterNumber(), game.getChapterLevel());
                        com.workshop.models.gameChapters.AdventureManager.getInstance().completeCurrentLevel();
                        new com.workshop.services.AdventureProgressService().saveAdventureProgressToPlayer();
                    }
                }

                new com.workshop.services.PlayerSessionService().clearSavedGame(player, chapter.getChapterName(),
                        game.getChapterLevel());
                player.increaseGamesPlayed();
                new com.workshop.services.PlayerSessionService().persistCurrentPlayer();
            }
            new PlayerSessionService().persistCurrentPlayer();
        } catch (Exception exception) {
            System.err.println("[Warning] Failed to persist player after level finished: " + exception.getMessage());
        }

        if (GeneralApp.getInstance() != null) {
            GeneralApp.getInstance().setCurrentGameData(null);
            // get back to its upper menu
            if (game != null && game.getChapter() > 100) {
                GeneralApp.getInstance().setCurrentMenu(MenuMode.MINI_GAME_MENU);
            } else {
                GeneralApp.getInstance().setCurrentMenu(MenuMode.GAME_CHAPTER_MENU);
            }
        }
    }

    private String checkIZombieResult(IZombie iZombie, StringBuilder result) {
        if (((GameStrategy) iZombie).checkWining()) {
            result.append("you won\n");
            result.append(QuestService.onLevelWon(game));
            finishLevelWithoutSavingGame();
            return result.toString();
        }
        if (GeneralApp.getCurrentGameData().getSunAmount() == 0 &&
                GeneralApp.getCurrentGameData().getZombies().isEmpty()) {
            result.append("you lose\n");
            com.workshop.services.QuestService.onLevelLost();
            finishLevelWithoutSavingGame();
            return result.toString();
        }
        return null;
    }
    private void advanceTick() {
        CurrentGameData.getCurrentGameData().cleanupDeadEntities();
        CurrentGameData.getCurrentGameData().setElapsedTick(
                CurrentGameData.getCurrentGameData().getElapsedTick() + 1);
    }
    private String getTimedWarStatus() {
        CurrentGameData timedData = GeneralApp.getInstance().getCurrentGameData();
        if (timedData == null || timedData.getElapsedTick() % 10 != 0) return "";
        int remainingTicks = Math.max(0, game.getTimedWarDurationTicks() - timedData.getElapsedTick());
        return "[Timed War] killed: " + timedData.getKilledZombies()
                + "/" + game.getTimedWarTargetKills()
                + " | time left: " + (remainingTicks / 10) + "s\n";
    }

    private String runOneTick(GameStrategy gameStrategy) {
        StringBuilder tickSb = new StringBuilder();
        if (gameStrategy != null) {
            String sunResult = gameStrategy.sunMaking();
            if (sunResult != null) tickSb.append(sunResult);
            gameStrategy.onTick();
            gameStrategy.handleSurroundingEffect();
            String spawnResult = gameStrategy.spawnZombies();
            if (spawnResult != null) tickSb.append(spawnResult);
        }
        tickSb.append(CurrentGameData.drainMessages());
        tickSb.append(game.update());
        tickSb.append(CurrentGameData.drainMessages());
        if (collisionService == null) collisionService = new CollisionService(game);
        collisionService.updateCollisions();
        tickSb.append(collisionService.updateLawnMowers());
        tickSb.append(CurrentGameData.drainMessages());
        if (game.isGameOver()) {
            tickSb.append("you lose\n");
            com.workshop.services.QuestService.onLevelLost();
            tickSb.append(MioPointService.finalizeRun());
            finishLevelWithoutSavingGame();
            return tickSb.toString();
        }
        advanceTick();
        return null;
    }
}
