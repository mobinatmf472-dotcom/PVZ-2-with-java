package com.workshop.net.payload;

import java.util.ArrayList;
import java.util.List;

/**
 * جواب لیدربورد: لیست همه‌ی بازیکن‌ها به صورت LeaderboardEntry امن.
 * باگ‌فیکس امنیتی: دیگر PlayerDTO کامل (با رمز و جواب سؤال امنیتی) ارسال نمی‌شود.
 */
public class LeaderboardResponse {
    public List<LeaderboardEntry> players = new ArrayList<>();

    public LeaderboardResponse() {
    }
}
