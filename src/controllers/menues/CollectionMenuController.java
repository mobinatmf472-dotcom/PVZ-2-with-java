package controllers.menues;

import models.GeneralApp;
import models.Player;
import models.enums.MenuMode;
import models.gameModels.enums.PlantType;
import models.gameModels.enums.ZombieType;
import services.CollectionMenuService;

import java.util.ArrayList;
import java.util.List;

public class CollectionMenuController extends Menu {

    // فیلد player را حذف کردیم تا مقدار null کش (Cache) نشود.
    public CollectionMenuController() {
    }

    // 🌟 یک متد کمکی ساختیم تا هر زمان به پلیر نیاز داشتیم، نسخه جدید و آپدیت شده را بدهد
    private Player getPlayer() {
        return GeneralApp.getCurrentPlayer();
    }

    // 🌟 لیست‌ها حالا مستقیما از نوع اینام هستند؛ دیگر تبدیل Plant/Zombie لازم نیست
    public List<PlantType> getOwnedPlants() {
        if (getPlayer().getOpenedPlants() == null) return new ArrayList<>();
        return new ArrayList<>(getPlayer().getOpenedPlants());
    }

    public List<PlantType> getAllGamePlants() {
        if (GeneralApp.getInstance().getAllPlants() == null) return new ArrayList<>();
        return new ArrayList<>(GeneralApp.getInstance().getAllPlants());
    }

    public List<ZombieType> getSeenZombies() {
        if (getPlayer().getOpenedZombies() == null) return new ArrayList<>();
        return new ArrayList<>(getPlayer().getOpenedZombies());
    }

    public List<ZombieType> getAllGameZombies() {
        if (GeneralApp.getInstance().getAllZombies() == null) return new ArrayList<>();
        return new ArrayList<>(GeneralApp.getInstance().getAllZombies());
    }

    public String getPlantDetails(String plantName) {
        return CollectionMenuService.getPlantInfo(plantName);
    }

    public String getZombieDetails(String zombieName) {
        return CollectionMenuService.getZombieInfo(zombieName);
    }

    public String upgradePlant(String plantName) {
        boolean success = CollectionMenuService.processUpgrade(getPlayer(), plantName);
        return success ? "Plant upgraded successfully!" : "Error: Insufficient coins or seed packets!";
    }

    public String purchasePlant(String plantName) {
        boolean success = CollectionMenuService.processPurchase(getPlayer(), plantName, 2000);
        return success ? "Plant purchased successfully!" : "Error: Not enough coins (Requires 2000) or already owned!";
    }

    @Override
    public void exit() {
        getPlayer().getRamApp().setCurrMenu(MenuMode.MAIN_MENU);
    }
}
