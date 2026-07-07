package controllers.menues;

import models.GeneralApp;
import models.Player;
import models.gameModels.entities.plants.Plant;
import models.gameModels.entities.zombies.Zombie;
import services.CollectionMenuService;

import java.util.ArrayList;
import java.util.List;

public class CollectionMenuController extends Menu {
    private Player player;

    public CollectionMenuController(Player P) {
        this.player = P;
    }

    public List<String> getOwnedPlants() {
        List<String> owned = new ArrayList<>();
        for (Plant p : player.getOpenedPlants()) {
            owned.add(p.getPlantType());
        }
        return owned;
    }

    public List<String> getAllGamePlants() {
        return GeneralApp.getAllPlants();
    }

    public List<String> getSeenZombies() {
        List<String> seen = new ArrayList<>();
        for (Zombie z : player.getOpenedZombies()) {
            seen.add(z.getType());
        }
        return seen;
    }

    public List<String> getAllGameZombies() {
        return GeneralApp.getAllZombies();
    }

    public String getPlantDetails(String plantName) {
        return CollectionMenuService.getPlantInfo(plantName);
    }

    public String getZombieDetails(String zombieName) {
        return CollectionMenuService.getZombieInfo(zombieName);
    }

    public String upgradePlant(String plantName) {
        boolean success = CollectionMenuService.processUpgrade(player, plantName);
        return success ? "Plant upgraded successfully!" : "Error: Insufficient coins or seed packets!";
    }

    public String purchasePlant(String plantName) {
        boolean success = CollectionMenuService.processPurchase(player, plantName, 2000);
        return success ? "Plant purchased successfully!" : "Error: Not enough coins (Requires 2000) or already owned!";
    }

    @Override
    void exit() {

    }
}