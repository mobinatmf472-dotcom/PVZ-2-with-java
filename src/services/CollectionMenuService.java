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

    // ================== ارتقای گیاه (طبق داک) ==================
    // سکه: لول 1→2 بیست درصد cost، لول 2→3 سی درصد cost
    // بذر: لول 1→2 پانزده درصد cost، لول 2→3 بیست درصد cost
    public static final int MAX_PLANT_LEVEL = 4;

    public static String processUpgrade(Player player, String plantName) {
        PlantType type = PlantType.fromString(plantName);
        if (type == null) return "Error: Plant '" + plantName + "' does not exist.";

        boolean owned = false;
        for (PlantType p : player.getOpenedPlants()) {
            if (p == type) { owned = true; break; }
        }
        if (!owned) return "Error: You don't own this plant.";

        int currentLevel = player.getPlantLevel(type);
        if (currentLevel >= MAX_PLANT_LEVEL) {
            return "Error: " + type.getPlantName() + " is already at max level (" + MAX_PLANT_LEVEL + ").";
        }

        int cost = type.getSunCost();
        int coinsNeeded;
        int seedsNeeded;
        if (type.isMint()) {
            // مینت‌ها (cost صفر): سکه از ۲۰ شروع، هر مرحله +۱۰ ← 20/30/40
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
            return "Error: Insufficient coins or seed packets! (need " + coinsNeeded + " coins & "
                    + seedsNeeded + " seed packets of " + type.getPlantName()
                    + "; you have " + player.getCoin() + " coins & " + seedsHave + " seed packets)";
        }

        player.setCoin(player.getCoin() - coinsNeeded);
        player.spendSeedPackets(type, seedsNeeded);
        player.setPlantLevel(type, currentLevel + 1);
        return type.getPlantName() + " upgraded to level " + (currentLevel + 1)
                + "! (-" + coinsNeeded + " coins, -" + seedsNeeded + " seed packets)";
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
