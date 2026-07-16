package models.enums.commands;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

public enum WallNutMiniGameCommands {
    // نمونه ورودی: put 0 in 1,2 (ایندکس 0 در مختصات x=1, y=2)
    PUT_BOWLING("^put\\s+(?<index>\\d+)\\s+in\\s+(?<x>\\d+),(?<y>\\d+)$"),

    // نمونه ورودی: show conveyor (نمایش نوار نقاله)
    SHOW_CONVEYOR("^show\\s+conveyor$");

    private final String regex;

    WallNutMiniGameCommands(String regex) {
        this.regex = regex;
    }

    public boolean matches(String input) {
        return input.matches(regex);
    }

    public String getGroup(String input, String groupName) {
        Matcher matcher = Pattern.compile(regex).matcher(input);
        if (matcher.find()) {
            return matcher.group(groupName);
        }
        return null;
    }
}