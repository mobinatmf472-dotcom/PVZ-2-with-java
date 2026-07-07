package services;

import models.GeneralApp;
import models.Player;
import models.gameModels.entities.plants.Plant;

public class CollectionMenuService {

    public static String getPlantInfo(String plantName) {
        // بازگرداندن اطلاعات پایه از جدول داک (مثال)
        return "Plant: " + plantName + " | Role: Defense/Offense | Cost: Varies";
    }

    public static String getZombieInfo(String zombieName) {
        return "Zombie: " + zombieName + " | HP: Medium | Speed: Normal";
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
        for (Plant p : player.getOpenedPlants()) {
            if (p.getPlantType().equals(plantName)) {
                return false;
            }
        }

        // ۲. بررسی بودجه سکه بازیکن
        if (player.getCoin() >= cost) {
            player.setCoin(player.getCoin() - cost);

            // ساخت شیء نمونه گیاه و اضافه کردن به لیست باز شده‌ها
            Plant newPlant = new Plant();
            // newPlant.setPlantType(plantName); // در صورت وجود ستر
            player.getOpenedPlants().add(newPlant);
            return true;
        }
        return false;
    }
}