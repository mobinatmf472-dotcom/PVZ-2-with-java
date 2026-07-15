package controllers.menues;

import models.GeneralApp;
import models.MiniGameManager;
import models.enums.MenuMode;

public class MiniGamePageController extends Menu {
    @Override
    public String exit() {
        return exitTo(MenuMode.TRAVEL_LOG_MENU);
    }

    public String startVaseBreakerMiniGame() {
        return MiniGameManager.getInstance().startVaseBreaker();
    }

    public String startWallNutBowlingGame() {
        String s = MiniGameManager.getInstance().startWallNutBowling();
        exitTo(MenuMode.WALL_NUT_BOWLING_MENU);
        return s;
    }

    public String startIZombieGame() {
        String s = MiniGameManager.getInstance().startIZombie();
        exitTo(MenuMode.I_ZOMMIE_MENU);
        return s;
    }
}