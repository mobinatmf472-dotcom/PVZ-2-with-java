package com.workshop.controllers.menues;

import com.workshop.dataBase.PlayerSaveMapper;
import com.workshop.models.Player;
import com.workshop.models.enums.MenuMode;
import com.workshop.models.enums.SecurityQuestion;
import com.workshop.models.enums.messages.LoginMenuMessages;
import com.workshop.net.ServerApi;
import com.workshop.services.AuthService;
import com.workshop.services.LoginService;
import com.workshop.services.PlayerSessionService;

/**
 * کنترلر منوی ورود — نسخه‌ی شبکه‌ای.
 * تمام بررسی‌های حساس (وجود کاربر، درستی رمز، قفل تلاش اشتباه، سؤال امنیتی)
 * حالا سمت سرور انجام می‌شود؛ این کلاس فقط درخواست می‌فرستد و همان پیام‌های
 * قدیمی (LoginMenuMessages) را برمی‌گرداند.
 */
public class LoginMenuController extends Menu {

    private final LoginService loginService;
    private final AuthService authService = new AuthService();

    private boolean isWaitingForPasswordReset = false; // a waiting state for resetting the password
    private String resetPlayername = "";

    public LoginMenuController() {
        this.loginService = new LoginService();
    }

    public boolean isWaitingForPasswordReset() {
        return this.isWaitingForPasswordReset;
    }

    public String handleLogin(String playername, String password, boolean stayLoggedIn) {
        if (!ServerApi.isConnected()) return LoginMenuMessages.SERVER_UNAVAILABLE.getFormatted();

        ServerApi.LoginResult result = ServerApi.login(playername, password);
        if (!result.success) {
            return mapLoginError(result.error);
        }

        // ورود موفق: پروفایل از سرور آمد؛ سشن محلی را برقرار کن
        Player player = PlayerSaveMapper.fromDTO(result.player);
        new PlayerSessionService().establishSession(player);

        if (stayLoggedIn) {
            loginService.saveStayLoggedIn(playername, password);
        } else {
            loginService.clearStayLoggedIn();
        }

        return LoginMenuMessages.SUCCESS.getFormatted();
    }

    /** نگاشت کدهای خطای سرور به همان پیام‌های قدیمی منو. */
    private String mapLoginError(String error) {
        if (error == null || error.equals("no_connection")) {
            return LoginMenuMessages.SERVER_UNAVAILABLE.getFormatted();
        }
        if (error.equals("user_not_found")) {
            return LoginMenuMessages.PLAYER_NOT_FOUND.getFormatted();
        }
        if (error.startsWith("wait_")) {
            return LoginMenuMessages.TOO_MANY_ATTEMPTS.getFormatted(parseSeconds(error));
        }
        if (error.startsWith("wrong_password_wait_")) {
            return LoginMenuMessages.WRONG_PASSWORD_WAIT.getFormatted(parseSeconds(error));
        }
        return "Error: " + error;
    }

    private int parseSeconds(String error) {
        try {
            String normalized = error.replace("wrong_password_wait_", "wait_");
            String[] parts = normalized.split("_");
            return Integer.parseInt(parts[1]);
        } catch (Exception e) {
            return 0;
        }
    }

    public static void handleAutoLogin(Player player) {
    }

    public String handleForgotPasswordStep1(String playername, String playerEmail) {
        if (!ServerApi.isConnected()) return LoginMenuMessages.SERVER_UNAVAILABLE.getFormatted();

        ServerApi.ForgotResult result = ServerApi.fetchSecurityQuestion(playername, playerEmail);
        if (result.error != null || result.questionNumber == null) {
            if ("user_not_found".equals(result.error)) return LoginMenuMessages.PLAYER_NOT_FOUND.getFormatted();
            if ("wrong_email".equals(result.error)) return LoginMenuMessages.WRONG_EMAIL.getFormatted();
            return LoginMenuMessages.SERVER_UNAVAILABLE.getFormatted();
        }

        SecurityQuestion question = SecurityQuestion.getByNumber(result.questionNumber);
        if (question == null) return LoginMenuMessages.NO_SECURITY_QUESTION.getFormatted();

        this.isWaitingForPasswordReset = true;
        this.resetPlayername = playername;

        return LoginMenuMessages.SECURITY_QUESTION_PREFIX.getFormatted(question.getQuestionText());
    }

    public String handleForgotPasswordStep2(String answer, String newPassword, String newPasswordConfirm) {
        if (!newPassword.equals(newPasswordConfirm)) {
            return LoginMenuMessages.PASSWORD_CONFIRM_MISMATCH.getFormatted();
        }
        if (!authService.isPasswordLengthValid(newPassword)) {
            return LoginMenuMessages.PASSWORD_TOO_SHORT.getFormatted();
        }
        if (!authService.hasPasswordDigit(newPassword)) {
            return LoginMenuMessages.PASSWORD_NEEDS_DIGIT.getFormatted();
        }
        if (!authService.hasPasswordSpecialChar(newPassword)) {
            return LoginMenuMessages.PASSWORD_NEEDS_SPECIAL.getFormatted();
        }
        if (!authService.hasPasswordLowercase(newPassword)) {
            return LoginMenuMessages.PASSWORD_NEEDS_LOWERCASE.getFormatted();
        }
        if (!authService.hasPasswordUppercase(newPassword)) {
            return LoginMenuMessages.PASSWORD_NEEDS_UPPERCASE.getFormatted();
        }

        if (!ServerApi.isConnected()) return LoginMenuMessages.SERVER_UNAVAILABLE.getFormatted();

        // بررسی جواب سؤال امنیتی و تغییر رمز، هر دو سمت سرور انجام می‌شوند
        boolean done = ServerApi.resetPassword(this.resetPlayername, answer, newPassword);
        if (!done) {
            return LoginMenuMessages.WRONG_SECURITY_ANSWER.getFormatted();
        }

        this.isWaitingForPasswordReset = false;
        this.resetPlayername = "";

        return LoginMenuMessages.PASSWORD_CHANGED.getFormatted();
    }

    public static void logout() {
        new PlayerSessionService().saveAndLogout();
        new LoginService().clearStayLoggedIn();
    }

    public String enterRegisterMenu() {
        return LoginMenuMessages.NAVIGATE_TO_REGISTER.getFormatted();
    }

    public String cancelResetPassword() {
        this.isWaitingForPasswordReset = false;
        return LoginMenuMessages.RESET_CANCELED.getFormatted();
    }

    @Override
    public String exit() {
        this.isWaitingForPasswordReset = false;
        return exitTo(MenuMode.GAME_CHAPTER_MENU);
    }
}
