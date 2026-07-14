package models.enums.commands;

public enum MenuNavigationCommands implements Commands {
    MENU_ENTER("\\s*menu\\s+enter\\s+(?<menuName>.+?)\\s*"),
    MENU_SHOW_CURRENT("\\s*menu\\s+show\\s+current\\s*"),
    MENU_EXIT("\\s*menu\\s+exit\\s*"),
    MENU_LOGOUT("\\s*menu\\s+logout\\s*"),
    SHOW("\\s*show\\s*"),
    EXIT("\\s*exit\\s*");

    private final String pattern;
    MenuNavigationCommands(String pattern) { this.pattern = pattern; }
    @Override public String getPattern() { return pattern; }
}
