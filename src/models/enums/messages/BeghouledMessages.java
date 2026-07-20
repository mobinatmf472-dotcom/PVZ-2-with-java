package models.enums.messages;

/**
 * پیام‌ها/اعلان‌های مینی‌گیم Beghouled: انجام شدن دستورها، اضافه شدن خورشید،
 * مچ‌ها، چاله‌ها، ریست تخته و رسیدن به هدف. پیام‌های داخل تیک (مثل چاله) با
 * CurrentGameData.postMessage به صورت خودکار در خروجی advance time نمایش داده می‌شوند.
 */
public enum BeghouledMessages {

    SWAP_DONE("Swap done: (%d, %d) <-> (%d, %d)\n"),
    MATCH_MADE("Match of %d %s! +%d sun(s) = +%d sun value | suns: %d | matches: %d/%d\n"),
    CASCADE_MATCH("Cascade match of %d %s (+1 bonus sun)! +%d sun(s) = +%d sun value | suns: %d | matches: %d/%d\n"),
    UPGRADE_DONE("Upgraded %d x %s to %s for %d suns. | remaining suns: %d\n"),
    SUN_AMOUNT("Beghouled suns: %d"),
    PROGRESS("Matches: %d/%d | Beghouled suns: %d | zombies on lawn: %d"),
    CRATER_CREATED("A zombie ate the plant at (%d, %d)! A crater was created; nothing can be placed there anymore.\n"),
    BOARD_RESET("No possible match left on the board! The board was reset with new random plants.\n"),
    TARGET_REACHED("Target of %d matches reached! All remaining zombies are destroyed. You win!\n"),
    CHEAT_SUNS_ADDED("(cheat) %d Beghouled suns added. | suns: %d"),
    CHEAT_MATCHES_ADDED("(cheat) %d matches added. | matches: %d/%d"),
    SWAP_QUEUED("Swap queued: (%d, %d) <-> (%d, %d). It will happen after %d ticks of advance time; only then the match is checked.\n"),
    SWAP_RESOLVED("Queued swap (%d, %d) <-> (%d, %d) is resolving now:\n"),
    SWAP_CANCELLED("Queued swap (%d, %d) <-> (%d, %d) was cancelled: %s.\n"),
    PENDING_SWAP_STATUS(" | pending swap: (%d, %d) <-> (%d, %d) resolves in %d ticks");

    private final String message;

    BeghouledMessages(String message) {
        this.message = message;
    }

    public String getFormatted(Object... args) {
        return String.format(message, args);
    }
}
