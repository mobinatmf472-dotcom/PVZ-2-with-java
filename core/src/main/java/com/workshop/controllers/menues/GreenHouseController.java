package com.workshop.controllers.menues;

import com.workshop.models.GeneralApp;
import com.workshop.models.Pot;
import com.workshop.models.enums.MenuMode;
import com.workshop.models.enums.messages.GreenHouseMenuMessages;
import com.workshop.models.gameModels.enums.PlantType;

import java.util.ArrayList;
import java.util.List;

public class GreenHouseController extends Menu {

    public static List<Pot> pots = new ArrayList<>();
    public GreenHouseController() {
        for (int index = 0; index < 20; index++) {
            pots.add(new Pot());
            if (GeneralApp.getInstance() != null && index < GeneralApp.getInstance().getCurrentPlayer().getPots())
                pots.getLast().setActive(true);
        }
    }

    private static final long MARIGOLD_PERIOD_SECONDS = 7200;
    private static final long NORMAL_PERIOD_SECONDS = 28800;

    private static int getIndex(int xPosition, int yPosition) {
        if (xPosition < 1 || xPosition > 5 || yPosition < 1 || yPosition > 4) return -1;
        return (yPosition - 1) * 5 + (xPosition - 1);
    }

    private static long growPeriodSeconds(Pot pot) {
        boolean isMarigold = pot.getPlantName() != null && pot.getPlantName().equalsIgnoreCase("Marigold");
        return isMarigold ? MARIGOLD_PERIOD_SECONDS : NORMAL_PERIOD_SECONDS;
    }

    public static String doThePlant(int xPosition, int yPosition) {
        int index = getIndex(xPosition, yPosition);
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

        for (int yPosition = 1; yPosition <= 4; yPosition++) {
            for (int xPosition = 1; xPosition <= 5; xPosition++) {
                Pot pot = pots.get(getIndex(xPosition, yPosition));

                if (!pot.isActive()) {
                    result.append(GreenHouseMenuMessages.POT_STATUS_LOCKED.getFormatted(xPosition, yPosition));
                } else if (pot.getPlantName() == null) {
                    result.append(GreenHouseMenuMessages.POT_STATUS_EMPTY.getFormatted(xPosition, yPosition));
                } else {
                    long secondsLeft = growPeriodSeconds(pot) - (currentTimeSeconds - pot.getLastTakeIn());
                    if (secondsLeft <= 0) {
                        result.append(GreenHouseMenuMessages.POT_STATUS_READY.getFormatted(xPosition, yPosition, pot
                            .getPlantName()));
                    } else {
                        long hours = secondsLeft / 3600;
                        long minutes = (secondsLeft % 3600) / 60;
                        long seconds = secondsLeft % 60;
                        result.append(GreenHouseMenuMessages.POT_STATUS_GROWING.getFormatted(
                                xPosition, yPosition, pot.getPlantName(), hours, minutes, seconds));
                    }
                }
                result.append("\n");
            }
        }
        return result.toString().trim();
    }

    public static String collect(int xPosition, int yPosition) {
        int index = getIndex(xPosition, yPosition);
        if (index == -1) return GreenHouseMenuMessages.INVALID_COORDINATES.getFormatted();

        Pot pot = pots.get(index);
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

    public static String grow(int xPosition, int yPosition) {
        int index = getIndex(xPosition, yPosition);
        if (index == -1) return GreenHouseMenuMessages.INVALID_COORDINATES.getFormatted();

        Pot pot = pots.get(index);
        if (!pot.isActive()) return GreenHouseMenuMessages.POT_LOCKED.getFormatted();
        if (pot.getPlantName() == null) return GreenHouseMenuMessages.POT_EMPTY.getFormatted();

        long currentTimeSeconds = System.currentTimeMillis() / 1000;
        long totalPeriodSeconds = growPeriodSeconds(pot);
        long secondsLeft = totalPeriodSeconds - (currentTimeSeconds - pot.getLastTakeIn());
        if (secondsLeft <= 0) return GreenHouseMenuMessages.ALREADY_GROWN.getFormatted();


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
        return exitTo(MenuMode.GAME_CHAPTER_MENU);
    }

}
