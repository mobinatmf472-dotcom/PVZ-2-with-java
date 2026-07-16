package models.enums.messages;

public enum LoginMenuMessages {
    HELP("--- Login Menu ---\n"
            + "user login -u <username> -p <password> [--stay-logged-in]\n"
            + "forgot password -u <username>\n"
            + "menu enter register\n"
            + "menu show current\n"
            + "cancel (for cancel resetting password.)\n"
            + "exit"),
    MENU_TITLE("=== Login Menu ==="),
    ENTER_MAIN_MENU("Entering Main Menu..."),
    NAVIGATE_TO_REGISTER("Navigating back to Register Menu..."),
    RESET_MODE_LOCK("Error: You are resetting your password. Please provide your answer using format:"),
    ANSWER_FORMAT("Format to answer: answer -a <answer> -p <new_password> -c <password_confirm>");

    private final String pattern;

    LoginMenuMessages(String pattern) { this.pattern = pattern; }

    public String getFormatted(Object... args) { return String.format(pattern, args); }
}
