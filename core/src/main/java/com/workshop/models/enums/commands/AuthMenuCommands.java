package com.workshop.models.enums.commands;

public enum AuthMenuCommands implements Commands {
    REGISTER("\\s*register\\s+-u\\s+(?<username>\\S+)\\s+-p\\s+(?<password>\\S+)\\s+(?<passwordConfirm>\\S+)\\s+"
            + "-n\\s+(?<nickname>\\S+)\\s+-e\\s+(?<email>\\S+)\\s+-g\\s+(?<gender>\\S+)\\s*"),
    PICK_QUESTION("\\s*pick\\s+question\\s+-q\\s+(?<question>\\d+)\\s+-a\\s+(?<answer>\\S+)\\s+"
            + "-c\\s+(?<answerConfirm>\\S+)\\s*"),
    ENTER_LOGIN_MENU("\\s*(?:enter\\s+login\\s+menu|menu\\s+enter\\s+login)\\s*"),
    SHOW_CURRENT("\\s*menu\\s+show\\s+current\\s*"),
    EXIT("\\s*(?:exit|menu\\s+exit)\\s*");

    private final String pattern;

    AuthMenuCommands(String pattern) {
        this.pattern = pattern;
    }

    @Override
    public String getPattern() {
        return pattern;
    }
}
