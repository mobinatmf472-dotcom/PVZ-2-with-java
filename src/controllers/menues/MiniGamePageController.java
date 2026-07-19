package controllers.menues;

import models.gameChapters.mminiGameChapters.MiniGameManager;
import models.enums.MenuMode;

public class MiniGamePageController extends Menu {
    @Override
    public String exit() {
        return exitTo(MenuMode.TRAVEL_LOG_MENU);
    }

    public String startVaseBreakerMiniGame(int level) {
        return MiniGameManager.getInstance().startVaseBreaker(level);
    }

    public String startWallNutBowlingGame(int level) {
        return MiniGameManager.getInstance().startWallNutBowling(level);
    }

    public String startIZombieGame(int level) {
        return MiniGameManager.getInstance().startIZombie(level);
    }

    public String startZombotany(int level) {
        return MiniGameManager.getInstance().startZombotany(level);
    }

    /** استارت مینی‌گیم Beghouled (ترکیب سه‌تایی) */
    public String startBeghouled(int level) {
        return MiniGameManager.getInstance().startBeghouled(level);
    }
}