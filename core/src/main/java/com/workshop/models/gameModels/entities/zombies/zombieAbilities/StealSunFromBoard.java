package com.workshop.models.gameModels.entities.zombies.zombieAbilities;

import com.workshop.models.GeneralApp;
import com.workshop.models.gameModels.CurrentGameData;
import com.workshop.models.gameModels.entities.Sun;
import com.workshop.models.gameModels.entities.zombies.Zombie;

import java.util.ArrayList;

public class StealSunFromBoard extends StealSun {

    private float lastDelta = 0f;
    private Sun targetSun = null;
    private float stealingProgressSeconds = 0;

    private static final float SECONDS_REQUIRED_TO_STEAL = 3.0f;

    public StealSunFromBoard(Zombie stealer) {
        super(stealer);
    }

    private Sun findAvailableSun() {
        CurrentGameData gameData = GeneralApp.getCurrentGameData();
        if (gameData == null || gameData.getSunsOnFloor() == null) {
            return null;
        }

        Sun nearest = null;
        double nearestDistance = Double.MAX_VALUE;
        for (Sun sun : new ArrayList<>(gameData.getSunsOnFloor())) {
            if (sun == null || !sun.isOnGround()) continue;
            double distance = distanceTo(sun);
            if (distance < nearestDistance) {
                nearestDistance = distance;
                nearest = sun;
            }
        }
        return nearest;
    }

    private double distanceTo(Sun sun) {
        if (stealer == null || stealer.getPosition() == null || sun.getPosition() == null) {
            return Double.MAX_VALUE;
        }
        double dx = stealer.getPosition().x - sun.getPosition().x;
        double dy = stealer.getPosition().y - sun.getPosition().y;
        return Math.sqrt(dx * dx + dy * dy);
    }

    @Override
    // خورشیدهای روی زمین را می‌دزدد
    public void stealSun() {
        CurrentGameData gameData = GeneralApp.getCurrentGameData();
        if (gameData == null) return;

        if (targetSun == null) {
            Sun availableSun = findAvailableSun();
            if (availableSun != null) {
                targetSun = availableSun;
                stealingProgressSeconds = 0;
            }
            return;
        }

        if (!gameData.getSunsOnFloor().contains(targetSun) || !targetSun.isOnGround()) {
            targetSun = null;
            stealingProgressSeconds = 0;
            return;
        }

        stealingProgressSeconds += lastDelta;
        if (stealingProgressSeconds >= SECONDS_REQUIRED_TO_STEAL) {
            int sunValue = targetSun.getValue();
            int col = targetSun.getTile() != null ? targetSun.getTile().getColumn() : -1;
            int row = targetSun.getTile() != null ? targetSun.getTile().getRow() : -1;

            gameData.unregisterEntity(targetSun);
            increaseSunCount(sunValue);

            com.workshop.models.gameModels.CurrentGameData
                    .postMessage("Ra zombie stole a sun (worth " + sunValue + ") from (" + col + ", " + row + ")");

            targetSun = null;
            stealingProgressSeconds = 0;
        }
    }

    @Override
    public void returnSuns() {
        CurrentGameData gameData = GeneralApp.getCurrentGameData();
        if (gameData != null && sunCount > 0) {
            gameData.increaseSun(sunCount);
            com.workshop.models.gameModels.CurrentGameData
                    .postMessage("Ra zombie died: " + sunCount + " stolen sun returned to the player");
            sunCount = 0;
        }
    }

    @Override
    public void update(float delta) {
        lastDelta = delta;
        stealSun();
    }
}
