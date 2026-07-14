package controllers.menues;

import models.GeneralApp;
import models.enums.MenuMode;
import models.Player;
import services.LeaderBoardMenuService;
import java.util.List;

public class LeaderBoardMenuController extends Menu {
    private final LeaderBoardMenuService service = new LeaderBoardMenuService();

    public List<Player> getAllPlayers() { return service.getAllPlayers(); }

    public String showAllPlayers() { return service.showAllPlayers(); }

    @Override
    public void exit() {
        GeneralApp.getCurrentPlayer().getRamApp().setCurrMenu(MenuMode.AUTH_MENU);
    }
}
