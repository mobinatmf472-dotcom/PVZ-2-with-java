package controllers.menues;

import models.GeneralApp;
import models.enums.MenuMode;

abstract class Menu {
    public String changeMenu (String menuName) {
       GeneralApp.getCurrentPlayer().getRamApp().setCurrMenu(MenuMode.valueOf(menuName));
        return "current menu: " + menuName;
    }

    public String showCurrentMenu() {
        return "current menu is " + GeneralApp.getCurrentPlayer().getRamApp().getCurrMenu().name();
    }

    abstract void exit ();
}
