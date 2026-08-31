package com.workshop.models.enums.commands;

public enum ProfileMenuCommands implements Commands {
    SHOW_INFO("(?i)\\s*menu\\s+profile\\s+show-info\\s*"),
    CHANGE_USERNAME("(?i)\\s*menu\\s+profile\\s+change-username\\s+-u\\s+(?<username>\\S+)\\s*"),
    CHANGE_NICKNAME("(?i)\\s*menu\\s+profile\\s+change-nickname\\s+-u\\s+(?<nickname>.+?)\\s*"),
    CHANGE_EMAIL("(?i)\\s*menu\\s+profile\\s+change-email\\s+-e\\s+(?<email>\\S+)\\s*"),
    CHANGE_PASSWORD("(?i)\\s*menu\\s+profile\\s+change-password\\s+-p\\s+(?<newPassword>\\S+)\\s+"
            + "-o\\s+(?<oldPassword>\\S+)\\s*"),
    SHOW_CURRENT("\\s*menu\\s+show\\s+current\\s*"),
    SHOW("(?i)\\s*show\\s*"),
    EXIT("\\s*(?:exit|menu\\s+exit)\\s*");

    private final String pattern;

    ProfileMenuCommands(String pattern) { this.pattern = pattern; }

    @Override
    public String getPattern() { return pattern; }
}
