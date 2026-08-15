package com.workshop.models.enums.commands;

public enum CollectionMenuCommands implements Commands {
    SHOW_PLANTS("(?i)\\s*menu\\s+collection\\s+show-plants\\s*"),
    SHOW_ALL_PLANTS("(?i)\\s*menu\\s+collection\\s+show-all-plants\\s*"),
    SHOW_ZOMBIES("(?i)\\s*menu\\s+collection\\s+show-zombies\\s*"),
    SHOW_ALL_ZOMBIES("(?i)\\s*menu\\s+collection\\s+show-all-zombies\\s*"),
    SHOW_PLANT("(?i)\\s*menu\\s+collection\\s+show-plant\\s+-p\\s+(?<plant>.+?)\\s*"),
    SHOW_ZOMBIE("(?i)\\s*menu\\s+collection\\s+show-zombie\\s+-z\\s+(?<zombie>.+?)\\s*"),
    UPGRADE_PLANT("(?i)\\s*menu\\s+collection\\s+upgrade-plant\\s+-p\\s+(?<plant>.+?)\\s*"),
    PURCHASE_PLANT("(?i)\\s*menu\\s+collection\\s+purchase-plant\\s+-p\\s+(?<plant>.+?)\\s*"),
    CHEAT_UNLOCK_ALL_PLANTS("(?i)\\s*menu\\s+collection\\s+cheat\\s+unlock-all-plants\\s*"),
    SHOW_CURRENT("\\s*menu\\s+show\\s+current\\s*"),
    SHOW("(?i)\\s*show\\s*"),
    EXIT("\\s*(?:exit|menu\\s+exit)\\s*");

    private final String pattern;

    CollectionMenuCommands(String pattern) { this.pattern = pattern; }

    @Override
    public String getPattern() { return pattern; }
}
