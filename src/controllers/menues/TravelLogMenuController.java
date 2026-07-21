package controllers.menues;

import models.enums.MenuMode;
import models.enums.QuestCategory;
import services.TravelLogMenuService;
import models.enums.messages.TravelLogMenuMessages;

/**
 * کنترلر منوی travel log: نمایش صفحات کوئست‌ها (بر اساس دسته‌بندی) و صفحه مینی‌گیم.
 * دستور طبق داک: travel log page <page_name>
 */
public class TravelLogMenuController extends Menu {

    private final TravelLogMenuService service = new TravelLogMenuService();
    private String currentPage = QuestCategory.DAILY.getPageName();

    /** لیست صفحات موجود */
    public String showPages() {
        return service.buildPagesList();
    }

    /** تغییر صفحه: travel log page <page_name> */
    public String changePage(String pageName) {
        if (pageName == null || pageName.isBlank()) return TravelLogMenuMessages.PAGE_NAME_REQUIRED.getFormatted();
        String target = pageName.trim().toLowerCase();

        if (target.equals("progress")) {
            currentPage = "progress";
            return service.buildProgressPage();
        }

        if (target.equals("minigame") || target.equals("minigames")) {
            currentPage = "minigame";
            exitTo(MenuMode.MINI_GAME_MENU);
            return TravelLogMenuMessages.ENTERED_MINI_GAMES.getFormatted();
        }

        QuestCategory category = QuestCategory.fromPageName(target);
        if (category == null) return TravelLogMenuMessages.PAGE_NOT_FOUND.getFormatted(pageName);
        currentPage = category.getPageName();
        return service.buildQuestPage(category);
    }

    /** نمایش دوباره‌ی صفحه‌ی فعلی */
    public String showCurrentPage() {
        return changePage(currentPage);
    }

    @Override
    public String exit() {
        return exitTo(MenuMode.MAIN_MENU);
    }
}
