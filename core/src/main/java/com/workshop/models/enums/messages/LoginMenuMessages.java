package com.workshop.models.enums.messages;

public enum LoginMenuMessages {
    PLAYER_NOT_FOUND("Error: Playername does not exist!"),
    TOO_MANY_ATTEMPTS("Error: Too many wrong password attempts. Please try again in %s seconds."),
    WRONG_PASSWORD_WAIT("Error: Password incorrect! You must wait %s seconds for the next try."),
    SUCCESS("SUCCESS"),
    NO_SECURITY_QUESTION("Error: This Player has not set a security question."),
    SECURITY_QUESTION_PREFIX("SECURITY_QUESTION: %s"),
    WRONG_SECURITY_ANSWER("Error: Wrong answer to the security question."),
    PASSWORD_CONFIRM_MISMATCH("Error: Password confirmation does not match."),
    PASSWORD_TOO_SHORT(" new Password is to short!"),
    PASSWORD_NEEDS_DIGIT("new password should have at least 1 digit."),
    PASSWORD_NEEDS_SPECIAL("new password should have at least 1 Special character."),
    PASSWORD_NEEDS_LOWERCASE(" new Password should have at least 1 small letter."),
    PASSWORD_NEEDS_UPPERCASE("new Password should have at least 1 capital character"),
    PASSWORD_CHANGED("SUCCESS: Password changed successfully!"),
    RESET_CANCELED("password resetting canceled."),
    HELP("--- Login Menu ---\n"
            + "login -u <username> -p <password> [--stay-logged-in]\n"
            + "forgot my password -u <username> [-e <email>]\n"
            + "answer -a <answer> -p <new_password> -c <password_confirm>\n"
            + "cancel\n"
            + "menu enter register | enter register menu\n"
            + "menu show current\n"
            + "exit | menu exit"),
    MENU_TITLE("=== Login Menu ==="),
    ENTER_MAIN_MENU("Entering Main Menu..."),
    NAVIGATE_TO_REGISTER("Navigating back to Register Menu..."),
    RESET_MODE_LOCK("Error: You are resetting your password. Please provide your answer using format:"),
    ANSWER_FORMAT("Format to answer: answer -a <answer> -p <new_password> -c <password_confirm>"),
    WRONG_EMAIL("your email is wrong!"),
    // فاز شبکه: تنها پیام جدید — وقتی سرور روشن نیست
    SERVER_UNAVAILABLE("Error: Server is not available. Please start the server and try again.");

    private final String pattern;

    LoginMenuMessages(String pattern) { this.pattern = pattern; }

    public String getFormatted(Object... args) { return String.format(pattern, args); }
}
