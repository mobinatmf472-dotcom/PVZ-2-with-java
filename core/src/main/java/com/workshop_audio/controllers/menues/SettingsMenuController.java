package com.workshop.controllers.menues;

import com.workshop.models.enums.MenuMode;
import com.workshop.models.enums.messages.SettingsMenuMessages;
import com.workshop.services.SettingsService;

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

    public int getGameSpeed() {
        return settingsService.getGameSpeed();
    }

    public String changeGameSpeed(int speed) {
        if (speed < 1 || speed > 3) {
            return SettingsMenuMessages.GAME_SPEED_OUT_OF_RANGE.getFormatted();
        }
        settingsService.updateGameSpeed(speed);
        return SettingsMenuMessages.GAME_SPEED_CHANGED.getFormatted(speed);
    }

    public boolean isShowGrid() {
        return settingsService.isShowGrid();
    }

    public void setShowGrid(boolean showGrid) {
        settingsService.setShowGrid(showGrid);
    }

    public boolean isDebugMode() {
        return settingsService.isDebugMode();
    }

    public void setDebugMode(boolean debugMode) {
        settingsService.setDebugMode(debugMode);
    }

    @Override
    public String exit() {
        return exitTo(MenuMode.GAME_CHAPTER_MENU);
    }
}
