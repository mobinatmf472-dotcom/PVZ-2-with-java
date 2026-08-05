package com.workshop.models.enums;

public enum QuestCategory {
    MAIN("main"),
    DAILY("daily"),
    EPIC("epic");

    private final String pageName;

    QuestCategory(String pageName) {
        this.pageName = pageName;
    }

    public String getPageName() { return pageName; }

    public static QuestCategory fromPageName(String name) {
        if (name == null) return null;
        for (QuestCategory questCategory : values()) {
            if (questCategory.pageName.equalsIgnoreCase(name)
                    || questCategory.name().equalsIgnoreCase(name)) return questCategory;
        }
        return null;
    }
}
