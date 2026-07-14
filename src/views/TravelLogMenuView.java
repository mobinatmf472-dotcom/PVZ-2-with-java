package views;

import controllers.menues.TravelLogMenuController;
import models.enums.commands.MenuNavigationCommands;

public class TravelLogMenuView implements MenuView {

    private final TravelLogMenuController controller = new TravelLogMenuController();

    @Override
    public void show() {
        System.out.println(controller.showPages());
    }

    @Override
    public void handleCommand(String command) {
        if (command == null) return;
        command = command.trim();

        if (command.startsWith("travel log page ")) {
            String pageName = command.substring("travel log page ".length());
            System.out.println(controller.changePage(pageName));
        } else if (command.equalsIgnoreCase("show quests") || command.equalsIgnoreCase("menu travel-log")) {
            System.out.println(controller.showCurrentPage());
        } else if (MenuNavigationCommands.MENU_ENTER.matches(command)) {
            String menuName = MenuNavigationCommands.MENU_ENTER.getGroup(command, "menuName");
            System.out.println(controller.changeMenu(menuName));
        } else if (MenuNavigationCommands.MENU_SHOW_CURRENT.matches(command)) {
            System.out.println(controller.showCurrentMenu());
        } else if (MenuNavigationCommands.MENU_EXIT.matches(command) || MenuNavigationCommands.EXIT.matches(command)) {
            controller.exit();
            System.out.println("Exited to Main Menu.");
        } else if (MenuNavigationCommands.SHOW.matches(command)) {
            show();
        } else {
            System.out.println("Invalid command. Use: travel log page <page_name> | show quests | menu exit");
        }
    }
}
