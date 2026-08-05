package com.workshop.models.enums.messages;

public enum ShopMenuMessages {
    WRONG_ITEM_ID("Error: Wrong item ID."),
    DAILY_ONCE_PER_DAY("Error: You can only buy the daily offer once per day."),
    NOT_ENOUGH_FUNDS("Error: You do not have enough coins or gems."),
    GREENHOUSE_CAPACITY_REACHED("Error: Reached maximum greenhouse slots capacity (Max 20). You can only buy %s more."),
    PLANT_FOOD_CAPACITY_REACHED("Error: Reached maximum plant food capacity (Max 3)."),
    PLANT_TYPE_REQUIRED("Error: You must provide a plant type (-t) for chosen seeds."),
    PLANT_NOT_UNLOCKED("Error: You haven't unlocked this plant yet or invalid plant name."),
    NO_UNLOCKED_PLANTS("Error: You haven't unlocked any plants yet."),
    EXCHANGE_SUCCESS("Exchange successful! Spent %s gems, gained %s coins."),
    DAILY_BOUGHT("Daily offer bought successfully! %s packets of %s added."),
    UNKNOWN_PRODUCT("Error: Unknown product."),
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
            + "show\n"
            + "exit | menu exit");

    private final String pattern;

    ShopMenuMessages(String pattern) { this.pattern = pattern; }

    public String getFormatted(Object... args) { return String.format(pattern, args); }
}
