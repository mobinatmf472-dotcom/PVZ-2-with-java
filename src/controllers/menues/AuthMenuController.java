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
            return AuthMenuMessages.INVALID_USERNAME.getFormatted();
        }
        if (authService.isUsernameTaken(username)) {
            return AuthMenuMessages.USERNAME_EXISTS.getFormatted();
        }
        if (!authService.isPasswordLengthValid(password)) {
            return AuthMenuMessages.WEAK_PASSWORD_LENGTH.getFormatted();
        }
        if (!authService.hasPasswordLowercase(password)) {
            return AuthMenuMessages.WEAK_PASSWORD_LOWERCASE.getFormatted();
        }
        if (!authService.hasPasswordUppercase(password)) {
            return AuthMenuMessages.WEAK_PASSWORD_UPPERCASE.getFormatted();
        }
        if (!authService.hasPasswordDigit(password)) {
            return AuthMenuMessages.WEAK_PASSWORD_DIGIT.getFormatted();
        }
        if (!authService.hasPasswordSpecialChar(password)) {
            return AuthMenuMessages.WEAK_PASSWORD_SPECIAL.getFormatted();
        }
        if (!password.equals(passwordConfirm)) {
            return AuthMenuMessages.PASSWORD_CONFIRM_MISMATCH.getFormatted();
        }
        if (!authService.isNicknameValid(nickname)) {
            return AuthMenuMessages.INVALID_NICKNAME_LENGTH.getFormatted();
        }
        if (!authService.isEmailValid(email)) {
            return AuthMenuMessages.INVALID_EMAIL.getFormatted();
        }

        String safePasswordHash = SecurityUtils.hashPassword(password);
        this.tempUser = new Player(username, safePasswordHash, nickname, email, gender);

        return AuthMenuMessages.SHOW_SECURITY_QUESTIONS.getFormatted();
    }

    /** مرحله دوم ثبت‌نام: ولیدیشن اطلاعات امنیتی و ذخیره نهایی */
    public String handleSecurityQuestion(int questionNum, String answer, String answerConfirm) {
        if (this.tempUser == null) {
            return AuthMenuMessages.REGISTER_FIRST.getFormatted();
        }

        SecurityQuestion question = SecurityQuestion.getByNumber(questionNum);
        if (question == null) {
            return AuthMenuMessages.INVALID_QUESTION_NUMBER.getFormatted();
        }
        if (!answer.equals(answerConfirm)) {
            return AuthMenuMessages.ANSWER_CONFIRM_MISMATCH.getFormatted();
        }

        this.tempUser.setSecurityQuestionNumber(questionNum);
        this.tempUser.setSecurityAnswer(answer);

        // ذخیره کاربر جدید: فقط Sunflower و Peashooter باز هستند و هیچ زامبی‌ای دیده نشده است
        authService.saveUserToRepository(this.tempUser);

        this.tempUser = null;

        return AuthMenuMessages.SUCCESS.getFormatted();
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
