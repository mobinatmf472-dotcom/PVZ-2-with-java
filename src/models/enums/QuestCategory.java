package models.enums;

/**
 * چهار دسته‌ی کلی کوئست‌ها (طبق داک). هر دسته یک صفحه‌ی جدا در travel log دارد.
 */
public enum QuestCategory {
    STORY("story"),   // داستانی - پیشرفت کاربر به آن‌ها وابسته است
    MAIN("main"),     // اصلی
    DAILY("daily"),   // روزانه و تکرارپذیر
    EPIC("epic");     // چالش‌های Epic با پاداش الماس

    private final String pageName;

    QuestCategory(String pageName) {
        this.pageName = pageName;
    }

    public String getPageName() { return pageName; }

    public static QuestCategory fromPageName(String name) {
        if (name == null) return null;
        for (QuestCategory c : values()) {
            if (c.pageName.equalsIgnoreCase(name) || c.name().equalsIgnoreCase(name)) return c;
        }
        return null;
    }
}
