package com.workshop.server;

import com.workshop.ObjectDTO.PlayerDTO;
import com.workshop.dataBase.PlayerSaveMapper;
import com.workshop.models.Player;
import com.workshop.net.payload.LeaderboardEntry;
import com.workshop.net.payload.MioPointSubmitResponse;

import java.util.ArrayList;
import java.util.List;

/**
 * سرویس حساب کاربری روی سرور.
 * همه‌ی کارهای مربوط به کاربران اینجاست: ثبت‌نام، ورود، ذخیره‌ی پیشرفت،
 * فراموشی رمز، تغییر نام کاربری و لیدربورد.
 *
 * نکته‌ی مهم: UserLoader حالا فقط روی سرور وجود دارد (پوشه‌ی Players کنار سرور ساخته می‌شود).
 * کلاینت دیگر هیچ فایل کاربری نمی‌خواند/نمی‌نویسد.
 *
 * چند متد synchronized هستند چون ممکن است چند ClientHandler هم‌زمان صدایشان بزنند
 * (مثلاً دو نفر هم‌زمان یک نام کاربری را ثبت کنند — یکی باید موفق شود و دیگری خطا بگیرد).
 */
public class AccountService {

    private final UserLoader userLoader = new UserLoader();

    /** ثبت بردِ مسابقه‌ی دونفره: شمارنده‌ی «مینی‌گیم‌های برده‌شده»‌ی برنده یکی زیاد می‌شود. */
    public synchronized boolean incrementPassedMinigames(String username) {
        if (username == null) return false;
        PlayerDTO dto = userLoader.loadPlayerDTO(username);
        if (dto == null) return false;
        dto.passedMinigames++;
        userLoader.savePlayerDTO(dto);
        return true;
    }

    // شمارنده‌ی تلاش‌های اشتباه برای قفل‌کردن موقت ورود (منطق قبلی LoginService، حالا سمت سرور)
    private final java.util.Map<String, Integer> wrongPasswordCountMap = new java.util.concurrent.ConcurrentHashMap<>();
    private final java.util.Map<String, Long> lastWrongPasswordTimeMap = new java.util.concurrent.ConcurrentHashMap<>();

    // ---------- ثبت‌نام ----------

    public synchronized PlayerDTO register(PlayerDTO newPlayer) {
        if (newPlayer == null || newPlayer.username == null) return null;
        if (userLoader.playerExists(newPlayer.username)) return null; // نام کاربری تکراری
        userLoader.savePlayerDTO(newPlayer);
        System.out.println("[SERVER] registered new user: " + newPlayer.username);
        return newPlayer;
    }

    public boolean isUsernameAvailable(String username) {
        return username != null && !userLoader.playerExists(username);
    }

    // ---------- ورود ----------

    /**
     * ورود. اگر موفق باشد PlayerDTO برمی‌گرداند؛ اگر نه null.
     * دلیل شکست در errorMessage نوشته می‌شود تا کلاینت همان پیام‌های قدیمی را نشان دهد:
     *   user_not_found / wait_N_seconds / wrong_password_wait_N_seconds
     */
    public synchronized PlayerDTO login(String username, String rawPassword, StringBuilder errorMessage) {
        if (username == null || rawPassword == null) {
            errorMessage.append("invalid_input");
            return null;
        }

        Player player = userLoader.loadPlayer(username);
        if (player == null) {
            errorMessage.append("user_not_found");
            return null;
        }

        // قفل تلاش اشتباه (همان منطق قدیمی LoginService)
        int remaining = getRemainingDelaySeconds(username);
        if (remaining > 0) {
            errorMessage.append("wait_").append(remaining).append("_seconds");
            return null;
        }

        String hashedInput = com.workshop.services.SecurityUtils.hashPassword(rawPassword);
        if (!player.getPasswordHash().equals(hashedInput)) {
            registerWrongPasswordAttempt(username);
            int newDelay = getRemainingDelaySeconds(username);
            errorMessage.append("wrong_password_wait_").append(newDelay).append("_seconds");
            return null;
        }

        resetWrongPasswordAttempts(username);
        return PlayerSaveMapper.toDTO(player);
    }

    // ---------- ذخیره‌ی پیشرفت ----------

    /** ذخیره‌ی کل پروفایل بازیکن. فقط کاربرِ موجود بازنویسی می‌شود. */
    public synchronized boolean saveProgress(PlayerDTO playerDTO) {
        if (playerDTO == null || playerDTO.username == null) return false;
        if (!userLoader.playerExists(playerDTO.username)) return false; // کاربری که روی سرور نیست را ایجاد نکن
        userLoader.savePlayerDTO(playerDTO);
        return true;
    }

    // ---------- فراموشی رمز ----------

