package com.workshop.net.payload;


public class InviteRequest {
    public String targetUsername;

    public InviteRequest() {
    }

    public InviteRequest(String targetUsername) {
        this.targetUsername = targetUsername;
    }
}
