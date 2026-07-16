package models.gameChapters.mminiGameChapters;

import models.Game;
import models.GeneralApp;
import models.Player;
import models.enums.MenuMode;

public class MiniGameManager {
    private static MiniGameManager instance;
    private Game currentGame;

    // ثبت فصل‌های مینی‌گیم
    private final VaseBreakerChapter vaseBreakerChapter;
    private final WallNutBowlingChapter wallNutBowlingChapter;
    private final IZombieChapter iZombieChapter;

    private MiniGameManager() {
        vaseBreakerChapter = new VaseBreakerChapter();
        wallNutBowlingChapter = new WallNutBowlingChapter();
        iZombieChapter = new IZombieChapter();
    }

    public static MiniGameManager getInstance() {
        if (instance == null) {
            instance = new MiniGameManager();
        }
        return instance;
    }

    public Game getCurrentGame() {
        return currentGame;
    }

    /** استارت مینی‌گیم کوزه‌شکن (با دریافت مرحله ۱ تا ۳) */
    public String startVaseBreaker(int level) {
        GeneralApp.getInstance().setCurrentMenu(MenuMode.VACE_BREAKER_MENU);
        return startGameFromChapter(vaseBreakerChapter, level);
    }

    /** استارت مینی‌گیم بولینگ گردو (با دریافت مرحله ۱ تا ۳) */
    public String startWallNutBowling(int level) {
        GeneralApp.getInstance().setCurrentMenu(MenuMode.WALL_NUT_BOWLING_MENU);
        return startGameFromChapter(wallNutBowlingChapter, level);
    }

    /** استارت مینی‌گیم من زامبی (با دریافت مرحله ۱ تا ۳) */
    public String startIZombie(int level) {
        GeneralApp.getInstance().setCurrentMenu(MenuMode.I_ZOMBIE_MENU);
        return startGameFromChapter(iZombieChapter, level);
    }

    // 🌟 متد واحد برای اجرای هر مینی‌گیم با استفاده از معماری زیبای Chapter
    private String startGameFromChapter(miniGameChapter chapter, int level) {
        if (level < 1 || level > 3) {
            return "Error: Level must be between 1 and 3!";
        }

        try {
            chapter.setCurrentLevel(level);

            // تمام کارهای ساخت Game، اتصال CurrentGameData، تنظیم Waveها و
            // اجرای setUpSurrounding به صورت خودکار داخل buildLevel هندل می‌شود![cite: 1]
            Game game = chapter.buildLevel(level);
            this.currentGame = game;

            // انتقال بازیکن به بازی
            Player player = GeneralApp.getCurrentPlayer();
            if (player != null) {
                player.getRamApp().setCurrentGame(game);
            }

            return "Entered Mini-Game: " + chapter.getChapterName() + " - Level " + level + "!";
        } catch (Exception e) {
            return "Error starting mini-game: " + e.getMessage();
        }
    }
}