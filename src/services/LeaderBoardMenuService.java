package services;

import models.Player;
import java.util.List;

public class LeaderBoardMenuService {
    private final PlayerSessionService sessionService = new PlayerSessionService();

    /** لیست تمام پلیرهای ذخیره‌شده برای استفاده در Leaderboard */
    public List<Player> getAllPlayers() {
        return sessionService.loadAllPlayers();
    }

    public String showAllPlayers() {
        List<Player> players = getAllPlayers();
        if (players.isEmpty()) return "No players found.";
        StringBuilder sb = new StringBuilder("Players:\n");
        for (Player p : players) {
            sb.append("- ").append(p.getUsername())
              .append(" | nickname: ").append(p.getNickname())
              .append(" | coins: ").append(p.getCoins())
              .append(" | diamonds: ").append(p.getDiamonds())
              .append(" | games: ").append(p.getGamesPlayed())
              .append(" | passed levels: ").append(p.getLevelsPassed())
              .append(" | highest mewpoint: ").append(p.getHighestMewpoint())
              .append(" | passed minigames: ").append(p.getPassedMinigames())
              .append("\n");
        }
        return sb.toString();
    }
}
