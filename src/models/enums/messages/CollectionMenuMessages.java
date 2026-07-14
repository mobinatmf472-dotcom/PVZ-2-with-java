package models.enums.messages;

public enum CollectionMenuMessages {
    HELP("--- Collection Menu ---\n"
            + "menu collection show-plants\n"
            + "menu collection show-all-plants\n"
            + "menu collection show-zombies\n"
            + "menu collection show-all-zombies\n"
            + "menu collection show-plant -p <plant_name>\n"
            + "menu collection show-zombie -z <zombie_name>\n"
            + "menu collection upgrade-plant -p <plant_name>\n"
            + "menu collection purchase-plant -p <plant_name>\n"
            + "menu show current\n"
            + "exit");

    private final String pattern;

    CollectionMenuMessages(String pattern) { this.pattern = pattern; }

    public String getFormatted(Object... args) { return String.format(pattern, args); }
}
