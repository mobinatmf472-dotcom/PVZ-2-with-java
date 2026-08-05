package com.workshop.models.enums.messages;

public enum NewsMenuMessages {
    NO_NEWS("No news available."),
    NO_UNREAD_NEWS("You have no unread news."),
    ALL_NEWS_HEADER("--- All News ---"),
    UNREAD_NEWS_HEADER("--- Unread News ---"),
    NEWS_ITEM("- %s"),
    HELP("--- News Menu ---\n"
            + "show all\n"
            + "show unread\n"
            + "menu show current\n"
            + "show\n"
            + "exit | menu exit");

    private final String pattern;

    NewsMenuMessages(String pattern) { this.pattern = pattern; }

    public String getFormatted(Object... args) { return String.format(pattern, args); }
}
