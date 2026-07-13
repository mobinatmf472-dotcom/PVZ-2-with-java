package views;

import controllers.menues.NewsMenuController;
import models.GeneralApp;
import models.News;
import models.enums.MenuMode;

import java.util.List;

public class NewsMenuView implements MenuView {
    private NewsMenuController controller = new NewsMenuController();

    @Override
    public void show() {
        System.out.println("--- News Menu ---");
        System.out.println("Available commands:");
        System.out.println("- show all");
        System.out.println("- show unread");
        System.out.println("- exit");
    }

    @Override
    public void handleCommand(String command) {
        if (command.equalsIgnoreCase("show all")) {
            List<String> allNews = controller.getAllNews();
            if (allNews == null || allNews.isEmpty()) {
                System.out.println("No news available.");
            } else {
                System.out.println("--- All News ---");
                for (int i = 0; i < allNews.size(); i++) {
                    System.out.println((i + 1) + ". " + allNews.get(i));
                }
            }
        }
        else if (command.equalsIgnoreCase("show unread")) {
            List<String> unreadNews = controller.getUnreadNews();
            if (unreadNews == null || unreadNews.isEmpty()) {
                System.out.println("You have no unread news.");
            } else {
                System.out.println("--- Unread News ---");
                for (int i = 0; i < unreadNews.size(); i++) {
                    System.out.println("- " + unreadNews.get(i));
                }
            }
        }
        else if (command.startsWith("read ")) {
            // نکته: برای کامل شدن این بخش، کنترلر شما باید بتونه خبر رو بر اساس ایندکس یا متن پیدا کنه.
            // در حال حاضر متد شما یک آبجکت News میگیره.
            System.out.println("This feature requires updating controller to accept index or title.");
            // controller.readNews(someNewsObject);
        }
        else if (command.equalsIgnoreCase("exit")) {
            // بازگشت به منوی اصلی
            GeneralApp.getCurrentPlayer().getRamApp().setCurrMenu(MenuMode.MAIN_MENU);
            System.out.println("Exited to Main Menu.");
        }
        else if (command.equalsIgnoreCase("show")) {
            show();
        }
        else {
            System.out.println("Invalid command in News Menu.");
        }
    }
}