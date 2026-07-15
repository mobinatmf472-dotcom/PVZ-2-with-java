package controllers.menues;

import models.GeneralApp;
import models.enums.MenuMode;
import models.enums.messages.MainMenuMessages;
import services.LeaderBoardMenuService;
import services.PlayerSessionService;

public class MainMenuController extends Menu {

    private final LeaderBoardMenuService leaderBoardService = new LeaderBoardMenuService();

    /** لیدربورد منو نیست؛ فقط جدول امتیازات را برمی‌گرداند */
    public String showLeaderboard() {
        return leaderBoardService.showAllPlayers();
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
