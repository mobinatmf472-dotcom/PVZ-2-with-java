package com.workshop.controllers.menues;

import com.workshop.models.GeneralApp;
import com.workshop.models.enums.MenuMode;
import com.workshop.models.enums.messages.MenuMessages;

abstract class Menu {

    protected MenuMode resolveMenuMode(String rawName) {
        if (rawName == null) return null;
        String name = rawName.trim().toLowerCase().replace("_", "-");
        switch (name) {

            case "game": case "play": case "game-menu": return MenuMode.GAME_CHAPTER_MENU;
            case "settings": case "setting": return MenuMode.SETTING_MENU;
            case "news": return MenuMode.NEWS_MENU;
            case "profile": return MenuMode.PROFILE_MENU;

            case "travel-log": case "travel": case "quest": case "quests": return MenuMode.TRAVEL_LOG_MENU;

            default:
                try {
                    return MenuMode.valueOf(rawName.trim().toUpperCase().replace('-', '_'));
                } catch (IllegalArgumentException exception) {
                    return null;
                }
        }
    }

    public String changeMenu(String menuName) {
        if (menuName == null || menuName.isBlank()) {
            return MenuMessages.MENU_NOT_FOUND.getFormatted(String.valueOf(menuName));
        }
        String name = menuName.trim().toLowerCase().replace("_", "-");
        if (name.equals("leaderboard") || name.equals("leader-board")) {
            return MenuMessages.LEADERBOARD_NOT_A_MENU.getFormatted();
        }
        MenuMode mode = resolveMenuMode(name);
        if (mode == null) return MenuMessages.MENU_NOT_FOUND.getFormatted(menuName.trim());

        return MenuMessages.CURRENT_MENU.getFormatted(mode.name());
    }

    protected String exitTo(MenuMode target) {

        return MenuMessages.EXITED_TO.getFormatted(target.name());
    }

    public abstract String exit();
}
