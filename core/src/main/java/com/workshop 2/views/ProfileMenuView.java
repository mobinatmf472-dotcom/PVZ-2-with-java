package com.workshop.views;

import com.workshop.controllers.menues.ProfileMenuController;
import com.workshop.models.enums.commands.ProfileMenuCommands;
import com.workshop.models.enums.messages.MenuMessages;
import com.workshop.models.enums.messages.ProfileMenuMessages;

public class ProfileMenuView implements MenuView {

    private final ProfileMenuController controller = new ProfileMenuController();

    @Override
    public void show() {
        System.out.println(ProfileMenuMessages.HELP.getFormatted());
    }

    @Override
    public void handleCommand(String input) {
        input = input.trim();

        if (ProfileMenuCommands.SHOW_INFO.matches(input)) {
            System.out.println(controller.getUserInfoString());
        }
        else if (ProfileMenuCommands.CHANGE_USERNAME.matches(input)) {
            System.out.println(controller.changeUsername(ProfileMenuCommands.CHANGE_USERNAME
                .getGroup(input, "username")));
        }
        else if (ProfileMenuCommands.CHANGE_NICKNAME.matches(input)) {
            System.out.println(controller.changeNickname(ProfileMenuCommands.CHANGE_NICKNAME
                .getGroup(input, "nickname")));
        }
        else if (ProfileMenuCommands.CHANGE_EMAIL.matches(input)) {
            System.out.println(controller.changeEmail(ProfileMenuCommands.CHANGE_EMAIL.getGroup(input, "email")));
        }
        else if (ProfileMenuCommands.CHANGE_PASSWORD.matches(input)) {
            System.out.println(controller.changePassword(
                    ProfileMenuCommands.CHANGE_PASSWORD.getGroup(input, "oldPassword"),
                    ProfileMenuCommands.CHANGE_PASSWORD.getGroup(input, "newPassword")));
        }
        else if (ProfileMenuCommands.SHOW_CURRENT.matches(input)) {
//            System.out.println(controller.showCurrentMenu());
        }
        else if (ProfileMenuCommands.SHOW.matches(input)) {
            show();
        }
        else if (ProfileMenuCommands.EXIT.matches(input)) {
            System.out.println(controller.exit());
        }
        else {
            System.out.println(MenuMessages.INVALID_COMMAND.getFormatted());
        }
    }
}
