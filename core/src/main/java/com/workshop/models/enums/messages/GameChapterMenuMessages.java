package com.workshop.models.enums.messages;

public enum GameChapterMenuMessages {
    COIN_AMOUNT("coin amount: %d"),
    GEM_AMOUNT("gem amount: %d"),
    CHEAT_APPLIED("Cheat activated: %d %s added."),
    NO_SAVED_GAME("No saved game found. Navigating to Choose Plant Menu..."),
    SAVED_GAME_LOADED("Saved game loaded successfully. Resuming game..."),
    HELP("--- Game Chapter Menu ---\n"
            + "show chapters\n"
            + "menu enter chapter -c <chapter_name> -l <level>\n"
            + "menu enter score game\n"
            + "menu coin-wallet\n"
            + "menu gem-wallet\n"
            + "menu cheat add <amount> <coin|diamond|gem>\n"
            + "menu show current\n"
            + "show\n"
            + "exit | menu exit");

    private final String pattern;

    GameChapterMenuMessages(String pattern) { this.pattern = pattern; }

    public String getFormatted(Object... args) { return String.format(pattern, args); }
}
