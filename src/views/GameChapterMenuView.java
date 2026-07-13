package views;

import controllers.menues.GameChaptersMenuController;

public class GameChapterMenuView implements MenuView {
    private GameChaptersMenuController controller = new GameChaptersMenuController();

    @Override
    public void show() {
        System.out.println("--- Game Chapters Menu ---");
    }

    @Override
    public void handleCommand(String command) {
        String[] parts = command.split(" ");

        if (command.startsWith("show wallet ")) {
            String walletType = command.replace("show wallet ", "").trim();
            System.out.println(controller.changeMenu(walletType + "-wallet"));

        } else if (command.startsWith("cheat ") && parts.length == 3) {
            try {
                String type = parts[1];
                int amount = Integer.parseInt(parts[2]);
                controller.GameMenuCheat(type, amount);
                System.out.println("Cheat activated: " + amount + " " + type + " added.");
            } catch (NumberFormatException e) {
                System.out.println("Amount must be a number.");
            }

        } else if (command.equalsIgnoreCase("exit")) {
            controller.exit();
        } else {
            System.out.println("Invalid command. Use: show wallet [coin/gem], cheat [type] [amount]");
        }
    }
}