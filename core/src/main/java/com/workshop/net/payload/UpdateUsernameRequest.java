package com.workshop.net.payload;

/** درخواست تغییر نام کاربری از صفحه‌ی پروفایل. */
public class UpdateUsernameRequest {
    public String oldUsername;
    public String newUsername;

    public UpdateUsernameRequest() {
    }

    public UpdateUsernameRequest(String oldUsername, String newUsername) {
        this.oldUsername = oldUsername;
        this.newUsername = newUsername;
    }
}
