package controllers.menues;

import services.SettingsService;

public class SettingsMenuController {
    private SettingsService settingsService;

    public void changeDifficulty(int level) {
        if (level >= 1 && level <= 5) {
            settingsService.updateDifficulty(level);
        }
    }
}
