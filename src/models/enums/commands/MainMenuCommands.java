package models.enums.commands;

public enum MainMenuCommands implements Commands {
    MENU_ENTER("\\s*menu\\s+enter\\s+(?<menuName>.+?)\\s*"),
    MENU_SHOW_CURRENT("\\s*menu\\s+show\\s+current\\s*"),
    MENU_LOGOUT("\\s*menu\\s+logout\\s*"),
    SHOW_LEADERBOARD("(?i)\\s*show\\s+leaderboard\\s*"),
    SHOW("(?i)\\s*show\\s*"),
    EXIT("\\s*(?:exit|menu\\s+exit)\\s*");

    private final String pattern;

    MainMenuCommands(String pattern) {
        this.pattern = pattern;
    }

    @Override
    public String getPattern() {
        return pattern;
    }
}
