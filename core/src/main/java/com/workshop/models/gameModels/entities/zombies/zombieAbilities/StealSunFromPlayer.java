package com.workshop.models.gameModels.entities.zombies.zombieAbilities;

import com.workshop.models.GeneralApp;
import com.workshop.models.gameModels.CurrentGameData;
import com.workshop.models.gameModels.entities.plants.Plant;
import com.workshop.models.gameModels.entities.zombies.Zombie;

import java.util.ArrayList;

public class StealSunFromPlayer extends StealSun {

    public StealSunFromPlayer(Zombie stealer) {
        super(stealer);
    }

    private static final float STEAL_DURATION_SECONDS = 5.0f;

    private static final float STEAL_INTERVAL_SECONDS = 1.0f;

    private float secondsCounter = 0;

    private float sinceLastStealSeconds = 0;

    private boolean isStealing = false;

    private Plant findTarget() {
        CurrentGameData gameData = GeneralApp.getCurrentGameData();
        if (gameData == null || gameData.getPlants() == null || stealer == null) {
            return null;
        }

        int zombieRow = stealer.getRow();
        int zombieCol = stealer.getColumn();

        for (Plant plant : gameData.getPlants()) {
            if (Math.abs(plant.getRow() - zombieRow) <= 4 &&
                Math.abs(plant.getColumn() - zombieCol) <= 4) {
                return plant;
            }
        }

        return null;
    }

    @Override
    public void stealSun() {
        CurrentGameData gameData = GeneralApp.getCurrentGameData();
        if (gameData == null) return;

        int availableSun = gameData.getSunAmount();
        int amountToSteal = Math.min(25, availableSun);

        if (amountToSteal > 0) {
            gameData.decreaseSun(amountToSteal);
            increaseSunCount(amountToSteal);
            com.workshop.models.gameModels.CurrentGameData.postMessage("Turquoise zombie stole " +
                    amountToSteal + " sun from you! (total stolen: " + sunCount + ")");
        }
    }

    // لیزر دزدیدن خورشید را شلیک می‌کند
    public void shootLaser() {
        CurrentGameData gameData = GeneralApp.getCurrentGameData();
        if (gameData == null || gameData.getPlants() == null || stealer == null) return;

        double zombieX = stealer.getPosition().x;
        int zombieRow = stealer.getRow();

        ArrayList<Plant> plantsToDestroy = new ArrayList<>();

        for (Plant plant : gameData.getPlants()) {
            if (plant.getRow() == zombieRow &&
                plant.getPosition().x <= zombieX &&
                (stealer.getColumn() - plant.getColumn()) <= 4.0) {
                plantsToDestroy.add(plant);
            }
        }

        if (!plantsToDestroy.isEmpty()) {
            com.workshop.models.gameModels.CurrentGameData.postMessage(
                    "Turquoise zombie fired its laser! " + plantsToDestroy.size()
                    + " plant(s) in the 4 tiles ahead in row " + zombieRow + " destroyed!");
        }
        for (Plant plant : plantsToDestroy) {
            plant.dying();
        }
    }

    @Override
    public void returnSuns() {
        CurrentGameData gameData = GeneralApp.getCurrentGameData();
        if (gameData != null) {
            int sunsToReturn = this.sunCount / 2;
            gameData.increaseSun(sunsToReturn);
            if (sunsToReturn > 0) {
                com.workshop.models.gameModels.CurrentGameData
                        .postMessage("Turquoise zombie died and dropped half of the stolen sun: +" + sunsToReturn);
            }
            this.sunCount = 0;
        }
    }

    @Override
    // هر فریم روند دزدیدن خورشید از بازیکن را جلو می‌برد
    public void update(float delta) {
        if (!isStealing) {
            Plant target = findTarget();
            if (target != null) {
                isStealing = true;
                secondsCounter = 0;
                sinceLastStealSeconds = 0;
                com.workshop.models.gameModels.CurrentGameData
                        .postMessage("Turquoise zombie spotted a plant and starts stealing your sun (25/s for 5s)!");
            }
            return;
        }

        // فیکسِ باگ: تا وقتی isStealing=true است هر فریم انیمیشنِ کارِ خاص (کلیپِ ویژه‌ی Turquoise)
        // را برای مدتِ کوتاهی رزرو می‌کند تا در کلِ بازه‌ی ۵ ثانیه‌ایِ دزدی روشن بماند
        if (stealer != null) {
            stealer.triggerAbilityAnimation(0.3f);
        }

        secondsCounter += delta;
        sinceLastStealSeconds += delta;

        if (sinceLastStealSeconds >= STEAL_INTERVAL_SECONDS) {
            sinceLastStealSeconds -= STEAL_INTERVAL_SECONDS;
            stealSun();
        }

        if (secondsCounter >= STEAL_DURATION_SECONDS) {
            shootLaser();
            isStealing = false;
            secondsCounter = 0;
        }
    }
}
