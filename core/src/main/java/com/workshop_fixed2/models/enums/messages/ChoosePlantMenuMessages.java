package com.workshop.models.enums.messages;

public enum ChoosePlantMenuMessages {
    NO_UNLOCKED_PLANTS("Error: You haven't unlocked any plants yet!"),
    NONE_ALLOWED_IN_LEVEL("Error: None of your unlocked plants are allowed in this level!"),
    SLOTS_FULL("Error: Your seed slots are full! (Maximum %s slots)"),
    PLANT_NOT_FOUND("Error: Plant '%s' does not exist!"),
    PLANT_NOT_AVAILABLE("Error: Plant '%s' is not available! It must be unlocked AND allowed in this level."),
    PLANT_ALREADY_SELECTED("Error: Plant '%s' is already selected."),
    FAMILY_LOCKED("Error: Plant '%s' is locked! You already picked '%s' from the %s family."),
    PLANT_ADDED("Plant '%s' added successfully."),
    PLANT_REMOVED("Plant '%s' removed from selection."),
    PLANT_NOT_IN_SELECTION("Error: Plant '%s' is not in your selected list."),
    ALREADY_BOOSTED("Error: This plant is already boosted."),
    NEED_TWO_GEMS_TO_BOOST("Error: You need 2 Gems to boost a plant."),
    PLANT_BOOSTED("Plant '%s' boosted successfully! (-2 Gems)"),
    SELECT_AT_LEAST_ONE("Error: You must select at least one plant to start the game."),
    NO_LEVEL_SELECTED("Error: No level selected. Please go back to map."),
    GAME_STARTED("Game started successfully with %s plants!"),
    IMITATER_NEEDS_COPY("Imitater added. Which plant do you want to copy? Use: copy plant -t <plant_type>"),
    IMITATER_NO_PLANTS_TO_COPY("Error: You have no other plants selected to copy with Imitater."),
    IMITATER_COPY_SUCCESS("Imitater will copy '%s'."),
    IMITATER_COPY_NOT_SELECTED("Error: Plant '%s' is not in your selected list."),
    IMITATER_COPY_SELF("Error: Imitater cannot copy itself."),
    IMITATER_NOT_PENDING("Error: No pending Imitater copy request. Add Imitater first."),
    HELP("--- Choose Plant Menu ---\n"
            + "show all plants\n"
            + "show available plants\n"
            + "add plant -t <plant_type>\n"
            + "remove plant -t <plant_type>\n"
            + "boost plant -t <plant_type>\n"
            + "start game\n"
            + "menu show current\n"
            + "show\n"
            + "exit | menu exit");

    private final String pattern;

    ChoosePlantMenuMessages(String pattern) { this.pattern = pattern; }

    public String getFormatted(Object... args) { return String.format(pattern, args); }
}
