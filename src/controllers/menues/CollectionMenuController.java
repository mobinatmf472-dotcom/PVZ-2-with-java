package controllers.menues;

import models.GeneralApp;
import models.Player;
import models.enums.MenuMode;
import models.gameModels.enums.PlantType;
import models.gameModels.enums.ZombieType;
import services.CollectionMenuService;

import java.util.ArrayList;
import java.util.List;
import models.enums.messages.CollectionMenuMessages;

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
        String result = CollectionMenuService.processUpgrade(getPlayer(), plantName);
        // Persist immediately so the upgrade is never lost if the app closes before logout
        if (!result.startsWith("Error:")) {
            new services.PlayerSessionService().persistCurrentPlayer();
        }
        return result;
    }

    // CHEAT: unlocks every plant in the game (debug helper)
    public String unlockAllPlantsCheat() {
        if (getPlayer() == null) return CollectionMenuMessages.NO_PLAYER_LOGGED_IN.getFormatted();
        int newlyUnlocked = 0;
        for (PlantType p : PlantType.values()) {
            if (!getPlayer().getOpenedPlants().contains(p)) {
                getPlayer().getOpenedPlants().add(p);
                newlyUnlocked++;
            }
        }
        return CollectionMenuMessages.CHEAT_UNLOCK_ALL.getFormatted(newlyUnlocked, getPlayer().getOpenedPlants().size());
    }

    public String purchasePlant(String plantName) {
        boolean success = CollectionMenuService.processPurchase(getPlayer(), plantName, 2000);
        if (success) {
            new services.PlayerSessionService().persistCurrentPlayer();
        }
        return success ? "Plant purchased successfully!" : "Error: Not enough coins (Requires 2000) or already owned!";
    }

    @Override
    public String exit() {
        return exitTo(MenuMode.MAIN_MENU);
    }
}
