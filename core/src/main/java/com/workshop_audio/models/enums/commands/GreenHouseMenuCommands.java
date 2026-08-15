package com.workshop.models.enums.commands;

public enum GreenHouseMenuCommands implements Commands {
    SHOW_GREENHOUSE("(?i)\\s*show\\s+greenhouse\\s*"),
    PLANT_POT("(?i)\\s*plant\\s+pot\\s+at\\s+\\(\\s*(?<x>\\d+)\\s*,\\s*(?<y>\\d+)\\s*\\)\\s*"),
    COLLECT("(?i)\\s*collect\\s+\\(\\s*(?<x>\\d+)\\s*,\\s*(?<y>\\d+)\\s*\\)\\s*"),
    GROW("(?i)\\s*grow\\s+\\(\\s*(?<x>\\d+)\\s*,\\s*(?<y>\\d+)\\s*\\)\\s*"),
    SHOW_CURRENT("\\s*menu\\s+show\\s+current\\s*"),
    EXIT("\\s*(?:exit|menu\\s+exit)\\s*");

    private final String pattern;

    GreenHouseMenuCommands(String pattern) { this.pattern = pattern; }

    @Override
    public String getPattern() { return pattern; }
}
