package com.workshop.models.enums.messages;

public enum SettingsMenuMessages {
    DIFFICULTY_CHANGED("Difficulty successfully changed to level %d."),
    DIFFICULTY_OUT_OF_RANGE("Error: Difficulty level must be between 1 and 5."),
    NOT_A_NUMBER("Error: Please enter a valid number."),
    CURRENT_DIFFICULTY("Current difficulty: %d"),
    GAME_SPEED_CHANGED("Game speed successfully changed to %d."),
    GAME_SPEED_OUT_OF_RANGE("Error: Game speed must be between 1 and 3."),
    HELP("--- Settings Menu ---\n"
            + "change difficulty <1-5>\n"
            + "menu show current\n"
            + "show\n"
            + "exit | menu exit");

    private final String pattern;

    SettingsMenuMessages(String pattern) { this.pattern = pattern; }

    public String getFormatted(Object... args) { return String.format(pattern, args); }
}
