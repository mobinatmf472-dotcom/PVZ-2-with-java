package views;

import models.GeneralApp;

import java.util.Scanner;

public class AppView {
    public static void run() {
        Scanner scanner = new Scanner(System.in);
        models.enums.MenuMode previousMenu = null;

        while (true) {
            models.enums.MenuMode currentMenu = GeneralApp.getCurrentMenu();
            MenuView view = currentMenu.getMenuInstance();

            // اگه منو تغییر کرده بود، پیام خوش‌آمد/راهنما رو چاپ کن
            if (currentMenu != previousMenu) {
                view.show();
                previousMenu = currentMenu;
            }

            String input = scanner.nextLine().trim();
            view.handleCommand(input);
        }
    }
}
