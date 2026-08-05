package com.workshop.views;

import com.workshop.controllers.menues.LoginMenuController;
import com.workshop.models.enums.commands.LoginMenuCommands;
import com.workshop.models.enums.commands.LoginMenuDocCommands;
import com.workshop.models.enums.messages.LoginMenuMessages;
import com.workshop.models.enums.messages.MenuMessages;

public class LoginMenuView implements MenuView {

    private final LoginMenuController controller = new LoginMenuController();

    @Override
    public void show() {
        System.out.println(LoginMenuMessages.HELP.getFormatted());
    }

    private void handlePasswordResetMode(String input) {
        if (LoginMenuDocCommands.CANCEL_FORGOT_PASS.matches(input)) {
            System.out.println(controller.cancelResetPassword()); return;
        }
        if (LoginMenuCommands.ANSWER.matches(input)) {
            System.out.println(controller.handleForgotPasswordStep2(
                    LoginMenuCommands.ANSWER.getGroup(input, "answer"),
                    LoginMenuCommands.ANSWER.getGroup(input, "newPassword"),
                    LoginMenuCommands.ANSWER.getGroup(input, "passwordConfirm")));
        } else if (LoginMenuCommands.EXIT.matches(input)) {
            System.out.println(controller.exit());
        } else {
            System.out.println(LoginMenuMessages.RESET_MODE_LOCK.getFormatted());
            System.out.println(LoginMenuMessages.ANSWER_FORMAT.getFormatted());
        }
    }
    public void handleCommand(String input) {
        input = input.trim();
        if (controller.isWaitingForPasswordReset()) {
            handlePasswordResetMode(input); return;
        }
        if (LoginMenuCommands.LOGIN.matches(input)) {
            String username = LoginMenuCommands.LOGIN.getGroup(input, "username");
            String password = LoginMenuCommands.LOGIN.getGroup(input, "password");
            boolean stayLoggedIn = LoginMenuCommands.LOGIN.getGroup(input, "stay") != null;
            String result = controller.handleLogin(username, password, stayLoggedIn);
            if (result.equals("SUCCESS")) {
                System.out.println(LoginMenuMessages.ENTER_MAIN_MENU.getFormatted());
            } else {
                System.out.println(result);
            }
        }
        else if (LoginMenuCommands.FORGOT_PASSWORD.matches(input)) {
            String result = controller.handleForgotPasswordStep1(
                    LoginMenuCommands.FORGOT_PASSWORD.getGroup(input, "username")
            , LoginMenuCommands.FORGOT_PASSWORD.getGroup(input, "email"));
            System.out.println(result);
            if (result.startsWith("SECURITY_QUESTION:")) {
                System.out.println(LoginMenuMessages.ANSWER_FORMAT.getFormatted());
            }
        }
        else if (LoginMenuCommands.ENTER_REGISTER_MENU.matches(input)) {
            System.out.println(controller.enterRegisterMenu());
        }
        else if (LoginMenuCommands.SHOW_CURRENT.matches(input)) {
            System.out.println(controller.showCurrentMenu());
        }
        else if (LoginMenuCommands.EXIT.matches(input)) {
            System.out.println(controller.exit());
        }
        else {
            System.out.println(MenuMessages.INVALID_COMMAND.getFormatted());
        }
    }
}
