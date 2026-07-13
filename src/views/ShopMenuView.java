package views;

import controllers.menues.ShopMenuController;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class ShopMenuView implements MenuView {
    private ShopMenuController controller = new ShopMenuController();

    @Override
    public void show() {
        System.out.println("--- Shop ---");
        controller.showShopList();
        System.out.println("--- Daily Shop ---");
        controller.showDailyShop();
    }

    @Override
    public void handleCommand(String command) {
        command = command.trim();

        if (command.equalsIgnoreCase("shop list")) {
            System.out.println("--- Permanent Shop ---");
            controller.showShopList();
        }
        else if (command.equalsIgnoreCase("shop daily")) {
            System.out.println("--- Daily Offer ---");
            controller.showDailyShop();
        }
        // رگکس برای هندل کردن دستور خرید با و بدون نام گیاه (پشتیبانی از نام‌های چند کلمه‌ای)
        else if (command.startsWith("shop buy")) {
            Pattern pattern = Pattern.compile("^shop buy -i\\s+(\\d+)\\s+-n\\s+(\\d+)(?:\\s+-t\\s+(.+))?$", Pattern.CASE_INSENSITIVE);
            Matcher matcher = pattern.matcher(command);

            if (matcher.matches()) {
                int id = Integer.parseInt(matcher.group(1));
                int count = Integer.parseInt(matcher.group(2));
                String plantName = matcher.group(3); // اگر -t نباشد، این مقدار null می‌شود

                System.out.println(controller.buyProduct(id, count, plantName));
            } else {
                System.out.println("Invalid buy command format. Use: shop buy -i <item_id> -n <count> [-t <plant_type>]");
            }
        }
        else if (command.equalsIgnoreCase("exit") || command.equalsIgnoreCase("menu exit")) {
            controller.exit();
        }
        else {
            System.out.println("Invalid command in Shop.");
        }
    }
}