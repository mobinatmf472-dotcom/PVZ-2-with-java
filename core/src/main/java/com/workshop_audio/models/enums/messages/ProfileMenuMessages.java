package com.workshop.models.enums.messages;

public enum ProfileMenuMessages {
    NO_LOGGED_IN_PLAYER("Error: No logged in player."),
    NO_PLAYER("No logged in player."),
    EMPTY_PASSWORD("Error: Password cannot be empty."),
    OLD_PASSWORD_INCORRECT("Error: Old password is incorrect."),
    SAME_AS_OLD_PASSWORD("Error: New password must be different from old password."),
    PASSWORD_UPDATED("Password updated successfully."),
    PASSWORD_RULE_LENGTH("Error: Password must be at least 8 characters long."),
    PASSWORD_RULE_LOWERCASE("Error: Password must contain at least one lowercase letter."),
    PASSWORD_RULE_UPPERCASE("Error: Password must contain at least one uppercase letter."),
    PASSWORD_RULE_DIGIT("Error: Password must contain at least one digit."),
    PASSWORD_RULE_SPECIAL("Error: Password must contain at least one special character."),
    HELP("--- Profile Menu ---\n"
            + "menu profile show-info\n"
            + "menu profile change-username -u <username>\n"
            + "menu profile change-nickname -u <nickname>\n"
            + "menu profile change-email -e <email>\n"
            + "menu profile change-password -p <new_password> -o <old_password>\n"
            + "menu show current\n"
            + "show\n"
            + "exit | menu exit"),
    USER_NAME_CHANGE_PASS("username changed successfully");

    private final String pattern;

    ProfileMenuMessages(String pattern) { this.pattern = pattern; }

    public String getFormatted(Object... args) { return String.format(pattern, args); }
}
