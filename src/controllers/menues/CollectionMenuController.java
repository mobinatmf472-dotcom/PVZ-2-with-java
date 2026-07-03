package controllers.menues;

import models.GeneralApp;
import models.Player;
import models.RamApp;
import services.CollectionMenuService;

import java.util.List;

public class CollectionMenuController extends Menu{
    private Player player;

    public CollectionMenuController(Player P) {
        this.player = P;
    }

    public List<String> getOwnedPlants() { return player.getOpenedPlants(); }
    public List<String> getAllGamePlants() { return GeneralApp.getAllPlants(); }
    public List<String> getSeenZombies() { return player.getOpenedZombies(); }
    public List<String> getAllGameZombies() { return GeneralApp.getAllZombies(); }

    public String getPlantDetails(String plantName) {
        return collectionService.getPlantInfo(plantName);
    }

    public String getZombieDetails(String zombieName) {
        return collectionService.getZombieInfo(zombieName);
    }

    public String upgradePlant(String plantName) {
        // چک کردن سکه و seed packet کافی طبق داک
        boolean success = collectionService.processUpgrade(plantName);
        return success ? "Plant upgraded successfully!" : "Error: Insufficient coins or seed packets!";
    }

    public String purchasePlant(String plantName) {
        // چک کردن ۲۰۰۰ سکه برای خرید گیاه جدید طبق داک
        boolean success = collectionService.processPurchase(plantName, 2000);
        return success ? "Plant purchased successfully!" : "Error: Not enough coins (Requires 2000)!";
    }
}
