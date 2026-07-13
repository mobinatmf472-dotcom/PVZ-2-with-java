package models.gameModels.entities.zombies.zombieAbilities;

import models.GeneralApp;
import models.gameModels.CurrentGameData;
import models.gameModels.entities.Sun;
import models.gameModels.entities.zombies.Zombie;

import java.util.ArrayList;

public class StealSunFromBoard extends StealSun {

    private Sun targetSun = null;
    private int stealingProgressTicks = 0;

    private static final int TICKS_REQUIRED_TO_STEAL = 30;

    public StealSunFromBoard(Zombie stealer) {
        super(stealer);
    }

    private Sun findAvailableSun() {
        CurrentGameData gameData = GeneralApp.getCurrentGameData();
        if (gameData == null || gameData.getSunsOnFloor() == null) {
            return null;
        }

        ArrayList<Sun> suns = gameData.getSunsOnFloor();
        if (!suns.isEmpty()) {
            return suns.getFirst();
        }
        return null;
    }

    @Override
    public void stealSun() {
        CurrentGameData gameData = GeneralApp.getCurrentGameData();
        if (gameData == null) return;

        if (targetSun == null) {
            Sun availableSun = findAvailableSun();
            if (availableSun != null) {
                targetSun = availableSun;
                stealingProgressTicks = 0;
            }
            return;
        }

        if (!gameData.getSunsOnFloor().contains(targetSun)) {
            targetSun = null;
            stealingProgressTicks = 0;
            return;
        }

        stealingProgressTicks++;
        if (stealingProgressTicks >= TICKS_REQUIRED_TO_STEAL) {
            int sunValue = targetSun.getValue();

            // 🌟 حذف خورشید از بازی فقط از طریق سیستم مرکزی چرخه حیات
            gameData.unregisterEntity(targetSun);

            increaseSunCount(sunValue);

            targetSun = null;
            stealingProgressTicks = 0;
        }
    }

    @Override
    public void returnSuns() {
        CurrentGameData gameData = GeneralApp.getCurrentGameData();
        if (gameData != null) {
            gameData.increaseSun(sunCount);
            sunCount = 0;
        }
    }

    @Override
    public void update() {
        stealSun();
    }
}
