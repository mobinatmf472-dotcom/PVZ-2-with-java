package com.workshop.views;

import com.workshop.controllers.menues.ShopMenuController;
import com.workshop.models.enums.commands.ShopMenuCommands;
import com.workshop.models.enums.messages.MenuMessages;
import com.workshop.models.enums.messages.ShopMenuMessages;

public class ShopMenuView implements MenuView {

    private final ShopMenuController controller = new ShopMenuController();

    @Override
    public void show() {
        System.out.println(ShopMenuMessages.HELP.getFormatted());
    }

    @Override
    public void handleCommand(String input) {
        input = input.trim();

        if (ShopMenuCommands.SHOP_LIST.matches(input)) {
            System.out.println(controller.showShopList());
        }
        else if (ShopMenuCommands.SHOP_DAILY.matches(input)) {
            System.out.println(controller.showDailyShop());
        }
        else if (ShopMenuCommands.SHOP_BUY.matches(input)) {
            int id = Integer.parseInt(ShopMenuCommands.SHOP_BUY.getGroup(input, "id"));
            int count = Integer.parseInt(ShopMenuCommands.SHOP_BUY.getGroup(input, "count"));
            String type = ShopMenuCommands.SHOP_BUY.getGroup(input, "type");
            System.out.println(controller.buyProduct(id, count, type));
        }
        else if (ShopMenuCommands.SHOP_BUY_ANY.matches(input)) {
            System.out.println(ShopMenuMessages.BUY_FORMAT.getFormatted());
        }
        else if (ShopMenuCommands.SHOW_CURRENT.matches(input)) {
            System.out.println(controller.showCurrentMenu());
        }
        else if (ShopMenuCommands.SHOW.matches(input)) {
            show();
        }
        else if (ShopMenuCommands.EXIT.matches(input)) {
            System.out.println(controller.exit());
        }
        else {
            System.out.println(MenuMessages.INVALID_COMMAND.getFormatted());
        }
    }
}
