package views;

import controllers.menues.LoginMenuController;
import models.enums.LoginMenuCommands;

import java.util.regex.Matcher;

public class LoginMenuView implements MenuView{

    private LoginMenuController controller = new LoginMenuController();
    @Override
    public void show() {

    }

    @Override
    public void handleCommand(String command) {
        command = command.trim();

        Matcher loginMatcher = LoginMenuCommands.LOGIN.getMatcher(command);
        Matcher forgotMatcher = LoginMenuCommands.FORGOT_PASSWORD.getMatcher(command);
        Matcher registerMenuMatcher = LoginMenuCommands.ENTER_REGISTER_MENU.getMatcher(command);
        Matcher exitMatcher = LoginMenuCommands.EXIT.getMatcher(command);

        // =================================================================
        // بخش اول: قفلِ وضعیت فراموشی رمز (استعلام مستقیم از کنترلر)
        // =================================================================
        if (controller.isWaitingForPasswordReset()) {

            Matcher answerMatcher = java.util.regex.Pattern.compile(
                "^answer\\s+-a\\s+(\\S+)\\s+-p\\s+(\\S+)\\s+-c\\s+(\\S+)$"
            ).matcher(command);

            if (answerMatcher.matches()) {
                String answer = answerMatcher.group(1);
                String newPassword = answerMatcher.group(2);
                String newPasswordConfirm = answerMatcher.group(3);

                // کنترلر وظیفه بررسی و باز کردن قفل را دارد
                String result = controller.handleForgotPasswordStep2(answer, newPassword, newPasswordConfirm);
                System.out.println(result);
            }
            else if (exitMatcher.matches()) {
                System.exit(0);
            }
            else {
                System.out.println("Error: You are resetting your password. Please provide your answer using format:");
                System.out.println("Format: answer -a <answer> -p <new_password> -c <password_confirm>");
            }
            return;
        }

        // =================================================================
        // بخش دوم: منوی عادی لاگین
        // =================================================================
        if (loginMatcher.matches()) {
            String result = controller.handleLogin(loginMatcher.group(1), loginMatcher.group(2));
            System.out.println(result);
            if (result.equals("SUCCESS")) {
                System.out.println("Entering Main Menu...");
            }

        } else if (forgotMatcher.matches()) {
            String result = controller.handleForgotPasswordStep1(forgotMatcher.group(1));
            System.out.println(result); // چاپ صورت سوال یا خطا
            if (result.startsWith("SECURITY_QUESTION:")) {
                System.out.println("Format to answer: answer -a <answer> -p <new_password> -c <password_confirm>");
            }

        } else if (registerMenuMatcher.matches()) {
            System.out.println("Navigating back to Register Menu...");

        } else if (exitMatcher.matches()) {
            System.exit(0);

        } else {
            System.out.println("Invalid command!");
        }
    }
}
