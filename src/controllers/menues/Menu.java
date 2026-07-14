package controllers.menues;

import models.GeneralApp;
import models.enums.MenuMode;
import models.enums.messages.MenuMessages;

/**
 * کلاس پایه‌ی همه‌ی کنترلرهای منو.
 * منوی فعلی فقط در GeneralApp نگهداری می‌شود (نه در RamApp).
 */
abstract class Menu {

    protected MenuMode resolveMenuMode(String rawName) {
        if (rawName == null) return null;
        String name = rawName.trim().toLowerCase().replace("_", "-");
        switch (name) {
            case "login": case "login-menu": return MenuMode.LOGIN_MENU;
            case "register": case "auth": case "signup": case "sign-up": return MenuMode.AUTH_MENU;
            case "main": case "main-menu": return MenuMode.MAIN_MENU;
            case "game": case "play": case "game-menu": return MenuMode.GAME_CHAPTER_MENU;
            case "settings": case "setting": return MenuMode.SETTING_MENU;
            case "news": return MenuMode.NEWS_MENU;
            case "profile": return MenuMode.PROFILE_MENU;
            case "collection": return MenuMode.COLLECTION_MENU;
            case "greenhouse": case "green-house": return MenuMode.GREEN_HOUSE_MENU;
            case "travel-log": case "travel": case "quest": case "quests": return MenuMode.TRAVEL_LOG_MENU;
            case "shop": return MenuMode.SHOP_MENU;
            default:
                try {
                    return MenuMode.valueOf(rawName.trim().toUpperCase().replace('-', '_'));
                } catch (IllegalArgumentException e) {
                    return null;
                }
        }
    }

    public String changeMenu(String menuName) {
        if (menuName == null || menuName.isBlank()) {
            return MenuMessages.MENU_NOT_FOUND.getFormatted(String.valueOf(menuName));
        }
        String name = menuName.trim().toLowerCase().replace("_", "-");
        // لیدربورد دیگر منو نیست؛ فقط یک دستور در منوی اصلی است
        if (name.equals("leaderboard") || name.equals("leader-board")) {
            return MenuMessages.LEADERBOARD_NOT_A_MENU.getFormatted();
        }
        MenuMode mode = resolveMenuMode(name);
        if (mode == null) return MenuMessages.MENU_NOT_FOUND.getFormatted(menuName.trim());
        GeneralApp.getInstance().setCurrentMenu(mode);
        return MenuMessages.CURRENT_MENU.getFormatted(mode.name());
    }

    public String showCurrentMenu() {
        return MenuMessages.CURRENT_MENU_IS.getFormatted(GeneralApp.getCurrentMenu().name());
    }

    /** تغییر منوی فعلی و برگرداندن پیام «به کدام منو رفتیم» */
    protected String exitTo(MenuMode target) {
        GeneralApp.getInstance().setCurrentMenu(target);
        return MenuMessages.EXITED_TO.getFormatted(target.name());
    }

    /** خروج از این منو؛ پیام مقصد را برمی‌گرداند */
    public abstract String exit();
}
