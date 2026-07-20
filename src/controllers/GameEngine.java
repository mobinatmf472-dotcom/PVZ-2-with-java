package controllers;

import models.Game;
import models.GeneralApp;
import models.Player;
import models.enums.MenuMode;
import models.gameChapters.AdventureManager;
import models.gameChapters.Chapter;
import models.gameChapters.mminiGameChapters.MiniGameManager;
import models.gameModels.CurrentGameData;
import models.gameModels.entities.zombies.Zombie;
import models.gameStrategies.GameStrategy;
import models.gameModels.enums.SpecialLevelType;
import models.gameStrategies.miniGames.IZombie;
import models.quests.MiniGameChapter;
import services.AdventureProgressService;
import services.CollisionService;
import services.PlayerSessionService;

import java.util.List;

public class GameEngine {
    private Game game;
    private CollisionService collisionService;
    private int tick;

    public GameEngine(Game game) {
        this.game = game;
    }

    public void setUpSurround() {
        // ۱۰۰٪ یک‌باره در طول هر بازی — آماده‌سازی اولیه محیط فصل اگر مسیری آن را جا انداخته باشد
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

            // 1. بررسی شرط برد
            if (gameStrategy != null && gameStrategy.checkWining()) {
                result.append("you won\n");
                result.append(services.QuestService.onLevelWon(game));
                result.append(services.MioPointService.finalizeRun());

                finishLevelWithoutSavingGame();
                return result.toString();
            }

            // 1.5) بررسی شرط باخت مرحله'های ویژه
            if (gameStrategy != null && !(gameStrategy instanceof IZombie)) {
                String loseReason = gameStrategy.checkLosing();
                if (loseReason != null) {
                    result.append(loseReason).append("\n");
                    result.append("you lose\n");
                    services.QuestService.onLevelLost();
                    result.append(services.MioPointService.finalizeRun());
                    finishLevelWithoutSavingGame();
                    return result.toString();
                }
            }

            // تایمر نبرد زمان'دار
            if (game.getSpecialLevelType() == SpecialLevelType.TIMED_WAR) {
                CurrentGameData timedData = GeneralApp.getInstance().getCurrentGameData();
                if (timedData != null && timedData.getElapsedTick() % 10 == 0) {
                    int remainingTicks = Math.max(0, game.getTimedWarDurationTicks() - timedData.getElapsedTick());
                    result.append("[Timed War] killed: ").append(timedData.getKilledZombies())
                            .append("/").append(game.getTimedWarTargetKills())
                            .append(" | time left: ").append(remainingTicks / 10).append("s\n");
                }
            }

            if (gameStrategy instanceof IZombie) {
                boolean[] booleans = ((IZombie) gameStrategy).getBrainsEaten();
                if (gameStrategy.checkWining()) {
                    result.append("you won\n");
                    result.append(services.QuestService.onLevelWon(game));
                    finishLevelWithoutSavingGame();
                    return result.toString();
                } else {
                    if (GeneralApp.getCurrentGameData().getSunAmount() == 0 &&
                            GeneralApp.getCurrentGameData().getZombies().isEmpty()) {
                        result.append("you lose\n");
                        services.QuestService.onLevelLost();
                        finishLevelWithoutSavingGame();
                        return result.toString();
                    }
                }
            }

            // 3-4. آپدیت استراتژی و موجودات
            if (gameStrategy != null) {
                String sunResult = gameStrategy.sunMaking();
                if (sunResult != null) result.append(sunResult);

                gameStrategy.onTick();
                gameStrategy.handleSurroundingEffect();

                String spawnResult = gameStrategy.spawnZombies();
                if (spawnResult != null) result.append(spawnResult);
            }
            result.append(CurrentGameData.drainMessages());
            result.append(game.update());
            result.append(CurrentGameData.drainMessages());

            if (collisionService == null) collisionService = new CollisionService(game);
            collisionService.updateCollisions();
            result.append(collisionService.updateLawnMowers());
            result.append(CurrentGameData.drainMessages());
            if (game.isGameOver()) {
                result.append("you lose\n");
                services.QuestService.onLevelLost();
                result.append(services.MioPointService.finalizeRun());
                finishLevelWithoutSavingGame();
                return result.toString();
            }

            CurrentGameData.getCurrentGameData().cleanupDeadEntities();
            result.append(CurrentGameData.drainMessages());

            // 5. افزایش تیک
            int currentElapsed = CurrentGameData.getCurrentGameData().getElapsedTick();
            CurrentGameData.getCurrentGameData().setElapsedTick(currentElapsed + 1);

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

                    // تشخیص اینکه الان تو مینی‌گیم هستیم یا ادونچر اصلی:
                    // اگر شماره چپتر بالای 100 باشه یعنی مینی‌گیمه (چون تو miniGameChapter گفتید شماره‌های بالا می‌دید)
                    if (game.getChapter() > 100) {
                        // 🌟 ثبت پیشرفت مینی‌گیم
                        models.gameChapters.mminiGameChapters.MiniGameManager.getInstance().completeCurrentMiniGameLevel();
                    } else {
                        // 🌟 ثبت پیشرفت داستانی + آخرین مرحله/فصل انجام‌شده برای لیدربرد
                        player.recordLevelCompletion(chapter.getChapterNumber(), game.getChapterLevel());
                        models.gameChapters.AdventureManager.getInstance().completeCurrentLevel();
                        new services.AdventureProgressService().saveAdventureProgressToPlayer();
                    }
                }

                // پاک کردن سیو موقت (فایل بازی ناتمام)
                new services.PlayerSessionService().clearSavedGame(player, chapter.getChapterName(), game.getChapterLevel());
                player.increaseGamesPlayed();
                new services.PlayerSessionService().persistCurrentPlayer();
            }
            new PlayerSessionService().persistCurrentPlayer();
        } catch (Exception e) {
            System.err.println("[Warning] Failed to persist player after level finished: " + e.getMessage());
        }

        if (GeneralApp.getInstance() != null) {
            GeneralApp.getInstance().setCurrentGameData(null);
            // برگشتن به منوی قبلی
            if (game != null && game.getChapter() > 100) {
                GeneralApp.getInstance().setCurrentMenu(MenuMode.MINI_GAME_MENU); // یا منوی دلخواه مینی‌گیم
            } else {
                GeneralApp.getInstance().setCurrentMenu(models.enums.MenuMode.GAME_CHAPTER_MENU);
            }
        }
    }


}
