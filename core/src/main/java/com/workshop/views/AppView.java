package com.workshop.views;

import com.workshop.controllers.menues.AuthMenuController;
import com.workshop.controllers.menues.LoginMenuController;
import com.workshop.controllers.menues.MainMenuController;
import com.workshop.dataBase.PlayerSaveMapper;
import com.workshop.models.Player;
import com.workshop.models.enums.SecurityQuestion;
import com.workshop.models.enums.commands.AuthMenuCommands;
import com.workshop.models.enums.commands.LoginMenuCommands;
import com.workshop.models.enums.commands.MainMenuCommands;
import com.workshop.models.enums.commands.ProfileMenuCommands;
import com.workshop.models.enums.messages.AuthMenuMessages;
import com.workshop.models.enums.messages.LoginMenuMessages;
import com.workshop.models.enums.messages.MainMenuMessages;
import com.workshop.models.enums.messages.MenuMessages;
import com.workshop.models.enums.messages.ProfileMenuMessages;
import com.workshop.net.ServerApi;
import com.workshop.services.LoginService;
import com.workshop.services.PlayerSessionService;
import com.workshop.services.ProfileService;

import java.util.Scanner;

/**
 * رابط کنسولی بازی — دقیقاً همان کامندها و پیام‌های فازهای قبل،
 * ولی حالا همه‌ی عملیات حساب کاربری از طریق سرور انجام می‌شود.
 *
 * اجرا: روی همین کلاس راست‌کلیک و Run (متد main دارد).
 * پیش‌نیاز: سرور روشن باشد  →  ./gradlew server:run
 *
 * جریان منوها:
 *   AUTH_MENU  (ثبت‌نام)  ←→  LOGIN_MENU (ورود)  →  MAIN_MENU  ←→  PROFILE_MENU
 */
public class AppView {

    private enum ConsoleMenu { AUTH_MENU, LOGIN_MENU, MAIN_MENU, PROFILE_MENU }

    private static final String SERVER_HOST = "127.0.0.1";
    private static final int SERVER_PORT = 5050;

    private static final Scanner scanner = new Scanner(System.in);
    private static final AuthMenuController authController = new AuthMenuController();
    private static final LoginMenuController loginController = new LoginMenuController();
    private static final MainMenuController mainController = new MainMenuController();
    private static final ProfileService profileService = new ProfileService();

    private static ConsoleMenu currentMenu = ConsoleMenu.AUTH_MENU;

    public static void main(String[] args) {
        run();
    }

    public static void run() {
        // ۱) اتصال به سرور
        if (!ServerApi.connect(SERVER_HOST, SERVER_PORT)) {
            System.out.println(LoginMenuMessages.SERVER_UNAVAILABLE.getFormatted());
        }

        // ۲) ورود خودکار (اگر stay-logged-in روی این دستگاه ذخیره شده باشد)
        currentMenu = tryAutoLogin() ? ConsoleMenu.MAIN_MENU : ConsoleMenu.AUTH_MENU;
        printMenuHelp(currentMenu);

        // ۳) حلقه‌ی کامندها
        while (true) {
            String input = scanner.nextLine().trim();
            if (input.isEmpty()) continue;

            boolean keepRunning;
            switch (currentMenu) {
                case AUTH_MENU:
                    keepRunning = handleAuthMenu(input);
                    break;
                case LOGIN_MENU:
                    keepRunning = handleLoginMenu(input);
                    break;
                case MAIN_MENU:
                    keepRunning = handleMainMenu(input);
                    break;
                case PROFILE_MENU:
                    keepRunning = handleProfileMenu(input);
                    break;
                default:
                    keepRunning = true;
            }
            if (!keepRunning) return;
        }
    }

