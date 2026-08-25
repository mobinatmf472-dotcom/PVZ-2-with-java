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

    /**
     * The single game-loop entry point. Call this once per frame from the
     * libGDX screen (e.g. GameScreen.render) with Gdx.graphics.getDeltaTime().
     * Time is continuous: every entity, strategy, cooldown and collision is
     * advanced by the real elapsed `delta` seconds, and win/lose checks run here.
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

    // طبق داک فاز ۲ (بخش «امتیازی»): پیام‌های میوپوینت (کشتن سریع/همزمان/کامبو...، یا
    // گزارشِ پایانیِ بازی امتیازی) از پیام‌های موج/برد/باخت جدا هستند و همیشه باید روی
    // وسط-بالای صفحه بروند؛ GameScreen هر فریم این را می‌خواند
    public String consumeScoreAnnouncement() {
        return com.workshop.services.MioPointService.consumeAnnouncement();
    }

    private void finishLevelWithoutSavingGame() {
        try {
            Player player = GeneralApp.getCurrentPlayer();
            Chapter chapter = AdventureManager.getInstance().getCurrentChapter();
            // Score game: no adventure progress - only games-played and the MioPoint record are persisted
            if (game != null && game.isScoreGame()) {
                if (player != null) player.increaseGamesPlayed();
            }
            else if (player != null && chapter != null && game != null) {
                // persist=false: سیوِ نهایی همین‌پایین (به‌صورت غیرهم‌زمان) انجام می‌شود؛
                // دو سیوِ پشت‌سرهم یعنی دو انتظارِ شبکه روی ترد رندر و فریزِ موقت بازی
                new PlayerSessionService().clearSavedGame(player, chapter.getChapterName(), game.getChapterLevel(), false);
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
            }
            // 🌟 باگ‌فیکس سیو: بلوکِ تکراری حذف شد؛ قبلا gamesPlayed دو برابر می‌شد
            // و پیشرفت دو بار نوشته می‌شد. این یک فراخوانی، پیشرفتِ کاملِ بازیکن را سیو می‌کند.
            // نسخه‌ی Async: این متد از داخل حلقه‌ی رندر صدا زده می‌شود و انتظارِ شبکه
            // روی ترد رندر یعنی فریز چندثانیه‌ای بازی هنگام کند/قطع‌بودن سرور
            new PlayerSessionService().persistCurrentPlayerAsync();
        } catch (Exception exception) {
            System.err.println("[Warning] Failed to persist player after level finished: " + exception.getMessage());
        }

        if (GeneralApp.getInstance() != null) {
            GeneralApp.getInstance().setCurrentGameData(null);
            // get back to its upper menu
//            if (game != null && game.getChapter() > 100) {
//                GeneralApp.getInstance().setCurrentMenu(MenuMode.MINI_GAME_MENU);
//            } else {
//                GeneralApp.getInstance().setCurrentMenu(MenuMode.GAME_CHAPTER_MENU);
//            }
        }
    }

    private String checkIZombieResult(IZombie iZombie, StringBuilder result) {
        if (((GameStrategy) iZombie).checkWining()) {
            result.append("you won\n");
            result.append(QuestService.onLevelWon(game));
            finishLevelWithoutSavingGame();
            return result.toString();
        }

        // جایگزینی دسترسی گلوبال به دسترسی محلی از طریق آبجکت game به همراه Null Check
        CurrentGameData gameData = (game != null) ? game.getCurrentGameData() : null;

        if (gameData != null) {
            // شرط باخت این مینی‌گیم داخل خود استراتژی است (خورشید کم + هیچ زامبی و هیچ
            // تولیدکننده خورشید زنده‌ای نمانده)؛ قبلا اینجا زامبی‌های تولیدکننده خورشید هم
            // به‌عنوان زامبی روی زمین شمرده می‌شدند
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
        // همیشه از dataیِ متعلق به همینِ game استفاده کن، نه از سینگلتونِ استاتیکِ سراسری؛
        // در غیر این صورت اگر جایی دیگر یک CurrentGameData تازه ساخته شده باشد (مثلاً در طول
        // ذخیره/بازیابی)، این متد ممکن است روی آبجکتِ اشتباهی زمان را جلو ببرد و کول‌دون/شلیک
        // برای بازیِ در حال اجرا اصلاً پیش نرود.
        CurrentGameData currentGameData = game.getCurrentGameData();
        if (currentGameData == null) return;
        currentGameData.cleanupDeadEntities();
        currentGameData.setElapsedTime(currentGameData.getElapsedTime() + delta);
    }

    /**
     * Advances the whole simulation by `delta` seconds: strategy hooks, entity
     * updates, collisions, and lawn mowers. Used by the per-frame `update(delta)`.
     */
    private String stepFrame(GameStrategy gameStrategy, float delta) {
        StringBuilder frameSb = new StringBuilder();
        String waveAnnouncement = null;
        if (gameStrategy != null) {
            gameStrategy.sunMaking();
            gameStrategy.onTick(delta);
            gameStrategy.handleSurroundingEffect(delta);
            gameStrategy.spawnZombies();
            // تنها پیامِ «موج اول/آخر داره میاد» مجاز است روی صفحه‌ی گرافیکی نشان داده
            // شود؛ بقیه‌ی پیام‌های ریزِ هر فریم (شوت شدن، افتادن خورشید، اسپاون زامبی و ...) که
            // میراثِ نسخه‌ی ترمینالی بازی بودند دیگر به صفحه نمی‌رسند.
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
        // طبقِ درخواست کاربر: در حالتِ عادیِ بازی (غیر از پایانِ بازی) فقط پیامِ
        // «موج اول/آخر داره میاد» روی صفحه نشان داده می‌شود.
        if (waveAnnouncement != null && !waveAnnouncement.isEmpty()) {
            return waveAnnouncement;
        }
        return null;
    }
}
