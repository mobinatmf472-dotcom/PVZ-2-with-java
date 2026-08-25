package com.workshop.services;

import com.workshop.models.GeneralApp;
import com.workshop.models.Player;
import com.workshop.models.gameModels.CurrentGameData;
import com.workshop.models.gameModels.entities.zombies.Zombie;
import com.workshop.net.ServerApi;

public class MioPointService {

    public static final int KILL_POINTS = 20;
    public static final int QUICK_KILL_BONUS = 30;
    public static final int QUICK_KILL_WINDOW_TIME = 10; // 10s
    public static final int LONG_RANGE_BONUS = 15;
    public static final int LONG_RANGE_MIN_COLUMN = 6;
    public static final int SIMULTANEOUS_BONUS = 40;
    public static final float COMBO_WINDOW_TIME = 3; // 3s
    public static final int COMBO_STEP = 10;
    public static final int COMBO_MAX_BONUS = 50;

    private static boolean active = false;
    private static int score = 0;
    private static Float lastKillTick = Float.MIN_VALUE / 2;
    private static int comboStreak = 0;

    public static void startNewRun() {
        active = true;
        score = 0;
        lastKillTick = Float.MIN_VALUE / 2;
        comboStreak = 0;
    }

    public static boolean isActive() { return active; }
    public static int getScore() { return score; }

    private static boolean isScoreGameRunning() {
        CurrentGameData data = CurrentGameData.getCurrentGameData();
        return active && data != null && data.getCurrGame() != null && data.getCurrGame().isScoreGame();
    }

    public static void onZombieKilled(Zombie zombie) {
        if (zombie == null || !isScoreGameRunning()) return;
        CurrentGameData data = CurrentGameData.getCurrentGameData();
        float now = data.getElapsedTime();

        int gained = KILL_POINTS;
        StringBuilder reasons = new StringBuilder("kill +" + KILL_POINTS);

        // pattern 2: quick kill
        if (zombie.getSpawnTime()>= 0 && now - zombie.getSpawnTime() <= QUICK_KILL_WINDOW_TIME) {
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
        if (now - lastKillTick <= COMBO_WINDOW_TIME) {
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

    // to check win and lose and record
    public static String finalizeRun() {
        if (!isScoreGameRunning()) return "";
        active = false;

        StringBuilder sb = new StringBuilder();
        sb.append("===== Score Game finished! =====\n");
        sb.append("Your MioPoint: ").append(score).append("\n");

        Player player = GeneralApp.getCurrentPlayer();
        if (player != null) {
            // کاربر بازی امتیازی تحت شبکه را انجام داده است؛ ستون My Point باید برایش نمایش داده شود
            player.setMioPointPlayed(true);

            // پیام رکورد از روی رکورد محلی ساخته می‌شود تا حلقه‌ی رندر منتظر شبکه نماند
            // (finalizeRun از داخل gameEngine.update روی ترد رندر صدا زده می‌شود)؛
            // خودِ ارسال به سرور روی ترد جدا انجام می‌شود و رکورد معتبر سرور وقتی جواب آمد اعمال می‌شود.
            final int finalScore = score;
            if (finalScore > player.getHighestMewpoint()) {
                sb.append("New record! (previous best: ").append(player.getHighestMewpoint()).append(")\n");
                player.setHighestMewpoint(finalScore);
            } else {
                sb.append("Your best MioPoint so far: ").append(player.getHighestMewpoint()).append("\n");
            }

            // ارسال امتیاز به سرور: مقایسه با رکورد قبلی و به‌روزرسانی «فقط در صورت بیشتر بودن»
            // سمت سرور انجام می‌شود (طبق سند فاز ۳) و رکورد معتبر در جواب برمی‌گردد
            Thread submitThread = new Thread(new Runnable() {
                @Override
                public void run() {
                    try {
                        ServerApi.MioPointSubmitResult submit = ServerApi.submitMioPointScore(finalScore);
                        if (submit != null && submit.bestScore > player.getHighestMewpoint()) {
                            player.setHighestMewpoint(submit.bestScore);
                        }
                    } catch (Exception exception) {
                        System.err.println("[NET] async MioPoint submit failed: " + exception.getMessage());
                    }
                }
            }, "miopoint-submit");
            submitThread.setDaemon(true);
            submitThread.start();
        }
        return sb.toString();
    }
}