    // ---------------- منوی ثبت‌نام ----------------
    private static boolean handleAuthMenu(String input) {
        // وسط ثبت‌نام (انتخاب سؤال امنیتی) فقط pick question یا exit معتبر است
        if (authController.isWaitingForSecurityQuestion()
                && !AuthMenuCommands.PICK_QUESTION.matches(input)
                && !AuthMenuCommands.EXIT.matches(input)) {
            System.out.println(AuthMenuMessages.MUST_PICK_QUESTION.getFormatted());
            return true;
        }

        if (AuthMenuCommands.REGISTER.matches(input)) {
            String result = authController.handleRegistration(
                    AuthMenuCommands.REGISTER.getGroup(input, "username"),
                    AuthMenuCommands.REGISTER.getGroup(input, "password"),
                    AuthMenuCommands.REGISTER.getGroup(input, "passwordConfirm"),
                    AuthMenuCommands.REGISTER.getGroup(input, "nickname"),
                    AuthMenuCommands.REGISTER.getGroup(input, "email"),
                    AuthMenuCommands.REGISTER.getGroup(input, "gender"));
            System.out.println(result);
            if (result.equals(AuthMenuMessages.SHOW_SECURITY_QUESTIONS.getFormatted())) {
                System.out.println(AuthMenuMessages.PICK_QUESTION_HEADER.getFormatted());
                for (SecurityQuestion question : SecurityQuestion.values()) {
                    System.out.println(AuthMenuMessages.QUESTION_ITEM.getFormatted(
                            question.getNumber(), question.getQuestionText()));
                }
                System.out.println(AuthMenuMessages.PICK_QUESTION_FORMAT.getFormatted());
            }
            return true;
        }

        if (AuthMenuCommands.PICK_QUESTION.matches(input)) {
            if (!authController.isWaitingForSecurityQuestion()) {
                System.out.println(AuthMenuMessages.REGISTER_FIRST.getFormatted());
                return true;
            }
            int questionNumber;
            try {
                questionNumber = Integer.parseInt(AuthMenuCommands.PICK_QUESTION.getGroup(input, "question"));
            } catch (NumberFormatException e) {
                System.out.println(AuthMenuMessages.INVALID_QUESTION_NUMBER.getFormatted());
                return true;
            }
            String result = authController.handleSecurityQuestion(questionNumber,
                    AuthMenuCommands.PICK_QUESTION.getGroup(input, "answer"),
                    AuthMenuCommands.PICK_QUESTION.getGroup(input, "answerConfirm"));
            System.out.println(result);
            if (result.equals(AuthMenuMessages.SUCCESS.getFormatted())) {
                System.out.println(AuthMenuMessages.NAVIGATE_TO_LOGIN.getFormatted());
                switchTo(ConsoleMenu.LOGIN_MENU);
            }
            return true;
        }

        if (AuthMenuCommands.ENTER_LOGIN_MENU.matches(input)) {
            System.out.println(authController.enterLoginMenu());
            switchTo(ConsoleMenu.LOGIN_MENU);
            return true;
        }

        if (AuthMenuCommands.SHOW_CURRENT.matches(input)) {
            System.out.println(MenuMessages.CURRENT_MENU_IS.getFormatted(currentMenu.name()));
            return true;
        }

        if (AuthMenuCommands.EXIT.matches(input)) {
            System.out.println(authController.exit());
            return false;
        }

        System.out.println(MenuMessages.INVALID_COMMAND.getFormatted());
        return true;
    }

