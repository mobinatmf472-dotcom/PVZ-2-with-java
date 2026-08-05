package com.workshop.models.enums.messages;

public enum WallNutBowlingMessages {
    NO_ACTIVE_GAME("Error: No active game."),
    NO_ACTIVE_GAME_SHORT("No active game."),
    NOT_BOWLING_MODE("Error: The current game is not Wall-nut Bowling mode!"),
    NOT_BOWLING_MODE_SHORT("Error: Not in Wall-nut Bowling mode!"),
    INVALID_CONVEYOR_INDEX("Error: Invalid plant index selected from conveyor belt."),
    INVALID_LOCATION("Error: Invalid location."),
    PLANTED("Planted %s at row %s, col %s"),
    CONVEYOR_EMPTY("The conveyor belt is currently empty! Wait for a few ticks.");

    private final String pattern;

    WallNutBowlingMessages(String pattern) { this.pattern = pattern; }

    public String getFormatted(Object... args) { return String.format(pattern, args); }
}
