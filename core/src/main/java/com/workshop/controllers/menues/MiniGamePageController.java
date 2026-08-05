package com.workshop.controllers.menues;

import com.workshop.models.gameChapters.miniGameChapters.MiniGameManager;
import com.workshop.models.enums.MenuMode;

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

    public String startBeghouled(int level) {
        return MiniGameManager.getInstance().startBeghouled(level);
    }
}
