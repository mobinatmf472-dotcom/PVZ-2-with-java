package models.enums.commands;

public enum AuthMenuDocCommands implements Commands {
    ENTER_LOGIN_MENU("\\s*menu\\s+enter\\s+login\\s*"),
    MENU_EXIT("\\s*menu\\s+exit\\s*"),
    SHOW_CURRENT("\\s*menu\\s+show\\s+current\\s*");
    private final String pattern;
    AuthMenuDocCommands(String pattern) { this.pattern = pattern; }
    @Override public String getPattern() { return pattern; }
}
