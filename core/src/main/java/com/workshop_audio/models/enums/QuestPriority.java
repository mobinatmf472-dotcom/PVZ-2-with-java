package com.workshop.models.enums;

public enum QuestPriority {
    CRITICAL(1, "critical"),
    HIGH(2, "high"),
    MEDIUM(3, "medium"),
    LOW(4, "low");

    private final int rank;
    private final String displayName;

    QuestPriority(int rank, String displayName) {
        this.rank = rank;
        this.displayName = displayName;
    }

    public int getRank() { return rank; }
    public String getDisplayName() { return displayName; }
}
