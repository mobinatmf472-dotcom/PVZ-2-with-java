package com.workshop.views;

import com.workshop.controllers.menues.SettingsMenuController;
import com.workshop.models.enums.commands.SettingsMenuCommands;
import com.workshop.models.enums.messages.MenuMessages;
import com.workshop.models.enums.messages.SettingsMenuMessages;

public class SettingMenuView implements MenuView {

    private final SettingsMenuController controller = new SettingsMenuController();

    @Override
    public void show() {
        System.out.println(SettingsMenuMessages.HELP.getFormatted());
        System.out.println(SettingsMenuMessages.CURRENT_DIFFICULTY.getFormatted(controller.getCurrentDifficulty()));
    }

    @Override
    public void handleCommand(String input) {
        input = input.trim();

        if (SettingsMenuCommands.CHANGE_DIFFICULTY.matches(input)) {
            System.out.println(controller.changeDifficulty(SettingsMenuCommands.CHANGE_DIFFICULTY
                .getGroup(input, "level")));
        }
        else if (SettingsMenuCommands.SHOW_CURRENT.matches(input)) {
//            System.out.println(controller.showCurrentMenu());
        }
        else if (SettingsMenuCommands.SHOW.matches(input)) {
            show();
        }
        else if (SettingsMenuCommands.EXIT.matches(input)) {
            System.out.println(controller.exit());
        }
        else {
            System.out.println(MenuMessages.INVALID_COMMAND.getFormatted());
        }
    }
}
