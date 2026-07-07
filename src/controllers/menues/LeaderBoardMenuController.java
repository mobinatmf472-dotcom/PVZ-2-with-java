package controllers.menues;

import models.GeneralApp;
import models.enums.MenuMode;

public class LeaderBoardMenuController extends Menu {
    @Override
    public void exit() {
        GeneralApp.getCurrentPlayer().getRamApp().setCurrentMenu(MenuMode.REGISTER_MENU);
    }
}
