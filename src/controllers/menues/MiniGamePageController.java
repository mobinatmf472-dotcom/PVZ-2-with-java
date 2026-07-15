package controllers.menues;

import models.MiniGameManager;
import models.enums.MenuMode;

public class MiniGamePageController extends Menu {
    @Override
    public String exit() {
        return exitTo(MenuMode.TRAVEL_LOG_MENU);
    }

    public String startVaseBreakerMiniGame() {
        String s = MiniGameManager.getInstance().startVaseBreaker();
        exitTo(MenuMode.VACE_BREAKER_MENU);
        return s;
    }

    public String startWallNutBowlingGame() {
        String s = MiniGameManager.getInstance().startWallNutBowling();
        exitTo(MenuMode.WALL_NUT_BOWLING_MENU);
        return s;
    }

    public String startIZombieGame() {
        String s = MiniGameManager.getInstance().startIZombie();
        exitTo(MenuMode.I_ZOMBIE_MENU);
        return s;
    }
}