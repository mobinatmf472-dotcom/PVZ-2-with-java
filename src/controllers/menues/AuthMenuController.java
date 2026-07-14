package controllers.menues;

import models.GeneralApp;
import models.Player;
import models.enums.MenuMode;
import models.enums.SecurityQuestion;
import services.AuthService;
import services.SecurityUtils;

public class AuthMenuController extends Menu {

    private final AuthService authService;
    private Player tempUser; // نگهداری موقت یوزر تا قبل از پاسخ به سوال امنیتی

    public AuthMenuController() {
        this.authService = new AuthService();
    }

    /**
     * بررسی وضعیت قفل منو: آیا سیستم منتظر دریافت سوال امنیتی است؟
     */
    public boolean isWaitingForSecurityQuestion() {
        return this.tempUser != null;
    }

    /**
     * مرحله اول ثبت‌نام: ولیدیشن دیتای اولیه و ساخت کاربر موقت
     */
    public String handleRegistration(String username, String password,
                                     String passwordConfirm, String nickname,
                                     String email, String gender) {

        // ۱. ولیدیشن نام کاربری
        if (!authService.isUsernameValid(username)) {
            return "Error: Invalid username format.";
        }
        if (authService.isUsernameTaken(username)) {
            return "Error: Username already exists.";
        }

        // ۲. ولیدیشن لایه به لایه قدرت پسورد
        if (!authService.isPasswordLengthValid(password)) {
            return "Error: Weak password. Reason: Must be at least 8 characters long.";
        }
        if (!authService.hasPasswordLowercase(password)) {
            return "Error: Weak password. Reason: Must contain at least one lowercase letter.";
        }
        if (!authService.hasPasswordUppercase(password)) {
            return "Error: Weak password. Reason: Must contain at least one uppercase letter.";
        }
        if (!authService.hasPasswordDigit(password)) {
            return "Error: Weak password. Reason: Must contain at least one digit.";
        }
        if (!authService.hasPasswordSpecialChar(password)) {
            return "Error: Weak password. Reason: Must contain at least one special character.";
        }

        // ۳. تطابق رمز عبور و تکرار آن
        if (!password.equals(passwordConfirm)) {
            return "Error: Password confirmation does not match.";
        }

        // ۴. ولیدیشن نام مستعار
        if (!authService.isNicknameValid(nickname)) {
            return "Error: Invalid nickname length. Must be between 3 and 30 characters.";
        }

        // ۵. ولیدیشن ایمیل
        if (!authService.isEmailValid(email)) {
            return "Error: Invalid email format.";
        }

        // عبور از تمامی مراحل ➔ هش کردن و ساخت کاربر موقت (بدون ذخیره در فایل)
        String safePasswordHash = SecurityUtils.hashPassword(password);
        this.tempUser = new Player(username, safePasswordHash, nickname, email, gender);

        // چراغ سبز به ویو برای نمایش سوالات امنیتی
        return "SHOW_SECURITY_QUESTIONS";
    }

    /**
     * مرحله دوم ثبت‌نام: ولیدیشن اطلاعات امنیتی و ذخیره نهایی در فایل JSON
     */
    public String handleSecurityQuestion(int questionNum, String answer, String answerConfirm) {
        // ۱. بررسی امنیتی: آیا اصلاً مرحله اول ثبت‌نام طی شده است؟
        if (this.tempUser == null) {
            return "Error: Please register first before picking a security question.";
        }

        // ۲. ولیدیشن شماره سوال با استفاده از اینام اختصاصی
        SecurityQuestion question = SecurityQuestion.getByNumber(questionNum);
        if (question == null) {
            return "Error: Invalid question number.";
        }

        // ۳. تطابق جواب سوال امنیتی و تکرار آن
        if (!answer.equals(answerConfirm)) {
            return "Error: Answer confirmation does not match.";
        }

        // ۴. تکمیل اطلاعات امنیتی روی شیء کاربر
        this.tempUser.setSecurityQuestionNumber(questionNum);
        this.tempUser.setSecurityAnswer(answer);

        // ۵. غول مرحله آخر ➔ دیتای کامل کاربر یک‌جا وارد دیتابیسِ جیسون می‌شود
        authService.saveUserToRepository(this.tempUser);

        // خالی کردن متغیر موقت برای آزاد شدن قفل منو و آمادگی برای ثبت‌نام‌های بعدی
        this.tempUser = null;

        return "SUCCESS";
    }

    @Override
    void exit() {// qiut game

    // void change menu

}
    public String enterLoginMenu(){
        GeneralApp.getInstance().setCurrentMenu(MenuMode.LOGIN_MENU);
         return "Navigating to Login Menu...";
    }
}
