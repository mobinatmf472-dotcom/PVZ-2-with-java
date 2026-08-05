package com.workshop.models.enums.messages;

public enum TravelLogMenuMessages {
    PAGE_NAME_REQUIRED("Error: page name is required."),
    ENTERED_MINI_GAMES("now we are in mini games"),
    PAGE_NOT_FOUND("Error: page '%s' does not exist in travel log."),
    HELP("--- Travel Log Menu ---\n"
            + "show quests | menu travel-log\n"
            + "travel log page <page>\n"
            + "menu enter <menu_name>\n"
            + "menu show current\n"
            + "show\n"
            + "exit | menu exit");

    private final String pattern;

    TravelLogMenuMessages(String pattern) { this.pattern = pattern; }

    public String getFormatted(Object... args) { return String.format(pattern, args); }
}