    // ---------------- منوی ورود ----------------
    private static boolean handleLoginMenu(String input) {
        // حالت بازیابی رمز: فقط answer / cancel / exit معتبر است
        if (loginController.isWaitingForPasswordReset()
                && !LoginMenuCommands.ANSWER.matches(input)
                && !input.equalsIgnoreCase("cancel")
                && !LoginMenuCommands.EXIT.matches(input)) {
            System.out.println(LoginMenuMessages.RESET_MODE_LOCK.getFormatted());
            System.out.println(LoginMenuMessages.ANSWER_FORMAT.getFormatted());
            return true;
        }

        if (LoginMenuCommands.LOGIN.matches(input)) {
            boolean stayLoggedIn = LoginMenuCommands.LOGIN.getGroup(input, "stay") != null;
            String result = loginController.handleLogin(
                    LoginMenuCommands.LOGIN.getGroup(input, "username"),
                    LoginMenuCommands.LOGIN.getGroup(input, "password"),
                    stayLoggedIn);
            System.out.println(result);
            if (result.equals(LoginMenuMessages.SUCCESS.getFormatted())) {
                System.out.println(LoginMenuMessages.ENTER_MAIN_MENU.getFormatted());
                switchTo(ConsoleMenu.MAIN_MENU);
            }
            return true;
        }

        if (LoginMenuCommands.FORGOT_PASSWORD.matches(input)) {
            System.out.println(loginController.handleForgotPasswordStep1(
                    LoginMenuCommands.FORGOT_PASSWORD.getGroup(input, "username"),
                    LoginMenuCommands.FORGOT_PASSWORD.getGroup(input, "email")));
            return true;
        }

        if (LoginMenuCommands.ANSWER.matches(input)) {
            System.out.println(loginController.handleForgotPasswordStep2(
                    LoginMenuCommands.ANSWER.getGroup(input, "answer"),
                    LoginMenuCommands.ANSWER.getGroup(input, "newPassword"),
                    LoginMenuCommands.ANSWER.getGroup(input, "passwordConfirm")));
            return true;
        }

        if (input.equalsIgnoreCase("cancel")) {
            System.out.println(loginController.cancelResetPassword());
            return true;
        }

        if (LoginMenuCommands.ENTER_REGISTER_MENU.matches(input)) {
            System.out.println(loginController.enterRegisterMenu());
            switchTo(ConsoleMenu.AUTH_MENU);
            return true;
        }

        if (LoginMenuCommands.SHOW_CURRENT.matches(input)) {
            System.out.println(MenuMessages.CURRENT_MENU_IS.getFormatted(currentMenu.name()));
            return true;
        }

        if (LoginMenuCommands.EXIT.matches(input)) {
            System.out.println(loginController.exit());
            return false;
        }

        System.out.println(MenuMessages.INVALID_COMMAND.getFormatted());
        return true;
    }

    // ---------------- منوی اصلی ----------------
    private static boolean handleMainMenu(String input) {
        if (MainMenuCommands.MENU_LOGOUT.matches(input) || MainMenuCommands.EXIT.matches(input)) {
            System.out.println(mainController.logout());
            switchTo(ConsoleMenu.AUTH_MENU);
            return true;
        }
        if (MainMenuCommands.SORT_LEADERBOARD.matches(input)) {
            System.out.println(mainController.sortLeaderboard(
                    MainMenuCommands.SORT_LEADERBOARD.getGroup(input, "field"),
                    MainMenuCommands.SORT_LEADERBOARD.getGroup(input, "order")));
            return true;
        }
        if (MainMenuCommands.SHOW_LEADERBOARD.matches(input)) {
            System.out.println(mainController.showLeaderboard());
            return true;
        }
        if (MainMenuCommands.MENU_ENTER.matches(input)) {
            String menuName = MainMenuCommands.MENU_ENTER.getGroup(input, "menuName");
            if (menuName != null && menuName.trim().equalsIgnoreCase("profile")) {
                switchTo(ConsoleMenu.PROFILE_MENU);
                return true;
            }
            System.out.println(mainController.changeMenu(menuName));
            return true;
        }
        if (MainMenuCommands.MENU_SHOW_CURRENT.matches(input)) {
            System.out.println(MenuMessages.CURRENT_MENU_IS.getFormatted(currentMenu.name()));
            return true;
        }
        if (MainMenuCommands.SHOW.matches(input)) {
            System.out.println(MainMenuMessages.HELP.getFormatted());
            return true;
        }
        System.out.println(MenuMessages.INVALID_COMMAND.getFormatted());
        return true;
    }

