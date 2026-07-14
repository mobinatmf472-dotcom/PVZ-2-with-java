package models.enums.messages;

/**
 * پیام‌های مشترک ناوبری بین منوها.
 */
public enum MenuMessages {
    INVALID_COMMAND("Invalid command!"),
    EXITED_TO("Exited to %s."),
    CURRENT_MENU("current menu: %s"),
    CURRENT_MENU_IS("current menu is %s"),
    MENU_NOT_FOUND("Error: Menu '%s' does not exist."),
    LEADERBOARD_NOT_A_MENU("Error: Leaderboard is not a menu. Use the 'show leaderboard' command in the main menu.");

    private final String pattern;

    MenuMessages(String pattern) { this.pattern = pattern; }

    public String getFormatted(Object... args) { return String.format(pattern, args); }
}
