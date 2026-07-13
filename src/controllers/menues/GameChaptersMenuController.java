package controllers.menues;

import models.GeneralApp;
import models.Player;
import models.RamApp;
import models.enums.MenuMode;

public class GameChaptersMenuController extends Menu{
    @Override
    public void exit() {
        GeneralApp.getCurrentPlayer().getRamApp().setCurrMenu(MenuMode.MAIN_MENU);
    }

    @Override
    public String changeMenu(String menuName) {
        if (menuName.equals("coin-wallet")) {
            return "coin amount " + GeneralApp.getCurrentPlayer().getCoin();
        }
        else if (menuName.equals("gem-wallet")) {
            return "gem amount " + GeneralApp.getCurrentPlayer().getGem();
        }
        return super.changeMenu(menuName);
    }

    public void GameMenuCheat (String type, int amount) {
        Player player = GeneralApp.getCurrentPlayer();
        if (type.equals("gem")) player.setGem(player.getGem() + amount);
        else if (type.equals("coin")) player.setCoin(player.getCoin() + amount);
    }
}
