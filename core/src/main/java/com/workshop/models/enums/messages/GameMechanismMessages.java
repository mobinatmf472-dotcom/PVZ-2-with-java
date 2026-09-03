package com.workshop.models.enums.messages;

public enum GameMechanismMessages {

        PLANT_PLANTED("new plant has been successfully planted"),
        PLANT_PLUCKED("you plucked the plant successfully!"),

        SUNS_CHEAT_ADDED("%d suns added to your balance (Cheat activated)."),
        MAP_GUIDE("Current Game Map:\n(M = mower ready | ~M = mower moving | X = mower used | G = grave | G$ = grave" +
                " with 50 sun" +
                " | GF = grave with plant food | B = barrel | P = plant | Z = zombie (2Z = two zombies) | * = sun on" +
                        " ground" +
                " | ^ = falling sun | _ = empty | / = slope up | \\ = slope down | ~ = water | @ = low beach" +
                " | & = necromancy ground)\nEntities sharing one tile are shown together, e.g. [GZ  ] = a zombie" +
                " standing on a grave.\nColumns shown with ( ) are the mower column and the zombie spawn column, not" +
                " planting tiles.\n"),
        PLANTS_STATUS_HEADER("Current Sun: %d\nCurrent Game Tick: %d\n----------------------------\n"),
        NO_PLANTS_CHOSEN("No plants chosen for this level.\n"),

        PLANT_PRODUCED_SUN("plant %s produced %d suns at (%d, %d)\n"),
        NEW_SUN_DROPPING("New %s sun is dropping at position (%d, %d)\n"),
        SUN_REACHED_GROUND("Sun reached the ground at position (%d, %d)\n"),

        PLANT_DESTROYED("Plant %s at (%d, %d) is destroyed.\n"),
        LAWN_MOWER_TRIGGERED("The lawn mower in the row %d is triggered and killed these zombies:\n"),

        WAVE_STARTED("Wave %d started.\n"),
        FINAL_WAVE_CAME("The final wave has come.\n"),
        FIRST_WAVE_COMING("First wave is coming.\n"),
        WAVE_COMING("Wave %d is coming.\n"),
        FINAL_WAVE_COMING("Final wave is coming.\n"),
        ZOMBIE_COMING_FROM_TILE("a zombie is coming out from %s tile.\n"),
        ZOMBIE_SPAWNED("Zombie %s spawned at wave %d in lane %d which costed %d.\n"),
        ZOMBIE_DEAD("Zombie of type %s is dead at (%d, %d)\n"),

        GAME_OVER_LOSER("The zombie ate your brain; LOSER!!!\n"),
        GAME_WON("Dear humanz, zis is not done yet; we will come back to eat your brainz, humanz.\n"),
        ZOMBIE_REACHED_END_FIRST_TIME("Game Over! Zombie reached the house in row"),
        ZOMBIE_REACHED_END_SECOND_TIME("Lawn mower in row "),

        GLOWING_ZOMBIE_DROPPED_FOOD("The glowing zombie dropeed a plant food; you have %d plant foods now.\n"),
        ZOMBIE_DROPPED_ITEM("A zombie dropeed %d %s; you have %d %ss now.\n"),
        COLLECT_PLANTFOOD("Collect plantfood!"),
        COLLECTED_COINS("you have collected 50 coins"),
        COLLECTED_ONE("you have collected one %s");

        private final String pattern;

        GameMechanismMessages(String pattern) {
            this.pattern = pattern;
        }

        public String getFormatted(Object... args) {
            return String.format(pattern, args);
    }
}
