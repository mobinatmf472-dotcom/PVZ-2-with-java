package controllers;

import models.Game;
import models.GeneralApp;
import models.enums.MenuMode;
import models.gameModels.CurrentGameData;
import models.gameModels.entities.zombies.Zombie;
import models.gameStrategies.GameStrategy;
import models.gameModels.enums.SpecialLevelType;
import services.CollisionService;
import services.PlayerSessionService;
import services.AdventureProgressService;
import models.gameChapters.AdventureManager;
import models.gameChapters.Chapter;
import models.Player;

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

            // 🌟 آماده‌سازی محیط فصل در لوپ اصلی (گارد داخلی فقط یک بار اجازه اجرا می‌دهد)
            setUpSurround();
            GameStrategy gameStrategy = game.getGameStrategy();

            // 1. بررسی شرط برد
            if (gameStrategy != null && gameStrategy.checkWining()) {
                result.append("you won\n");
                result.append(services.QuestService.onLevelWon(game));

                finishLevelWithoutSavingGame();

                return result.toString();
            }

            // ۱.۵) بررسی شرط باخت مرحله‌های ویژه (تایمر نبرد زمان‌دار، از دست دادن گیاهان)
            if (gameStrategy != null) {
                String loseReason = gameStrategy.checkLosing();
                if (loseReason != null) {
                    result.append(loseReason).append("\n");
                    result.append("you lose\n");
                    services.QuestService.onLevelLost();

                    finishLevelWithoutSavingGame();

                    return result.toString();
                }
            }

            // ⏳ نمایش تایمر نبرد زمان‌دار بالای خروجی (هر ۱ ثانیه = ۱۰ تیک یک بار) // to complete
            if (game.getSpecialLevelType() == SpecialLevelType.TIMED_WAR) {
                CurrentGameData timedData = GeneralApp.getInstance().getCurrentGameData();
                if (timedData != null && timedData.getElapsedTick() % 10 == 0) {
                    int remainingTicks = Math.max(0, game.getTimedWarDurationTicks() - timedData.getElapsedTick());
                    result.append("[Timed War] killed: ").append(timedData.getKilledZombies())
                            .append("/").append(game.getTimedWarTargetKills())
                            .append(" | time left: ").append(remainingTicks / 10).append("s\n");
                }
            }

            // 2. شرط باخت حالا داخل منطق ماشین چمن‌زنی بررسی می‌شود (بعد از game.update و حرکت موجودات)

            // 3. آپدیت تمام موجودات داخل زمین

            // 4. آپدیت استراتژی و تولید خورشید / اسپاون زامبی
            if (gameStrategy != null) {
                String sunResult = gameStrategy.sunMaking();
                if (sunResult != null) result.append(sunResult);

                gameStrategy.onTick();
                gameStrategy.handleSurroundingEffect();

                String spawnResult = gameStrategy.spawnZombies();
                if (spawnResult != null) result.append(spawnResult);
            }
            result.append(game.update());

            // \ud83c\udf1f منطق ماشین چمن‌زنی در انتهای هر ردیف (بار اول فعال می‌شود، بار دوم باخت)
            if (collisionService == null) collisionService = new CollisionService(game);
            result.append(collisionService.updateLawnMowers());
            if (game.isGameOver()) {
                result.append("you lose\n");
                services.QuestService.onLevelLost();

                finishLevelWithoutSavingGame();

                return result.toString();
            }

            // 🌟 سرویس پاکسازی: حذف موجودات مرده یا خارج از زمین در پایان هر تیک
            CurrentGameData.getCurrentGameData().cleanupDeadEntities();

            // 5. افزایش زمان (تیک) کل بازی
            int currentElapsed = CurrentGameData.getCurrentGameData().getElapsedTick();
            CurrentGameData.getCurrentGameData().setElapsedTick(currentElapsed + 1);

            tick--;
        }

        return result.toString().trim();
    }

    public int getTick() { return tick; }
    public void setTick(int tick) { this.tick = tick; }
    public void setGame(Game game) { this.game = game; this.collisionService = new CollisionService(game); }

    private void finishLevelWithoutSavingGame() {
        try {
            Player player = GeneralApp.getCurrentPlayer();
            Chapter chapter = AdventureManager.getInstance().getCurrentChapter();
            if (player != null && chapter != null && game != null) {
                new PlayerSessionService().clearSavedGame(player, chapter.getChapterName(), game.getChapterLevel());
                player.increaseGamesPlayed();
                if (!game.isGameOver()) {
                    player.increaseLevelsPassed();
                    AdventureManager.getInstance().completeCurrentLevel();
                    new AdventureProgressService().saveAdventureProgressToPlayer();
                }
            }
            new PlayerSessionService().persistCurrentPlayer();
        } catch (Exception e) {
            System.err.println("[Warning] Failed to persist player after level finished: " + e.getMessage());
        }

        if (GeneralApp.getInstance() != null) {
            GeneralApp.getInstance().setCurrentGameData(null);
            GeneralApp.getInstance().setCurrentMenu(MenuMode.GAME_CHAPTER_MENU);
        }
    }
}
