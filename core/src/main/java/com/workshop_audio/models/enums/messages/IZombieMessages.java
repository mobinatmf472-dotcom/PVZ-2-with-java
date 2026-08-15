package com.workshop.models.enums.messages;

public enum IZombieMessages {
    NO_ACTIVE_GAME("Error: No active game."),
    NOT_IZOMBIE_MODE("Error: The current game is not I, Zombie mode!"),
    RED_LINE_LIMIT("You can only place zombies on the right side of the red line (col %s or greater)."),
    INVALID_LOCATION("Error: Invalid location."),
    UNKNOWN_ZOMBIE_TYPE("Error: Unknown zombie type '%s'."),
    NOT_ENOUGH_SUN("Error: Not enough sun! You need %s sun. You have %s."),
    ZOMBIE_SPAWNED("Spawned %s at row %s, col %s. Remaining Sun: %s"),
    AVAILABLE_ZOMBIES("=== Available Zombies ===\n"
            + "1. Default - %s Sun\n"
            + "2. Bucket_Head - %s Sun\n"
            + "3. AllStar - %s Sun\n"
            + "4. King - %s Sun\n"
            + "5. Dodo - %s Sun\n"
            + "Current Sun: %s");

    private final String pattern;

    IZombieMessages(String pattern) { this.pattern = pattern; }

    public String getFormatted(Object... args) { return String.format(pattern, args); }
}