    // ---------------- منوی پروفایل ----------------
    private static boolean handleProfileMenu(String input) {
        if (ProfileMenuCommands.SHOW_INFO.matches(input)) {
            System.out.println(profileService.fetchUserStats());
            return true;
        }
        if (ProfileMenuCommands.CHANGE_USERNAME.matches(input)) {
            boolean done = profileService.updateUsername(
                    ProfileMenuCommands.CHANGE_USERNAME.getGroup(input, "username"));
            System.out.println(done
                    ? ProfileMenuMessages.USER_NAME_CHANGE_PASS.getFormatted()
                    : "Error: username could not be changed (invalid, taken, or server unavailable).");
            return true;
        }
        if (ProfileMenuCommands.CHANGE_NICKNAME.matches(input)) {
            boolean done = profileService.updateNickname(
                    ProfileMenuCommands.CHANGE_NICKNAME.getGroup(input, "nickname"));
            System.out.println(done ? "nickname changed successfully" : "Error: invalid nickname.");
            return true;
        }
        if (ProfileMenuCommands.CHANGE_EMAIL.matches(input)) {
            boolean done = profileService.updateEmail(
                    ProfileMenuCommands.CHANGE_EMAIL.getGroup(input, "email"));
            System.out.println(done ? "email changed successfully" : "Error: invalid email.");
            return true;
        }
        if (ProfileMenuCommands.CHANGE_PASSWORD.matches(input)) {
            // دقت: امضای متد (oldPass, newPass) است ولی کامند اول new و بعد old می‌گیرد
            System.out.println(profileService.updatePassword(
                    ProfileMenuCommands.CHANGE_PASSWORD.getGroup(input, "oldPassword"),
                    ProfileMenuCommands.CHANGE_PASSWORD.getGroup(input, "newPassword")));
            return true;
        }
        if (ProfileMenuCommands.SHOW_CURRENT.matches(input)) {
            System.out.println(MenuMessages.CURRENT_MENU_IS.getFormatted(currentMenu.name()));
            return true;
        }
        if (ProfileMenuCommands.SHOW.matches(input)) {
            System.out.println(ProfileMenuMessages.HELP.getFormatted());
            return true;
        }
        if (ProfileMenuCommands.EXIT.matches(input)) {
            switchTo(ConsoleMenu.MAIN_MENU);
            return true;
        }
        System.out.println(MenuMessages.INVALID_COMMAND.getFormatted());
        return true;
    }

    // ---------------- ابزارها ----------------
    private static void switchTo(ConsoleMenu menu) {
        currentMenu = menu;
        printMenuHelp(menu);
    }

    private static void printMenuHelp(ConsoleMenu menu) {
        switch (menu) {
            case AUTH_MENU:
                System.out.println(AuthMenuMessages.HELP.getFormatted());
                break;
            case LOGIN_MENU:
                System.out.println(LoginMenuMessages.HELP.getFormatted());
                break;
            case MAIN_MENU:
                System.out.println(MainMenuMessages.HELP.getFormatted());
                break;
            case PROFILE_MENU:
                System.out.println(ProfileMenuMessages.HELP.getFormatted());
                break;
        }
    }

    /** ورود خودکار با اعتبارنامه‌ی ذخیره‌شده روی این دستگاه؛ احراز هویت از طریق سرور. */
    private static boolean tryAutoLogin() {
        LoginService loginService = new LoginService();
        String username = loginService.getStayLoggedInUsername();
        String password = loginService.getStayLoggedInPassword();
        if (username == null || password == null || username.isBlank() || !ServerApi.isConnected()) {
            return false;
        }
        ServerApi.LoginResult result = ServerApi.login(username, password);
        if (!result.success) {
            loginService.clearStayLoggedIn();
            return false;
        }
        Player player = PlayerSaveMapper.fromDTO(result.player);
        new PlayerSessionService().establishSession(player);
        LoginMenuController.handleAutoLogin(player);
        System.out.println("Auto logged in as " + player.getUsername());
        System.out.println(LoginMenuMessages.ENTER_MAIN_MENU.getFormatted());
        return true;
    }
}
