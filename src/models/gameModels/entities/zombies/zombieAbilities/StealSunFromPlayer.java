package models.gameModels.entities.zombies.zombieAbilities;

import models.GeneralApp;
import models.gameModels.CurrentGameData;
import models.gameModels.entities.plants.Plant;
import models.gameModels.entities.zombies.Zombie;

import java.util.ArrayList;

public class StealSunFromPlayer extends StealSun {

    /** کانستراکتور: زامبیِ دزد موقع ساخت پاس داده می‌شود */
    public StealSunFromPlayer(Zombie stealer) {
        super(stealer);
    }

    // مدت زمان کل ability
    private static final int STEAL_DURATION_TICKS = 50;

    // هر چند تیک یک بار sun دزدیده شود
    private static final int STEAL_INTERVAL_TICKS = 10;

    // شمارنده مدت اجرای ability
    private int tickCounter = 0;

    // آیا ability الان فعال است یا نه
    private boolean isStealing = false;

    private Plant findTarget() {
        CurrentGameData gameData = GeneralApp.getCurrentGameData();
        if (gameData == null || gameData.getPlants() == null || stealer == null) {
            return null;
        }

        int zombieRow = stealer.getRow();
        int zombieCol = stealer.getColumn();

        // doc: it triggers when it sees ANY plant within a 4-tile radius (not only its own row)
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
            models.gameModels.CurrentGameData.postMessage("Turquoise zombie stole " + amountToSteal + " sun from you! (total stolen: " + sunCount + ")");
        }
    }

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
            models.gameModels.CurrentGameData.postMessage("Turquoise zombie fired its laser! " + plantsToDestroy.size()
                    + " plant(s) in the 4 tiles ahead in row " + zombieRow + " destroyed!");
        }
        for (Plant plant : plantsToDestroy) {
            plant.dying(); // 🌟 حذف از همه لیست‌ها و تایل به صورت خودکار انجام می‌شود
        }
    }

    @Override
    public void returnSuns() {
        CurrentGameData gameData = GeneralApp.getCurrentGameData();
        if (gameData != null) {
            int sunsToReturn = this.sunCount / 2;
            gameData.increaseSun(sunsToReturn);
            if (sunsToReturn > 0) {
                models.gameModels.CurrentGameData.postMessage("Turquoise zombie died and dropped half of the stolen sun: +" + sunsToReturn);
            }
            this.sunCount = 0;
        }
    }

    @Override
    public void update() {
        // اگر ability فعال نیست، سعی کن target پیدا کنی
        if (!isStealing) {
            Plant target = findTarget();
            if (target != null) {
                isStealing = true;
                tickCounter = 0;
                models.gameModels.CurrentGameData.postMessage("Turquoise zombie spotted a plant and starts stealing your sun (25/s for 5s)!");
            }
            return;
        }

        // ability فعال است، پس یک تیک جلو می‌رویم
        tickCounter++;

        // هر چند تیک یک بار sun بدزد
        if (tickCounter % STEAL_INTERVAL_TICKS == 0) {
            stealSun();
        }

        // وقتی duration تمام شد، laser بزن و ability را ببند
        if (tickCounter >= STEAL_DURATION_TICKS) {
            shootLaser();
            isStealing = false;
            tickCounter = 0;
        }
    }
}

/*package models.gameModels.entities.zombies.zombieAbilities;

import models.GeneralApp;
import models.gameModels.CurrentGameData;
import models.gameModels.entities.plants.Plant;
import java.util.ArrayList;

public class StealSunFromPlayer extends StealSun {


    public StealSunFromPlayer(models.gameModels.entities.zombies.Zombie stealer) {
        super(stealer);
    }

    private int tickCounter = 0;
    private boolean isStealing = false;

    private Plant findTarget() {
        CurrentGameData gameData = GeneralApp.getCurrentGameData();
        if (gameData == null || gameData.getPlants() == null || stealer == null) {
            return null;
        }

        double zombieX = stealer.getPosition().x;
        int zombieRow =stealer.getRow();

        for (Plant plant : gameData.getPlants()) {
            if (plant.getRow() == zombieRow && plant.getPosition().x <= zombieX
                    && (stealer.getColumn()- plant.getColumn() <= 4.0) ){
                return plant;
            }
        }
        return null;
    }

    @Override
    public void stealSun() {
        CurrentGameData gameData = GeneralApp.getCurrentGameData();
        if (gameData == null) return;

        if (tickCounter % 10 == 0) {
            int availableSun = gameData.getSunAmount();
            int amountToSteal = Math.min(25, availableSun);

            if (amountToSteal > 0) {
                gameData.decreaseSun(amountToSteal);
                increaseSunCount(amountToSteal);
            }
        }
    }

    public void shootLaser() {
        CurrentGameData gameData = GeneralApp.getCurrentGameData();
        if (gameData == null || gameData.getPlants() == null || stealer == null) return;

        double zombieX = stealer.getPosition().x;
        int zombieRow = stealer.getRow();

        ArrayList<Plant> plantsToDestroy = new ArrayList<>();

        for (Plant plant : gameData.getPlants()) {
            if (plant.getRow() == zombieRow && plant.getPosition().x <= zombieX
                    && (stealer.getColumn() - plant.getColumn()) <= 4.0) {
                plantsToDestroy.add(plant);
            }
        }
        //add in gameEngine;

        for (Plant plant : plantsToDestroy) {
            plant.dying(); // 🌟 حذف از همه لیست‌ها و تایل به صورت خودکار انجام می‌شود
        }
    }

    @Override
    public void returnSuns() {
        CurrentGameData gameData = GeneralApp.getCurrentGameData();
        if (gameData != null) {
            int sunsToReturn = this.sunCount / 2;
            gameData.increaseSun(sunsToReturn);
            this.sunCount = 0;
        }
    }

    @Override
    public void update() {
        if (!isStealing) {
            Plant target = findTarget();
            if (target != null) {
                isStealing = true;
                tickCounter = 0;
            }
        }

        if (isStealing) {
            tickCounter++;
            stealSun();

            if (tickCounter >= 50) {
                shootLaser();

                isStealing = false;
                tickCounter = 0;
            }
        }
    }*/
