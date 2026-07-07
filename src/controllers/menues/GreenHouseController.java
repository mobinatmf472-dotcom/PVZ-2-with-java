package controllers.menues;

import models.GeneralApp;
import models.Pot;
import models.gameModels.entities.plants.Plant;

import java.util.ArrayList;
import java.util.List;

public class GreenHouseController {
    // مقداردهی اولیه لیست گلدان‌ها (فرض بر این است که یک گرید ۵x۵ داریم یعنی ۲۵ گلدان)
    private static List<Pot> pots = new ArrayList<>();

    static {
        for (int i = 0; i < 20; i++) {
            pots.add(new Pot());
        }
    }

    public static String doThePlant(int x, int y) {
        int index = y * 5 + x;
        if (pots.get(index).getPlant() != null) {
            return "Error: This pot is already full.";
        }

        // استفاده از ثانیه مطلق (Epoch) برای جلوگیری از باگ تغییر روز
        long currentTimeSeconds = System.currentTimeMillis() / 1000;
        Plant plant = new Plant();

        int rand = (int) (Math.random() * 100);
        if (rand % 2 == 0) {
            plant.setPlantType("marigold");
        } else {
            List<Plant> openedPlants = GeneralApp.getCurrentPlayer().getOpenedPlants();
            if (openedPlants.isEmpty()) return "Error: No opened plants available.";

            int randIndex = (int) (Math.random() * openedPlants.size());
            // باید نام گیاه را از گیاهان باز شده بازیکن بگیریم
            plant.setPlantType(openedPlants.get(randIndex).getPlantType());
        }

        pots.get(index).setPlant(plant);
        pots.get(index).setLastTakeIn(currentTimeSeconds);

        return "Planting was successful!";
    }

    public static String showGreenhouse() {
        StringBuilder result = new StringBuilder();
        for (int i = 0; i < pots.size(); i++) {
            result.append("Pot ").append(i).append(": ").append(pots.get(i).show()).append("\n");
        }
        return result.toString();
    }

    public static String collect(int x, int y) {
        int index = y * 5 + x;
        Pot pot = pots.get(index);

        if (pot.getPlant() == null) return "Error: It's empty.";

        long currentTimeSeconds = System.currentTimeMillis() / 1000;
        long elapsedSeconds = currentTimeSeconds - pot.getLastTakeIn();
        Plant plant = pot.getPlant();

        if (plant.getPlantType().equals("marigold")) {
            // ۲ ساعت = ۷۲۰۰ ثانیه
            if (elapsedSeconds >= 7200) {
                pot.setPlant(null);
                GeneralApp.getCurrentPlayer().setCoin(GeneralApp.getCurrentPlayer().getCoin() + 500);
                return "Marigold collected! +500 Coins.";
            } else {
                return "Not ready yet!";
            }
        } else {
            // ۸ ساعت = ۲۸۸۰۰ ثانیه
            if (elapsedSeconds >= 28800) {
                // اعمال Boost به گیاه موجود در کالکشن بازیکن
                for (Plant p : GeneralApp.getCurrentPlayer().getOpenedPlants()) {
                    if (p.getPlantType().equals(plant.getPlantType())) {
                        p.setBoosted(true); // این متد باید در کلاس Plant اضافه شود
                        break;
                    }
                }
                pot.setPlant(null);
                return plant.getPlantType() + " collected! Boost activated.";
            } else {
                return "Not ready yet!";
            }
        }
    }

    public static String grow(int x, int y) {
        int index = y * 5 + x;
        Pot pot = pots.get(index);

        if (pot.getPlant() == null) return "Error: It's empty.";

        long currentTimeSeconds = System.currentTimeMillis() / 1000;
        long elapsedSeconds = currentTimeSeconds - pot.getLastTakeIn();

        boolean isMarigold = pot.getPlant().getPlantType().equals("marigold");
        long totalPeriodSeconds = isMarigold ? 7200 : 28800; // ۲ ساعت یا ۸ ساعت

        long secondsLeft = totalPeriodSeconds - elapsedSeconds;

        if (secondsLeft <= 0) return "Plant is already fully grown!";

        // محاسبه تعداد ساعت باقی‌مانده (هر ساعت یا بخشی از آن = ۱ جم)
        int hoursLeft = (int) Math.ceil(secondsLeft / 3600.0);

        if (GeneralApp.getCurrentPlayer().getGem() < hoursLeft) {
            return "Error: You don't have enough gems (Requires " + hoursLeft + ").";
        }

        // کم کردن جم و صفر کردن زمان باقی‌مانده (انگار که همین الان دوره تمام شده)
        GeneralApp.getCurrentPlayer().setGem(GeneralApp.getCurrentPlayer().getGem() - hoursLeft);
        pot.setLastTakeIn(currentTimeSeconds - totalPeriodSeconds); // زمان کاشت را به عقب می‌بریم تا آماده برداشت شود

        return "Growing boosted! The plant is now ready to collect.";
    }
}