package com.workshop.models.enums;

import com.workshop.views.*;
import com.workshop.views.minigameViews.*;

public enum MenuMode {
    GAME_CHAPTER_MENU(null),
    CHOOSE_PLANT_MENU(null),
    GAME_PLAY(new GameMenuView()),
    NEWS_MENU(null),
    PROFILE_MENU(null),
    SETTING_MENU(null),
    MINI_GAME_MENU(new MiniGamesPageView()),
    VASE_BREAKER_MENU(null),
    ZOMBOTANY_MENU(new ZombotanyView()),
    TRAVEL_LOG_MENU(null);

    private final MenuView menu;

    MenuMode(MenuView menu) {
        this.menu = menu;
    }

    public MenuView getMenuInstance() {
        return menu;
    }
}
