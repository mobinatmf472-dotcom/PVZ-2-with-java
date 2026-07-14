package models.enums.messages;

public enum ChoosePlantMenuMessages {
    HELP("--- Choose Plant Menu ---\n"
            + "show all plants\n"
            + "show available plants\n"
            + "add plant -t <plant_type>\n"
            + "remove plant -t <plant_type>\n"
            + "boost plant -t <plant_type>\n"
            + "start game\n"
            + "menu show current\n"
            + "exit");

    private final String pattern;

    ChoosePlantMenuMessages(String pattern) { this.pattern = pattern; }

    public String getFormatted(Object... args) { return String.format(pattern, args); }
}
