package models.enums;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

public enum AuthMenuCommands {
    REGISTER("^register\\s+-u\\s+(\\S+)\\s+-p\\s+(\\S+)\\s+(\\S+)\\s+-n\\s+(\\S+)\\s+-e\\s+(\\S+)\\s+-g\\s+(\\S+)$"),
    PICK_QUESTION("^pick\\s+question\\s+-q\\s+(\\d+)\\s+-a\\s+(\\S+)\\s+-c\\s+(\\S+)$"),
    ENTER_LOGIN_MENU("^(?:enter\\s+login\\s+menu|menu\\s+enter\\s+login)$"),
    SHOW_CURRENT("^menu\\s+show\\s+current$"),
    EXIT("^(?:exit|menu\\s+exit)$");

    private final String regex;

    AuthMenuCommands(String regex) {
        this.regex = regex;
    }

    public Matcher getMatcher(String input) {
        return Pattern.compile(this.regex).matcher(input);
    }
}
