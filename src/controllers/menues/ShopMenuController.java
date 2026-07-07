package controllers.menues;

import models.GeneralApp;
import models.Player;
import models.Product;
import models.Pot;
import models.enums.MenuMode;
import models.gameModels.entities.plants.Plant;

import java.util.ArrayList;
import java.util.List;

public class ShopMenuController extends Menu {
    private boolean temporaryIsUsed = false;
    private List<Product> temporaryProducts = new ArrayList<>();
    private List<Product> primitiveProducts = new ArrayList<>();

    @Override
    void exit() {
        GeneralApp.getCurrentPlayer().getRamApp().setCurrentMenu(MenuMode.GREEN_HOUSE_MENU);
    }

    public void processTheProducts(Plant chosenPlantType) {
        primitiveProducts.clear();
        temporaryProducts.clear();
        int id = 1;

        // 1. Make Pot Product (یافتن اولین گلدان غیرفعال و قرار دادن در فروشگاه)
        // فرض بر این است که GreenHouseController.pots پابلیک است
        for (int i = 0; i < GreenHouseController.pots.size(); i++) {
            Pot currentPot = GreenHouseController.pots.get(i);
            if (!currentPot.isActive()) {
                // قیمت فرضی گلدان: 1000 سکه و 0 جم
                primitiveProducts.add(new Product("pot", id++, currentPot, 1, 1000, 0));
                break; // فقط یک گلدان در هر بار نمایش داده شود
            }
        }

        // 2. Food Effect (قیمت فرضی: 0 سکه، 10 جم)
        primitiveProducts.add(new Product("food effect", id++, null, 1, 0, 10));

        Player player = GeneralApp.getCurrentPlayer();

        // 3. Random Seed & Special Seed
        if (!player.getOpenedPlants().isEmpty()) {
            int rand = (int) (Math.random() * player.getOpenedPlants().size());
            Plant randomPlant = player.getOpenedPlants().get(rand);

            // قیمت فرضی بذر تصادفی: 500 سکه
            primitiveProducts.add(new Product("random seed", id++, randomPlant, 1, 500, 0));

            // Temporary Seed
            Plant specialPlant = player.getOpenedPlants().get(Math.max(0, rand - 1));
            // قیمت فرضی بذر ویژه: 5 جم
            temporaryProducts.add(new Product("special seed", id++, specialPlant, 1, 0, 5));
        }

        // 4. Chosen Seed
        if (chosenPlantType != null) {
            // قیمت فرضی بذر انتخابی: 800 سکه
            primitiveProducts.add(new Product("chosen seed", id++, chosenPlantType, 1, 800, 0));
        }

        // 5. Exchange (مثال: خرید 1000 سکه با 20 جم)
        primitiveProducts.add(new Product("exchange", id++, null, 1000, 0, 20));
    }

    public void showShopList() {
        for (Product p : primitiveProducts) {
            System.out.println(p.show());
        }
    }

    public void showDailyShop() {
        for (Product p : temporaryProducts) {
            System.out.println(p.show());
        }
    }

    public String buyProduct(int id, int count, String plantType) {
        Product product = giveProductById(id);
        Player player = GeneralApp.getCurrentPlayer();

        if (product == null) return "Error: Wrong ID.";

        int coinCost = count * product.getCoinCost();
        int gemCost = count * product.getGemCost();

        if (player.getGem() < gemCost || player.getCoin() < coinCost) {
            return "Error: You do not have enough money.";
        }

        // اگر نوع گیاه از ورودی مشخص شده بود (برای Chosen Seed) صحت آن را چک می‌کنیم
        Plant targetPlant = null;
        if (plantType != null && !plantType.isEmpty()) {
            for (Plant x : player.getOpenedPlants()) {
                if (x.getPlantType().equals(plantType)) {
                    targetPlant = x;
                    break;
                }
            }
            if (targetPlant == null) return "Error: Wrong plant type or you don't own it.";
        }

        // کسر هزینه
        player.setGem(player.getGem() - gemCost);
        player.setCoin(player.getCoin() - coinCost);

        // اعمال خرید
        switch (product.getType()) {
            case "pot":
                Pot pot = (Pot) product.getObject();
                pot.setActive(true); // اکتیو کردن گلدان خریداری شده
                return "Pot purchased and activated successfully!";

            case "food effect":
                player.setFoodEffectsHave(player.getFoodEffectsHave() + count);
                return count + " Food Effect(s) purchased!";

            case "random seed":
            case "special seed":
                Plant p = (Plant) product.getObject();
                for (int i = 0; i < count; i++) {
                    player.getSeedPackets().add(p);
                }
                return count + " Seed packets of " + p.getPlantType() + " purchased!";

            case "chosen seed":
                // اگر از طریق منو گیاهی انتخاب شده بود آن را می‌دهیم، در غیر این صورت گیاه پیش‌فرض محصول
                Plant chosen = (targetPlant != null) ? targetPlant : (Plant) product.getObject();
                for (int i = 0; i < count; i++) {
                    player.getSeedPackets().add(chosen);
                }
                return count + " Chosen seed packets purchased!";

            case "exchange":
                // اضافه کردن سکه به پلیر (تعداد محصول = مقدار سکه)
                int gainedCoins = count * product.getCountOfProducts();
                player.setCoin(player.getCoin() + gainedCoins);
                return "Exchange successful! Gained " + gainedCoins + " coins.";

            default:
                return "Unknown product.";
        }
    }

    private Product giveProductById(int id) {
        // جستجو در لیست دائمی
        for (Product p : primitiveProducts) {
            if (p.getId() == id) return p;
        }
        // جستجو در لیست موقت
        for (Product p : temporaryProducts) {
            if (p.getId() == id) return p;
        }
        return null; // پیدا نشد
    }
}