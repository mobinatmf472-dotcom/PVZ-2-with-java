package controllers.menues;

import models.GeneralApp;
import models.enums.MenuMode;
import models.enums.QuestCategory;
import services.TravelLogMenuService;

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
        if (pageName == null || pageName.isBlank()) return "Error: page name is required.";
        String target = pageName.trim().toLowerCase();

        if (target.equals("minigame") || target.equals("minigames")) {
            currentPage = "minigame";
            return service.buildMinigamePage();
        }

        QuestCategory category = QuestCategory.fromPageName(target);
        if (category == null) return "Error: page '" + pageName + "' does not exist in travel log.";
        currentPage = category.getPageName();
        return service.buildQuestPage(category);
    }

    /** نمایش دوباره‌ی صفحه‌ی فعلی */
    public String showCurrentPage() {
        return changePage(currentPage);
    }

    @Override
    public void exit() {
        GeneralApp.getCurrentPlayer().getRamApp().setCurrMenu(MenuMode.MAIN_MENU);
    }
}
