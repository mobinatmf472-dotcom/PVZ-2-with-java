package com.workshop.net;

import com.workshop.ObjectDTO.PlayerDTO;
import com.workshop.net.payload.ForgotPasswordRequest;
import com.workshop.net.payload.InviteReply;
import com.workshop.net.payload.InviteRequest;
import com.workshop.net.payload.GameOverPayload;
import com.workshop.net.payload.GameSnapshot;
import com.workshop.net.payload.ReactionPayload;
import com.workshop.net.payload.InviteResult;
import com.workshop.net.payload.VersusAction;
import com.workshop.net.payload.LeaderboardEntry;
import com.workshop.net.payload.LeaderboardResponse;
import com.workshop.net.payload.LoginRequest;
import com.workshop.net.payload.MioPointSubmitRequest;
import com.workshop.net.payload.MioPointSubmitResponse;
import com.workshop.net.payload.ResetPasswordRequest;
import com.workshop.net.payload.UpdateUsernameRequest;

import java.util.Collections;
import java.util.List;

/**
 * رابط سطح‌بالای سمت کلاینت برای حرف‌زدن با سرور.
 * سرویس‌ها (PlayerSessionService, LoginService, ...) به‌جای خواندن/نوشتن فایل محلی،
 * از این کلاس استفاده می‌کنند. همه‌ی متدها همگام‌اند: درخواست می‌فرستند و جواب می‌گیرند.
 */
public class ServerApi {

    private static final long TIMEOUT_MS = 5000;

    private static NetworkClient client() {
        return NetworkClient.getInstance();
    }

    public static boolean isConnected() {
        return client().isConnected();
    }

    public static boolean connect(String host, int port) {
        return client().connect(host, port);
    }

    // ---------- ثبت‌نام ----------

    /** true یعنی نام کاربری آزاد است. null یعنی ارتباط برقرار نشد. */
    public static Boolean checkUsernameAvailable(String username) {
        Message response = client().request(new Message(MessageType.CHECK_USERNAME, username), TIMEOUT_MS);
        if (response == null || response.type != MessageType.CHECK_USERNAME_RES) return null;
        return "available".equals(response.payload);
    }

    public static class RegisterResult {
        public boolean success;
        public String error;       // دلیل خطا از سرور
        public PlayerDTO player;   // پروفایل ساخته‌شده
    }

    /** ثبت‌نام کاربر جدید روی سرور. */
    public static RegisterResult register(PlayerDTO newPlayer) {
        RegisterResult result = new RegisterResult();
        Message response = client().request(Message.of(MessageType.REGISTER, newPlayer), TIMEOUT_MS);
        if (response == null) {
            result.error = "no_connection";
            return result;
        }
        result.success = response.type == MessageType.REGISTER_OK;
        if (result.success) {
            result.player = response.payloadAs(PlayerDTO.class);
        } else {
            result.error = response.payload;
        }
        return result;
    }

    // ---------- ورود / خروج ----------

    public static class LoginResult {
        public boolean success;
        public String error;      // user_not_found / wrong_password_wait_N_seconds / wait_N_seconds / no_connection
        public PlayerDTO player;  // پروفایل کامل کاربر از سرور
    }

    public static LoginResult login(String username, String password) {
        LoginResult result = new LoginResult();
        Message response = client().request(
                Message.of(MessageType.LOGIN, new LoginRequest(username, password)), TIMEOUT_MS);
        if (response == null) {
            result.error = "no_connection";
            return result;
        }
        result.success = response.type == MessageType.LOGIN_OK;
        if (result.success) {
            result.player = response.payloadAs(PlayerDTO.class);
        } else {
            result.error = response.payload;
        }
        return result;
    }

    /** اطلاع خروج به سرور (بدون نیاز به جواب). */
    public static void logout(String username) {
        client().sendOnly(new Message(MessageType.LOGOUT, username));
    }

    // ---------- ذخیره‌ی پیشرفت ----------

    /** ذخیره‌ی کل پروفایل/پیشرفت بازیکن روی سرور. true یعنی سرور تأیید کرد. */
    public static boolean saveProgress(PlayerDTO playerDTO) {
        Message response = client().request(Message.of(MessageType.SAVE_PROGRESS, playerDTO), TIMEOUT_MS);
        return response != null && response.type == MessageType.SAVE_PROGRESS_OK;
    }

    // ---------- فراموشی رمز ----------

