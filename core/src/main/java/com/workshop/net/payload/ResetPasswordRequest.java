package com.workshop.net.payload;


public class ResetPasswordRequest {
    public String username;
    public String answer;
    public String newPassword;

    public ResetPasswordRequest() {
    }

    public ResetPasswordRequest(String username, String answer, String newPassword) {
        this.username = username;
        this.answer = answer;
        this.newPassword = newPassword;
    }
}
