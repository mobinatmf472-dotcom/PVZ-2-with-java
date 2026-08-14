package com.workshop.models.enums.messages;

public enum CollectionMenuMessages {
    NO_PLAYER_LOGGED_IN("Error: No player is logged in!"),
    CHEAT_UNLOCK_ALL("Cheat activated! Unlocked %s new plants. (Total owned: %s)"),
    PLANT_NOT_EXIST("Error: Plant '%s' does not exist."),
    ZOMBIE_NOT_EXIST("Error: Zombie '%s' does not exist."),
    DONT_OWN_PLANT("Error: You don't own this plant."),
    ALREADY_MAX_LEVEL("Error: %s is already at max level (%s)."),
    INSUFFICIENT_UPGRADE_FUNDS("Error: Insufficient coins or seed packets!" +
            " (need %s coins & %s seed packets of %s; you have %s coins & %s seed packets)"),
    PLANT_UPGRADED("%s upgraded to level %s! (-%s coins, -%s seed packets)"),
    PLANT_INFO("Plant: %s | HP: %s | Sun Cost: %s | Recharge: %ss"),
    ZOMBIE_INFO("Zombie: %s | HP: %s | Eat DPS: %s | Wave Cost: %s"),
    HELP("--- Collection Menu ---\n"
            + "menu collection show-plants\n"
            + "menu collection show-all-plants\n"
            + "menu collection show-zombies\n"
            + "menu collection show-all-zombies\n"
            + "menu collection show-plant -p <plant_name>\n"
            + "menu collection show-zombie -z <zombie_name>\n"
            + "menu collection upgrade-plant -p <plant_name>\n"
            + "menu collection purchase-plant -p <plant_name>\n"
            + "menu collection cheat unlock-all-plants\n"
            + "menu show current\n"
            + "show\n"
            + "exit | menu exit");

    private final String pattern;

    CollectionMenuMessages(String pattern) { this.pattern = pattern; }

    public String getFormatted(Object... args) { return String.format(pattern, args); }
}
