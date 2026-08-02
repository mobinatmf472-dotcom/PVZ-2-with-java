package models.enums;

import views.*;
import views.minigameViews.IZombieView;
import views.minigameViews.VaseBreakerView;
import views.minigameViews.WallNutBowlingView;
import views.minigameViews.ZombotanyView;
import views.minigameViews.BeghouledView;

public enum MenuMode {
    AUTH_MENU(new AuthMenuView()),
    LOGIN_MENU(new LoginMenuView()),
    MAIN_MENU(new MainMenuView()),
    GAME_CHAPTER_MENU(new GameChapterMenuView()),
    CHOOSE_PLANT_MENU(new ChoosePlantView()),
    GAME_PLAY(new GameMenuView()),
    COLLECTION_MENU(new CollectionMenuView()),
    GREEN_HOUSE_MENU(new GreenHouseMenuView()),
    NEWS_MENU(new NewsMenuView()),
    PROFILE_MENU(new ProfileMenuView()),
    SETTING_MENU(new SettingMenuView()),
    SHOP_MENU(new ShopMenuView()),
    MINI_GAME_MENU(new MiniGamesPageView()),
    WALL_NUT_BOWLING_MENU(new WallNutBowlingView()),
    I_ZOMBIE_MENU(new IZombieView()),
    VASE_BREAKER_MENU(new VaseBreakerView()),
    ZOMBOTANY_MENU(new ZombotanyView()),
    BEGHOULED_MENU(new BeghouledView()),
    TRAVEL_LOG_MENU(new TravelLogMenuView());

    private final MenuView menu;

    MenuMode(MenuView menu) {
        this.menu = menu;
    }

    public MenuView getMenuInstance() {
        return menu;
    }
}
