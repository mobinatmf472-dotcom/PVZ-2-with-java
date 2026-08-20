package com.workshop.net;

import com.workshop.ObjectDTO.PlayerDTO;
import com.workshop.net.payload.ForgotPasswordRequest;
import com.workshop.net.payload.LeaderboardResponse;
import com.workshop.net.payload.LoginRequest;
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

    /** لیست همه‌ی بازیکن‌ها از سرور؛ در صورت خطا لیست خالی. */
    public static List<PlayerDTO> fetchAllPlayers() {
        Message response = client().request(new Message(MessageType.LEADERBOARD_REQ, null), TIMEOUT_MS);
        if (response == null || response.type != MessageType.LEADERBOARD_RES) return Collections.emptyList();
        LeaderboardResponse body = response.payloadAs(LeaderboardResponse.class);
        return body != null && body.players != null ? body.players : Collections.emptyList();
    }
}
