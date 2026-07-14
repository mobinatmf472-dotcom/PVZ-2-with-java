package models.enums.messages;

public enum AuthMenuMessages {
    HELP("--- Auth Menu ---\n"
            + "user register -u <username> -p <password> -c <password_confirm> -n <nickname> -e <email> [-g <gender>]\n"
            + "menu enter login\n"
            + "exit"),
    EXIT_PROGRAM("Exiting program. Goodbye!"),
    MUST_PICK_QUESTION("Error: You must pick a security question first to complete your registration!"),
    PICK_QUESTION_HEADER("Please pick a security question from the list:"),
    PICK_QUESTION_FORMAT("Format: pick question -q <question_number> -a <answer> -c <answer_confirm>"),
    QUESTION_ITEM("%d. %s"),
    NAVIGATE_TO_LOGIN("Navigating to Login Menu...");

    private final String pattern;

    AuthMenuMessages(String pattern) { this.pattern = pattern; }

    public String getFormatted(Object... args) { return String.format(pattern, args); }
}
