package controllers.menues;

import models.GeneralApp;
import models.enums.MenuMode;

abstract class Menu {
    protected MenuMode resolveMenuMode(String rawName) {
        if (rawName == null) throw new IllegalArgumentException("Menu name is required.");
        String name = rawName.trim().toLowerCase().replace("_", "-");
        switch (name) {
            case "login": case "login-menu": return MenuMode.LOGIN_MENU;
            case "register": case "auth": case "signup": case "sign-up": return MenuMode.AUTH_MENU;
            case "main": case "main-menu": return MenuMode.MAIN_MENU;
            case "game": case "play": case "game-menu": return MenuMode.GAME_PLAY;
            case "chapter": case "chapters": case "game-chapter": case "game-chapters": return MenuMode.GAME_CHAPTER_MENU;
            case "settings": case "setting": return MenuMode.SETTING_MENU;
            case "news": return MenuMode.NEWS_MENU;
            case "profile": return MenuMode.PROFILE_MENU;
            case "collection": return MenuMode.COLLECTION_MENU;
            case "greenhouse": case "green-house": return MenuMode.GREEN_HOUSE_MENU;
            case "travel-log": case "travel": case "quest": case "quests": return MenuMode.TRAVEL_LOG_MENU;
            case "leaderboard": case "leader-board": return MenuMode.LEADER_BOARD_MENU;
            case "shop": return MenuMode.SHOP_MENU;
            default: return MenuMode.valueOf(rawName.trim().toUpperCase().replace('-', '_'));
        }
    }

    public String changeMenu(String menuName) {
        MenuMode mode = resolveMenuMode(menuName);
        if (GeneralApp.getCurrentPlayer() == null) {
            GeneralApp.getInstance().setCurrentMenu(mode);
        } else {
            GeneralApp.getCurrentPlayer().getRamApp().setCurrMenu(mode);
        }
        return "current menu: " + mode.name();
    }

    public String showCurrentMenu() {
        if (GeneralApp.getCurrentPlayer() == null) return "current menu is " + GeneralApp.getCurrentMenu().name();
        return "current menu is " + GeneralApp.getCurrentPlayer().getRamApp().getCurrMenu().name();
    }

    abstract void exit();
}
