package views;

import controllers.menues.TravelLogMenuController;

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
        } else if (command.equalsIgnoreCase("show quests")) {
            System.out.println(controller.showCurrentPage());
        } else if (command.startsWith("enter menu ")) {
            String menuName = command.replace("enter menu ", "").trim().toUpperCase();
            try {
                System.out.println(controller.changeMenu(menuName));
            } catch (IllegalArgumentException e) {
                System.out.println("Error: Menu '" + menuName + "' does not exist.");
            }
        } else if (command.equals("show current menu")) {
            System.out.println(controller.showCurrentMenu());
        } else if (command.equalsIgnoreCase("exit")) {
            controller.exit();
            System.out.println("Exited to Main Menu.");
        } else if (command.equalsIgnoreCase("show")) {
            show();
        } else {
            System.out.println("Invalid command. Use: travel log page <page_name> | show quests | exit");
        }
    }
}
