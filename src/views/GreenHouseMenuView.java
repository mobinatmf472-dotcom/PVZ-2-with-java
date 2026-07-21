package views;

import controllers.menues.GreenHouseController;
import models.enums.commands.GreenHouseMenuCommands;
import models.enums.commands.MainMenuCommands;
import models.enums.messages.GreenHouseMenuMessages;
import models.enums.messages.MenuMessages;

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
            int x = Integer.parseInt(GreenHouseMenuCommands.PLANT_POT.getGroup(input, "x"));
            int y = Integer.parseInt(GreenHouseMenuCommands.PLANT_POT.getGroup(input, "y"));
            System.out.println(GreenHouseController.doThePlant(x, y));
        }
        else if (GreenHouseMenuCommands.COLLECT.matches(input)) {
            int x = Integer.parseInt(GreenHouseMenuCommands.COLLECT.getGroup(input, "x"));
            int y = Integer.parseInt(GreenHouseMenuCommands.COLLECT.getGroup(input, "y"));
            System.out.println(GreenHouseController.collect(x, y));
        }
        else if (GreenHouseMenuCommands.GROW.matches(input)) {
            int x = Integer.parseInt(GreenHouseMenuCommands.GROW.getGroup(input, "x"));
            int y = Integer.parseInt(GreenHouseMenuCommands.GROW.getGroup(input, "y"));
            System.out.println(GreenHouseController.grow(x, y));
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
