package views;

import controllers.menues.MainMenuController;
import models.enums.commands.MainMenuCommands;

public class MainMenuView implements MenuView {
    private MainMenuController controller = new MainMenuController();

    @Override
    public void show() {
        System.out.println("--- Main Menu ---");
        System.out.println("Commands:");
        System.out.println("menu enter game | settings | news | profile | greenhouse | travel-log | leaderboard | collection | shop");
        System.out.println("menu show current");
        System.out.println("menu logout");
    }

    @Override
    public void handleCommand(String command) {
        command = command.trim();
        if (MainMenuCommands.MENU_ENTER.matches(command)) {
            String menuName = MainMenuCommands.MENU_ENTER.getGroup(command, "menuName");
            System.out.println(controller.changeMenu(menuName));
        } else if (MainMenuCommands.MENU_SHOW_CURRENT.matches(command)) {
            System.out.println(controller.showCurrentMenu());
        } else if (MainMenuCommands.MENU_LOGOUT.matches(command)) {
            System.out.println(controller.logout());
        } else if (MainMenuCommands.SHOW.matches(command)) {
            show();
        } else {
            System.out.println("Invalid command. Use: menu enter <menu_name> | menu show current | menu logout");
        }
    }
}
