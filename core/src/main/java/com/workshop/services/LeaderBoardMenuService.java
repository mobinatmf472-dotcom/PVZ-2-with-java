package com.workshop.services;

import com.workshop.models.gameChapters.AdventureManager;
import com.workshop.models.gameChapters.Chapter;
import com.workshop.net.payload.LeaderboardEntry;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import com.workshop.models.enums.messages.MainMenuMessages;

/**
 * سرویس لیدربورد — نسخه‌ی امن.
 * باگ‌فیکس امنیتی: به‌جای Player کامل (با passwordHash و securityAnswer)،
 * فقط LeaderboardEntry سبک از سرور گرفته می‌شود؛ پس داده‌ی حساس هیچ‌وقت
 * به کلاینت نمی‌رسد. منطق مرتب‌سازی و نمایش دقیقاً مثل قبل مانده است.
 */
public class LeaderBoardMenuService {
    private final PlayerSessionService sessionService = new PlayerSessionService();

    public List<LeaderboardEntry> getAllPlayers() {
        return sessionService.loadLeaderboard();
    }

    public String showLeaderboard(String field, boolean ascending) {
        List<LeaderboardEntry> players = new ArrayList<>(getAllPlayers());
        if (players.isEmpty()) return MainMenuMessages.NO_PLAYERS_FOUND.getFormatted();

        String normalizedField = field == null ? "level" : field.toLowerCase();
        Comparator<LeaderboardEntry> comparator = comparatorFor(normalizedField);
        if (!ascending) comparator = comparator.reversed();
        comparator = comparator.thenComparing(element -> safe(element.username));
        players.sort(comparator);

        StringBuilder sb = new StringBuilder("Leaderboard (sorted by " + normalizedField
                + (ascending ? ", ascending" : ", descending") + "):\n");
        String rowFormat = "%-4s %-16s %-24s %-10s %-13s %-13s %-11s%n";
        // ستون «My Point» (سند فاز ۳): همان امتیاز بازی امتیازی تحت شبکه (MioPoint) است
        sb.append(String.format(rowFormat,
                "#", "username", "last completed", "minigames", "daily quests", "other quests", "My Point"));
        sb.append("-".repeat(96)).append("\n");
        int rank = 1;
        for (LeaderboardEntry element : players) {
            sb.append(String.format(rowFormat,
                    rank++,
                    safe(element.username),
                    lastCompletedText(element),
                    element.passedMinigames,
                    element.dailyQuestsDone,
                    element.otherQuestsDone,
                    myPointText(element)));
        }
        return sb.toString();
    }

    private Comparator<LeaderboardEntry> comparatorFor(String field) {
        switch (field) {
            case "minigames":
                return Comparator.comparingInt(element -> element.passedMinigames);
            case "daily-quests":
                return Comparator.comparingInt(element -> element.dailyQuestsDone);
            case "quests":
                return Comparator.comparingInt(element -> element.otherQuestsDone);
            case "score":
                return Comparator.comparingInt(element -> element.highestMewpoint);
            case "level":
            default:
                // فصل مهم‌تر از مرحله است = فصل × ۱۰ + مرحله
                return Comparator.comparingInt(this::progressKey);
        }
    }

    private int progressKey(LeaderboardEntry entry) {
        int[] last = resolveLastCompleted(entry);
        return last == null ? 0 : last[0] * 10 + last[1];
    }

    private String lastCompletedText(LeaderboardEntry entry) {
        int[] last = resolveLastCompleted(entry);
        if (last == null) return "-";
        return MainMenuMessages.LAST_COMPLETED_FORMAT.getFormatted(last[1], last[0]);
    }

    private int[] resolveLastCompleted(LeaderboardEntry entry) {
        if (entry.lastCompletedChapter > 0 && entry.lastCompletedLevel > 0) {
            return new int[]{entry.lastCompletedChapter, entry.lastCompletedLevel};
        }
        if (entry.chapterProgress == null || entry.chapterProgress.isEmpty()) return null;
        int[] best = null;
        for (Chapter chapter : AdventureManager.getInstance().getChapters()) {
            com.workshop.ObjectDTO.ChapterProgressDTO dto = entry.chapterProgress.get(chapter.getChapterName());
            if (dto == null || dto.completedLevels <= 0) continue;
            if (best == null || chapter.getChapterNumber() > best[0]) {
                best = new int[]{chapter.getChapterNumber(), dto.completedLevels};
            }
        }
        return best;
    }

    /**
     * ستون My Point (سند فاز ۳): کاربری که هنوز بازی امتیازی تحت شبکه را انجام نداده،
     * نباید امتیاز قبلی یا ساختگی داشته باشد؛ برایش «-» نمایش داده می‌شود.
     */
    private String myPointText(LeaderboardEntry entry) {
        return entry.mioPointPlayed ? String.valueOf(entry.highestMewpoint) : "-";
    }

    private String safe(String text) {
        return text == null ? "" : text;
    }
}
