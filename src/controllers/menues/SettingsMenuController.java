package controllers.menues;

import models.GeneralApp;
import models.enums.MenuMode;
import services.SettingsService;

public class SettingsMenuController extends Menu {

    private final SettingsService settingsService = new SettingsService();

    @Override
    public void exit() {
        GeneralApp.getCurrentPlayer().getRamApp().setCurrMenu(MenuMode.MAIN_MENU);
    }

    /** تغییر سختی (۱ تا ۵) — مقدار در RamApp بازیکن ذخیره می‌شود */
    public void changeDifficulty(int level) {
        if (level >= 1 && level <= 5) {
            settingsService.updateDifficulty(level);
        }
    }

    public int getCurrentDifficulty() {
        return settingsService.getCurrentDifficulty();
    }
}
