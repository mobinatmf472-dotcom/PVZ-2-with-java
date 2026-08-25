package com.workshop.net.payload;

/**
 * نتیجه‌ی یک دعوت برای فرستنده‌ی دعوت.
 * وضعیت‌ها (status) عمداً رشته‌ی ثابت‌اند تا کلاینت پیام فارسی مناسب را نشان دهد:
 *   sent            دعوت برای طرف مقابل فرستاده شد و منتظر جواب هستیم
 *   rejected        طرف مقابل دعوت را رد کرد
 *   expired         مهلت دعوت تمام شد یا طرف مقابل قطع شد
 *   not_found       چنین نام کاربری وجود ندارد
 *   offline         کاربر وجود دارد ولی آنلاین نیست
 *   busy            کاربر الان درگیر یک بازی/دعوت دیگر است
 *   self            نمی‌توان خودت را دعوت کرد
 *   not_logged_in   فرستنده لاگین نیست
 *   no_connection   ارتباط با سرور برقرار نشد (فقط سمت کلاینت ساخته می‌شود)
 */
public class InviteResult {
    public static final String SENT = "sent";
    public static final String REJECTED = "rejected";
    public static final String EXPIRED = "expired";
    public static final String NOT_FOUND = "not_found";
    public static final String OFFLINE = "offline";
    public static final String BUSY = "busy";
    public static final String SELF = "self";
    public static final String NOT_LOGGED_IN = "not_logged_in";
    public static final String NO_CONNECTION = "no_connection";

    public String status;
    public String targetUsername;
    public String inviteId;

    public InviteResult() {
    }

    public InviteResult(String status, String targetUsername, String inviteId) {
        this.status = status;
        this.targetUsername = targetUsername;
        this.inviteId = inviteId;
    }
}
