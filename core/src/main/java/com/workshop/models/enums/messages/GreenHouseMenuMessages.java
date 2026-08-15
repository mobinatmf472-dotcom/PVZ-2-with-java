package com.workshop.models.enums.messages;

public enum GreenHouseMenuMessages {
    HELP("--- GreenHouse Menu ---\n"
            + "show greenhouse\n"
            + "plant pot at (<x>, <y>)\n"
            + "collect (<x>, <y>)\n"
            + "grow (<x>, <y>)\n"
            + "menu show current\n"
            + "exit | menu exit"),
    INVALID_COORDINATES("Error: Invalid coordinates. X must be 1-5, Y must be 1-4."),
    POT_LOCKED("Error: This pot is locked."),
    POT_ALREADY_FULL("Error: This pot is already full."),
    POT_EMPTY("Error: It's empty."),
    NO_OPENED_PLANTS("Error: No opened plants available to plant."),
    PLANT_SUCCESS("Planting was successful!"),
    NOT_READY("Error: Plant is not ready yet!"),
    MARIGOLD_COLLECTED("Marigold collected! +500 Coins."),
    PLANT_COLLECTED("%s collected! Boost activated."),
    ALREADY_GROWN("Error: Plant is already fully grown and ready to collect!"),
    NOT_ENOUGH_GEMS("Error: You don't have enough gems (Requires %d)."),
    GROW_SUCCESS("Growing boosted! Spent %d gems. The plant is now ready to collect."),
    GREENHOUSE_HEADER("--- GreenHouse Status ---"),
    POT_STATUS_LOCKED("Pot (%d,%d): [LOCKED]"),
    POT_STATUS_EMPTY("Pot (%d,%d): [EMPTY]"),
    POT_STATUS_READY("Pot (%d,%d): [%s] READY to collect!"),
    POT_STATUS_GROWING("Pot (%d,%d): [%s] %02d:%02d:%02d left");

    private final String pattern;

    GreenHouseMenuMessages(String pattern) { this.pattern = pattern; }

    public String getFormatted(Object... args) { return String.format(pattern, args); }
}
