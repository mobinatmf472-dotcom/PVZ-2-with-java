package models.gameChapters.mminiGameChapters;

import models.Game;
import models.GeneralApp;
import models.Player;
import models.enums.MenuMode;
import models.gameChapters.AdventureManager;
import services.PlayerSessionService;

public class MiniGameManager {
    private static MiniGameManager instance;
    private Game currentGame;

    // ثبت فصل‌های مینی‌گیم
    private final VaseBreakerChapter vaseBreakerChapter;
    private final WallNutBowlingChapter wallNutBowlingChapter;
    private final IZombieChapter iZombieChapter;
    private final ZombotanyChapter zombotanyChapter;
    private final BeghouledChapter beghouledChapter;

    // 🌟 فصلی که بازی جاری از روی آن ساخته شده (برای ثبت درست پیشرفت هنگام برد)
    private miniGameChapter currentChapter;

    private MiniGameManager() {
        vaseBreakerChapter = new VaseBreakerChapter();
        wallNutBowlingChapter = new WallNutBowlingChapter();
        iZombieChapter = new IZombieChapter();
        zombotanyChapter = new ZombotanyChapter();
        beghouledChapter = new BeghouledChapter();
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
        return startGameFromChapter(vaseBreakerChapter, level);
    }

    /** استارت مینی‌گیم بولینگ گردو (با دریافت مرحله ۱ تا ۳) */
    public String startWallNutBowling(int level) {
        return startGameFromChapter(wallNutBowlingChapter, level);
    }

    /** استارت مینی‌گیم من زامبی (با دریافت مرحله ۱ تا ۳) */
    public String startIZombie(int level) {
        return startGameFromChapter(iZombieChapter, level);
    }

    public String startZombotany(int level) {
        return startGameFromChapter(zombotanyChapter, level);
    }

    /** استارت مینی‌گیم Beghouled ترکیب سه‌تایی (با دریافت مرحله ۱ تا ۳) */
    public String startBeghouled(int level) {
        return startGameFromChapter(beghouledChapter, level);
    }

    // 🌟 متد واحد برای اجرای هر مینی‌گیم با استفاده از معماری زیبای Chapter
    private String startGameFromChapter(miniGameChapter chapter, int level) {
        if (level < 1 || level > 3) {
            return "Error: Level must be between 1 and 3!";
        }

        // 🔒 بررسی قفل بودن مرحله
        Player player = GeneralApp.getCurrentPlayer();
        if (player != null) {
            int unlockedLevel = player.getMiniGameUnlockedLevel(chapter.getChapterName());
            if (level > unlockedLevel) {
                return "Error: Level " + level + " is locked! You need to beat level " + (level - 1) + " first.";
            }
        }

        try {
            chapter.setCurrentLevel(level);

            // تمام کارهای ساخت Game، اتصال CurrentGameData، تنظیم Waveها و
            // اجرای setUpSurrounding به صورت خودکار داخل buildLevel هندل می‌شود!
            Game game = chapter.buildLevel(level);
            this.currentGame = game;
            this.currentChapter = chapter;

            // انتقال بازیکن به بازی
            if (player != null) {
                player.getRamApp().setCurrentGame(game);
            }

            switch (chapter.getChapterName()) {
                case "Zombotany":
                    GeneralApp.getInstance().setCurrentMenu(MenuMode.CHOOSE_PLANT_MENU);
                    break;
                case "Wall-nut Bowling":
                    GeneralApp.getInstance().setCurrentMenu(MenuMode.WALL_NUT_BOWLING_MENU);
                    break;
                case "I, Zombie":
                    GeneralApp.getInstance().setCurrentMenu(MenuMode.I_ZOMBIE_MENU);
                    break;
                case "Vase Breaker":
                    GeneralApp.getInstance().setCurrentMenu(MenuMode.VASE_BREAKER_MENU);
                    break;
                case "Beghouled":
                    GeneralApp.getInstance().setCurrentMenu(MenuMode.BEGHOULED_MENU);
                    break;
            }

            return "Entered Mini-Game: " + chapter.getChapterName() + " - Level " + level + "!";
        } catch (Exception e) {
            return "Error starting mini-game: " + e.getMessage();
        }
    }

    // 🏆 متد جدید برای باز کردن مرحله بعدی هنگام پیروزی
    public void completeCurrentMiniGameLevel() {
        if (currentGame == null) return;

        Player player = GeneralApp.getCurrentPlayer();
        if (player == null) return;

        // 🌟 باگ‌فیکس: قبلا اسم فصل از AdventureManager (فصل‌های داستانی) خوانده می‌شد،
        // نه مینی‌گیم جاری؛ در نتیجه پیشرفت زیر اسم اشتباه ثبت می‌شد!
        String chapterName = (currentChapter != null)
                ? currentChapter.getChapterName()
                : AdventureManager.getInstance().getCurrentChapter().getChapterName();
        int currentLevel = currentGame.getChapterLevel();

        // 🌟 باگ‌فیکس: باز کردن بدون شرط؛ پاس شدن مرحله ۳ هم باید ثبت شود
        // (unlocked = 4 یعنی هر ۳ مرحله پاس شده؛ برای شمارش تراول لاگ لازم است)
        player.unlockMiniGameLevel(chapterName, currentLevel + 1);

        // ذخیره کردن پیشرفت بازیکن در فایل سیو (JSON)
        try {
            new PlayerSessionService().persistCurrentPlayer();
        } catch (Exception e) {
            System.err.println("Failed to save mini-game progress: " + e.getMessage());
        }
    }
}