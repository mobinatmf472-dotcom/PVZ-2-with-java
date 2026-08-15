package com.workshop.models.enums.commands;

public enum NewsMenuCommands implements Commands {
    SHOW_ALL("(?i)\\s*show\\s+all\\s*"),
    SHOW_UNREAD("(?i)\\s*show\\s+unread\\s*"),
    SHOW_CURRENT("\\s*menu\\s+show\\s+current\\s*"),
    SHOW("(?i)\\s*show\\s*"),
    EXIT("\\s*(?:exit|menu\\s+exit)\\s*");

    private final String pattern;

    NewsMenuCommands(String pattern) { this.pattern = pattern; }

    @Override
    public String getPattern() { return pattern; }
}
