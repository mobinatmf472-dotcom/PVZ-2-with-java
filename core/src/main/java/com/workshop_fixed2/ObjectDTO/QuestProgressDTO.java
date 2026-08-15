package com.workshop.ObjectDTO;

/**
 * وضعیت ذخیره‌شده‌ی یک کوئست داخل فایلِ «پیشرفت بازیکن».
 * فقط پیشرفتِ خودِ کوئست ذخیره می‌شود، نه وضعیت زنده‌ی بازی.
 */
public class QuestProgressDTO {
    public String questName;
    public String category;
    public int progress;
    public int targetAmount;
    public boolean completed;
    public boolean rewardApplied;
}
