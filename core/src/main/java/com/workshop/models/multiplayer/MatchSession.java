package com.workshop.models.multiplayer;

import com.workshop.net.payload.MatchFound;

/**
 * وضعیت مسابقه‌ی دونفره‌ی جاری سمت کلاینت.
 * در قدم بعدی (دونفره کردنِ خودِ بازی I,Zombie) همین کلاس مرجع نقش و
 * شناسه‌ی مسابقه برای همگام‌سازی زمین بازی خواهد بود.
 */
public class MatchSession {

    private static MatchSession current;

    private final String matchId;
    private final String opponentUsername;
    private final String role;      // MatchFound.ROLE_ZOMBIE یا MatchFound.ROLE_PLANTS
    private final String matchType; // "invite" یا "random"

    public MatchSession(String matchId, String opponentUsername, String role, String matchType) {
        this.matchId = matchId;
        this.opponentUsername = opponentUsername;
        this.role = role;
        this.matchType = matchType;
    }

    public static MatchSession from(MatchFound found) {
        if (found == null) return null;
        return new MatchSession(found.matchId, found.opponentUsername, found.yourRole, found.matchType);
    }

    public static MatchSession getCurrent() {
        return current;
    }

    public static void setCurrent(MatchSession session) {
        current = session;
    }

    public static void clearCurrent() {
        current = null;
    }

    public static boolean isInMatch() {
        return current != null;
    }

    public String getMatchId() {
        return matchId;
    }

    public String getOpponentUsername() {
        return opponentUsername;
    }

    public String getRole() {
        return role;
    }

    public String getMatchType() {
        return matchType;
    }

    public boolean isZombie() {
        return MatchFound.ROLE_ZOMBIE.equals(role);
    }

    public boolean isPlants() {
        return MatchFound.ROLE_PLANTS.equals(role);
    }

    /** متن قابل نمایش نقش برای رابط گرافیکی. */
    public String getRoleLabel() {
        return isZombie() ? "Zombies" : "Plants";
    }
}
