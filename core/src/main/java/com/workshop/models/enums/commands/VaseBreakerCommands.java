package com.workshop.models.enums.commands;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

public enum VaseBreakerCommands {
    BREAK_VASE("break -l (?<x>\\d+)\\s*,\\s*(?<y>\\d+)"),
    PLANT_PLANT("plant -n (?<type>[a-zA-Z\\s_]+) -l (?<x>\\d+)\\s*,\\s*(?<y>\\d+)"),
    SHOW_MAP("show map"),
    SHOW_HAND("show hand"),
    EXIT("exit");

    private final String regex;

    VaseBreakerCommands(String regex) {
        this.regex = regex;
    }

    public Matcher getMatcher(String input) {
        return Pattern.compile(this.regex, Pattern.CASE_INSENSITIVE).matcher(input);
    }

    public String getGroup(String input, String groupName) {
        Matcher matcher = getMatcher(input);
        if (matcher.find()) {
            return matcher.group(groupName);
        }
        return null;
    }
}
