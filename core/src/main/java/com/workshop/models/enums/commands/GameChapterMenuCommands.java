package com.workshop.models.enums.commands;

public enum GameChapterMenuCommands implements Commands {
    SHOW_CHAPTERS("\\s*show\\s+chapters\\s*"),
    ENTER_CHAPTER("\\s*menu\\s+enter\\s+chapter\\s+-c\\s+(?<chaptername>.+?)\\s+-l\\s+(?<level>\\d+)\\s*"),
    ENTER_SCORE_GAME("(?i)\\s*menu\\s+enter\\s+score\\s+game\\s*"),
    COIN_WALLET("(?i)\\s*menu\\s+coin-wallet\\s*"),
    GEM_WALLET("(?i)\\s*menu\\s+gem-wallet\\s*"),
    CHEAT_ADD_CURRENCY("(?i)\\s*menu\\s+cheat\\s+add\\s+(?<amount>\\d+)\\s+(?<type>coin|diamond|gem)\\s*"),
    SHOW_CURRENT("\\s*menu\\s+show\\s+current\\s*"),
    SHOW("(?i)\\s*show\\s*"),
    EXIT("\\s*(?:exit|menu\\s+exit)\\s*");

    private final String pattern;

    GameChapterMenuCommands(String pattern) { this.pattern = pattern; }

    @Override
    public String getPattern() { return pattern; }
}
