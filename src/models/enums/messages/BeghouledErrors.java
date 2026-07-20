package models.enums.messages;

/**
 * ارورهای مینی‌گیم Beghouled.
 * طبق اصل مسئولیت: کنترلر این ارورها را برمی‌گرداند و ویو فقط چاپشان می‌کند.
 */
public enum BeghouledErrors {

    NO_ACTIVE_GAME("Error: No active game. Start the Beghouled mini-game first."),
    NOT_BEGHOULED_MODE("Error: The current game is not Beghouled mode!"),
    INVALID_LOCATION("Error: (%d, %d) is out of the board! (columns 0-8, rows 0-4)"),
    TILES_NOT_ADJACENT("Error: The two tiles are not adjacent! Only horizontal/vertical neighbors can be swapped."),
    NO_PLANT_ON_TILE("Error: There is no plant on tile (%d, %d)!"),
    TILE_HAS_CRATER("Error: Tile (%d, %d) has a crater! Nothing can ever be placed there."),
    SWAP_MAKES_NO_MATCH("Error: This swap makes no match of 3! The plants were returned to their places."),
    UNKNOWN_PLANT_TYPE("Error: Unknown plant type: %s"),
    NOT_UPGRADABLE("Error: %s has no upgrade in this level! (use 'show upgrades' to see the table) | your suns: %d"),
    NO_PLANTS_TO_UPGRADE("Error: There is no %s in the garden to upgrade! | your suns: %d"),
    NOT_ENOUGH_SUN("Error: Not enough sun to upgrade %s to %s! cost: %d, your suns: %d"),
    SWAP_ALREADY_PENDING("Error: Another swap is already pending! It resolves in %d ticks; advance time and wait for it first."),
    INVALID_COMMAND("Invalid command in Beghouled! Type 'help' to see the command guide.");

    private final String message;

    BeghouledErrors(String message) {
        this.message = message;
    }

    public String getFormatted(Object... args) {
        return String.format(message, args);
    }
}
