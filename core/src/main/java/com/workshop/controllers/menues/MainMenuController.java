package com.workshop.controllers.menues;

import models.GeneralApp;
import models.enums.MenuMode;
import models.enums.messages.MainMenuMessages;
import services.LeaderBoardMenuService;
import services.PlayerSessionService;

public class MainMenuController extends Menu {

    private final LeaderBoardMenuService leaderBoardService = new LeaderBoardMenuService();

    public String showLeaderboard() {
        return leaderBoardService.showLeaderboard("level", false);
    }

    public String sortLeaderboard(String field, String order) {
        return leaderBoardService.showLeaderboard(field, "asc".equalsIgnoreCase(order));
    }

    public String logout() {
        LoginMenuController.logout();
        new PlayerSessionService().persistCurrentPlayer();
        GeneralApp.getInstance().setCurrentMenu(MenuMode.AUTH_MENU);
        return MainMenuMessages.LOGGED_OUT.getFormatted();
    }

    @Override
    public String exit() {
        return logout();
    }
}
