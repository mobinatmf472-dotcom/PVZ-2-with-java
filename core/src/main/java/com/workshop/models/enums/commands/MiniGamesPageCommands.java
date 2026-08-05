package com.workshop.models.enums.commands;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

public enum MiniGamesPageCommands {

    START_WALLNUT_MINIGAME("(?i)start\\s+wallnut\\s+minigame\\s+(\\d+)"),
    START_IZOMBIE_MINIGAME("(?i)start\\s+IZombie\\s+minigame\\s+(\\d+)"),
    START_VASEBREAKER_MINIGAME("(?i)start\\s+vasebreaker\\s+minigame\\s+(\\d+)"),
    START_ZOMBOTANY_MINIGAME("(?i)start\\s+zombotany\\s+minigame\\s+(\\d+)"),
    START_BEGHOULED_MINIGAME("(?i)start\\s+beghouled\\s+minigame\\s+(\\d+)");

    private final String regex;

    MiniGamesPageCommands(String regex) {
        this.regex = regex;
    }

    public Matcher getMatcher(String input) {
        Pattern pattern = Pattern.compile(regex);
        Matcher matcher = pattern.matcher(input.trim());
        if (matcher.matches()) {
            return matcher;
        }
        return null;
    }
}
