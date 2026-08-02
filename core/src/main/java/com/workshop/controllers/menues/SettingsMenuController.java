package controllers.menues;

import models.enums.MenuMode;
import models.enums.messages.SettingsMenuMessages;
import services.SettingsService;

public class SettingsMenuController extends Menu {

    private final SettingsService settingsService = new SettingsService();

    public String changeDifficulty(String rawLevel) {
        int level;
        try {
            level = Integer.parseInt(rawLevel.trim());
        } catch (NumberFormatException exception) {
            return SettingsMenuMessages.NOT_A_NUMBER.getFormatted();
        }
        if (level < 1 || level > 5) {
            return SettingsMenuMessages.DIFFICULTY_OUT_OF_RANGE.getFormatted();
        }
        settingsService.updateDifficulty(level);
        return SettingsMenuMessages.DIFFICULTY_CHANGED.getFormatted(level);
    }

    public int getCurrentDifficulty() {

        return settingsService.getCurrentDifficulty();
    }

    @Override
    public String exit() {
        return exitTo(MenuMode.MAIN_MENU);
    }
}
