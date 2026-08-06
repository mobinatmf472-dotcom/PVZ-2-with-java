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
    // Fixed simulation step (seconds) used by the legacy "advance time" terminal
    // command so that discrete-step behavior (wave triggers, cooldown ticks,
    // etc.) stays identical to the old tick-based simulation. 10 steps = 1 second.
    private static final float FIXED_STEP = 1f / Game.TICKS_PER_SECOND;

    private Game game;
    private CollisionService collisionService;
    // Remaining simulation time (seconds) requested by the legacy "advance time"
    // command. Replaces the old integer `tick` countdown.
    private float remainingSeconds;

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

    // Legacy/debug entry point used by the terminal "advance time" command.
    // It steps the simulation forward in fixed FIXED_STEP (0.1s == 1 tick)
    // increments until `remainingSeconds` is exhausted, which reproduces the
    // exact discrete-step behavior the terminal test-suite relies on.
    // (This also fixes the original bug where the countdown was decremented
    // twice per loop iteration.)
    public String run() {
        StringBuilder result = new StringBuilder();
        while (remainingSeconds > 0f) {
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
            // update the game according to its strategies, one fixed step at a time
            String stepResult = stepFrame(gameStrategy, FIXED_STEP);
            if (stepResult != null) { result.append(stepResult); return result.toString(); }
            remainingSeconds -= FIXED_STEP;
        }
        return result.toString();
    }

    /**
     * libGDX-facing per-frame entry point: call this once per render() with the
     * real elapsed time (e.g. Gdx.graphics.getDeltaTime()) to advance the game
     * continuously in sync with the actual frame rate, instead of discrete ticks.
     */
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
        if (game.getSpecialLevelType() == SpecialLevelType.TIMED_WAR) {
            result.append(getTimedWarStatus());
        }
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

    /** Advances the requested number of seconds using the debug/terminal fixed-step loop. */
    public void advanceBySeconds(float seconds) {
        this.remainingSeconds = seconds;
    }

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
    private void advanceElapsedTime(float delta) {
        CurrentGameData.getCurrentGameData().cleanupDeadEntities();
    }

    private int lastReportedWholeSecond = -1;

    private String getTimedWarStatus() {
        CurrentGameData timedData = GeneralApp.getInstance().getCurrentGameData();
        if (timedData == null) return "";
        int wholeSecond = (int) timedData.getElapsedTime();
        if (wholeSecond == lastReportedWholeSecond) return "";
        lastReportedWholeSecond = wholeSecond;
        float remainingSeconds = Math.max(0f, game.getTimedWarDurationSeconds() - timedData.getElapsedTime());
        return "[Timed War] killed: " + timedData.getKilledZombies()
                + "/" + game.getTimedWarTargetKills()
                + " | time left: " + (int) remainingSeconds + "s\n";
    }

    /**
     * Advances the whole simulation by `delta` seconds: strategy hooks, entity
     * updates, collisions, and lawn mowers. This is the shared body used by
     * both the legacy fixed-step `run()` loop and the new per-frame `update(delta)`.
     */
    private String stepFrame(GameStrategy gameStrategy, float delta) {
        StringBuilder frameSb = new StringBuilder();
        if (gameStrategy != null) {
            String sunResult = gameStrategy.sunMaking();
            if (sunResult != null) frameSb.append(sunResult);
            gameStrategy.onTick(delta);
            gameStrategy.handleSurroundingEffect(delta);
            String spawnResult = gameStrategy.spawnZombies();
            if (spawnResult != null) frameSb.append(spawnResult);
        }
        frameSb.append(CurrentGameData.drainMessages());
        frameSb.append(game.update(delta));
        frameSb.append(CurrentGameData.drainMessages());
        if (collisionService == null) collisionService = new CollisionService(game);
        collisionService.updateCollisions();
        frameSb.append(collisionService.updateLawnMowers());
        frameSb.append(CurrentGameData.drainMessages());
        if (game.isGameOver()) {
            frameSb.append("you lose\n");
            com.workshop.services.QuestService.onLevelLost();
            frameSb.append(MioPointService.finalizeRun());
            finishLevelWithoutSavingGame();
            return frameSb.toString();
        }
        advanceElapsedTime(delta);
        return null;
    }
}
