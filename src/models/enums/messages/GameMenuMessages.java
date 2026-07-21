package models.enums.messages;

public enum GameMenuMessages {
    NO_ACTIVE_GAME("No active game. Enter a chapter/level first."),
    SUN_COLLECTED("Sun collected successfully."),
    NO_SUN_FOUND("No sun found at this location."),
    COOLDOWNS_REMOVED("All plant cooldowns have been removed for this game (Cheat activated)."),
    PLANT_FOOD_ADDED("1 Plant Food added. Total: %s (Cheat activated)."),
    PLANT_FOOD_STORED("You currently have %s plant food(s) stored."),
    NO_ZOMBIES_ON_GROUND("No zombies on the ground."),
    ZOMBIE_TYPE_NOT_FOUND("Error: Zombie type '%s' does not exist."),
    ZOMBIE_SPAWNED("Zombie '%s' spawned at (%s, %s) (Cheat activated)."),
    MAP_EMPTY("Map is empty."),
    INVALID_LOCATION("invalid location"),
    NO_PLANT_IN_TILE("no plant found in this tile"),
    NOT_ENOUGH_PLANT_FOOD("not enough plant food in inventory"),
    PLANT_HAS_NO_FOOD_EFFECT("this plant has no food effect"),
    PLANT_FED("plant fed successfully"),
    SCORE_GAME_NOT_SAVABLE("Score Game cannot be saved!"),
    SAVED_GAME_LOADED_FOR("Saved game loaded for %s level %s."),
    NO_LOGGED_IN_PLAYER("No logged in player."),
    NO_RUNNING_GAME_TO_SAVE("No running game to save."),
    GAME_SAVED_FOR("Game saved for %s level %s."),
    SCORE_GAME_ENTERED("Entered Score Game (%s)! MioPoint is your score.\n"
            + "Today's zombie waves are generated with the same algorithm for all players.\n"
            + "Scoring patterns:\n"
            + "  1. Kill a zombie: +20\n"
            + "  2. Quick kill (within 10s of the zombie entering the field): +30\n"
            + "  3. Long-range kill (zombie dies at column 6 or further): +15\n"
            + "  4. Simultaneous kills (2+ zombies die on the same tick): +40 per extra zombie\n"
            + "  5. Combo streak (kills at most 3s apart): +10 x (streak-1), up to +50\n"),
    HELP("--- Game Menu ---\n"
            + "advance time -t <count> ticks\n"
            + "show map\n"
            + "show sun amount\n"
            + "show plants status\n"
            + "show tile status -l (<x>, <y>)\n"
            + "zombies info\n"
            + "collect sun -l (<x>, <y>)\n"
            + "plant plant -t <plant_type> -l (<x>, <y>)\n"
            + "pluck plant -l (<x>, <y>)\n"
            + "feed plant -l (<x>, <y>)\n"
            + "release the nuke\n"
            + "cheat add -n <count> suns\n"
            + "cheat add-plant-food\n"
            + "cheat show-plant-food\n"
            + "cheat remove-cooldown\n"
            + "cheat spawn-zombie -t <zombie-type> -l (<x>, <y>)\n"
            + "cheat complete level\n"
            + "show chapters\n"
            + "menu enter chapter -c <chaptername> -l <level>\n"
            + "enter level -l <level>\n"
            + "save game | menu save\n"
            + "show\n"
            + "exit | menu exit");

    private final String pattern;

    GameMenuMessages(String pattern) {
        this.pattern = pattern;
    }

    public String getFormatted(Object... args) {
        return String.format(pattern, args);
    }
}
