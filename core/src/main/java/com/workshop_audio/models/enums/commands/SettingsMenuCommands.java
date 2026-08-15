package com.workshop.models.enums.commands;

public enum SettingsMenuCommands implements Commands {
    CHANGE_DIFFICULTY("(?i)\\s*change\\s+difficulty\\s+(?<level>\\S+)\\s*"),
    SHOW_CURRENT("\\s*menu\\s+show\\s+current\\s*"),
    SHOW("(?i)\\s*show\\s*"),
    EXIT("\\s*(?:exit|menu\\s+exit)\\s*");

    private final String pattern;

    SettingsMenuCommands(String pattern) { this.pattern = pattern; }

    @Override
    public String getPattern() { return pattern; }
}
