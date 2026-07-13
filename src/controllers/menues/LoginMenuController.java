//package controllers.menues;
//
//import models.User;
//import services.LoginService;
//import services.SecurityUtils;
//
//public class LoginMenuController {
//
//    private final LoginService loginService;
//    private static User loggedInUser;
//
//    // فیلدهای وضعیت بازیابی رمز عبور در کنترلر
//    private boolean isWaitingForPasswordReset = false;
//    private String resetUsername = "";
//
//    public LoginMenuController() {
//        this.loginService = new LoginService();
//    }
//
//    /**
//     * استعلام ویو از کنترلر: آیا سیستم قفلِ ریست پسورد است؟
//     */
//    public boolean isWaitingForPasswordReset() {
//        return this.isWaitingForPasswordReset;
//    }
//
//    /**
//     * متد اصلی ورود به حساب کاربری با پشتیبانی از فلگ ماندگاری (Stay Logged In)
//     */
//    public String handleLogin(String username, String password, boolean stayLoggedIn) {
//        // ۱. لود کردن کاربر از فایل JSON
//        User user = loginService.loadUser(username);
//        if (user == null) {
//            return "Error: Username does not exist!";
//        }
//
//        // ۲. بررسی وضعیت تاخیر امنیتی
//        int remainingDelay = loginService.getRemainingDelaySeconds(username);
//        if (remainingDelay > 0) {
//            return "Error: Too many wrong password attempts. Please try again in " + remainingDelay + " seconds.";
//        }
//
//        // ۳. بررسی صحت رمز عبور
//        if (!loginService.isPasswordCorrect(user, password)) {
//            loginService.registerWrongPasswordAttempt(username);
//            int newDelay = loginService.getRemainingDelaySeconds(username);
//            return "Error: Password incorrect! You must wait " + newDelay + " seconds for the next try.";
//        }
//
//        // ۴. لاگین موفق: ریست کردن شمارنده‌ی خطاها و ست کردن سشن آنلاین
//        loginService.resetWrongPasswordAttempts(username);
//        loggedInUser = user;
//
//        // ۵. مدیریت وضعیت لاگین ماندگار روی هارد دیسک
//        if (stayLoggedIn) {
//            loginService.saveStayLoggedIn(username);
//        } else {
//            // اگر تیک را نزده بود، هر وضعیت ماندگاری قبلی (یوزرهای دیگر) از روی هارد پاک شود
//            loginService.clearStayLoggedIn();
//        }
//
//        return "SUCCESS";
//    }
//
//    /**
//     * متد ورود خودکار مخصوص استفاده در متد Main هنگام اجرای ابتدایی کل برنامه
//     */
//    public static void handleAutoLogin(User user) {
//        loggedInUser = user;
//    }
//
//    /**
//     * مرحله اول فراموشی رمز: در صورت موفقیت، کنترلر خودش وضعیت قفل را فعال می‌کند
//     */
//    public String handleForgotPasswordStep1(String username) {
//        User user = loginService.loadUser(username);
//        if (user == null) return "Error: Username does not exist!";
//
//        int questionNum = user.getSecurityQuestionNumber();
//        models.enums.SecurityQuestion question = models.enums.SecurityQuestion.getByNumber(questionNum);
//
//        if (question == null) return "Error: This user has not set a security question.";
//
//        // قفل کردن وضعیت در کنترلر
//        this.isWaitingForPasswordReset = true;
//        this.resetUsername = username;
//
//        return "SECURITY_QUESTION: " + question.getQuestionText();
//    }
//
//    /**
//     * مرحله دوم فراموشی رمز: در صورت موفقیت، کنترلر قفل را باز می‌کند
//     */
//    public String handleForgotPasswordStep2(String answer, String newPassword, String newPasswordConfirm) {
//        User user = loginService.loadUser(this.resetUsername);
//        if (user == null) return "Error: Username does not exist!";
//
//        if (!user.getSecurityAnswer().equalsIgnoreCase(answer.trim())) {
//            return "Error: Wrong answer to the security question.";
//        }
//
//        if (!newPassword.equals(newPasswordConfirm)) {
//            return "Error: Password confirmation does not match.";
//        }
//
//        String newHash = SecurityUtils.hashPassword(newPassword);
//        user.setPasswordHash(newHash);
//        loginService.updateUserFile(user);
//
//        // باز کردن قفل وضعیت پس از موفقیت
//        this.isWaitingForPasswordReset = false;
//        this.resetUsername = "";
//
//        return "SUCCESS: Password changed successfully!";
//    }
//
//    public static User getLoggedInUser() {
//        return loggedInUser;
//    }
//
//    /**
//     * خروج از حساب کاربری (هم سشن رم و هم فایل هارد دیسک پاک می‌شوند)
//     */
//    public static void logout() {
//        loggedInUser = null;
//        // ساخت سریع نمونه سرویس برای دسترسی به متد غیراستاتیک پاکسازی هارد
//        new LoginService().clearStayLoggedIn();
//    }
//}
