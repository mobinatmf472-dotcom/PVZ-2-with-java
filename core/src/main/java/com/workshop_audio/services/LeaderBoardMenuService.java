package com.workshop.services;

import com.workshop.models.Player;
import com.workshop.models.gameChapters.AdventureManager;
import com.workshop.models.gameChapters.Chapter;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import com.workshop.models.enums.messages.MainMenuMessages;

public class LeaderBoardMenuService {
    private final PlayerSessionService sessionService = new PlayerSessionService();

    public List<Player> getAllPlayers() {
        return sessionService.loadAllPlayers();
    }

    public String showLeaderboard(String field, boolean ascending) {
        List<Player> players = new ArrayList<>(getAllPlayers());
        if (players.isEmpty()) return MainMenuMessages.NO_PLAYERS_FOUND.getFormatted();

        String normalizedField = field == null ? "level" : field.toLowerCase();
        Comparator<Player> comparator = comparatorFor(normalizedField);
        if (!ascending) comparator = comparator.reversed();
        comparator = comparator.thenComparing(element -> safe(element.getUsername()));
        players.sort(comparator);

        StringBuilder sb = new StringBuilder("Leaderboard (sorted by " + normalizedField
                + (ascending ? ", ascending" : ", descending") + "):\n");
        String rowFormat = "%-4s %-16s %-24s %-10s %-13s %-13s %-11s%n";
        sb.append(String.format(rowFormat,
                "#", "username", "last completed", "minigames", "daily quests", "other quests", "best score"));
        sb.append("-".repeat(96)).append("\n");
        int rank = 1;
        for (Player element : players) {
            sb.append(String.format(rowFormat,
                    rank++,
                    safe(element.getUsername()),
                    lastCompletedText(element),
                    element.getPassedMinigames(),
                    element.getDailyQuestsDone(),
                    element.getOtherQuestsDone(),
                    element.getHighestMewpoint()));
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
                // فصل مهم‌تر از مرحله است = فصل × ۱۰ + مرحله
                return Comparator.comparingInt(this::progressKey);
        }
    }

    private int progressKey(Player player) {
        int[] last = resolveLastCompleted(player);
        return last == null ? 0 : last[0] * 10 + last[1];
    }

    private String lastCompletedText(Player player) {
        int[] last = resolveLastCompleted(player);
        if (last == null) return "-";
        return MainMenuMessages.LAST_COMPLETED_FORMAT.getFormatted(last[1], last[0]);
    }

    private int[] resolveLastCompleted(Player player) {
        if (player.getLastCompletedChapter() > 0 && player.getLastCompletedLevel() > 0) {
            return new int[]{player.getLastCompletedChapter(), player.getLastCompletedLevel()};
        }
        if (player.getChapterProgress() == null || player.getChapterProgress().isEmpty()) return null;
        int[] best = null;
        for (Chapter chapter : AdventureManager.getInstance().getChapters()) {
            com.workshop.ObjectDTO.ChapterProgressDTO dto = player.getChapterProgress().get(chapter.getChapterName());
            if (dto == null || dto.completedLevels <= 0) continue;
            if (best == null || chapter.getChapterNumber() > best[0]) {
                best = new int[]{chapter.getChapterNumber(), dto.completedLevels};
            }
        }
        return best;
    }

    private String safe(String text) {
        return text == null ? "" : text;
    }
}
