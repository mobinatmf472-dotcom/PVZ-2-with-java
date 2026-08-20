package com.workshop.models.enums.messages;

public enum AuthMenuMessages {
    INVALID_USERNAME("Error: Invalid username format."),
    USERNAME_EXISTS("Error: Username already exists."),
    WEAK_PASSWORD_LENGTH("Error: Weak password. Reason: Must be at least 8 characters long."),
    WEAK_PASSWORD_LOWERCASE("Error: Weak password. Reason: Must contain at least one lowercase letter."),
    WEAK_PASSWORD_UPPERCASE("Error: Weak password. Reason: Must contain at least one uppercase letter."),
    WEAK_PASSWORD_DIGIT("Error: Weak password. Reason: Must contain at least one digit."),
    WEAK_PASSWORD_SPECIAL("Error: Weak password. Reason: Must contain at least one special character."),
    PASSWORD_CONFIRM_MISMATCH("Error: Password confirmation does not match."),
    INVALID_NICKNAME_LENGTH("Error: Invalid nickname length. Must be between 3 and 30 characters."),
    INVALID_EMAIL("Error: Invalid email format."),
    SHOW_SECURITY_QUESTIONS("SHOW_SECURITY_QUESTIONS"),
    REGISTER_FIRST("Error: Please register first before picking a security question."),
    INVALID_QUESTION_NUMBER("Error: Invalid question number."),
    ANSWER_CONFIRM_MISMATCH("Error: Answer confirmation does not match."),
    SUCCESS("SUCCESS"),
    HELP("--- Auth Menu ---\n"
            + "register -u <username> -p <password> <password_confirm> -n <nickname> -e <email> -g <gender>\n"
            + "pick question -q <question_number> -a <answer> -c <answer_confirm>\n"
            + "menu enter login | enter login menu\n"
            + "menu show current\n"
            + "exit | menu exit"),
    EXIT_PROGRAM("Exiting program. Goodbye!"),
    MUST_PICK_QUESTION("Error: You must pick a security question first to complete your registration!"),
    PICK_QUESTION_HEADER("Please pick a security question from the list:"),
    PICK_QUESTION_FORMAT("Format: pick question -q <question_number> -a <answer> -c <answer_confirm>"),
    QUESTION_ITEM("%d. %s"),
    NAVIGATE_TO_LOGIN("Navigating to Login Menu..."),
    // فاز شبکه: تنها پیام جدید — وقتی سرور روشن نیست
    SERVER_UNAVAILABLE("Error: Server is not available. Please start the server and try again.");

    private final String pattern;

    AuthMenuMessages(String pattern) { this.pattern = pattern; }

    public String getFormatted(Object... args) { return String.format(pattern, args); }
}
