package com.workshop.models.enums.commands;

public enum LoginMenuDocCommands implements Commands {
    ENTER_REGISTER_MENU("\\s*menu\\s+enter\\s+register\\s*"),
    MENU_EXIT("\\s*menu\\s+exit\\s*"),
    SHOW_CURRENT("\\s*menu\\s+show\\s+current\\s*"),
    CANCEL_FORGOT_PASS("\\s*cancel\\s*");
    private final String pattern;
    LoginMenuDocCommands(String pattern) { this.pattern = pattern; }
    @Override public String getPattern() { return pattern; }
}
