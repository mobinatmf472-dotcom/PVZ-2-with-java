package com.workshop.net.payload;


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
