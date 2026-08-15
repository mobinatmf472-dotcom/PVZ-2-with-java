package com.workshop.models.enums.commands;

public enum TravelLogMenuCommands implements Commands {
    PAGE("(?i)\\s*travel\\s+log\\s+page\\s+(?<page>.+?)\\s*"),
    SHOW_QUESTS("(?i)\\s*(?:show\\s+quests|menu\\s+travel-log)\\s*"),
    MENU_ENTER("\\s*menu\\s+enter\\s+(?<menuName>.+?)\\s*"),
    SHOW_CURRENT("\\s*menu\\s+show\\s+current\\s*"),
    SHOW("(?i)\\s*show\\s*"),
    EXIT("\\s*(?:exit|menu\\s+exit)\\s*");

    private final String pattern;

    TravelLogMenuCommands(String pattern) { this.pattern = pattern; }

    @Override
    public String getPattern() { return pattern; }
}
