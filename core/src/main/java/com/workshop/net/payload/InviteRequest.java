package com.workshop.net.payload;

/** درخواست دعوت به بازی دونفره: نام کاربری فردی که می‌خواهیم با او بازی کنیم. */
public class InviteRequest {
    public String targetUsername;

    public InviteRequest() {
    }

    public InviteRequest(String targetUsername) {
        this.targetUsername = targetUsername;
    }
}
