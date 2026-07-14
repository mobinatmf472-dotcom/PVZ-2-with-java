package models.enums.messages;

public enum ProfileMenuMessages {
    HELP("--- Profile Menu ---\n"
            + "menu profile show-info\n"
            + "menu profile change-username -u <username>\n"
            + "menu profile change-nickname -u <nickname>\n"
            + "menu profile change-email -e <email>\n"
            + "menu profile change-password -p <new_password> -o <old_password>\n"
            + "menu show current\n"
            + "exit"),
    USER_NAME_CHANGE_PASS("username changed successfully");

    private final String pattern;

    ProfileMenuMessages(String pattern) { this.pattern = pattern; }

    public String getFormatted(Object... args) { return String.format(pattern, args); }
}