    public static class ForgotResult {
        public Integer questionNumber; // شماره‌ی سؤال امنیتی در صورت موفقیت
        public String error;           // user_not_found / wrong_email / null در خطای ارتباط
    }

    /** مرحله‌ی اول فراموشی رمز: گرفتن سؤال امنیتی کاربر از سرور. */
    public static ForgotResult fetchSecurityQuestion(String username, String email) {
        ForgotResult result = new ForgotResult();
        Message response = client().request(
                Message.of(MessageType.FORGOT_PASSWORD_INFO, new ForgotPasswordRequest(username, email)), TIMEOUT_MS);
        if (response == null) return result; // error=null یعنی ارتباط قطع است
        if (response.type == MessageType.FORGOT_PASSWORD_INFO_RES) {
            try {
                result.questionNumber = Integer.parseInt(response.payload);
            } catch (Exception ignored) {
                result.error = "bad_response";
            }
        } else {
            result.error = response.payload; // user_not_found یا wrong_email
        }
        return result;
    }

    /** مرحله‌ی دوم: true یعنی رمز با موفقیت روی سرور عوض شد. */
    public static boolean resetPassword(String username, String answer, String newPassword) {
        Message response = client().request(
                Message.of(MessageType.RESET_PASSWORD, new ResetPasswordRequest(username, answer, newPassword)), TIMEOUT_MS);
        return response != null && response.type == MessageType.RESET_OK;
    }

    // ---------- پروفایل ----------

    /** تغییر نام کاربری روی سرور (فایل کاربر هم rename می‌شود). */
    public static boolean updateUsername(String oldUsername, String newUsername) {
        Message response = client().request(
                Message.of(MessageType.UPDATE_USERNAME, new UpdateUsernameRequest(oldUsername, newUsername)), TIMEOUT_MS);
        return response != null && response.type == MessageType.UPDATE_USERNAME_RES && "ok".equals(response.payload);
    }

    // ---------- لیدربورد ----------

    /**
     * لیدربورد: لیست «امن» همه‌ی بازیکن‌ها از سرور؛ در صورت خطا لیست خالی.
     * باگ‌فیکس امنیتی: دیگر PlayerDTO کامل (با passwordHash و securityAnswer)
     * از سرور گرفته نمی‌شود؛ فقط LeaderboardEntry سبک و بدون داده‌ی حساس.
     */
    public static List<LeaderboardEntry> fetchLeaderboard() {
        Message response = client().request(new Message(MessageType.LEADERBOARD_REQ, null), TIMEOUT_MS);
        if (response == null || response.type != MessageType.LEADERBOARD_RES) return Collections.emptyList();
        LeaderboardResponse body = response.payloadAs(LeaderboardResponse.class);
        return body != null && body.players != null ? body.players : Collections.emptyList();
    }

    // ---------- سیستم انتخاب رقیب (فاز ۳) ----------

    /**
     * دعوت یک کاربر مشخص به مینی‌گیم دونفره.
     * نتیجه‌ی برگشتی فقط «وضعیت ارسال دعوت» است (sent / not_found / offline / busy / self).
     * پاسخ نهایی طرف مقابل بعداً به‌صورت پیام پوش می‌آید (MATCH_FOUND یا INVITE_RESULT=rejected).
     */
    public static InviteResult invite(String targetUsername) {
        Message response = client().request(
                Message.of(MessageType.INVITE, new InviteRequest(targetUsername)), TIMEOUT_MS);
        if (response == null) {
            return new InviteResult(InviteResult.NO_CONNECTION, targetUsername, null);
        }
        if (response.type == MessageType.INVITE_RESULT) {
            InviteResult result = response.payloadAs(InviteResult.class);
            return result != null ? result : new InviteResult("error", targetUsername, null);
        }
        return new InviteResult(response.payload != null ? response.payload : "error", targetUsername, null);
    }

    /** تایید یا رد دعوتِ دریافت‌شده (جواب لازم ندارد؛ نتیجه به‌صورت پوش برمی‌گردد). */
    public static void replyInvite(String inviteId, boolean accepted) {
        client().sendOnly(Message.of(MessageType.INVITE_REPLY, new InviteReply(inviteId, accepted)));
    }

