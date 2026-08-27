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

    // ---------- بازی امتیازی تحت شبکه (MioPoint) ----------
    SUBMIT_MIO_POINT,       // کلاینت -> سرور: امتیاز پایان دور (payload = MioPointSubmitRequest)
    SUBMIT_MIO_POINT_RES,   // سرور -> کلاینت: نتیجه‌ی مقایسه با رکورد (payload = MioPointSubmitResponse)

    // ---------- سیستم انتخاب رقیب (دعوت / صف تصادفی) ----------
    INVITE,                 // کلاینت -> سرور: دعوت یک کاربر مشخص (payload = InviteRequest)
    INVITE_INCOMING,        // سرور -> کلاینت مقصد (پوش): درخواست ورود به بازی (payload = InviteIncoming)
    INVITE_REPLY,           // کلاینت مقصد -> سرور: تایید/رد دعوت (payload = InviteReply)
    INVITE_RESULT,          // سرور -> دعوت‌کننده: نتیجه‌ی دعوت (payload = InviteResult)
    RANDOM_MATCH,           // کلاینت -> سرور: ورود به صف انتظار بازی تصادفی
    MATCH_WAIT,             // سرور -> کلاینت: در صف انتظار قرار گرفتی
    CANCEL_RANDOM_MATCH,    // کلاینت -> سرور: خروج از صف انتظار
    MATCH_CANCEL_OK,        // سرور -> کلاینت: از صف خارج شدی
    MATCH_FOUND,            // سرور -> هر دو کلاینت (پوش): مسابقه شکل گرفت (payload = MatchFound)
    LEAVE_MATCH,            // کلاینت -> سرور: خروج از مسابقه؛ هر دو بازیکن برای بازی بعدی آزاد می‌شوند

    // ---------- مسابقه‌ی دونفره (اکشن‌ها و همگام‌سازی) ----------
    GAME_START,             // رزرو برای شروع هم‌زمان
    PLACE_ZOMBIE,           // سمت زامبی -> میزبان: کاشت زامبی (payload = VersusAction)
    PLACE_PLANT,            // سمت گیاه -> حریف: کاشت گیاه (payload = VersusAction)
    STATE_UPDATE,           // میزبان -> حریف: اسنپ‌شات کامل زمین (payload = GameSnapshot)
    REACTION,               // واکنش‌های داخل مسابقه (پیام آماده/ایموجی/استیکر متحرک) - payload = ReactionPayload - سرور فقط رله می‌کند
    GAME_OVER,              // پایان مسابقه (payload = GameOverPayload) - سرور برد را ثبت می‌کند

    // ---------- عمومی ----------
    ERROR
}
