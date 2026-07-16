package models.enums.commands;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

public enum IZombieMiniGame {
    PUT_ZOMBIE("put (?<zombieName>[a-zA-Z]+) in (?<row>\\d+),(?<col>\\d+)"),
    ADVANCE_TIME("advance time -t (?<ticks>\\d+)"),
    SHOW_MAP("show map"),
    SHOW_ZOMBIES("show zombies"), // برای دیدن لیست زامبی‌های قابل خرید و قیمتشان
    EXIT("exit");

    private final String pattern;

    IZombieMiniGame(String pattern) {
        this.pattern = pattern;
    }

    public Matcher getMatcher(String input) {
        Matcher matcher = Pattern.compile(this.pattern, Pattern.CASE_INSENSITIVE).matcher(input);
        if (matcher.matches()) {
            return matcher;
        }
        return null;
    }
}