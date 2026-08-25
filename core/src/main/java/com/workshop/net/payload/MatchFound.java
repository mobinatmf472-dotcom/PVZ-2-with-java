package com.workshop.net.payload;

/**
 * پیام «پوش» سرور به هر دو بازیکن: مسابقه شکل گرفت.
 * نقش‌ها را سرور تعیین می‌کند تا هر دو کلاینت روی یک چیز توافق داشته باشند:
 *   دعوت‌کننده / نفر دومِ صف  ->  ZOMBIE
 *   دعوت‌شده  / نفر اولِ صف   ->  PLANTS
 */
public class MatchFound {
    public static final String ROLE_PLANTS = "PLANTS";
    public static final String ROLE_ZOMBIE = "ZOMBIE";

    public String matchId;
    public String opponentUsername;
    public String yourRole;      // ROLE_PLANTS یا ROLE_ZOMBIE
    public String plantsUsername;
    public String zombieUsername;
    public String matchType;     // "invite" یا "random"

    public MatchFound() {
    }

    public MatchFound(String matchId, String opponentUsername, String yourRole,
                      String plantsUsername, String zombieUsername, String matchType) {
        this.matchId = matchId;
        this.opponentUsername = opponentUsername;
        this.yourRole = yourRole;
        this.plantsUsername = plantsUsername;
        this.zombieUsername = zombieUsername;
        this.matchType = matchType;
    }

    public boolean isZombie() {
        return ROLE_ZOMBIE.equals(yourRole);
    }
}
