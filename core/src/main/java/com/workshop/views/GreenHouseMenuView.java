package com.workshop.views;

import com.workshop.controllers.menues.GreenHouseController;
import com.workshop.models.enums.commands.GreenHouseMenuCommands;
import com.workshop.models.enums.commands.MainMenuCommands;
import com.workshop.models.enums.messages.GreenHouseMenuMessages;
import com.workshop.models.enums.messages.MenuMessages;

public class GreenHouseMenuView implements MenuView {

    private final GreenHouseController controller = new GreenHouseController();

    @Override
    public void show() {
        System.out.println(GreenHouseMenuMessages.HELP.getFormatted());
        System.out.println(GreenHouseController.showGreenhouse());
    }

    @Override
    public void handleCommand(String input) {
        input = input.trim();

        if (GreenHouseMenuCommands.SHOW_GREENHOUSE.matches(input)) {
            show();
        }
        else if (GreenHouseMenuCommands.PLANT_POT.matches(input)) {
            int xPosition = Integer.parseInt(GreenHouseMenuCommands.PLANT_POT.getGroup(input, "x"));
            int yPosition = Integer.parseInt(GreenHouseMenuCommands.PLANT_POT.getGroup(input, "y"));
            System.out.println(GreenHouseController.doThePlant(xPosition, yPosition));
        }
        else if (GreenHouseMenuCommands.COLLECT.matches(input)) {
            int xPosition = Integer.parseInt(GreenHouseMenuCommands.COLLECT.getGroup(input, "x"));
            int yPosition = Integer.parseInt(GreenHouseMenuCommands.COLLECT.getGroup(input, "y"));
            System.out.println(GreenHouseController.collect(xPosition, yPosition));
        }
        else if (GreenHouseMenuCommands.GROW.matches(input)) {
            int xPosition = Integer.parseInt(GreenHouseMenuCommands.GROW.getGroup(input, "x"));
            int yPosition = Integer.parseInt(GreenHouseMenuCommands.GROW.getGroup(input, "y"));
            System.out.println(GreenHouseController.grow(xPosition, yPosition));
        }
        else if (GreenHouseMenuCommands.SHOW_CURRENT.matches(input)) {
            System.out.println(controller.showCurrentMenu());
        }
        else if (MainMenuCommands.MENU_ENTER.matches(input)) {
            System.out.println(controller.changeMenu(MainMenuCommands.MENU_ENTER.getGroup(input, "menuName")));
        }
        else if (GreenHouseMenuCommands.EXIT.matches(input)) {
            System.out.println(controller.exit());
        }
        else {
            System.out.println(MenuMessages.INVALID_COMMAND.getFormatted());
        }
    }
}
