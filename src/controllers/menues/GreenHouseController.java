package controllers.menues;

import models.GeneralApp;
import models.enums.MenuMode;
import models.Pot;
import models.gameModels.enums.PlantType;
import java.util.ArrayList;
import java.util.List;

public class GreenHouseController extends Menu {
    @Override
    public void exit() {
        GeneralApp.getCurrentPlayer().getRamApp().setCurrMenu(MenuMode.MAIN_MENU);
    }


    public static List<Pot> pots = new ArrayList<>();

    // مقداردهی اولیه ۲۵ گلدان (گرید ۴ در ۵)
    static {
        for (int i = 0; i < 20; i++) {
            Pot pot = new Pot();
            // ردیف ۱ (ایندکس‌های 0 تا 4) آزاد هستند، بقیه قفلند
            if (i < 5) {
                pot.setActive(true);
            }
            pots.add(pot);
        }
    }

    // متد کمکی برای تبدیل x و y به ایندکس واقعی لیست
    private static int getIndex(int x, int y) {
        if (x < 1 || x > 5 || y < 1 || y > 4) return -1;
        return (y - 1) * 5 + (x - 1);
    }

    public static String doThePlant(int x, int y) {
        int index = getIndex(x, y);
        if (index == -1) return "Error: Invalid coordinates. X must be 1-5, Y must be 1-4.";

        Pot pot = pots.get(index);

        if (!pot.isActive()) return "Error: This pot is locked.";
        if (pot.getPlantName() != null) return "Error: This pot is already full.";

        long currentTimeSeconds = System.currentTimeMillis() / 1000;
        int rand = (int) (Math.random() * 100);

        // شانس ۵۰ درصد برای Marigold و ۵۰ درصد برای یک گیاه رندوم از کالکشن
        if (rand < 50) {
            pot.setPlantName("Marigold");
        } else {
            List<PlantType> openedPlants = GeneralApp.getCurrentPlayer().getOpenedPlants();
            if (openedPlants == null || openedPlants.isEmpty()) {
                return "Error: No opened plants available to plant.";
            }
            int randIndex = (int) (Math.random() * openedPlants.size());
            pot.setPlantName(openedPlants.get(randIndex).getPlantName());
        }

        pot.setLastTakeIn(currentTimeSeconds);
        return "Planting was successful!";
    }

    public static String showGreenhouse() {
        StringBuilder result = new StringBuilder();
        long currentTimeSeconds = System.currentTimeMillis() / 1000;

        for (int y = 1; y <= 4; y++) {
            for (int x = 1; x <= 5; x++) {
                int index = getIndex(x, y);
                Pot pot = pots.get(index);
                result.append("Pot (").append(x).append(",").append(y).append("): ");

                if (!pot.isActive()) {
                    result.append("Locked");
                } else if (pot.getPlantName() == null) {
                    result.append("Empty");
                } else {
                    long elapsedSeconds = currentTimeSeconds - pot.getLastTakeIn();
                    boolean isMarigold = pot.getPlantName().equalsIgnoreCase("Marigold");
                    long totalPeriod = isMarigold ? 7200 : 28800;
                    long left = totalPeriod - elapsedSeconds;

                    result.append(pot.getPlantName()).append(" -> ");
                    if (left <= 0) {
                        result.append("[Ready]");
                    } else {
                        // فرمت کردن زمان باقی‌مانده
                        long h = left / 3600;
                        long m = (left % 3600) / 60;
                        long s = left % 60;
                        result.append(String.format("%02d:%02d:%02d left", h, m, s));
                    }
                }
                result.append("\n");
            }
        }
        return result.toString().trim();
    }

    public static String collect(int x, int y) {
        int index = getIndex(x, y);
        if (index == -1) return "Error: Invalid coordinates.";

        Pot pot = pots.get(index);
        if (pot.getPlantName() == null) return "Error: It's empty.";

        long currentTimeSeconds = System.currentTimeMillis() / 1000;
        long elapsedSeconds = currentTimeSeconds - pot.getLastTakeIn();
        boolean isMarigold = pot.getPlantName().equalsIgnoreCase("Marigold");

        long totalPeriod = isMarigold ? 7200 : 28800;

        if (elapsedSeconds < totalPeriod) return "Error: Plant is not ready yet!";

        if (isMarigold) {
            GeneralApp.getCurrentPlayer().setCoin(GeneralApp.getCurrentPlayer().getCoin() + 500);
            pot.setPlantName(null);
            return "Marigold collected! +500 Coins.";
        } else {
            // بوست گیاهان حالا با اینام PlantType در ChoosePlantController/CurrentGameData مدیریت می‌شود
            String collectedName = pot.getPlantName();
            pot.setPlantName(null);
            return collectedName + " collected! Boost activated.";
        }
    }

    public static String grow(int x, int y) {
        int index = getIndex(x, y);
        if (index == -1) return "Error: Invalid coordinates.";

        Pot pot = pots.get(index);
        if (pot.getPlantName() == null) return "Error: It's empty.";

        long currentTimeSeconds = System.currentTimeMillis() / 1000;
        long elapsedSeconds = currentTimeSeconds - pot.getLastTakeIn();
        boolean isMarigold = pot.getPlantName().equalsIgnoreCase("Marigold");

        long totalPeriodSeconds = isMarigold ? 7200 : 28800;
        long secondsLeft = totalPeriodSeconds - elapsedSeconds;

        if (secondsLeft <= 0) return "Error: Plant is already fully grown and ready to collect!";

        int hoursLeft = (int) Math.ceil(secondsLeft / 3600.0);

        if (GeneralApp.getCurrentPlayer().getGem() < hoursLeft) {
            return "Error: You don't have enough gems (Requires " + hoursLeft + ").";
        }

        GeneralApp.getCurrentPlayer().setGem(GeneralApp.getCurrentPlayer().getGem() - hoursLeft);

        // زمان کاشت را به عقب می‌بریم تا گیاه فوراً آماده برداشت شود
        pot.setLastTakeIn(currentTimeSeconds - totalPeriodSeconds);
        return "Growing boosted! Spent " + hoursLeft + " gems. The plant is now ready to collect.";
    }


}


