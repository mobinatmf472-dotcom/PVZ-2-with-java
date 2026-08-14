package com.workshop.models.enums.commands;

public enum ChoosePlantMenuCommands implements Commands {
    SHOW_ALL_PLANTS("(?i)\\s*show\\s+all\\s+plants\\s*"),
    SHOW_AVAILABLE_PLANTS("(?i)\\s*show\\s+available\\s+plants\\s*"),
    ADD_PLANT("(?i)\\s*add\\s+plant\\s+-t\\s+(?<type>.+?)\\s*"),
    COPY_IMITATER("(?i)\\s*copy\\s+plant\\s+-t\\s+(?<type>.+?)\\s*"),
    REMOVE_PLANT("(?i)\\s*remove\\s+plant\\s+-t\\s+(?<type>.+?)\\s*"),
    BOOST_PLANT("(?i)\\s*boost\\s+plant\\s+-t\\s+(?<type>.+?)\\s*"),
    START_GAME("(?i)\\s*start\\s+game\\s*"),
    SHOW_CURRENT("\\s*menu\\s+show\\s+current\\s*"),
    SHOW("(?i)\\s*show\\s*"),
    EXIT("\\s*(?:exit|menu\\s+exit)\\s*");

    private final String pattern;

    ChoosePlantMenuCommands(String pattern) { this.pattern = pattern; }

    @Override
    public String getPattern() { return pattern; }
}
