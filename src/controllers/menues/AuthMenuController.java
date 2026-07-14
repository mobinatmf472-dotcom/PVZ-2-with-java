package controllers.menues;

import models.GeneralApp;
import models.Player;
import models.enums.MenuMode;
import models.enums.SecurityQuestion;
import models.enums.messages.AuthMenuMessages;
import services.AuthService;
import services.SecurityUtils;

public class AuthMenuController extends Menu {

    private final AuthService authService;
    private Player tempUser; // نگهداری موقت کاربر تا قبل از پاسخ به سوال امنیتی

    public AuthMenuController() {
        this.authService = new AuthService();
    }

    /** آیا سیستم منتظر دریافت پاسخ سوال امنیتی است؟ */
    public boolean isWaitingForSecurityQuestion() {
        return this.tempUser != null;
    }

    /** مرحله اول ثبت‌نام: ولیدیشن دیتای اولیه و ساخت کاربر موقت */
    public String handleRegistration(String username, String password,
                                     String passwordConfirm, String nickname,
                                     String email, String gender) {

        if (!authService.isUsernameValid(username)) {
            return "Error: Invalid username format.";
        }
        if (authService.isUsernameTaken(username)) {
            return "Error: Username already exists.";
        }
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
        if (!password.equals(passwordConfirm)) {
            return "Error: Password confirmation does not match.";
        }
        if (!authService.isNicknameValid(nickname)) {
            return "Error: Invalid nickname length. Must be between 3 and 30 characters.";
        }
        if (!authService.isEmailValid(email)) {
            return "Error: Invalid email format.";
        }

        String safePasswordHash = SecurityUtils.hashPassword(password);
        this.tempUser = new Player(username, safePasswordHash, nickname, email, gender);

        return "SHOW_SECURITY_QUESTIONS";
    }

    /** مرحله دوم ثبت‌نام: ولیدیشن اطلاعات امنیتی و ذخیره نهایی */
    public String handleSecurityQuestion(int questionNum, String answer, String answerConfirm) {
        if (this.tempUser == null) {
            return "Error: Please register first before picking a security question.";
        }

        SecurityQuestion question = SecurityQuestion.getByNumber(questionNum);
        if (question == null) {
            return "Error: Invalid question number.";
        }
        if (!answer.equals(answerConfirm)) {
            return "Error: Answer confirmation does not match.";
        }

        this.tempUser.setSecurityQuestionNumber(questionNum);
        this.tempUser.setSecurityAnswer(answer);

        // ذخیره کاربر جدید: فقط Sunflower و Peashooter باز هستند و هیچ زامبی‌ای دیده نشده است
        authService.saveUserToRepository(this.tempUser);

        this.tempUser = null;

        return "SUCCESS";
    }

    public String enterLoginMenu() {
        GeneralApp.getInstance().setCurrentMenu(MenuMode.LOGIN_MENU);
        return AuthMenuMessages.NAVIGATE_TO_LOGIN.getFormatted();
    }

    @Override
    public String exit() {
        return AuthMenuMessages.EXIT_PROGRAM.getFormatted();
    }
}
