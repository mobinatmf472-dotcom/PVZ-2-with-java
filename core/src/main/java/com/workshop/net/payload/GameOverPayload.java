package com.workshop.net.payload;


public class GameOverPayload {
    public static final String REASON_OPPONENT_LEFT = "opponent_left";
    public static final String REASON_FORFEIT = "forfeit";

    public String winnerUsername;
    public String reason;

    public GameOverPayload() {
    }

    public GameOverPayload(String winnerUsername, String reason) {
        this.winnerUsername = winnerUsername;
        this.reason = reason;
    }
}
