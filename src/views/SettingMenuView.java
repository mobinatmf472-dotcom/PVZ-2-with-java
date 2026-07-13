package views;

import controllers.menues.SettingsMenuController;

public class SettingMenuView implements MenuView {
    private SettingsMenuController controller = new SettingsMenuController();

    @Override
    public void show() {
        System.out.println("--- Settings Menu ---");
        System.out.println("Current difficulty: " + controller.getCurrentDifficulty() + " (1 = easiest, 5 = hardest)");
        System.out.println("Available commands:");
        System.out.println("- change difficulty [1-5]");
        System.out.println("- exit");
    }

    @Override
    public void handleCommand(String command) {
        String[] parts = command.split(" ");

        if (command.startsWith("change difficulty ") && parts.length == 3) {
            try {
                int level = Integer.parseInt(parts[2]);
                if (level >= 1 && level <= 5) {
                    controller.changeDifficulty(level);
                    System.out.println("Difficulty successfully changed to level " + level + ".");
                } else {
                    System.out.println("Error: Difficulty level must be between 1 and 5.");
                }
            } catch (NumberFormatException e) {
                System.out.println("Error: Please enter a valid number for difficulty.");
            }
        }
        else if (command.equalsIgnoreCase("exit")) {
            controller.exit();
        }
        else if (command.equalsIgnoreCase("show")) {
            show();
        }
        else {
            System.out.println("Invalid command. Use: change difficulty [level] or exit.");
        }
    }
}