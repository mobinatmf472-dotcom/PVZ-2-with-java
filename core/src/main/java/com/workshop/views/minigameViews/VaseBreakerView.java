package com.workshop.views.minigameViews;

import com.workshop.controllers.menues.GameController;
import com.workshop.controllers.menues.miniGamesController.VaseBreakerController;
import com.workshop.models.enums.commands.GameMenuCommands;
import com.workshop.models.enums.commands.VaseBreakerCommands;
import com.workshop.views.MenuView;

import java.util.Scanner;

public class VaseBreakerView implements MenuView {
    private final VaseBreakerController controller = new VaseBreakerController();
    private final GameController gameController = new GameController();

    @Override
    public void show() {
        System.out.println("=== Welcome to Vase Breaker Mini-game! ===");
        System.out.println("Instructions:");
        System.out.println("  - Use 'break -l <x>, <y>' to shatter a vase.");
        System.out.println("  - Use 'plant -n <plant_name> -l <x>, <y>' to plant a seed card from your hand.");
        System.out.println("  - Use 'show hand' to see your won plants.");
        System.out.println("  - Use 'show map' to view the yard.");
        System.out.println("  - Type 'exit' to return to the main menu.");
        System.out.println();
        System.out.println(controller.showMap());

        Scanner scanner = new Scanner(System.in);
        while (true) {
            System.out.print("VaseBreaker > ");
            String command = scanner.nextLine().trim();
            if (VaseBreakerCommands.EXIT.getMatcher(command).matches()) {
                System.out.println("Exiting Vase Breaker...");
                break;
            }
            handleCommand(command);
        }
    }

    @Override
    public void handleCommand(String command) {
        if (VaseBreakerCommands.BREAK_VASE.getMatcher(command).matches()) {
            int xPosition = Integer.parseInt(VaseBreakerCommands.BREAK_VASE.getGroup(command, "x"));
            int yPosition = Integer.parseInt(VaseBreakerCommands.BREAK_VASE.getGroup(command, "y"));
            System.out.println(controller.breakVase(xPosition, yPosition));
        }
        else if (VaseBreakerCommands.PLANT_PLANT.getMatcher(command).matches()) {
            String name = VaseBreakerCommands.PLANT_PLANT.getGroup(command, "type").trim();
            int xPosition = Integer.parseInt(VaseBreakerCommands.PLANT_PLANT.getGroup(command, "x"));
            int yPosition = Integer.parseInt(VaseBreakerCommands.PLANT_PLANT.getGroup(command, "y"));
            System.out.println(controller.plantPlant(name, xPosition, yPosition));
        }
        else if (VaseBreakerCommands.SHOW_MAP.getMatcher(command).matches()) {
            System.out.println(controller.showMap());
        } else if (GameMenuCommands.ADVANCE_TIME.matches(command)) {
            System.out.println(gameController.advanceTime(command));
        } else if (VaseBreakerCommands.SHOW_HAND.getMatcher(command).matches()) {
            System.out.println(controller.showHand());
        } else if (GameMenuCommands.EXIT_GAME.matches(command)) {
            System.out.println(gameController.exitGameMenu());
        } else {
            System.out.println("Invalid command! Try 'break -l <x>, <y>' or 'show hand'.");
        }
    }
}
