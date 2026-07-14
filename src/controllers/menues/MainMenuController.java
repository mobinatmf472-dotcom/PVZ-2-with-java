package controllers.menues;

import models.GeneralApp;
import models.enums.MenuMode;
import controllers.menues.LoginMenuController;

public class MainMenuController extends Menu {
    @Override
    public void exit() {
        logout();
    }

    public String logout() {
        LoginMenuController.logout();
        GeneralApp.getInstance().setCurrentMenu(MenuMode.AUTH_MENU);
        return "Logged out successfully. Current menu: AUTH_MENU";
    }
}
