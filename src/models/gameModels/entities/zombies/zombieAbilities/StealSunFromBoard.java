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

    /** Doc: Ra steals suns that are ON THE GROUND; the nearest one is pulled toward it. */
    private Sun findAvailableSun() {
        CurrentGameData gameData = GeneralApp.getCurrentGameData();
        if (gameData == null || gameData.getSunsOnFloor() == null) {
            return null;
        }

        Sun nearest = null;
        double nearestDistance = Double.MAX_VALUE;
        for (Sun sun : new ArrayList<>(gameData.getSunsOnFloor())) {
            if (sun == null || !sun.isOnGround()) continue; // falling suns cannot be stolen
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

        // target disappeared (collected/expired) -> look for another one next tick
        if (!gameData.getSunsOnFloor().contains(targetSun) || !targetSun.isOnGround()) {
            targetSun = null;
            stealingProgressTicks = 0;
            return;
        }

        stealingProgressTicks++;
        if (stealingProgressTicks >= TICKS_REQUIRED_TO_STEAL) {
            int sunValue = targetSun.getValue();
            int col = targetSun.getTile() != null ? targetSun.getTile().getColumn() : -1;
            int row = targetSun.getTile() != null ? targetSun.getTile().getRow() : -1;

            gameData.unregisterEntity(targetSun);
            increaseSunCount(sunValue);

            // announce the steal so the player knows where the sun went
            models.gameModels.CurrentGameData.postMessage("Ra zombie stole a sun (worth " + sunValue + ") from (" + col + ", " + row + ")");

            targetSun = null;
            stealingProgressTicks = 0;
        }
    }

    @Override
    public void returnSuns() {
        CurrentGameData gameData = GeneralApp.getCurrentGameData();
        if (gameData != null && sunCount > 0) {
            gameData.increaseSun(sunCount);
            models.gameModels.CurrentGameData.postMessage("Ra zombie died: " + sunCount + " stolen sun returned to the player");
            sunCount = 0;
        }
    }

    @Override
    public void update() {
        stealSun();
    }
}
