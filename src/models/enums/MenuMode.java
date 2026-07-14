package models.enums;

import views.*;

public enum MenuMode {
    AUTH_MENU(new AuthMenuView()),
    COLLECTION_MENU(new CollectionMenuView()),
    GAME_CHAPTER_MENU(new GameChapterMenuView()),
    GREEN_HOUSE_MENU(new GreenHouseMenuView()),
    LEADER_BOARD_MENU(new LeaderBoardMenuView()),
    MAIN_MENU(new MainMenuView()),
    NEWS_MENU(new NewsMenuView()),
    PROFILE_MENU(new ProfileMenuView()),
    REGISTER_MENU(new RegisterMenuView()),
    SETTING_MENU(new SettingMenuView()),
    SHOP_MENU(new ShopMenuView()),
    TRAVEL_LOG_MENU(new TravelLogMenuView()),
    GAME_PLAY(new GameMenuView()),
    CHOOSE_PLANT_MENU(new ChoosePlantView()),
    LOGIN_MENU(new LoginMenuView()),
    EXIT_MENU(null);

    private final MenuView menu;

    MenuMode(MenuView menu) {
        this.menu = menu;
    }
    public MenuView getMenuInstance() {
        return menu;
    }

}
