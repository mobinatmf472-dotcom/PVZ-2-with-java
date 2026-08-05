package com.workshop.views.minigameViews;

import com.workshop.controllers.menues.GameController;
import com.workshop.controllers.menues.miniGamesController.WallNutBowlingController;
import com.workshop.models.enums.commands.GameMenuCommands;
import com.workshop.models.enums.commands.WallNutMiniGameCommands;
import com.workshop.views.MenuView;

public class WallNutBowlingView implements MenuView {
    private GameController controller = new GameController();
    private WallNutBowlingController wallNutBowlingController = new WallNutBowlingController();

    @Override
    public void show() {
        System.out.println("Welcome to the Wall-nut Bowling game! Let's roll some nuts!");
    }

    @Override
    public void handleCommand(String input) {
        input = input.trim();

        if (GameMenuCommands.ADVANCE_TIME.matches(input)) {
            System.out.println(controller.advanceTime(input));
        }
        else if (GameMenuCommands.SHOW_MAP.matches(input)) {
            // دقت کنید: برای مینی‌گیم از showMap اختصاصی همین کنترلر استفاده می‌کنیم
            System.out.println(wallNutBowlingController.showMap());
        }
        else if (WallNutMiniGameCommands.SHOW_CONVEYOR.matches(input)) {
            System.out.println(wallNutBowlingController.showConveyorBelt());
        }
        else if (input.equalsIgnoreCase("exit")) {
            System.out.println(controller.exitGameMenu());
        }
        else if (WallNutMiniGameCommands.PUT_BOWLING.matches(input)) {
            int index = Integer.parseInt(WallNutMiniGameCommands.PUT_BOWLING.getGroup(input, "index"));
            int xPosition = Integer.parseInt(WallNutMiniGameCommands.PUT_BOWLING.getGroup(input, "x"));
            int yPosition = Integer.parseInt(WallNutMiniGameCommands.PUT_BOWLING.getGroup(input, "y"));

            // دقت کنید: متد شما (row, col, index) می‌گیرد که row همان y و col همان x است
            System.out.println(wallNutBowlingController.plantBowlings(yPosition, xPosition, index));
        }
        else if (GameMenuCommands.EXIT_GAME.matches(input)) {
            System.out.println(controller.exitGameMenu());
        }
        else {
            System.out.println("Invalid command in Wall-nut Bowling!");
        }
    }
}
