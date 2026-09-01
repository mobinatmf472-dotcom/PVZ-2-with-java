package com.workshop.net.payload;


public class InviteReply {
    public String inviteId;
    public boolean accepted;

    public InviteReply() {
    }

    public InviteReply(String inviteId, boolean accepted) {
        this.inviteId = inviteId;
        this.accepted = accepted;
    }
}
