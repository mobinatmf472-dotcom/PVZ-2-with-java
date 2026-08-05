package com.workshop.views;

import com.workshop.controllers.menues.TravelLogMenuController;
import com.workshop.models.enums.commands.TravelLogMenuCommands;
import com.workshop.models.enums.messages.MenuMessages;
import com.workshop.models.enums.messages.TravelLogMenuMessages;

public class TravelLogMenuView implements views.MenuView {

    private final TravelLogMenuController controller = new TravelLogMenuController();

    @Override
    public void show() {
        System.out.println(TravelLogMenuMessages.HELP.getFormatted());
        System.out.println(controller.showPages());
    }

    @Override
    public void handleCommand(String input) {
        if (input == null) return;
        input = input.trim();

        if (TravelLogMenuCommands.PAGE.matches(input)) {
            System.out.println(controller.changePage(TravelLogMenuCommands.PAGE.getGroup(input, "page")));
        }
        else if (TravelLogMenuCommands.SHOW_QUESTS.matches(input)) {
            System.out.println(controller.showCurrentPage());
        }
        else if (TravelLogMenuCommands.MENU_ENTER.matches(input)) {
            System.out.println(controller.changeMenu(TravelLogMenuCommands.MENU_ENTER.getGroup(input, "menuName")));
        }
        else if (TravelLogMenuCommands.SHOW_CURRENT.matches(input)) {
            System.out.println(controller.showCurrentMenu());
        }
        else if (TravelLogMenuCommands.SHOW.matches(input)) {
            show();
        }
        else if (TravelLogMenuCommands.EXIT.matches(input)) {
            System.out.println(controller.exit());
        }
        else {
            System.out.println(MenuMessages.INVALID_COMMAND.getFormatted());
        }
    }
}
