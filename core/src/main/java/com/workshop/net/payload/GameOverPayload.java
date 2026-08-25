package com.workshop.net.payload;

/**
 * پایان مسابقه‌ی دونفره: میزبان (یا سرور هنگام قطع‌شدن حریف) اعلام می‌کند چه کسی برد.
 * سرور با دیدن این پیام، شمارنده‌ی «مینی‌گیم‌های برده‌شده»‌ی برنده را یکی زیاد می‌کند.
 */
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
