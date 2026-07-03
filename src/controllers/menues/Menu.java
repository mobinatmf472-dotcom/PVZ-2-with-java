package controllers.menues;

import models.GeneralApp;
import models.enums.MenuMode;

abstract class Menu {
    public String changeMenu (String menuName) {
        GeneralApp.getCurrentPlayer().getRamApp().setCurrentMenu(MenuMode.valueOf(menuName));
        return "current menu: " + menuName;
    }

    abstract void exit ();
}
