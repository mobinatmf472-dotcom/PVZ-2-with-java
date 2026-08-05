package com.workshop.views.minigameViews;

import com.workshop.controllers.menues.GameController;
import com.workshop.controllers.menues.miniGamesController.BeghouledController;
import com.workshop.models.enums.commands.BeghouledCommands;
import com.workshop.models.enums.messages.BeghouledErrors;
import com.workshop.views.MenuView;


public class BeghouledView implements MenuView {

    private GameController gameController = new GameController();
    private BeghouledController beghouledController = new BeghouledController();

    @Override
    public void show() {
        System.out.println("=== Welcome to Beghouled! (match-3 mini-game) ===");
        System.out.println("Swap two adjacent plants to make a line of 3+ same plants.");
        System.out.println("Each match gives Beghouled suns (separate from normal suns); spend them on upgrades.");
        System.out.println("You start with 500 Beghouled suns - enough for your first upgrade!");
        System.out.println("A swap does NOT happen instantly: it is queued, and only after 300 ticks of advance time");
        System.out.println("the plants are swapped and the match is checked (in sync with the zombie spawn pace).");
        System.out.println("Reach the target number of matches to destroy all zombies and win!");
        System.out.println("If a zombie eats a plant, its tile becomes a crater forever. Don't let zombies reach your" +
                " house!");
        System.out.println("Commands:");
        System.out.println("1. show map");
        System.out.println("2. swap plant -l (x1, y1) with (x2, y2)   (x = column, y = row; resolves after 300 ticks)");
        System.out.println("3. advance time -t <n> ticks");
        System.out.println("4. upgrade plant -t <plant name>");
        System.out.println("5. show sun amount");
        System.out.println("6. show progress");
        System.out.println("7. show upgrades");
        System.out.println("8. cheat add -n <n> suns   |   cheat add -n <n> matches");
        System.out.println("9. help   |   exit");
        System.out.println(beghouledController.showUpgradeTable());
        System.out.println(beghouledController.showMap());
    }

    @Override
    public void handleCommand(String input) {
        input = input.trim();

        if (BeghouledCommands.ADVANCE_TIME.matches(input)) {
            // استفاده مجدد از موتور گذر زمان موجود (مثل بقیه مینی‌گیم‌ها)
            System.out.println(gameController.advanceTime(input));
        } else if (BeghouledCommands.SHOW_MAP.matches(input)) {
            System.out.println(beghouledController.showMap());
        } else if (BeghouledCommands.SWAP_PLANT.matches(input)) {
            int x1 = Integer.parseInt(BeghouledCommands.SWAP_PLANT.getGroup(input, "x1"));
            int y1 = Integer.parseInt(BeghouledCommands.SWAP_PLANT.getGroup(input, "y1"));
            int x2 = Integer.parseInt(BeghouledCommands.SWAP_PLANT.getGroup(input, "x2"));
            int y2 = Integer.parseInt(BeghouledCommands.SWAP_PLANT.getGroup(input, "y2"));
            System.out.println(beghouledController.swapPlants(x1, y1, x2, y2));
        } else if (BeghouledCommands.UPGRADE_PLANT.matches(input)) {
            System.out.println(beghouledController.upgradePlant(
                    BeghouledCommands.UPGRADE_PLANT.getGroup(input, "type")));
        } else if (BeghouledCommands.SHOW_SUN_AMOUNT.matches(input)) {
            System.out.println(beghouledController.showSunAmount());
        } else if (BeghouledCommands.SHOW_PROGRESS.matches(input)) {
            System.out.println(beghouledController.showProgress());
        } else if (BeghouledCommands.SHOW_UPGRADES.matches(input)) {
            System.out.println(beghouledController.showUpgradeTable());
        } else if (BeghouledCommands.CHEAT_ADD_SUNS.matches(input)) {
            int count = Integer.parseInt(BeghouledCommands.CHEAT_ADD_SUNS.getGroup(input, "count"));
            System.out.println(beghouledController.cheatAddSuns(count));
        } else if (BeghouledCommands.CHEAT_ADD_MATCHES.matches(input)) {
            int count = Integer.parseInt(BeghouledCommands.CHEAT_ADD_MATCHES.getGroup(input, "count"));
            System.out.println(beghouledController.cheatAddMatches(count));
        } else if (BeghouledCommands.EXIT.matches(input)) {
            System.out.println(gameController.exitGameMenu());
        } else if (BeghouledCommands.HELP.matches(input)) {

            show();
        } else {
            System.out.println(BeghouledErrors.INVALID_COMMAND.getFormatted());
        }
    }
}
