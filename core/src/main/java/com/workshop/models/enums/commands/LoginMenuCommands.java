package com.workshop.models.enums.commands;

public enum LoginMenuCommands implements Commands {
    LOGIN("\\s*login\\s+-u\\s+(?<username>\\S+)\\s+-p\\s+(?<password>\\S+)(?:\\s+(?<stay>--stay-logg" +
            "ed-in|-stay-logged-in))?\\s*"),
    FORGOT_PASSWORD(
        "\\s*(?:forgot\\s+my\\s+password|forget\\s+password)\\s+-u\\s+" +
            "(?<username>\\S+)(?:\\s+-e\\s+(?<email>\\S+))?\\s*"
    ),
    ANSWER("\\s*answer\\s+-a\\s+(?<answer>\\S+)\\s+-p\\s+(?<newPassword>\\S+)\\s+-c\\s+(?<passwordConfirm>\\S+)\\s*"),
    ENTER_REGISTER_MENU("\\s*(?:enter\\s+register\\s+menu|menu\\s+enter\\s+register)\\s*"),
    SHOW_CURRENT("\\s*menu\\s+show\\s+current\\s*"),
    EXIT("\\s*(?:exit|menu\\s+exit)\\s*");

    private final String pattern;

    LoginMenuCommands(String pattern) {
        this.pattern = pattern;
    }

    @Override
    public String getPattern() {
        return pattern;
    }
}
