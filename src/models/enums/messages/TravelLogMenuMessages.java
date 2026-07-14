package models.enums.messages;

public enum TravelLogMenuMessages {
    HELP("--- Travel Log Menu ---\n"
            + "show quests\n"
            + "travel log page <page>\n"
            + "menu enter <menu_name>\n"
            + "menu show current\n"
            + "exit");

    private final String pattern;

    TravelLogMenuMessages(String pattern) { this.pattern = pattern; }

    public String getFormatted(Object... args) { return String.format(pattern, args); }
}
