package com.workshop.views;

import com.workshop.controllers.menues.MainMenuController;
import com.workshop.models.enums.commands.MainMenuCommands;
import com.workshop.models.enums.messages.MainMenuMessages;
import com.workshop.models.enums.messages.MenuMessages;

public class MainMenuView implements MenuView {

    private final MainMenuController controller = new MainMenuController();

    @Override
    public void show() {
        System.out.println(MainMenuMessages.HELP.getFormatted());
    }

    @Override
    public void handleCommand(String input) {
        input = input.trim();

        if (MainMenuCommands.MENU_SHOW_CURRENT.matches(input)) {
//            System.out.println(controller.showCurrentMenu());
        }
        else if (MainMenuCommands.MENU_ENTER.matches(input)) {
            System.out.println(controller.changeMenu(MainMenuCommands.MENU_ENTER.getGroup(input, "menuName")));
        }
        else if (MainMenuCommands.SHOW_LEADERBOARD.matches(input)) {
            System.out.println(controller.showLeaderboard());
        }
        else if (MainMenuCommands.SORT_LEADERBOARD.matches(input)) {
            System.out.println(controller.sortLeaderboard(
                    MainMenuCommands.SORT_LEADERBOARD.getGroup(input, "field"),
                    MainMenuCommands.SORT_LEADERBOARD.getGroup(input, "order")));
        }
        else if (MainMenuCommands.MENU_LOGOUT.matches(input)) {
            System.out.println(controller.logout());
        }
        else if (MainMenuCommands.SHOW.matches(input)) {
            show();
        }
        else if (MainMenuCommands.EXIT.matches(input)) {
            System.out.println(controller.exit());
        }
        else {
            System.out.println(MenuMessages.INVALID_COMMAND.getFormatted());
        }
    }
}
