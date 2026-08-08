package com.workshop.views;

import com.workshop.controllers.menues.ChoosePlantController;
import com.workshop.models.enums.commands.ChoosePlantMenuCommands;
import com.workshop.models.enums.messages.ChoosePlantMenuMessages;
import com.workshop.models.enums.messages.MenuMessages;

public class ChoosePlantView implements MenuView {

    private final ChoosePlantController controller = new ChoosePlantController();

    /** استفاده در {@link TerminalGameBridge} برای فراخوانی مستقیم startGame() و خواندن نتیجه‌اش. */
    public ChoosePlantController getController() {
        return controller;
    }

    @Override
    public void show() {
        System.out.println(ChoosePlantMenuMessages.HELP.getFormatted());
    }

    @Override
    public void handleCommand(String input) {
        input = input.trim();

        if (ChoosePlantMenuCommands.SHOW_ALL_PLANTS.matches(input)) {
            System.out.println(controller.showAllPlants());
        }
        else if (ChoosePlantMenuCommands.SHOW_AVAILABLE_PLANTS.matches(input)) {
            System.out.println(controller.showAvailablePlants());
        }
        else if (ChoosePlantMenuCommands.COPY_IMITATER.matches(input)) {
            System.out.println(controller.copyImitater(ChoosePlantMenuCommands.COPY_IMITATER.getGroup(input, "type")));
        }
        else if (ChoosePlantMenuCommands.ADD_PLANT.matches(input)) {
            System.out.println(controller.addPlant(ChoosePlantMenuCommands.ADD_PLANT.getGroup(input, "type")));
        }
        else if (ChoosePlantMenuCommands.REMOVE_PLANT.matches(input)) {
            System.out.println(controller.removePlant(ChoosePlantMenuCommands.REMOVE_PLANT.getGroup(input, "type")));
        }
        else if (ChoosePlantMenuCommands.BOOST_PLANT.matches(input)) {
            System.out.println(controller.boostPlant(ChoosePlantMenuCommands.BOOST_PLANT.getGroup(input, "type")));
        }
        else if (ChoosePlantMenuCommands.START_GAME.matches(input)) {
            System.out.println(controller.startGame());
        }
        else if (ChoosePlantMenuCommands.SHOW_CURRENT.matches(input)) {
//            System.out.println(controller.showCurrentMenu());
        }
        else if (ChoosePlantMenuCommands.SHOW.matches(input)) {
            show();
        }
        else if (ChoosePlantMenuCommands.EXIT.matches(input)) {
            System.out.println(controller.exit());
        }
        else {
            System.out.println(MenuMessages.INVALID_COMMAND.getFormatted());
        }
    }
}
