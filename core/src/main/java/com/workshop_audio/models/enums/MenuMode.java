package com.workshop.models.enums;

import com.workshop.views.*;
import com.workshop.views.minigameViews.*;

public enum MenuMode {
//    AUTH_MENU(new AuthMenuView()),
//    LOGIN_MENU(new LoginMenuView()),
//    MAIN_MENU(new MainMenuView()),
    // GameChapterMenuView is a libGDX Screen now (graphical), reached via
    // Uimanager.setScreen(new GameChapterMenuView()) instead of this lookup.
    GAME_CHAPTER_MENU(null),
    // ChoosePlantView is a libGDX Screen now (graphical), reached via
    // Uimanager.setScreen(new ChoosePlantView(...)) instead of this lookup.
    CHOOSE_PLANT_MENU(null),
    GAME_PLAY(new GameMenuView()),
//    COLLECTION_MENU(new CollectionMenuView()),
//    GREEN_HOUSE_MENU(new GreenHouseMenuView()),
    // NewsMenuView/ProfileMenuView/SettingMenuView are libGDX Screens now (graphical),
    // reached via Uimanager.setScreen(new NewsMenuView()) etc. instead of this lookup.
    NEWS_MENU(null),
    PROFILE_MENU(null),
    SETTING_MENU(null),
//    SHOP_MENU(new ShopMenuView()),
    MINI_GAME_MENU(new MiniGamesPageView()),
//    WALL_NUT_BOWLING_MENU(new WallNutBowlingView()),
//    I_ZOMBIE_MENU(new IZombieView()),
    // VaseBreakerView is a libGDX Screen now (graphical), reached via
    // Uimanager.setScreen(new VaseBreakerView()) instead of this lookup.
    VASE_BREAKER_MENU(null),
    ZOMBOTANY_MENU(new ZombotanyView()),
//    BEGHOULED_MENU(new BeghouledView()),
    // TravelLogMenuView is a libGDX Screen now (graphical), reached via
    // Uimanager.setScreen(new TravelLogMenuView()) instead of this lookup.
    TRAVEL_LOG_MENU(null);

    private final MenuView menu;

    MenuMode(MenuView menu) {
        this.menu = menu;
    }

    public MenuView getMenuInstance() {
        return menu;
    }
}
