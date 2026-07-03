package controllers.menues;

import models.GeneralApp;
import models.RamApp;
import models.enums.MenuMode;

public class GameChaptersMenuController extends Menu{
    @Override
    public void exit() {
        GeneralApp.getCurrentPlayer().getRamApp().setCurrentMenu(MenuMode.MAIN_MENU);
    }

    @Override
    public String changeMenu(String menuName) {
        if (menuName.equals("coin-wallet")) {
            return "coin amount " + GeneralApp.getCurrentPlayer().getRamApp().getCoinAmount();
        }
        else if (menuName.equals("gem-wallet")) {
            return "gem amount " + GeneralApp.getCurrentPlayer().getRamApp().getGemAmount();
        }
        super.changeMenu(menuName);
    }

    public void GameMenuCheat (String type, int amount) {
        RamApp ramApp = GeneralApp.getCurrentPlayer().getRamApp();
        if (type.equals("gem")) ramApp.setGemAmount(ramApp.getGemAmount() + amount);
        else if (type.equals("coin")) ramApp.setCoinAmount(ramApp.getCoinAmount() + amount);
    }
}
