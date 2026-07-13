package controllers.menues;

import models.GeneralApp;
import models.enums.MenuMode;

public class MainMenuController extends Menu{
    @Override
    public void exit() {
        GeneralApp.getCurrentPlayer().getRamApp().setCurrMenu(MenuMode.REGISTER_MENU);
    }

    @Override
    public String changeMenu(String menuName) {
        // error
        return super.changeMenu(menuName);
    }
}
