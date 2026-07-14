package models.enums.messages;

public enum GameMenuMessages {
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
            + "cheat remove-cooldown\n"
            + "cheat spawn-zombie -t <zombie-type> -l (<x>, <y>)\n"
            + "cheat complete level\n"
            + "show chapters\n"
            + "menu enter chapter -c <chaptername> -l <level>\n"
            + "enter level -l <level>\n"
            + "save game | menu save\n"
            + "save exit | menu save exit\n"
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
