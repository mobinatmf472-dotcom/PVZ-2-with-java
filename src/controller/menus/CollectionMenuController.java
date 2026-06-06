package controller.menus;

import service.menus.CollectionMenuService;

import java.util.List;

public class CollectionMenuController extends Menu{
    private CollectionMenuService collectionService;

    public CollectionMenuController(CollectionMenuService collectionService) {
        this.collectionService = collectionService;
    }

    public List<String> getOwnedPlants() { return collectionService.getUnlockedPlants(); }
    public List<String> getAllGamePlants() { return collectionService.getAllPlantsInGame(); }
    public List<String> getSeenZombies() { return collectionService.getObservedZombies(); }
    public List<String> getAllGameZombies() { return collectionService.getAllZombiesInGame(); }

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
