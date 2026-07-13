package controllers.menues;

import models.GeneralApp;
import models.enums.MenuMode;
import services.SettingsService;

public class SettingsMenuController extends Menu{
    @Override
    public void exit() {
       // GeneralApp.getCurrentPlayer().getRamApp().setCurrentMenu(MenuMode.MAIN_MENU);

    }

    private SettingsService settingsService;

    public void changeDifficulty(int level) {
        if (level >= 1 && level <= 5) {
            settingsService.updateDifficulty(level);
        }
    }
}