    /**
     * ورود به صف انتظار بازی تصادفی.
     * "waiting" یعنی در صف قرار گرفتیم و منتظر MATCH_FOUND هستیم.
     * اگر همان لحظه حریفی در صف باشد، سرور برای هر دو نفر MATCH_FOUND پوش می‌کند.
     */
    public static String joinRandomQueue() {
        Message response = client().request(new Message(MessageType.RANDOM_MATCH, null), TIMEOUT_MS);
        if (response == null) return InviteResult.NO_CONNECTION;
        if (response.type == MessageType.MATCH_WAIT) return "waiting";
        return response.payload != null ? response.payload : "error";
    }

    /** خروج از صف انتظار بازی تصادفی. */
    public static void cancelRandomQueue() {
        client().sendOnly(new Message(MessageType.CANCEL_RANDOM_MATCH, null));
    }

    /** خروج از مسابقه‌ی دونفره‌ی فعال؛ سرور هر دو بازیکن را آزاد می‌کند تا بتوانند دوباره بازی کنند. */
    public static void leaveMatch() {
        client().sendOnly(new Message(MessageType.LEAVE_MATCH, null));
    }

    // ---------- مسابقه‌ی دونفره‌ی I,Zombie: اکشن‌ها و همگام‌سازی ----------
    // همه‌ی این‌ها sendOnly هستند و سرور بدون خواندن محتوا به حریف رله می‌کند؛
    // نتیجه از طریق اسنپ‌شات (STATE_UPDATE) یا GAME_OVER به‌صورت پوش برمی‌گردد.

    /** سمت زامبی: درخواست کاشت زامبی در یک خانه (پشت خط قرمز). */
    public static void sendPlaceZombie(String zombieType, int row, int col) {
        client().sendOnly(Message.of(MessageType.PLACE_ZOMBIE, VersusAction.zombie(zombieType, row, col)));
    }

    /** سمت گیاه: کاشت گیاه (برای توسعه‌ی بعدی؛ فعلاً کاشت گیاه محلیِ میزبان است). */
    public static void sendPlacePlant(String plantType, int row, int col) {
        client().sendOnly(Message.of(MessageType.PLACE_PLANT, VersusAction.plant(plantType, row, col)));
    }

    /** میزبان: ارسال اسنپ‌شات کامل زمین برای حریف (حدود ۱۰ بار در ثانیه). */
    public static void sendGameSnapshot(GameSnapshot snapshot) {
        client().sendOnly(Message.of(MessageType.STATE_UPDATE, snapshot));
    }

    /** واکنشِ داخل مسابقه (پیام متنی آماده / ایموجی / استیکر متحرک)؛ سرور بدون خواندنِ محتوا به حریف رله می‌کند. */
    public static void sendReaction(String kind, String value) {
        client().sendOnly(Message.of(MessageType.REACTION, ReactionPayload.of(kind, value)));
    }

    /** اعلام پایان مسابقه؛ سرور برد را برای برنده ثبت می‌کند و به حریف رله می‌کند. */
    public static void sendGameOver(String winnerUsername, String reason) {
        client().sendOnly(Message.of(MessageType.GAME_OVER, new GameOverPayload(winnerUsername, reason)));
    }

    // ---------- بازی امتیازی تحت شبکه (MioPoint) ----------

    public static class MioPointSubmitResult {
        public int bestScore;      // رکورد معتبر روی سرور بعد از این ثبت
        public int previousBest;   // رکورد قبلی (قبل از این ثبت)
        public boolean newRecord;  // آیا این دور رکورد را شکست؟
    }

    /**
     * ارسال امتیاز پایانِ دورِ بازی امتیازی به سرور (طبق سند فاز ۳).
     * مقایسه با رکورد قبلی و به‌روزرسانی «فقط در صورت بیشتر بودن» سمت سرور انجام می‌شود.
     * null یعنی ارتباط/پاسخ ناموفق بود (کلاینت در آن حالت رکورد محلی را نگه می‌دارد).
     */
    public static MioPointSubmitResult submitMioPointScore(int score) {
        Message response = client().request(
                Message.of(MessageType.SUBMIT_MIO_POINT, new MioPointSubmitRequest(score)), TIMEOUT_MS);
        if (response == null || response.type != MessageType.SUBMIT_MIO_POINT_RES) return null;
        MioPointSubmitResponse body = response.payloadAs(MioPointSubmitResponse.class);
        if (body == null) return null;
        MioPointSubmitResult result = new MioPointSubmitResult();
        result.bestScore = body.bestScore;
        result.previousBest = body.previousBest;
        result.newRecord = body.newRecord;
        return result;
    }
}
