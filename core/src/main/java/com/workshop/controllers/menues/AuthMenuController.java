package com.workshop.controllers.menues;

import com.workshop.models.Player;
import com.workshop.models.enums.SecurityQuestion;
import com.workshop.models.enums.messages.AuthMenuMessages;
import com.workshop.net.ServerApi;
import com.workshop.services.AuthService;
import com.workshop.services.SecurityUtils;

/**
 * کنترلر منوی ثبت‌نام — نسخه‌ی شبکه‌ای.
 * بررسی فرمت‌ها همان‌جور سمت کلاینت می‌ماند (نمایش سریع خطا با همان پیام‌های قدیمی)؛
 * بررسی تکراری‌نبودن نام کاربری و ذخیره‌ی نهایی کاربر سمت سرور انجام می‌شود.
 */
public class AuthMenuController extends Menu {

    private final AuthService authService;
    private Player tempUser; // temporarily holds the user being registered

    public AuthMenuController() {
        this.authService = new AuthService();
    }

    public boolean isWaitingForSecurityQuestion() {
        return this.tempUser != null;
    }

    public String handleRegistration(String username, String password,
                                     String passwordConfirm, String nickname,
                                     String email, String gender) {

        if (!ServerApi.isConnected()) {
            return AuthMenuMessages.SERVER_UNAVAILABLE.getFormatted();
        }
        if (!authService.isUsernameValid(username)) {
            return AuthMenuMessages.INVALID_USERNAME.getFormatted();
        }
        // بررسی تکراری‌نبودن — از سرور پرسیده می‌شود (قطعی هم موقع ثبت روی سرور چک می‌شود)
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

        // ذخیره‌ی نهایی روی سرور؛ null یعنی موفق
        String error = authService.saveUserToRepository(this.tempUser);
        this.tempUser = null;

        if (error != null) {
            if (!ServerApi.isConnected()) return AuthMenuMessages.SERVER_UNAVAILABLE.getFormatted();
            return AuthMenuMessages.USERNAME_EXISTS.getFormatted();
        }
        return AuthMenuMessages.SUCCESS.getFormatted();
    }

    public String enterLoginMenu() {
        return AuthMenuMessages.NAVIGATE_TO_LOGIN.getFormatted();
    }

    @Override
    public String exit() {
        return AuthMenuMessages.EXIT_PROGRAM.getFormatted();
    }
}
