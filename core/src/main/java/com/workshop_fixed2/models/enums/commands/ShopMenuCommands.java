package com.workshop.models.enums.commands;

public enum ShopMenuCommands implements Commands {
    SHOP_LIST("(?i)\\s*shop\\s+list\\s*"),
    SHOP_DAILY("(?i)\\s*shop\\s+daily\\s*"),
    SHOP_BUY("(?i)\\s*shop\\s+buy\\s+-i\\s+(?<id>\\d+)\\s+-n\\s+(?<count>\\d+)(?:\\s+-t\\s+(?<type>.+?))?\\s*"),
    SHOP_BUY_ANY("(?i)\\s*shop\\s+buy\\b.*"),
    SHOW_CURRENT("\\s*menu\\s+show\\s+current\\s*"),
    SHOW("(?i)\\s*show\\s*"),
    EXIT("\\s*(?:exit|menu\\s+exit)\\s*");

    private final String pattern;

    ShopMenuCommands(String pattern) { this.pattern = pattern; }

    @Override
    public String getPattern() { return pattern; }
}
