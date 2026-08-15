package com.workshop.services;

import com.workshop.models.Player;
import com.workshop.models.gameModels.enums.PlantType;
import com.workshop.models.gameModels.enums.ZombieType;
import com.workshop.models.enums.messages.CollectionMenuMessages;

public class CollectionMenuService {
    public static final int MAX_PLANT_LEVEL = 4;

    public static String getPlantInfo(String plantName) {
        PlantType plant = PlantType.fromString(plantName);
        if (plant == null) return CollectionMenuMessages.PLANT_NOT_EXIST.getFormatted(plantName);
        return CollectionMenuMessages.PLANT_INFO.getFormatted(plant.getPlantName(), plant.getFirstHp(),
                plant.getSunCost(), plant.getRechargeSeconds());
    }

    public static String getZombieInfo(String zombieName) {
        ZombieType zombie = ZombieType.fromString(zombieName);
        if (zombie == null) return CollectionMenuMessages.ZOMBIE_NOT_EXIST.getFormatted(zombieName);
        return CollectionMenuMessages.ZOMBIE_INFO.getFormatted(zombie.getZombieName(), zombie.getFirstHp(),
                zombie.getEatDps(), zombie.getWaveCost());
    }

    public static String processUpgrade(Player player, String plantName) {
        PlantType type = PlantType.fromString(plantName);
        if (type == null) return CollectionMenuMessages.PLANT_NOT_EXIST.getFormatted(plantName);

        boolean owned = false;
        for (PlantType plantType : player.getOpenedPlants()) {
            if (plantType == type) { owned = true; break; }
        }
        if (!owned) return CollectionMenuMessages.DONT_OWN_PLANT.getFormatted();

        int currentLevel = player.getPlantLevel(type);
        if (currentLevel >= MAX_PLANT_LEVEL) {
            return CollectionMenuMessages.ALREADY_MAX_LEVEL.getFormatted(type.getPlantName(), MAX_PLANT_LEVEL);
        }

        int cost = type.getSunCost();
        int coinsNeeded;
        int seedsNeeded;
        if (type.isMint()) {
            // سکه از ۲۰ شروع، هر مرحله +۱۰ ← 20/30/40
            coinsNeeded = 20 + (currentLevel - 1) * 10;
            // بذر از ۱۵ شروع، هر مرحله +۱۰ ← 15/25/35
            seedsNeeded = 15 + (currentLevel - 1) * 10;
        } else {
            // سکه: 1→2: 20٪ / 2→3: 30٪ / 3→4: 40٪ از cost
            coinsNeeded = (int) Math.round(cost * (currentLevel == 1 ? 0.20 : currentLevel == 2 ? 0.30 : 0.40));
            // بذر: 1→2: 15٪ / 2→3: 20٪ / 3→4: 25٪ از cost
            seedsNeeded = (int) Math.round(cost * (currentLevel == 1 ? 0.15 : currentLevel == 2 ? 0.20 : 0.25));
        }
        int seedsHave = player.countSeedPackets(type);

        if (player.getCoin() < coinsNeeded || seedsHave < seedsNeeded) {
            return CollectionMenuMessages.INSUFFICIENT_UPGRADE_FUNDS.getFormatted(coinsNeeded, seedsNeeded,
                    type.getPlantName(), player.getCoin(), seedsHave);
        }

        player.setCoin(player.getCoin() - coinsNeeded);
        player.spendSeedPackets(type, seedsNeeded);
        player.setPlantLevel(type, currentLevel + 1);
        return CollectionMenuMessages.PLANT_UPGRADED.getFormatted(type.getPlantName(), currentLevel + 1, coinsNeeded,
                seedsNeeded);
    }

    public static boolean processPurchase(Player player, String plantName, int cost) {
        for (PlantType plantType : player.getOpenedPlants()) {
            if (plantType.getPlantName().equalsIgnoreCase(plantName)) {
                return false;
            }
        }

        PlantType newPlant = PlantType.fromString(plantName);
        if (newPlant == null) return false;

        if (player.getCoin() >= cost) {
            player.setCoin(player.getCoin() - cost);
            player.getOpenedPlants().add(newPlant);
            return true;
        }
        return false;
    }
}
