package com.workshop.views;

import com.workshop.controllers.menues.NewsMenuController;
import com.workshop.models.enums.commands.NewsMenuCommands;
import com.workshop.models.enums.messages.MenuMessages;
import com.workshop.models.enums.messages.NewsMenuMessages;

import java.util.List;

public class NewsMenuView implements MenuView {

    private final NewsMenuController controller = new NewsMenuController();

    @Override
    public void show() {
        System.out.println(NewsMenuMessages.HELP.getFormatted());
    }

    @Override
    public void handleCommand(String input) {
        input = input.trim();

        if (NewsMenuCommands.SHOW_ALL.matches(input)) {
            List<String> allNews = controller.getAllNews();
            if (allNews == null || allNews.isEmpty()) {
                System.out.println(NewsMenuMessages.NO_NEWS.getFormatted());
            } else {
                System.out.println(NewsMenuMessages.ALL_NEWS_HEADER.getFormatted());
                for (String news : allNews) {
                    System.out.println(NewsMenuMessages.NEWS_ITEM.getFormatted(news));
                }
            }
        }
        else if (NewsMenuCommands.SHOW_UNREAD.matches(input)) {
            List<String> unreadNews = controller.getUnreadNews();
            if (unreadNews == null || unreadNews.isEmpty()) {
                System.out.println(NewsMenuMessages.NO_UNREAD_NEWS.getFormatted());
            } else {
                System.out.println(NewsMenuMessages.UNREAD_NEWS_HEADER.getFormatted());
                for (String news : unreadNews) {
                    System.out.println(NewsMenuMessages.NEWS_ITEM.getFormatted(news));
                }
            }
        }
        else if (NewsMenuCommands.SHOW_CURRENT.matches(input)) {
//            System.out.println(controller.showCurrentMenu());
        }
        else if (NewsMenuCommands.SHOW.matches(input)) {
            show();
        }
        else if (NewsMenuCommands.EXIT.matches(input)) {
            System.out.println(controller.exit());
        }
        else {
            System.out.println(MenuMessages.INVALID_COMMAND.getFormatted());
        }
    }
}
