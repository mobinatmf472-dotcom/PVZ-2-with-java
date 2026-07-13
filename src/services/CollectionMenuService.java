package services;

import models.Player;
import models.gameModels.enums.PlantType;
import models.gameModels.enums.ZombieType;

public class CollectionMenuService {

    // 🌟 اطلاعات مستقیم از اینام PlantType خوانده می‌شود؛ بدون ساخت آبجکت Plant
    public static String getPlantInfo(String plantName) {
        PlantType plant = PlantType.fromString(plantName);
        if (plant == null) return "Error: Plant '" + plantName + "' does not exist.";
        return "Plant: " + plant.getPlantName()
                + " | HP: " + plant.getFirstHp()
                + " | Sun Cost: " + plant.getSunCost()
                + " | Recharge: " + plant.getRechargeSeconds() + "s";
    }

    public static String getZombieInfo(String zombieName) {
        ZombieType zombie = ZombieType.fromString(zombieName);
        if (zombie == null) return "Error: Zombie '" + zombieName + "' does not exist.";
        return "Zombie: " + zombie.getZombieName()
                + " | HP: " + zombie.getFirstHp()
                + " | Eat DPS: " + zombie.getEatDps()
                + " | Wave Cost: " + zombie.getWaveCost();
    }

    public static boolean processUpgrade(Player player, String plantName) {
        // هزینه فرضی آپگرید لول: ۱۰۰۰ سکه
        int upgradeCost = 1000;
        if (player.getCoin() >= upgradeCost) {
            player.setCoin(player.getCoin() - upgradeCost);
            System.out.println(plantName + " upgraded to next level!");
            return true;
        }
        return false;
    }

    public static boolean processPurchase(Player player, String plantName, int cost) {
        // ۱. بررسی اینکه بازیکن از قبل این گیاه را نداشته باشد
        // (باگ قبلی: PlantType با String مقایسه می‌شد و همیشه false بود)
        for (PlantType p : player.getOpenedPlants()) {
            if (p.getPlantName().equalsIgnoreCase(plantName)) {
                return false;
            }
        }

        // ۲. اعتبارسنجی نام گیاه قبل از کسر سکه
        PlantType newPlant = PlantType.fromString(plantName);
        if (newPlant == null) return false;

        // ۳. بررسی بودجه سکه بازیکن
        if (player.getCoin() >= cost) {
            player.setCoin(player.getCoin() - cost);
            player.getOpenedPlants().add(newPlant);
            return true;
        }
        return false;
    }
}
