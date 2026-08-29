package com.workshop.models.gameChapters.miniGameChapters;

import com.workshop.models.Game;
import com.workshop.models.GeneralApp;
import com.workshop.models.Player;
import com.workshop.models.enums.MenuMode;
import com.workshop.models.gameChapters.AdventureManager;
import com.workshop.services.PlayerSessionService;

public class MiniGameManager {
    private static MiniGameManager instance;
    private Game currentGame;

    private final VaseBreakerChapter vaseBreakerChapter;
    private final WallNutBowlingChapter wallNutBowlingChapter;
    private final IZombieChapter iZombieChapter;
    private final ZombotanyChapter zombotanyChapter;
    private final BeghouledChapter beghouledChapter;

    private MiniGameChapter currentChapter;
    private final CouchPlayChapter couchPlayChapter;

    private MiniGameManager() {
        vaseBreakerChapter = new VaseBreakerChapter();
        wallNutBowlingChapter = new WallNutBowlingChapter();
        iZombieChapter = new IZombieChapter();
        zombotanyChapter = new ZombotanyChapter();
        beghouledChapter = new BeghouledChapter();
        couchPlayChapter = new CouchPlayChapter();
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

    public String startVaseBreaker(int level) {
        return startGameFromChapter(vaseBreakerChapter, level);
    }

    public String startWallNutBowling(int level) {
        return startGameFromChapter(wallNutBowlingChapter, level);
    }

    public String startIZombie(int level) {
        return startGameFromChapter(iZombieChapter, level);
    }

    /**
     * Couch Play: بازی IZombieVersus محلی روی یک دستگاه.
     * استراتژی I_ZOMBIE_VERSUS را مستقیماً روی مرحله‌ی اول IZombie راه‌اندازی می‌کند.
     */
    public String startIZombieVersus() {
        try {
            couchPlayChapter.setCurrentLevel(1);
            Game game = couchPlayChapter.buildLevel(1);
            this.currentGame = game;
            this.currentChapter = couchPlayChapter;
            Player player = GeneralApp.getCurrentPlayer();
            if (player != null) player.getRamApp().setCurrentGame(game);
            AdventureManager.getInstance().enterChapter(couchPlayChapter.getChapterName());
            return "Couch Play started";
        } catch (Exception e) {
            return "Error starting Couch Play: " + e.getMessage();
        }
    }

    public String startZombotany(int level) {
        return startGameFromChapter(zombotanyChapter, level);
    }

    public String startBeghouled(int level) {
        return startGameFromChapter(beghouledChapter, level);
    }

    // بازی مینی‌گیم انتخاب‌شده را از روی چپتر راه‌اندازی می‌کند
    private String startGameFromChapter(MiniGameChapter chapter, int level) {
        if (level < 1 || level > 3) {
            return "Error: Level must be between 1 and 3!";
        }

        Player player = GeneralApp.getCurrentPlayer();
        if (player != null) {
            int unlockedLevel = player.getMiniGameUnlockedLevel(chapter.getChapterName());
            if (level > unlockedLevel) {
                return "Error: Level " + level + " is locked! You need to beat level " + (level - 1) + " first.";
            }
        }

        try {
            chapter.setCurrentLevel(level);

            Game game = chapter.buildLevel(level);
            this.currentGame = game;
            this.currentChapter = chapter;

            if (game.getCurrentGameData() != null
                    && game.getCurrentGameData().absorbPurchasedPlantFood(player)) {
                new com.workshop.services.PlayerSessionService().persistCurrentPlayer();
            }

            if (player != null) {
                player.getRamApp().setCurrentGame(game);
            }

            openMiniGameMenu(chapter);

            return "Entered Mini-Game: " + chapter.getChapterName() + " - Level " + level + "!";
        } catch (Exception exception) {
            return "Error starting mini-game: " + exception.getMessage();
        }
    }

    private void openMiniGameMenu(MiniGameChapter chapter) {
        switch (chapter.getChapterName()) {
            case "Zombotany":
//                GeneralApp.getInstance().setCurrentMenu(MenuMode.CHOOSE_PLANT_MENU);
                break;
            case "Wall-nut Bowling":
//                GeneralApp.getInstance().setCurrentMenu(MenuMode.WALL_NUT_BOWLING_MENU);
                break;
            case "I, Zombie":
//                GeneralApp.getInstance().setCurrentMenu(MenuMode.I_ZOMBIE_MENU);
                break;
            case "Vase Breaker":
//                GeneralApp.getInstance().setCurrentMenu(MenuMode.VASE_BREAKER_MENU);
                break;
            case "Beghouled":
//                GeneralApp.getInstance().setCurrentMenu(MenuMode.BEGHOULED_MENU);
                break;
        }
    }

    public void completeCurrentMiniGameLevel() {
        if (currentGame == null) return;

        Player player = GeneralApp.getCurrentPlayer();
        if (player == null) return;

        String chapterName = (currentChapter != null)
                ? currentChapter.getChapterName()
                : AdventureManager.getInstance().getCurrentChapter().getChapterName();
        int currentLevel = currentGame.getChapterLevel();

        player.unlockMiniGameLevel(chapterName, currentLevel + 1);

        try {
            new PlayerSessionService().persistCurrentPlayer();
        } catch (Exception exception) {
            System.err.println("Failed to save mini-game progress: " + exception.getMessage());
        }
    }
}
