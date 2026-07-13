package views;

import controllers.menues.MainMenuController;

public class MainMenuView implements MenuView {
    private MainMenuController controller = new MainMenuController();

    @Override
    public void show() {
        System.out.println("--- Main Menu ---");
        System.out.println("Available menus to enter:");
        System.out.println("- SHOP_MENU");
        System.out.println("- GREEN_HOUSE_MENU");
        System.out.println("- COLLECTION_MENU");
        System.out.println("- GAME_CHAPTERS_MENU");
        System.out.println("- SETTINGS_MENU");
        System.out.println("- NEWS_MENU");
        System.out.println("- TRAVEL_LOG_MENU");
        System.out.println("- LEADER_BOARD_MENU");
        System.out.println("Command format: enter menu [MENU_NAME]");
    }

    @Override
    public void handleCommand(String command) {
        if (command.startsWith("enter menu ")) {
            String menuName = command.replace("enter menu ", "").trim().toUpperCase();
            try {
                // اگر اسم منو در Enum ها وجود داشته باشه، کنترلر اون رو ست میکنه
                System.out.println(controller.changeMenu(menuName));
            } catch (IllegalArgumentException e) {
                System.out.println("Error: Menu '" + menuName + "' does not exist.");
            }
        } else if (command.equals("show current menu")) {
            System.out.println(controller.showCurrentMenu());
        } else if (command.equalsIgnoreCase("exit")) {
            controller.exit();
            System.out.println("Exited to Register Menu/Login Menu.");
        }
        else if (command.equalsIgnoreCase("show")) {
            show();
        }
        else {
            System.out.println("Invalid command. Use: enter menu [name] or exit.");
        }
    }
}