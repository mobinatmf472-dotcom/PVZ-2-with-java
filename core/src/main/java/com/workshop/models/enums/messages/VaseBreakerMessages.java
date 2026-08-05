package com.workshop.models.enums.messages;

public enum VaseBreakerMessages {
    NO_ACTIVE_GAME("Error: No active game."),
    INVALID_LOCATION("Error: Invalid location."),
    NO_VASE_FOUND("Error: No vase found at this location."),
    GARGANTUAR_VASE_BROKEN("You broke a GARGANTUAR VASE! A Gargantuar has emerged!"),
    PLANT_VASE_BROKEN("You broke a PLANT VASE! Added %s to your hand."),
    NORMAL_VASE_BROKEN("You broke a NORMAL VASE! A zombie has spawned!"),
    PLANT_NOT_IN_HAND("Error: You do not have this plant in your hand!"),
    TILE_OCCUPIED("Error: This tile is already occupied!"),
    PLANTED("Planted %s at row %s, col %s"),
    HAND_EMPTY("Your hand is currently empty. Shatter more green Plant Vases!");

    private final String pattern;

    VaseBreakerMessages(String pattern) { this.pattern = pattern; }

    public String getFormatted(Object... args) { return String.format(pattern, args); }
}
