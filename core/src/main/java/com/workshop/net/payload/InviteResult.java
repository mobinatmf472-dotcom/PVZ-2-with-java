package com.workshop.net.payload;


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
