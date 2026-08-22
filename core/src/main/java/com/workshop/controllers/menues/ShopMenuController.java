package com.workshop.controllers.menues;

import com.workshop.models.GeneralApp;
import com.workshop.models.Player;
import com.workshop.models.Pot;
import com.workshop.models.Product;
import com.workshop.models.enums.MenuMode;
import com.workshop.models.enums.messages.ShopMenuMessages;
import com.workshop.models.gameModels.enums.PlantType;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class ShopMenuController extends Menu {
    private List<Product> primitiveProducts = new ArrayList<>();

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
        return exitTo(MenuMode.GAME_CHAPTER_MENU);
    }

    private void checkAndUpdateDaily() {
        LocalDate today = LocalDate.now();
        Player player = GeneralApp.getCurrentPlayer();

        if (lastDailyDate == null || !lastDailyDate.equals(today)) {
            lastDailyDate = today;
            isDailyBought = false;

            // random plant for daily offer
            if (player.getOpenedPlants() != null && !player.getOpenedPlants().isEmpty()) {
                int rand = (int) (Math.random() * player.getOpenedPlants().size());
                dailyPlantName = player.getOpenedPlants().get(rand).getPlantName();
                dailyOffer = new Product(6, "daily offer", "Daily Special: " + dailyPlantName, 10, 1600, 0);
            } else {
                dailyOffer = null;
            }
        }
    }

    public String showShopList() {
        StringBuilder result = new StringBuilder(ShopMenuMessages.SHOP_LIST_HEADER.getFormatted());
        for (Product product : primitiveProducts) {
            result.append("\n").append(product.show());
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
        checkAndUpdateDaily();
        Player player = GeneralApp.getCurrentPlayer();
        Product product = getProductById(id);
        if (product == null) return ShopMenuMessages.WRONG_ITEM_ID.getFormatted();
        if (id == 6 && isDailyBought) {
            return ShopMenuMessages.DAILY_ONCE_PER_DAY.getFormatted();
        }
        int totalCoinCost = count * product.getCoinCost();
        int totalGemCost = count * product.getGemCost();
        if (player.getGem() < totalGemCost || player.getCoin() < totalCoinCost) {
            return ShopMenuMessages.NOT_ENOUGH_FUNDS.getFormatted();
        }
        String validationError = validateProductPurchase(product, player, count, targetPlantType);
        if (validationError != null) return validationError;
        player.setGem(player.getGem() - totalGemCost);
        player.setCoin(player.getCoin() - totalCoinCost);
        return processPurchase(product, player, count, targetPlantType, totalGemCost);
    }

    private Product getProductById(int id) {
        for (Product product : primitiveProducts) {
            if (product.getId() == id) return product;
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
        for (PlantType plantType : player.getOpenedPlants()) {
            if (plantType.getPlantName().equalsIgnoreCase(plantName.trim())) {
                return plantType;
            }
        }
        return null;
    }

    private String validateProductPurchase(Product product, Player player, int count, String targetPlantType) {
        switch (product.getType()) {
            case "pot":
                int inactivePotsCount = getInactivePotsCount();
                if (count > inactivePotsCount)
                    return ShopMenuMessages.GREENHOUSE_CAPACITY_REACHED.getFormatted(inactivePotsCount);
                break;
            case "plant food":
                if (player.getFoodEffectsHave() + count > 3)
                    return ShopMenuMessages.PLANT_FOOD_CAPACITY_REACHED.getFormatted();
                break;
            case "chosen seed":
                if (targetPlantType == null || targetPlantType.isEmpty())
                    return ShopMenuMessages.PLANT_TYPE_REQUIRED.getFormatted();
                if (!hasUnlockedPlant(player, targetPlantType))
                    return ShopMenuMessages.PLANT_NOT_UNLOCKED.getFormatted();
                break;
            case "random seed":
                if (player.getOpenedPlants() == null || player.getOpenedPlants().isEmpty())
                    return ShopMenuMessages.NO_UNLOCKED_PLANTS.getFormatted();
                break;
            default: break;
        }
        return null;
    }

    private String processPurchase(Product product, Player player, int count,
            String targetPlantType, int totalGemCost) {
        switch (product.getType()) {
            case "pot":
                activatePots(count);
                return count + " Greenhouse slot(s) purchased and activated!";
            case "plant food":
                player.setFoodEffectsHave(player.getFoodEffectsHave() + count);
                return count + " Plant Food(s) purchased! Total: " + player.getFoodEffectsHave();
            case "random seed":
                int totalRandomPackets = count * product.getCountOfProducts();
                for (int index = 0; index < totalRandomPackets; index++) {
                    PlantType randomPlant = player.getOpenedPlants()
                            .get((int) (Math.random() * player.getOpenedPlants().size()));
                    player.getSeedPackets().add(randomPlant);
                }
                return totalRandomPackets + " Random Seed packets purchased!";
            case "chosen seed":
                int totalChosenPackets = count * product.getCountOfProducts();
                PlantType chosenPlant = getUnlockedPlantByName(player, targetPlantType);
                for (int index = 0; index < totalChosenPackets; index++) player.getSeedPackets().add(chosenPlant);
                return totalChosenPackets + " Seed packets for '" + targetPlantType + "' purchased!";
            case "exchange":
                int gainedCoins = count * product.getCountOfProducts();
                player.setCoin(player.getCoin() + gainedCoins);
                return ShopMenuMessages.EXCHANGE_SUCCESS.getFormatted(totalGemCost, gainedCoins);
            case "daily offer":
                isDailyBought = true;
                int dailyPackets = count * product.getCountOfProducts();
                PlantType dailyPlant = getUnlockedPlantByName(player, dailyPlantName);
                for (int index = 0; index < dailyPackets; index++) player.getSeedPackets().add(dailyPlant);
                return ShopMenuMessages.DAILY_BOUGHT.getFormatted(dailyPackets, dailyPlantName);
            default: return ShopMenuMessages.UNKNOWN_PRODUCT.getFormatted();
        }
    }

    public List<Product> getPrimitiveProducts() {
        return primitiveProducts;
    }

    // ------------------------------------------------------------ daily getters

    /** بدون خطر صدا زدنِ آپدیتِ روزانه (اگر بازیکن لاگین نباشد کاری نمی‌کند). */
    private void safeCheckDaily() {
        try {
            if (GeneralApp.getCurrentPlayer() != null) checkAndUpdateDaily();
        } catch (Exception ignored) {
            // no-op
        }
    }

    /** پیشنهادِ ویژه‌ی امروز (ممکن است null باشد). */
    public Product getDailyOffer() {
        safeCheckDaily();
        return dailyOffer;
    }

    /** آیا پیشنهادِ امروز قبلا خریده شده است؟ */
    public boolean isDailyOfferBought() {
        safeCheckDaily();
        return isDailyBought;
    }

    /** اسمِ گیاهِ پیشنهادِ امروز. */
    public String getDailyPlantName() {
        safeCheckDaily();
        return dailyPlantName == null ? "" : dailyPlantName;
    }

}
