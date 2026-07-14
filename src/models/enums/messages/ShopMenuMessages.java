package models.enums.messages;

public enum ShopMenuMessages {
    SHOP_LIST_HEADER("--- Shop List ---"),
    DAILY_SHOP_HEADER("--- Daily Shop ---"),
    NO_DAILY_OFFER("No daily offer available (No unlocked plants)."),
    DAILY_ALREADY_BOUGHT("Daily offer already bought today!"),
    BUY_FORMAT("Error: Invalid format. Use: shop buy -i <id> -n <count> [-t <type>]"),
    HELP("--- Shop Menu ---\n"
            + "shop list\n"
            + "shop daily\n"
            + "shop buy -i <id> -n <count> [-t <type>]\n"
            + "menu show current\n"
            + "exit");

    private final String pattern;

    ShopMenuMessages(String pattern) { this.pattern = pattern; }

    public String getFormatted(Object... args) { return String.format(pattern, args); }
}
