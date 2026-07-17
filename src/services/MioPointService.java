package services;

import models.GeneralApp;
import models.Player;
import models.gameModels.CurrentGameData;
import models.gameModels.entities.zombies.Zombie;

/**
 * Score Game (MioPoint) scoring - doc: "5 scoring patterns so that different
 * strategies earn different amounts of MioPoint".
 *
 * The 5 patterns:
 *  1. Kill a zombie:                                   +20
 *  2. Quick kill (<=10s after the zombie entered):     +30
 *  3. Long-range kill (zombie dies at column >= 6):    +15
 *  4. Simultaneous kills (2+ zombies die on one tick): +40 per extra zombie
 *  5. Combo streak (kills at most 3s apart):           +10 x (streak-1), capped at +50
 *
 * All messages go through the CurrentGameData message queue (no printing here).
 */
public class MioPointService {

    public static final int KILL_POINTS = 20;
    public static final int QUICK_KILL_BONUS = 30;
    public static final int QUICK_KILL_WINDOW_TICKS = 100; // 10s
    public static final int LONG_RANGE_BONUS = 15;
    public static final int LONG_RANGE_MIN_COLUMN = 6;
    public static final int SIMULTANEOUS_BONUS = 40;
    public static final int COMBO_WINDOW_TICKS = 30; // 3s
    public static final int COMBO_STEP = 10;
    public static final int COMBO_MAX_BONUS = 50;

    private static boolean active = false;
    private static int score = 0;
    private static int lastKillTick = Integer.MIN_VALUE / 2;
    private static int comboStreak = 0;

    /** Called when the player enters the Score Game from the game chapter menu. */
    public static void startNewRun() {
        active = true;
        score = 0;
        lastKillTick = Integer.MIN_VALUE / 2;
        comboStreak = 0;
    }

    public static boolean isActive() { return active; }
    public static int getScore() { return score; }

    private static boolean isScoreGameRunning() {
        CurrentGameData data = CurrentGameData.getCurrentGameData();
        return active && data != null && data.getCurrGame() != null && data.getCurrGame().isScoreGame();
    }

    /** Called from Zombie.update() whenever a zombie dies. Only scores inside the Score Game. */
    public static void onZombieKilled(Zombie zombie) {
        if (zombie == null || !isScoreGameRunning()) return;
        CurrentGameData data = CurrentGameData.getCurrentGameData();
        int now = data.getElapsedTick();

        int gained = KILL_POINTS;
        StringBuilder reasons = new StringBuilder("kill +" + KILL_POINTS);

        // pattern 2: quick kill
        if (zombie.getSpawnTick() >= 0 && now - zombie.getSpawnTick() <= QUICK_KILL_WINDOW_TICKS) {
            gained += QUICK_KILL_BONUS;
            reasons.append(", quick kill +").append(QUICK_KILL_BONUS);
        }
        // pattern 3: long-range kill
        if (zombie.getColumn() >= LONG_RANGE_MIN_COLUMN) {
            gained += LONG_RANGE_BONUS;
            reasons.append(", long-range kill +").append(LONG_RANGE_BONUS);
        }
        // pattern 4: simultaneous kills (same tick as the previous kill)
        if (now == lastKillTick) {
            gained += SIMULTANEOUS_BONUS;
            reasons.append(", simultaneous kill +").append(SIMULTANEOUS_BONUS);
        }
        // pattern 5: combo streak
        if (now - lastKillTick <= COMBO_WINDOW_TICKS) {
            comboStreak++;
            int comboBonus = Math.min(COMBO_MAX_BONUS, COMBO_STEP * (comboStreak - 1));
            if (comboBonus > 0) {
                gained += comboBonus;
                reasons.append(", combo x").append(comboStreak).append(" +").append(comboBonus);
            }
        } else {
            comboStreak = 1;
        }
        lastKillTick = now;

        score += gained;
        CurrentGameData.postMessage("[MioPoint] +" + gained + " (" + reasons + ") | total: " + score);
    }

    /** Called by the GameEngine when the Score Game ends (win or lose). Records the player's best. */
    public static String finalizeRun() {
        if (!isScoreGameRunning()) return "";
        active = false;

        StringBuilder sb = new StringBuilder();
        sb.append("===== Score Game finished! =====\n");
        sb.append("Your MioPoint: ").append(score).append("\n");

        Player player = GeneralApp.getCurrentPlayer();
        if (player != null) {
            if (score > player.getHighestMewpoint()) {
                sb.append("New record! (previous best: ").append(player.getHighestMewpoint()).append(")\n");
                player.setHighestMewpoint(score);
            } else {
                sb.append("Your best MioPoint so far: ").append(player.getHighestMewpoint()).append("\n");
            }
        }
        return sb.toString();
    }
}
