package views;

import controllers.menues.LoginMenuController;
import models.enums.LoginMenuCommands;
import models.GeneralApp;
import models.enums.MenuMode;

import java.util.regex.Matcher;

public class LoginMenuView implements MenuView {

   private final LoginMenuController controller = new LoginMenuController();

    @Override
    public void show() {
        System.out.println("=== Login Menu ===");
    }

    @Override
    public void handleCommand(String command) {
        command = command.trim();

        Matcher loginMatcher = LoginMenuCommands.LOGIN.getMatcher(command);
        Matcher forgotMatcher = LoginMenuCommands.FORGOT_PASSWORD.getMatcher(command);
        Matcher registerMenuMatcher = LoginMenuCommands.ENTER_REGISTER_MENU.getMatcher(command);
        Matcher exitMatcher = LoginMenuCommands.EXIT.getMatcher(command);
        Matcher showCurrentMatcher = LoginMenuCommands.SHOW_CURRENT.getMatcher(command);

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
                GeneralApp.getInstance().setCurrentMenu(MenuMode.AUTH_MENU);
                System.out.println("Exited to Register Menu.");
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
            String username = loginMatcher.group(1);
            String password = loginMatcher.group(2);

            // اگر گروپ ۳ نال نباشد، یعنی کاربر فلگ --stay-logged-in را وارد کرده است
            boolean stayLoggedIn = loginMatcher.group(3) != null;

            // ارسال سه پارامتر (نام کاربری، رمز، وضعیت ماندگاری) به کنترلر
            String result = controller.handleLogin(username, password, stayLoggedIn);
            System.out.println(result);

            if (result.equals("SUCCESS")) {
                System.out.println("Entering Main Menu...");
                // اینجا لایه راهبردی منوهای شما (مثلا MenuManager) متد اجرای MainMenu را صدا می‌زند
            }

        } else if (forgotMatcher.matches()) {
            String result = controller.handleForgotPasswordStep1(forgotMatcher.group(1));
            System.out.println(result); // چاپ صورت سوال یا خطا

            if (result.startsWith("SECURITY_QUESTION:")) {
               System.out.println("Format to answer: answer -a <answer> -p <new_password> -c <password_confirm>");
            }

       } else if (registerMenuMatcher.matches()) {
            GeneralApp.getInstance().setCurrentMenu(MenuMode.AUTH_MENU);
            System.out.println("Navigating back to Register Menu...");
        } else if (showCurrentMatcher.matches()) {
            System.out.println("current menu is " + GeneralApp.getCurrentMenu().name());
        } else if (exitMatcher.matches()) {
            GeneralApp.getInstance().setCurrentMenu(MenuMode.AUTH_MENU);
            System.out.println("Exited to Register Menu.");

        } else {
            System.out.println("Invalid command!");
        }
    }
}
