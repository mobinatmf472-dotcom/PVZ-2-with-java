package service.menus;

import java.util.List;

public class CollectionMenuService {
    public List<String> getUnlockedPlants() { return null; }
    public List<String> getAllPlantsInGame() { return null; }
    public List<String> getObservedZombies() { return null; } // فقط زامبی‌هایی که در بازی دیده شده‌اند
    public List<String> getAllZombiesInGame() { return null; }

    public String getPlantInfo(String plantName) { return "Plant Specs..."; }
    public String getZombieInfo(String zombieName) { return "Zombie Specs..."; }

    public boolean processUpgrade(String plantName) { return true; }
    public boolean processPurchase(String plantName, int cost) { return true; }
}
