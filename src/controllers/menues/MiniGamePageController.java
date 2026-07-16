package controllers.menues;

import models.gameChapters.mminiGameChapters.MiniGameManager;
import models.enums.MenuMode;

public class MiniGamePageController extends Menu {
    @Override
    public String exit() {
        return exitTo(MenuMode.TRAVEL_LOG_MENU);
    }

    public String startVaseBreakerMiniGame(int level) {
        String s = MiniGameManager.getInstance().startVaseBreaker(level);
        exitTo(MenuMode.VACE_BREAKER_MENU);
        return s;
    }

    public String startWallNutBowlingGame(int level) {
        String s = MiniGameManager.getInstance().startWallNutBowling(level);
        exitTo(MenuMode.WALL_NUT_BOWLING_MENU);
        return s;
    }

    public String startIZombieGame(int level) {
        String s = MiniGameManager.getInstance().startIZombie(level);
        exitTo(MenuMode.I_ZOMBIE_MENU);
        return s;
    }
}