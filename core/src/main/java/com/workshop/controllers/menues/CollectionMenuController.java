package com.workshop.controllers.menues;

import com.workshop.models.GeneralApp;
import com.workshop.models.Player;
import com.workshop.models.enums.MenuMode;
import com.workshop.models.gameModels.enums.PlantType;
import com.workshop.models.gameModels.enums.ZombieType;
import com.workshop.services.CollectionMenuService;

import java.util.ArrayList;
import java.util.List;

public class CollectionMenuController extends Menu {
    private Player getPlayer() {
        return GeneralApp.getCurrentPlayer();
    }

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

    public String upgradePlant(String plantName) {
        String result = CollectionMenuService.processUpgrade(getPlayer(), plantName);
        if (!result.startsWith("Error:")) {
            new com.workshop.services.PlayerSessionService().persistCurrentPlayer();
        }
        return result;
    }

    public String purchasePlant(String plantName) {
        boolean success = CollectionMenuService.processPurchase(getPlayer(), plantName, 2000);
        if (success) {
            new com.workshop.services.PlayerSessionService().persistCurrentPlayer();
        }
        return success ? "Plant purchased successfully!" : "Error: Not enough coins (Requires 2000) or already owned!";
    }

    @Override
    public String exit() {
        return exitTo(MenuMode.GAME_CHAPTER_MENU);
    }
}
