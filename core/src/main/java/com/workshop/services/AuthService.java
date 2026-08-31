package com.workshop.services;

import com.workshop.models.Player;
import com.workshop.net.ServerApi;

/**
 * اعتبارسنجی فرم‌ها — نسخه‌ی شبکه‌ای.
 *
 * بررسی فرمت (رجکس‌ها) همچنان سمت کلاینت می‌ماند تا کاربر سریع خطا ببیند؛
 * ولی بررسی «تکراری نبودن نام کاربری» و ذخیره‌ی نهایی کاربر از طریق سرور انجام می‌شود.
 * (سرور هم همین بررسی‌ها را دوباره انجام می‌دهد و حرف آخر با سرور است.)
 */
public class AuthService {

    private enum ValidationPattern {
        USERNAME("^[A-Za-z0-9-]+$"),
        LOWERCASE(".*[a-z].*"),
        UPPERCASE(".*[A-Z].*"),
        DIGIT(".*[0-9].*"),
        SPECIAL_CHAR(".*[!#\\$%\\^&\\*\\)\\(=+\\{\\}\\]\\[\\|/\\\\:\\;'\",<>\\?].*"),
        FORBIDDEN_EMAIL_CHARS("[!#\\$%\\^&\\*\\)\\(=+\\{\\}\\]\\[\\|/\\\\:\\;'\",<>\\?]"),
        EMAIL_LOCAL_ALLOWED("^[A-Za-z0-9._-]+$"),
        EMAIL_START_END("^[A-Za-z0-9].*[A-Za-z0-9]$"),
        EMAIL_SINGLE_CHAR("^[A-Za-z0-9]$"),
        DOMAIN_ALLOWED("^[A-Za-z0-9.-]+$"),
        DOMAIN_EXTENSION("^[A-Za-z0-9-]+$");

        private final String regex;
        ValidationPattern(String regex) { this.regex = regex; }
        public boolean matches(String input) { return input != null && input.matches(this.regex); }
        public String getRegex() { return regex; }
    }

    public boolean isUsernameValid(String username) {
        return ValidationPattern.USERNAME.matches(username);
    }

    /**
     * بررسی تکراری‌بودن نام کاربری — حالا از سرور پرسیده می‌شود.
     * اگر سرور در دسترس نباشد false برمی‌گردانیم تا جریان ادامه پیدا کند و
     * بررسی قطعی را خود سرور موقع ثبت‌نام انجام دهد.
     */
    public boolean isUsernameTaken(String username) {
        Boolean available = ServerApi.checkUsernameAvailable(username);
        return available != null && !available;
    }

    public boolean isPasswordLengthValid(String password) {
        return password != null && password.length() >= 8;
    }

    public boolean hasPasswordLowercase(String password) {
        return ValidationPattern.LOWERCASE.matches(password);
    }

    public boolean hasPasswordUppercase(String password) {
        return ValidationPattern.UPPERCASE.matches(password);
    }

    public boolean hasPasswordDigit(String password) {
        return ValidationPattern.DIGIT.matches(password);
    }

    public boolean hasPasswordSpecialChar(String password) {
        return ValidationPattern.SPECIAL_CHAR.matches(password);
    }

    public boolean isNicknameValid(String nickname) {
        return nickname != null && nickname.length() >= 3 && nickname.length() <= 30;
    }

    public boolean isEmailValid(String email) {
        if (email == null) return false;
        String[] parts = email.split("@");
        if (parts.length != 2) return false;

        String localPart = parts[0];
        String domainPart = parts[1];

        if (email.matches(".*" + ValidationPattern.FORBIDDEN_EMAIL_CHARS.getRegex() + ".*")) return false;
        if (!ValidationPattern.EMAIL_LOCAL_ALLOWED.matches(localPart)) return false;
        if (localPart.contains("..")) return false;

        if (localPart.length() == 1) {
            if (!ValidationPattern.EMAIL_SINGLE_CHAR.matches(localPart)) return false;
        } else {
            if (!ValidationPattern.EMAIL_START_END.matches(localPart)) return false;
        }

        if (!ValidationPattern.DOMAIN_ALLOWED.matches(domainPart)) return false;
        if (!domainPart.contains(".")) return false;
        if (domainPart.contains("..")) return false;

        if (domainPart.length() == 1) {
            if (!ValidationPattern.EMAIL_SINGLE_CHAR.matches(domainPart)) return false;
        } else {
            if (!ValidationPattern.EMAIL_START_END.matches(domainPart)) return false;
        }

        String[] domainParts = domainPart.split("\\.");
        String extension = domainParts[domainParts.length - 1];
        return extension.length() >= 2 && ValidationPattern.DOMAIN_EXTENSION.matches(extension);
    }

    /**
     * ذخیره‌ی کاربر جدید — حالا از طریق سرور (پیام REGISTER).
     * برمی‌گرداند: null اگر موفق، وگرنه متن دلیل خطا.
     */
    public String saveUserToRepository(Player player) {
        if (player == null) return "invalid_player";
        Player created = new PlayerSessionService().createNewPlayer(player);
        if (created == null) return "username_taken_or_server_error";
        return null;
    }
}
