package com.workshop.models.enums.commands;

public enum BeghouledCommands implements Commands {

    SHOW_MAP("\\s*show\\s+map\\s*"),

    ADVANCE_TIME("\\s*advance\\s+time\\s+-t\\s+(?<count>\\d+)\\s+ticks\\s*"),

    SWAP_PLANT("\\s*swap\\s+plant\\s+-l\\s+\\(\\s*(?<x1>\\d+)\\s*,\\s*(?<y1>\\d+)\\s*\\)\\s+with\\s+\\(\\s*(?<" +
            "x2>\\d+)\\s*,\\s*(?<y2>\\d+)\\s*\\)\\s*"),

    UPGRADE_PLANT("\\s*upgrade\\s+plant\\s+-t\\s+(?<type>.+?)\\s*"),

    SHOW_SUN_AMOUNT("\\s*show\\s+sun\\s+amount\\s*"),

    SHOW_PROGRESS("\\s*show\\s+progress\\s*"),
    SHOW_UPGRADES("\\s*show\\s+upgrades\\s*"),
    CHEAT_ADD_SUNS("\\s*cheat\\s+add\\s+-n\\s+(?<count>\\d+)\\s+suns\\s*"),
    CHEAT_ADD_MATCHES("\\s*cheat\\s+add\\s+-n\\s+(?<count>\\d+)\\s+matches\\s*"),

    HELP("\\s*(?:help|show)\\s*"),
    EXIT("\\s*(?:exit|menu\\s+exit)\\s*");

    private final String pattern;

    BeghouledCommands(String pattern) {
        this.pattern = pattern;
    }

    @Override
    public String getPattern() {
        return pattern;
    }
}
