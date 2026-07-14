package controllers.menues;

import models.GeneralApp;
import models.Pot;
import models.enums.MenuMode;
import models.enums.messages.GreenHouseMenuMessages;
import models.gameModels.enums.PlantType;

import java.util.ArrayList;
import java.util.List;

public class GreenHouseController extends Menu {

    public static List<Pot> pots = new ArrayList<>();

    // همه‌ی ۲۰ گلدان از ابتدا قفل هستند و فقط با خرید از فروشگاه باز می‌شوند
    static {
        for (int i = 0; i < 20; i++) {
            pots.add(new Pot());
        }
    }

    /** دوره رشد: Marigold دو ساعت، بقیه گیاهان هشت ساعت */
    private static final long MARIGOLD_PERIOD_SECONDS = 7200;
    private static final long NORMAL_PERIOD_SECONDS = 28800;

    private static int getIndex(int x, int y) {
        if (x < 1 || x > 5 || y < 1 || y > 4) return -1;
        return (y - 1) * 5 + (x - 1);
    }

    private static long growPeriodSeconds(Pot pot) {
        boolean isMarigold = pot.getPlantName() != null && pot.getPlantName().equalsIgnoreCase("Marigold");
        return isMarigold ? MARIGOLD_PERIOD_SECONDS : NORMAL_PERIOD_SECONDS;
    }

    public static String doThePlant(int x, int y) {
        int index = getIndex(x, y);
        if (index == -1) return GreenHouseMenuMessages.INVALID_COORDINATES.getFormatted();

        Pot pot = pots.get(index);
        if (!pot.isActive()) return GreenHouseMenuMessages.POT_LOCKED.getFormatted();
        if (pot.getPlantName() != null) return GreenHouseMenuMessages.POT_ALREADY_FULL.getFormatted();

        long currentTimeSeconds = System.currentTimeMillis() / 1000;
        int rand = (int) (Math.random() * 100);

        if (rand < 50) {
            pot.setPlantName("Marigold");
        } else {
            List<PlantType> openedPlants = GeneralApp.getCurrentPlayer().getOpenedPlants();
            if (openedPlants == null || openedPlants.isEmpty()) {
                return GreenHouseMenuMessages.NO_OPENED_PLANTS.getFormatted();
            }
            int randIndex = (int) (Math.random() * openedPlants.size());
            pot.setPlantName(openedPlants.get(randIndex).getPlantName());
        }

        pot.setLastTakeIn(currentTimeSeconds);
        return GreenHouseMenuMessages.PLANT_SUCCESS.getFormatted();
    }

    public static String showGreenhouse() {
        StringBuilder result = new StringBuilder(GreenHouseMenuMessages.GREENHOUSE_HEADER.getFormatted()).append("\n");
        long currentTimeSeconds = System.currentTimeMillis() / 1000;

        for (int y = 1; y <= 4; y++) {
            for (int x = 1; x <= 5; x++) {
                Pot pot = pots.get(getIndex(x, y));

                if (!pot.isActive()) {
                    result.append(GreenHouseMenuMessages.POT_STATUS_LOCKED.getFormatted(x, y));
                } else if (pot.getPlantName() == null) {
                    result.append(GreenHouseMenuMessages.POT_STATUS_EMPTY.getFormatted(x, y));
                } else {
                    long secondsLeft = growPeriodSeconds(pot) - (currentTimeSeconds - pot.getLastTakeIn());
                    if (secondsLeft <= 0) {
                        result.append(GreenHouseMenuMessages.POT_STATUS_READY.getFormatted(x, y, pot.getPlantName()));
                    } else {
                        long hours = secondsLeft / 3600;
                        long minutes = (secondsLeft % 3600) / 60;
                        long seconds = secondsLeft % 60;
                        result.append(GreenHouseMenuMessages.POT_STATUS_GROWING.getFormatted(
                                x, y, pot.getPlantName(), hours, minutes, seconds));
                    }
                }
                result.append("\n");
            }
        }
        return result.toString().trim();
    }

    public static String collect(int x, int y) {
        int index = getIndex(x, y);
        if (index == -1) return GreenHouseMenuMessages.INVALID_COORDINATES.getFormatted();

        Pot pot = pots.get(index);
        // اول وضعیت قفل بودن چک می‌شود، بعد خالی بودن
        if (!pot.isActive()) return GreenHouseMenuMessages.POT_LOCKED.getFormatted();
        if (pot.getPlantName() == null) return GreenHouseMenuMessages.POT_EMPTY.getFormatted();

        long elapsedSeconds = System.currentTimeMillis() / 1000 - pot.getLastTakeIn();
        if (elapsedSeconds < growPeriodSeconds(pot)) return GreenHouseMenuMessages.NOT_READY.getFormatted();

        if (pot.getPlantName().equalsIgnoreCase("Marigold")) {
            GeneralApp.getCurrentPlayer().setCoin(GeneralApp.getCurrentPlayer().getCoin() + 500);
            pot.setPlantName(null);
            return GreenHouseMenuMessages.MARIGOLD_COLLECTED.getFormatted();
        }

        String collectedName = pot.getPlantName();
        pot.setPlantName(null);
        return GreenHouseMenuMessages.PLANT_COLLECTED.getFormatted(collectedName);
    }

    public static String grow(int x, int y) {
        int index = getIndex(x, y);
        if (index == -1) return GreenHouseMenuMessages.INVALID_COORDINATES.getFormatted();

        Pot pot = pots.get(index);
        // اول وضعیت قفل بودن چک می‌شود، بعد خالی بودن
        if (!pot.isActive()) return GreenHouseMenuMessages.POT_LOCKED.getFormatted();
        if (pot.getPlantName() == null) return GreenHouseMenuMessages.POT_EMPTY.getFormatted();

        long currentTimeSeconds = System.currentTimeMillis() / 1000;
        long totalPeriodSeconds = growPeriodSeconds(pot);
        long secondsLeft = totalPeriodSeconds - (currentTimeSeconds - pot.getLastTakeIn());
        if (secondsLeft <= 0) return GreenHouseMenuMessages.ALREADY_GROWN.getFormatted();

        // هر ساعت باقی‌مانده یک جم هزینه دارد
        int hoursLeft = (int) Math.ceil(secondsLeft / 3600.0);
        if (GeneralApp.getCurrentPlayer().getGem() < hoursLeft) {
            return GreenHouseMenuMessages.NOT_ENOUGH_GEMS.getFormatted(hoursLeft);
        }

        GeneralApp.getCurrentPlayer().setGem(GeneralApp.getCurrentPlayer().getGem() - hoursLeft);
        pot.setLastTakeIn(currentTimeSeconds - totalPeriodSeconds);
        return GreenHouseMenuMessages.GROW_SUCCESS.getFormatted(hoursLeft);
    }

    @Override
    public String exit() {
        return exitTo(MenuMode.MAIN_MENU);
    }
}
