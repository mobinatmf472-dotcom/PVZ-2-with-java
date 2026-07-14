package controllers.menues;

import models.Player;
import models.GeneralApp;
import models.enums.MenuMode;
import services.PlayerSessionService;
import services.LoginService;
import services.SecurityUtils;

public class LoginMenuController {

    private final LoginService loginService;
    private static Player loggedInPlayer;

    // فیلدهای وضعیت بازیابی رمز عبور در کنترلر
    private boolean isWaitingForPasswordReset = false;
    private String resetPlayername = "";

    public LoginMenuController() {
        this.loginService = new LoginService();
    }

    /**
     * استعلام ویو از کنترلر: آیا سیستم قفلِ ریست پسورد است؟
     */
    public boolean isWaitingForPasswordReset() {
        return this.isWaitingForPasswordReset;
    }

    /**
     * متد اصلی ورود به حساب کاربری با پشتیبانی از فلگ ماندگاری (Stay Logged In)
     */
    public String handleLogin(String Playername, String password, boolean stayLoggedIn) {
        // ۱. لود کردن کاربر از فایل JSON
        Player Player = loginService.loadPlayer(Playername);
        if (Player == null) {
            return "Error: Playername does not exist!";
        }

        // ۲. بررسی وضعیت تاخیر امنیتی
        int remainingDelay = loginService.getRemainingDelaySeconds(Playername);
        if (remainingDelay > 0) {
            return "Error: Too many wrong password attempts. Please try again in " + remainingDelay + " seconds.";
        }

        // ۳. بررسی صحت رمز عبور
        if (!loginService.isPasswordCorrect(Player, password)) {
            loginService.registerWrongPasswordAttempt(Playername);
            int newDelay = loginService.getRemainingDelaySeconds(Playername);
            return "Error: Password incorrect! You must wait " + newDelay + " seconds for the next try.";
        }

        // ۴. لاگین موفق: ریست کردن شمارنده‌ی خطاها و ست کردن سشن آنلاین
        loginService.resetWrongPasswordAttempts(Playername);
        loggedInPlayer = Player;
        GeneralApp.getInstance().setCurrentPlayer(Player);
        Player.getRamApp().setCurrMenu(MenuMode.MAIN_MENU);

        // ۵. مدیریت وضعیت لاگین ماندگار روی هارد دیسک
        if (stayLoggedIn) {
            loginService.saveStayLoggedIn(Playername);
        } else {
            // اگر تیک را نزده بود، هر وضعیت ماندگاری قبلی (یوزرهای دیگر) از روی هارد پاک شود
            loginService.clearStayLoggedIn();
        }

        return "SUCCESS";
    }

    /**
     * متد ورود خودکار مخصوص استفاده در متد Main هنگام اجرای ابتدایی کل برنامه
     */
    public static void handleAutoLogin(Player Player) {
        loggedInPlayer = Player;
    }

    /**
     * مرحله اول فراموشی رمز: در صورت موفقیت، کنترلر خودش وضعیت قفل را فعال می‌کند
     */
    public String handleForgotPasswordStep1(String Playername) {
        Player Player = loginService.loadPlayer(Playername);
        if (Player == null) return "Error: Playername does not exist!";

        int questionNum = Player.getSecurityQuestionNumber();
        models.enums.SecurityQuestion question = models.enums.SecurityQuestion.getByNumber(questionNum);

        if (question == null) return "Error: This Player has not set a security question.";

        // قفل کردن وضعیت در کنترلر
        this.isWaitingForPasswordReset = true;
        this.resetPlayername = Playername;

        return "SECURITY_QUESTION: " + question.getQuestionText();
    }

    /**
     * مرحله دوم فراموشی رمز: در صورت موفقیت، کنترلر قفل را باز می‌کند
     */
    public String handleForgotPasswordStep2(String answer, String newPassword, String newPasswordConfirm) {
        Player Player = loginService.loadPlayer(this.resetPlayername);
        if (Player == null) return "Error: Playername does not exist!";

        if (!Player.getSecurityAnswer().equalsIgnoreCase(answer.trim())) {
            return "Error: Wrong answer to the security question.";
        }

        if (!newPassword.equals(newPasswordConfirm)) {
            return "Error: Password confirmation does not match.";
        }

        String newHash = SecurityUtils.hashPassword(newPassword);
        Player.setPasswordHash(newHash);
        loginService.updatePlayerFile(Player);

        // باز کردن قفل وضعیت پس از موفقیت
        this.isWaitingForPasswordReset = false;
        this.resetPlayername = "";

        return "SUCCESS: Password changed successfully!";
    }

    public static Player getLoggedInPlayer() {
        return loggedInPlayer;
    }

    /**
     * خروج از حساب کاربری (هم سشن رم و هم فایل هارد دیسک پاک می‌شوند)
     */
    public static void logout() {
        new PlayerSessionService().saveAndLogout();
        loggedInPlayer = null;
        new LoginService().clearStayLoggedIn();
    }


}
