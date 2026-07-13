package models.enums;

/**
 * اولویت نمایش کوئست‌ها (طبق داک - بخش اولویت‌بندی و مکانیزم تعاملی):
 * بحرانی: کوئست‌های داستانی و باز کردن گیاهان جدید - همیشه در صدر لیست
 * بالا: چالش‌های Epic با پاداش الماس
 * متوسط و کم: کوئست‌های روزانه و تکرارپذیر
 */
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
