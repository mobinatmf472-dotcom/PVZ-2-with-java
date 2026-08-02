package com.workshop.controllers.menues;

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

    public String getPlantDetails(String plantName) {
        return CollectionMenuService.getPlantInfo(plantName);
    }

    public String getZombieDetails(String zombieName) {
        return CollectionMenuService.getZombieInfo(zombieName);
    }

    public String upgradePlant(String plantName) {
        String result = CollectionMenuService.processUpgrade(getPlayer(), plantName);
        if (!result.startsWith("Error:")) {
            new services.PlayerSessionService().persistCurrentPlayer();
        }
        return result;
    }

    public String unlockAllPlantsCheat() {
        if (getPlayer() == null) return CollectionMenuMessages.NO_PLAYER_LOGGED_IN.getFormatted();
        int newlyUnlocked = 0;
        for (PlantType plantType : PlantType.values()) {
            if (!getPlayer().getOpenedPlants().contains(plantType)) {
                getPlayer().getOpenedPlants().add(plantType);
                newlyUnlocked++;
            }
        }
        return CollectionMenuMessages.CHEAT_UNLOCK_ALL.getFormatted(newlyUnlocked,
                getPlayer().getOpenedPlants().size());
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
