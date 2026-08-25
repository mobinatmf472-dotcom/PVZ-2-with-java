package com.workshop.net.payload;

import com.workshop.ObjectDTO.ChapterProgressDTO;
import com.workshop.ObjectDTO.PlayerDTO;

import java.util.HashMap;
import java.util.Map;

/**
 * آیتم امن لیدربورد: فقط فیلدهای غیرحساس هر بازیکن.
 * باگ‌فیکس امنیتی: PlayerDTO کامل (شامل passwordHash و securityAnswer) دیگر
 * هرگز از طریق لیدربورد برای کلاینت‌ها فرستاده نمی‌شود؛ سرور فقط همین
 * ساختارِ سبک را می‌سازد و می‌فرستد.
 */
public class LeaderboardEntry {
    public String username;
    public int lastCompletedChapter;
    public int lastCompletedLevel;
    public int passedMinigames;
    public int dailyQuestsDone;
    public int otherQuestsDone;
    public int highestMewpoint;
    // false یعنی کاربر هنوز بازی امتیازی تحت شبکه را انجام نداده و نباید امتیازی در ستون My Point داشته باشد
    public boolean mioPointPlayed;
    // برای محاسبه‌ی «last completed» وقتی lastCompletedChapter/Level صفر است
    public Map<String, ChapterProgressDTO> chapterProgress = new HashMap<>();

    public LeaderboardEntry() {
    }

    /** تبدیل PlayerDTO کامل به نسخه‌ی امن لیدربورد (فیلدهای حساس کپی نمی‌شوند). */
    public static LeaderboardEntry fromPlayerDTO(PlayerDTO dto) {
        LeaderboardEntry entry = new LeaderboardEntry();
        entry.username = dto.username;
        entry.lastCompletedChapter = dto.lastCompletedChapter;
        entry.lastCompletedLevel = dto.lastCompletedLevel;
        entry.passedMinigames = dto.passedMinigames;
        entry.dailyQuestsDone = dto.dailyQuestsDone;
        entry.otherQuestsDone = dto.otherQuestsDone;
        entry.highestMewpoint = dto.highestMewpoint;
        entry.mioPointPlayed = dto.mioPointPlayed;
        if (dto.chapterProgress != null) entry.chapterProgress.putAll(dto.chapterProgress);
        return entry;
    }
}