    /**
     * شماره‌ی سؤال امنیتی کاربر را برمی‌گرداند.
     * مقادیر منفی: -1 یعنی کاربر وجود ندارد، -2 یعنی ایمیل اشتباه است.
     */
    public int getSecurityQuestionNumber(String username, String email) {
        Player player = userLoader.loadPlayer(username);
        if (player == null) return -1;
        if (email != null && !email.isBlank() && !email.equals(player.getEmail())) return -2;
        return player.getSecurityQuestionNumber();
    }

    /** اگر جواب سؤال امنیتی درست باشد رمز را عوض می‌کند و true برمی‌گرداند. */
    public synchronized boolean resetPassword(String username, String answer, String newRawPassword) {
        Player player = userLoader.loadPlayer(username);
        if (player == null) return false;
        if (player.getSecurityAnswer() == null || !player.getSecurityAnswer().equalsIgnoreCase(answer.trim())) {
            return false;
        }
        player.setPasswordHash(com.workshop.services.SecurityUtils.hashPassword(newRawPassword));
        userLoader.savePlayer(player);
        return true;
    }

    // ---------- تغییر نام کاربری ----------

    /** نام کاربری را عوض می‌کند و فایل قدیمی را پاک می‌کند (منطق قدیمی ProfileService). */
    public synchronized boolean updateUsername(String oldUsername, String newUsername) {
        if (oldUsername == null || newUsername == null) return false;
        if (oldUsername.equals(newUsername)) return false;
        if (!isUsernameAvailable(newUsername)) return false;

        Player player = userLoader.loadPlayer(oldUsername);
        if (player == null) return false;

        player.setUsername(newUsername);
        userLoader.savePlayer(player);
        userLoader.deletePlayerFile(oldUsername);
        return true;
    }

    // ---------- لیدربورد ----------

    public List<PlayerDTO> loadAllPlayerDTOs() {
        return userLoader.loadAllPlayerDTOs();
    }

    /**
     * لیدربورد امن: PlayerDTO کامل شامل passwordHash و securityAnswer است و
     * هرگز نباید برای کلاینت فرستاده شود؛ اینجا فقط فیلدهای غیرحساس کپی می‌شوند.
     */
    public List<LeaderboardEntry> loadLeaderboardEntries() {
        List<LeaderboardEntry> entries = new ArrayList<>();
        for (PlayerDTO dto : userLoader.loadAllPlayerDTOs()) {
            entries.add(LeaderboardEntry.fromPlayerDTO(dto));
        }
        return entries;
    }

    // ---------- بازی امتیازی تحت شبکه (MioPoint) ----------

    /**
     * ثبت امتیاز بازی امتیازی (سند فاز ۳): فقط اگر امتیاز جدید بیشتر از رکورد قبلی
     * کاربر باشد، رکورد در سرور به‌روزرسانی می‌شود. با اولین دور، پرچم mioPointPlayed
     * روشن می‌شود تا کاربر در ستون «My Point» لیدربورد امتیاز واقعی بگیرد.
     * synchronized چون چند کلاینت ممکن است هم‌زمان امتیاز بفرستند.
     */
    public synchronized MioPointSubmitResponse submitMioPointScore(String username, int score) {
        if (username == null || score < 0) return null;
        Player player = userLoader.loadPlayer(username);
        if (player == null) return null;

        int previousBest = player.getHighestMewpoint();
        boolean newRecord = score > previousBest;
        if (newRecord) player.setHighestMewpoint(score);
        player.setMioPointPlayed(true);
        userLoader.savePlayer(player);

        return new MioPointSubmitResponse(player.getHighestMewpoint(), previousBest, newRecord);
    }

    // ---------- قفل تلاش اشتباه (منتقل‌شده از LoginService قدیمی) ----------

    private int getRemainingDelaySeconds(String username) {
        Integer wrongAttempts = wrongPasswordCountMap.get(username);
        Long lastAttemptTime = lastWrongPasswordTimeMap.get(username);
        if (wrongAttempts == null || lastAttemptTime == null) return 0;

        long delayInMillis = wrongAttempts * 5000L;
        long timePassed = System.currentTimeMillis() - lastAttemptTime;
        if (timePassed < delayInMillis) {
            return (int) ((delayInMillis - timePassed) / 1000);
        }
        return 0;
    }

    private void registerWrongPasswordAttempt(String username) {
        int currentAttempts = wrongPasswordCountMap.getOrDefault(username, 0) + 1;
        wrongPasswordCountMap.put(username, currentAttempts);
        lastWrongPasswordTimeMap.put(username, System.currentTimeMillis());
    }

    private void resetWrongPasswordAttempts(String username) {
        wrongPasswordCountMap.remove(username);
        lastWrongPasswordTimeMap.remove(username);
    }
}
