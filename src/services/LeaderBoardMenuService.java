package services;

import models.Player;
import models.gameChapters.AdventureManager;
import models.gameChapters.Chapter;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import models.enums.messages.MainMenuMessages;

/**
 * جدول امتیازات کل بازی (طبق داک لیدربرد): نام کاربری همه بازیکنان ثبت‌نام‌شده + ۴ ستون:
 * 1) آخرین مرحله/فصلی که بازیکن با موفقیت تمام کرده (مثلا مرحله ۱ فصل ۳)
 * 2) تعداد مینی‌گیم‌های انجام‌شده
 * 3) تعداد کوئست‌های روزانه و غیرروزانه (به طور مجزا)
 * 4) بالاترین امتیاز بازی امتیازی (MioPoint)
 * مرتب‌سازی صعودی/نزولی روی هر ستون با دستور sort leaderboard انجام می‌شود
 * (معادل CLI کلیک روی ستون‌ها در داک).
 */
public class LeaderBoardMenuService {
    private final PlayerSessionService sessionService = new PlayerSessionService();

    /** لیست تمام پلیرهای ذخیره‌شده برای استفاده در Leaderboard */
    public List<Player> getAllPlayers() {
        return sessionService.loadAllPlayers();
    }

    /** نمایش پیش‌فرض (سازگار با کد قبلی): مرتب بر اساس پیشرفت داستانی، نزولی */
    public String showAllPlayers() {
        return showLeaderboard("level", false);
    }

    public String showLeaderboard(String field, boolean ascending) {
        List<Player> players = new ArrayList<>(getAllPlayers());
        if (players.isEmpty()) return MainMenuMessages.NO_PLAYERS_FOUND.getFormatted();

        String normalizedField = field == null ? "level" : field.toLowerCase();
        Comparator<Player> comparator = comparatorFor(normalizedField);
        if (!ascending) comparator = comparator.reversed();
        // نام کاربری به عنوان tie-breaker همیشه صعودی
        comparator = comparator.thenComparing(p -> safe(p.getUsername()));
        players.sort(comparator);

        StringBuilder sb = new StringBuilder("Leaderboard (sorted by " + normalizedField
                + (ascending ? ", ascending" : ", descending") + "):\n");
        String rowFormat = "%-4s %-16s %-24s %-10s %-13s %-13s %-11s%n";
        sb.append(String.format(rowFormat,
                "#", "username", "last completed", "minigames", "daily quests", "other quests", "best score"));
        sb.append("-".repeat(96)).append("\n");
        int rank = 1;
        for (Player p : players) {
            sb.append(String.format(rowFormat,
                    rank++,
                    safe(p.getUsername()),
                    lastCompletedText(p),
                    p.getPassedMinigames(),
                    p.getDailyQuestsDone(),
                    p.getOtherQuestsDone(),
                    p.getHighestMewpoint()));
        }
        return sb.toString();
    }

    private Comparator<Player> comparatorFor(String field) {
        switch (field) {
            case "minigames":
                return Comparator.comparingInt(Player::getPassedMinigames);
            case "daily-quests":
                return Comparator.comparingInt(Player::getDailyQuestsDone);
            case "quests":
                return Comparator.comparingInt(Player::getOtherQuestsDone);
            case "score":
                return Comparator.comparingInt(Player::getHighestMewpoint);
            case "level":
            default:
                // فصل مهم‌تر از مرحله است: کلید مقایسه = فصل × ۱۰ + مرحله
                return Comparator.comparingInt(this::progressKey);
        }
    }

    private int progressKey(Player p) {
        int[] last = resolveLastCompleted(p);
        return last == null ? 0 : last[0] * 10 + last[1];
    }

    private String lastCompletedText(Player p) {
        int[] last = resolveLastCompleted(p);
        if (last == null) return "-";
        return MainMenuMessages.LAST_COMPLETED_FORMAT.getFormatted(last[1], last[0]);
    }

    /**
     * آخرین مرحله/فصل انجام‌شده: {شماره فصل, شماره مرحله} یا null.
     * برای سیوهای قدیمی که فیلد جدید را ندارند، از chapterProgress ذخیره‌شده
     * استخراج می‌شود (بالاترین فصلی که مرحله تمام‌شده دارد).
     */
    private int[] resolveLastCompleted(Player p) {
        if (p.getLastCompletedChapter() > 0 && p.getLastCompletedLevel() > 0) {
            return new int[]{p.getLastCompletedChapter(), p.getLastCompletedLevel()};
        }
        if (p.getChapterProgress() == null || p.getChapterProgress().isEmpty()) return null;
        int[] best = null;
        for (Chapter chapter : AdventureManager.getInstance().getChapters()) {
            ObjectDTO.ChapterProgressDTO dto = p.getChapterProgress().get(chapter.getChapterName());
            if (dto == null || dto.completedLevels <= 0) continue;
            if (best == null || chapter.getChapterNumber() > best[0]) {
                best = new int[]{chapter.getChapterNumber(), dto.completedLevels};
            }
        }
        return best;
    }

    private String safe(String s) {
        return s == null ? "" : s;
    }
}
