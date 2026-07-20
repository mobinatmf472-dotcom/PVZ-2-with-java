package controllers.menues;

import models.GeneralApp;
import models.Player;
import models.Pot;
import models.Product;
import models.enums.MenuMode;
import models.enums.messages.ShopMenuMessages;
import models.gameModels.enums.PlantType;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class ShopMenuController extends Menu {
    private List<Product> primitiveProducts = new ArrayList<>();

    // متغیرهای استاتیک برای پیشنهاد روزانه تا در کل برنامه ثابت بماند
    private static Product dailyOffer;
    private static LocalDate lastDailyDate;
    private static boolean isDailyBought = false;
    private static String dailyPlantName = "";

    public ShopMenuController() {
        // ساخت کالاهای دائمی طبق جدول داکیومنت
        primitiveProducts.add(new Product(1, "pot", "Unlock Greenhouse Slot", 1, 2000, 0));
        primitiveProducts.add(new Product(2, "plant food", "Plant Food", 1, 0, 3));
        primitiveProducts.add(new Product(3, "random seed", "Random Seed Packets", 5, 1000, 0));
        primitiveProducts.add(new Product(4, "chosen seed", "Chosen Seed Packets", 10, 0, 5));
        primitiveProducts.add(new Product(5, "exchange", "Gem to Coin", 500, 0, 5));
    }

    @Override
    public String exit() {
        return exitTo(MenuMode.MAIN_MENU);
    }

    // این متد هر بار که شاپ باز می‌شود تاریخ را چک می‌کند تا در صورت نیاز پیشنهاد روزانه را ریست کند
    private void checkAndUpdateDaily() {
        LocalDate today = LocalDate.now();
        Player player = GeneralApp.getCurrentPlayer();

        if (lastDailyDate == null || !lastDailyDate.equals(today)) {
            lastDailyDate = today;
            isDailyBought = false;

            // انتخاب یک گیاه تصادفی از بین گیاهان آنلاک شده برای پیشنهاد روزانه
            if (player.getOpenedPlants() != null && !player.getOpenedPlants().isEmpty()) {
                int rand = (int) (Math.random() * player.getOpenedPlants().size());
                dailyPlantName = player.getOpenedPlants().get(rand).getPlantName();
                // 2000 سکه پایه با 20% تخفیف = 1600 سکه
                dailyOffer = new Product(6, "daily offer", "Daily Special: " + dailyPlantName, 10, 1600, 0);
            } else {
                dailyOffer = null; // اگر گیاهی ندارد، آفر روزانه هم ندارد
            }
        }
    }

    public String showShopList() {
        StringBuilder result = new StringBuilder(ShopMenuMessages.SHOP_LIST_HEADER.getFormatted());
        for (Product p : primitiveProducts) {
            result.append("\n").append(p.show());
        }
        return result.toString();
    }

    public String showDailyShop() {
        checkAndUpdateDaily();
        String body;
        if (dailyOffer == null) {
            body = ShopMenuMessages.NO_DAILY_OFFER.getFormatted();
        } else if (isDailyBought) {
            body = ShopMenuMessages.DAILY_ALREADY_BOUGHT.getFormatted();
        } else {
            body = dailyOffer.show();
        }
        return ShopMenuMessages.DAILY_SHOP_HEADER.getFormatted() + "\n" + body;
    }

    public String buyProduct(int id, int count, String targetPlantType) {
        checkAndUpdateDaily(); // آپدیت پیشنهاد روزانه
        Player player = GeneralApp.getCurrentPlayer();
        Product product = getProductById(id);

        if (product == null) return "Error: Wrong item ID.";

        if (id == 6 && isDailyBought) {
            return "Error: You can only buy the daily offer once per day.";
        }

        int totalCoinCost = count * product.getCoinCost();
        int totalGemCost = count * product.getGemCost();

        if (player.getGem() < totalGemCost || player.getCoin() < totalCoinCost) {
            return "Error: You do not have enough coins or gems.";
        }

        // بررسی شرایط خاص هر محصول
        switch (product.getType()) {
            case "pot":
                int inactivePotsCount = getInactivePotsCount();
                if (count > inactivePotsCount) {
                    return "Error: Reached maximum greenhouse slots capacity (Max 20). You can only buy " + inactivePotsCount + " more.";
                }
                break;
            case "plant food":
                // Doc: plant food is not tied to a plant type; at most 3 can be stored
                if (player.getFoodEffectsHave() + count > 3) {
                    return "Error: Reached maximum plant food capacity (Max 3).";
                }
                break;
            case "chosen seed":
                if (targetPlantType == null || targetPlantType.isEmpty()) {
                    return "Error: You must provide a plant type (-t) for chosen seeds.";
                }
                if (!hasUnlockedPlant(player, targetPlantType)) {
                    return "Error: You haven't unlocked this plant yet or invalid plant name.";
                }
                break;
            case "random seed":
                if (player.getOpenedPlants() == null || player.getOpenedPlants().isEmpty()) {
                    return "Error: You haven't unlocked any plants yet.";
                }
                break;
        }

        // کسر هزینه
        player.setGem(player.getGem() - totalGemCost);
        player.setCoin(player.getCoin() - totalCoinCost);

        // اعمال خرید
        switch (product.getType()) {
            case "pot":
                activatePots(count);
                return count + " Greenhouse slot(s) purchased and activated!";

            case "plant food":
                player.setFoodEffectsHave(player.getFoodEffectsHave() + count);
                return count + " Plant Food(s) purchased! Total: " + player.getFoodEffectsHave();

            case "random seed":
                int totalRandomPackets = count * product.getCountOfProducts();
                for (int i = 0; i < totalRandomPackets; i++) {
                    PlantType randomPlant = player.getOpenedPlants().get((int) (Math.random() * player.getOpenedPlants().size()));
                    player.getSeedPackets().add(randomPlant); // افزودن به موجودی پلیر
                }
                return totalRandomPackets + " Random Seed packets purchased!";

            case "chosen seed":
                int totalChosenPackets = count * product.getCountOfProducts();
                PlantType chosenPlant = getUnlockedPlantByName(player, targetPlantType);
                for (int i = 0; i < totalChosenPackets; i++) {
                    player.getSeedPackets().add(chosenPlant);
                }
                return totalChosenPackets + " Seed packets for '" + targetPlantType + "' purchased!";

            case "exchange":
                int gainedCoins = count * product.getCountOfProducts();
                player.setCoin(player.getCoin() + gainedCoins);
                return "Exchange successful! Spent " + totalGemCost + " gems, gained " + gainedCoins + " coins.";

            case "daily offer":
                isDailyBought = true; // علامت گذاری به عنوان خریداری شده
                int dailyPackets = count * product.getCountOfProducts(); // count اینجا همیشه 1 است
                PlantType dailyPlant = getUnlockedPlantByName(player, dailyPlantName);
                for (int i = 0; i < dailyPackets; i++) {
                    player.getSeedPackets().add(dailyPlant);
                }
                return "Daily offer bought successfully! " + dailyPackets + " packets of " + dailyPlantName + " added.";

            default:
                return "Error: Unknown product.";
        }
    }

    private Product getProductById(int id) {
        for (Product p : primitiveProducts) {
            if (p.getId() == id) return p;
        }
        if (dailyOffer != null && dailyOffer.getId() == id) return dailyOffer;
        return null;
    }

    private int getInactivePotsCount() {
        int count = 0;
        for (Pot pot : GreenHouseController.pots) {
            if (!pot.isActive()) count++;
        }
        return count;
    }

    private void activatePots(int count) {
        int activated = 0;
        for (Pot pot : GreenHouseController.pots) {
            if (!pot.isActive()) {
                pot.setActive(true);
                activated++;
                if (activated == count) break;
            }
        }
    }

    private boolean hasUnlockedPlant(Player player, String plantName) {
        return getUnlockedPlantByName(player, plantName) != null;
    }

    private PlantType getUnlockedPlantByName(Player player, String plantName) {
        if (player.getOpenedPlants() == null) return null;
        for (PlantType p : player.getOpenedPlants()) {
            if (p.getPlantName().equalsIgnoreCase(plantName.trim())) {
                return p;
            }
        }
        return null;
    }
}
