package com.workshop.controllers.menues;

import com.workshop.models.enums.MenuMode;
import com.workshop.models.enums.QuestCategory;
import com.workshop.services.TravelLogMenuService;
import com.workshop.models.enums.messages.TravelLogMenuMessages;

public class TravelLogMenuController extends Menu {

    private final TravelLogMenuService service = new TravelLogMenuService();
    private String currentPage = QuestCategory.DAILY.getPageName();

    public String showPages() {
        return service.buildPagesList();
    }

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

    public String showCurrentPage() {
        return changePage(currentPage);
    }

    @Override
    public String exit() {
        return exitTo(MenuMode.GAME_CHAPTER_MENU);
    }
}
