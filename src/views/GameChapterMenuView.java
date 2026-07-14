package views;

import controllers.menues.GameChaptersMenuController;
import models.enums.commands.GameMenuCommands;

public class GameChapterMenuView implements MenuView {
    private GameChaptersMenuController controller = new GameChaptersMenuController();

    @Override
    public void show() {
        System.out.println("--- Game Chapters Menu ---");
        System.out.println("Commands: show chapters | menu enter chapter -c <chaptername> -l <level> | menu coin-wallet | menu gem-wallet | menu cheat add <n> <coin/diamond> | menu exit");
    }

    @Override
    public void handleCommand(String command) {
        command = command.trim();
        if (GameMenuCommands.SHOW_CHAPTERS.matches(command)) {
            System.out.println(controller.showChapters());
        } else if (GameMenuCommands.ENTER_CHAPTER.matches(command)) {
            System.out.println(controller.enterChapter(command));
        } else if (command.equalsIgnoreCase("menu coin-wallet")) {
            System.out.println(controller.changeMenu("coin-wallet"));
        } else if (command.equalsIgnoreCase("menu gem-wallet")) {
            System.out.println(controller.changeMenu("gem-wallet"));
        } else if (command.matches("(?i)^\\s*menu\\s+cheat\\s+add\\s+\\d+\\s+(coin|diamond|gem)\\s*$")) {
            String[] parts = command.split("\\s+");
            int amount = Integer.parseInt(parts[3]);
            String type = parts[4];
            controller.GameMenuCheat(type, amount);
            System.out.println("Cheat activated: " + amount + " " + type + " added.");
        } else if (GameMenuCommands.EXIT_GAME.matches(command)) {
            controller.exit();
            System.out.println("Exited to Main Menu.");
        } else if (command.equalsIgnoreCase("show")) {
            show();
        } else {
            System.out.println("Invalid command in Game Chapter Menu.");
        }
    }
}
