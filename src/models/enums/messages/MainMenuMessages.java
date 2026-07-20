package models.enums.messages;

public enum MainMenuMessages {
    LOGGED_OUT("Logged out successfully. Exited to AUTH_MENU."),
    HELP("--- Main Menu ---\n"
            + "menu enter <menu_name>   (game | greenhouse | collection | news | profile | settings | shop | travel-log)\n"
            + "menu show current\n"
            + "show leaderboard\n"
            + "sort leaderboard by <level | minigames | daily-quests | quests | score> <asc | desc>\n"
            + "menu logout\n"
            + "exit");

    private final String pattern;

    MainMenuMessages(String pattern) { this.pattern = pattern; }

    public String getFormatted(Object... args) { return String.format(pattern, args); }
}
