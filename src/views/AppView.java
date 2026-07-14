package views;

import models.GeneralApp;
import models.enums.MenuMode;

import java.util.Scanner;

public class AppView {
    public static void run() {
        System.out.println("run is calling!");
        Scanner scanner = new Scanner(System.in);

        while (true) {
            MenuView view;

            if (GeneralApp.getCurrentPlayer() == null) {
                view = GeneralApp.getInstance().getCurrentMenu().getMenuInstance();
            } else {
                view = GeneralApp.getCurrentPlayer().getRamApp().getCurrMenu().getMenuInstance();
            }

            String input = scanner.nextLine().trim();
            view.handleCommand(input);
        }
    }
}
