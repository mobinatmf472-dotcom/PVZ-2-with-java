package models.enums.commands;

public enum GameMenuCommands implements Commands {
    // گذر زمان
    ADVANCE_TIME("\\s*advance\\s+time\\s+-t\\s+(?<count>\\d+)\\s+ticks\\s*"),

    // خورشید
    COLLECT_SUN("\\s*collect\\s+sun\\s+-l\\s+\\(\\s*(?<x>\\d+)\\s*,\\s*(?<y>\\d+)\\s*\\)\\s*"),
    SHOW_SUN_AMOUNT("\\s*show\\s+sun\\s+amount\\s*"),
    CHEAT_ADD_SUN("\\s*cheat\\s+add\\s+-n\\s+(?<count>\\d+)\\s+suns\\s*"),

    // زامبی‌ها
    RELEASE_NUKE("\\s*release\\s+the\\s+nuke\\s*"),
    ZOMBIES_INFO("\\s*zombies\\s+info\\s*"),
    CHEAT_SPAWN_ZOMBIE("\\s*cheat\\s+spawn-zombie\\s+-t\\s+(?<type>.+?)\\s+-l\\s+\\(?\\s*(?<x>\\d+)\\s*,\\s*(?<y>\\d+)\\s*\\)?\\s*"),

    // کاشتن و برداشتن گیاه
    PLANT_PLANT("\\s*plant\\s+plant\\s+-t\\s+(?<type>\\S+)\\s+-l\\s+\\(\\s*(?<x>\\d+)\\s*,\\s*(?<y>\\d+)\\s*\\)\\s*"),
    PLUCK_PLANT("\\s*pluck\\s+plant\\s+-l\\s+\\(\\s*(?<x>\\d+)\\s*,\\s*(?<y>\\d+)\\s*\\)\\s*"),
    CHEAT_REMOVE_COOLDOWN("\\s*cheat\\s+remove-cooldown\\s*"),

    // غذای گیاهان
    FEED_PLANT("\\s*feed\\s+plant\\s+-l\\s+\\(\\s*(?<x>\\d+)\\s*,\\s*(?<y>\\d+)\\s*\\)\\s*"),
    CHEAT_ADD_PLANT_FOOD("\\s*cheat\\s+add-plant-food\\s*"),

    // فصل‌ها و مراحل (Adventure)
    SHOW_CHAPTERS("\\s*show\\s+chapters\\s*"),
    ENTER_CHAPTER("\\s*menu\\s+enter\\s+chapter\\s+-c\\s+(?<chaptername>.+?)\\s+-l\\s+(?<level>\\d+)\\s*"),
    ENTER_LEVEL("\\s*enter\\s+level\\s+-l\\s+(?<level>\\d+)\\s*"),
    CHEAT_COMPLETE_LEVEL("\\s*cheat\\s+complete\\s+level\\s*"),
    SAVE_GAME("\\s*(?:save\\s+game|menu\\s+save)\\s*"),
    SAVE_EXIT_GAME("\\s*(?:save\\s+exit|menu\\s+save\\s+exit)\\s*"),
    EXIT_GAME("\\s*(?:exit|menu\\s+exit)\\s*"),

    // وضعیت و مپ
    SHOW_MAP("\\s*show\\s+map\\s*"),
    SHOW_PLANTS_STATUS("\\s*show\\s+plants\\s+status\\s*"),
    SHOW_TILE_STATUS("\\s*show\\s+tile\\s+status\\s+-l\\s+\\(\\s*(?<x>\\d+)\\s*,\\s*(?<y>\\d+)\\s*\\)\\s*"),

    // نمایش راهنمای منو (مثل بقیه منوها)
    SHOW("\\s*show\\s*");

    private final String pattern;

    GameMenuCommands(String pattern) {
        this.pattern = pattern;
    }

    @Override
    public String getPattern() {
        return pattern;
    }
}