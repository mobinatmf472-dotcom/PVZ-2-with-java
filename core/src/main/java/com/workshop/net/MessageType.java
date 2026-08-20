package com.workshop.net;

/**
 * انواع پیام‌هایی که بین کلاینت و سرور رد و بدل می‌شوند.
 * هر دو طرف دقیقاً همین enum را می‌شناسند؛ برای همین داخل core است.
 */
public enum MessageType {

    // ---------- تست اتصال ----------
    PING,               // کلاینت -> سرور
    PONG,               // سرور -> کلاینت

    // ---------- حساب کاربری ----------
    CHECK_USERNAME,         // کلاینت -> سرور: «این نام کاربری آزاد است؟» (payload = username)
    CHECK_USERNAME_RES,     // سرور -> کلاینت: payload = "available" یا "taken"
    REGISTER,               // کلاینت -> سرور: ثبت‌نام (payload = PlayerDTO)
    REGISTER_OK,            // سرور -> کلاینت (payload = PlayerDTO ذخیره‌شده)
    REGISTER_FAIL,          // سرور -> کلاینت (payload = دلیل خطا)
    LOGIN,                  // کلاینت -> سرور (payload = LoginRequest)
    LOGIN_OK,               // سرور -> کلاینت (payload = PlayerDTO)
    LOGIN_FAIL,             // سرور -> کلاینت (payload = دلیل خطا)
    LOGOUT,                 // کلاینت -> سرور (payload = username) — بدون جواب
    SAVE_PROGRESS,          // کلاینت -> سرور (payload = PlayerDTO)
    SAVE_PROGRESS_OK,       // سرور -> کلاینت
    FORGOT_PASSWORD_INFO,   // کلاینت -> سرور (payload = ForgotPasswordRequest)
    FORGOT_PASSWORD_INFO_RES,// سرور -> کلاینت (payload = شماره سؤال امنیتی به صورت رشته)
    RESET_PASSWORD,         // کلاینت -> سرور (payload = ResetPasswordRequest)
    RESET_OK,               // سرور -> کلاینت
    RESET_FAIL,             // سرور -> کلاینت (payload = دلیل خطا)
    UPDATE_USERNAME,        // کلاینت -> سرور (payload = UpdateUsernameRequest)
    UPDATE_USERNAME_RES,    // سرور -> کلاینت (payload = "ok" یا دلیل خطا)

    // ---------- لیدربورد ----------
    LEADERBOARD_REQ,    // کلاینت -> سرور
    LEADERBOARD_RES,    // سرور -> کلاینت (payload = LeaderboardResponse)

    // ---------- دعوت و بازی دونفره (فازهای بعدی) ----------
    INVITE, INVITE_INCOMING, INVITE_REPLY, INVITE_RESULT,
    RANDOM_MATCH, MATCH_WAIT, MATCH_FOUND,
    GAME_START, PLACE_ZOMBIE, STATE_UPDATE,
    REACTION, GAME_OVER,

    // ---------- عمومی ----------
    ERROR
}
