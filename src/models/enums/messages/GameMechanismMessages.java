package models.enums.messages;

public enum GameMechanismMessages {


        PLANT_PLANTED("new plant has been successfully planted"),
        PLANT_PLUCKED("you plucked the plant successfully!"),
        // پیام‌های خورشید
        PLANT_PRODUCED_SUN("plant %s produced %d suns at (%d, %d)\n"),
        NEW_SUN_DROPPING("New %s sun is dropping at position (%d, %d)\n"),
        SUN_REACHED_GROUND("Sun reached the ground at position (%d, %d)\n"),

        // پیام‌های درگیری و گیاهان
        PLANT_DESTROYED("Plant %s at (%d, %d) is destroyed.\n"),
        LAWN_MOWER_TRIGGERED("The lawn mower in the row %d is triggered and killed these zombies:\n"),

        // پیام‌های امواج و زامبی‌ها
        WAVE_STARTED("Wave %d started.\n"),
        FINAL_WAVE_CAME("The final wave has come.\n"),
        ZOMBIE_SPAWNED("Zombie %s spawned at wave \n%d in lane %d which costed %d.\n"),
        ZOMBIE_DEAD("Zombie of type %s is dead at (%d, %d)\n"),

        // پیام‌های برد و باخت
        GAME_OVER_LOSER("The zombie ate your brain; LOSER!!!\n"),
        GAME_WON("Dear humanz, zis is not done yet; we will come back to eat your brainz, humanz.\n"),
        ZOMBIE_REACHED_END_FIRST_TIME("Game Over! Zombie reached the house in row"),
        ZOMBIE_REACHED_END_SECOND_TIME("Lawn mower in row "),


        // پیام‌های دراپ شدن آیتم‌ها (با املای دقیق داکیومنت)
        GLOWING_ZOMBIE_DROPPED_FOOD("The glowing zombie dropeed a plant food; you have %d plant foods now.\n"),
        ZOMBIE_DROPPED_ITEM("A zombie dropeed %d %s; you have %d %ss now.\n");

        private final String pattern;

        GameMechanismMessages(String pattern) {
            this.pattern = pattern;
        }

        public String getFormatted(Object... args) {
            return String.format(pattern, args);
    }
}
