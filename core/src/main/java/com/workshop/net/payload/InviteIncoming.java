package com.workshop.net.payload;

/**
 * پیام «پوش» سرور به کاربر مقصد: یک نفر تو را به بازی دعوت کرده است.
 * کلاینت با دیدن این پیام پاپ‌آپ تایید/رد را نشان می‌دهد.
 */
public class InviteIncoming {
    public String inviteId;
    public String fromUsername;
    public int expiresInSeconds;

    public InviteIncoming() {
    }

    public InviteIncoming(String inviteId, String fromUsername, int expiresInSeconds) {
        this.inviteId = inviteId;
        this.fromUsername = fromUsername;
        this.expiresInSeconds = expiresInSeconds;
    }
}
