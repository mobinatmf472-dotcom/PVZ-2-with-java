package models.gameModels.entities.zombies.zombieAbilities;

import models.GeneralApp;
import models.gameModels.CurrentGameData;
import models.gameModels.entities.plants.Plant;
import models.gameModels.entities.tiles.Tile;
import models.gameModels.entities.zombies.Zombie;

import java.util.ArrayList;
import java.util.concurrent.ThreadLocalRandom;

public class FishPlant implements ZombieAbility {
    private Zombie self;
    private int tickCounter = 0;

    // مدت زمان انیمیشن/اجرای اکشن ماهی‌گیری (مثلاً ۱۵ تیک طول می‌کشد تا قلاب به هدف برسد)
    private static final int FISH_DURATION_TICKS = 15;
    private boolean isFishing = false;
    private int durationCounter = 0;
    private Plant targetPlant = null; // ذخیره موقت هدف انتخاب شده در طول مدت انیمیشن

    public FishPlant(Zombie self) {
        this.self = self;
    }

    private Plant chooseTarget() {
        CurrentGameData gameData = GeneralApp.getCurrentGameData();
        if (gameData == null || gameData.getPlants() == null) return null;

        int zombieX = self.getColumn();
        int zombieRow = self.getRow();

        ArrayList<Plant> validPlants = new ArrayList<>();

        for (Plant plant : gameData.getPlants()) {
            if (plant.getRow() == zombieRow && plant.getColumn() < zombieX) {
                int plantX = plant.getColumn();

                if (plantX == zombieX - 1) {
                    validPlants.add(plant);
                }
                else {
                    Tile rightTile = gameData.findTile(zombieRow, plantX + 1); // (row, col)
                    if (rightTile != null && !rightTile.isFull() && rightTile.getPlants().isEmpty()) {
                        validPlants.add(plant);
                    }
                }
            }
        }

        if (validPlants.isEmpty()) {
            return null;
        }

        int randomIndex = ThreadLocalRandom.current().nextInt(validPlants.size());
        return validPlants.get(randomIndex);
    }

    /**
     * اعمال نهایی اثر کشیدن یا کشتن روی هدف مشخص شده
     */
    private void applyFishingEffect(Plant target) {
        if (target == null) return;

        // بررسی اینکه آیا گیاه هدف در طول این مدت حذف نشده باشد
        CurrentGameData gameData = GeneralApp.getCurrentGameData();
        if (gameData == null || !gameData.getPlants().contains(target)) return;

        int zombieX = self.getColumn();
        int plantX = target.getColumn();
        int row = target.getRow();

        if (plantX == zombieX - 1) {
            target.dying(); // 🌟 حذف از همه لیست‌ها و تایل به صورت خودکار انجام می‌شود
        }
        else {
            Tile currentTile = gameData.findTile(row, plantX);
            Tile rightTile = gameData.findTile(row, plantX + 1);

            if (currentTile != null && rightTile != null && rightTile.getPlants().isEmpty()) {
                // جابه‌جایی گیاه یک خانه به سمت زامبی؛ مختصات گیاه در setTile خودکار آپدیت می‌شود
                currentTile.removePlant(target);
                target.setTile(rightTile);
                rightTile.addPlant(target);
            }
        }
    }

    @Override
    public void update() {
        // اگر در حال ماهی‌گیری نیست، تیک‌های زمان استراحت (Cooldown) را بشمار
        if (!isFishing) {
            tickCounter++;
            if (tickCounter >= 50) {
                // هدف را از قبل نشانه‌گیری و قفل می‌کنیم
                targetPlant = chooseTarget();
                if (targetPlant != null) {
                    isFishing = true;
                    durationCounter = 0;
                }
                tickCounter = 0; // ریست کردن برای دوره بعدی
            }
            return;
        }

        // در طول مدت اجرای اکشن (Duration)
        if (isFishing) {
            durationCounter++;

            // وقتی زمان انیمیشن/اجرای کار به پایان رسید، اثر نهایی روی گیاه گذاشته می‌شود
            if (durationCounter >= FISH_DURATION_TICKS) {
                applyFishingEffect(targetPlant);
                isFishing = false;
                targetPlant = null;
                durationCounter = 0;
            }
        }
    }
}

/*
package models.gameModels.entities.zombies.zombieAbilities;

import models.GeneralApp;
import models.gameModels.CurrentGameData;
import models.gameModels.entities.plants.Plant;
import models.gameModels.entities.tiles.Tile;
import models.gameModels.entities.zombies.Zombie;

import java.util.ArrayList;
import java.util.concurrent.ThreadLocalRandom;

public class FishPlant implements ZombieAbility {
    private Zombie self;
    private int tickCounter = 0;

    public FishPlant(Zombie self) {
        this.self = self;
    }

    private Plant chooseTarget() {
        CurrentGameData gameData = GeneralApp.getCurrentGameData();
        if (gameData == null || gameData.getPlants() == null) return null;

        int zombieX =self.getColumn();
        int zombieRow = self.getRow();

        ArrayList<Plant> validPlants = new ArrayList<>();

        for (Plant plant : gameData.getPlants()) {
            if (plant.getRow() == zombieRow && plant.getColumn() < zombieX) {
                int plantX = plant.getColumn();

                if (plantX == zombieX - 1) {
                    validPlants.add(plant);
                }
                else {
                    Tile rightTile = gameData.findTile(zombieRow, plantX + 1); // (row, col)
                    if (rightTile != null && !rightTile.isFull() && rightTile.getPlants().isEmpty()) {
                        validPlants.add(plant);
                    }
                }
            }
        }

        if (validPlants.isEmpty()) {
            return null;
        }

        int randomIndex = ThreadLocalRandom.current().nextInt(validPlants.size());
        return validPlants.get(randomIndex);
    }

    private void fishPlant() {
        Plant target = chooseTarget();
        if (target == null) return;

        int zombieX = self.getColumn();
        int plantX = target.getColumn();
        int row = target.getRow();

        if (plantX == zombieX - 1) {
            target.dying(); // 🌟 حذف از همه لیست‌ها و تایل به صورت خودکار انجام می‌شود
        }
        else {
            CurrentGameData gameData = GeneralApp.getCurrentGameData();
            Tile currentTile = gameData.findTile(plantX, row);
            Tile rightTile = gameData.findTile(plantX + 1, row);

            if (currentTile != null && rightTile != null) {
                currentTile.setPlant(null);
                currentTile.setFull(false);

                target.getPosition().setX(plantX + 1);
                rightTile.setPlant(target);
                rightTile.setFull(true);
            }
        }
    }

    @Override
    public void update() {
        tickCounter++;
        if (tickCounter >= 50) {
            fishPlant();
            tickCounter = 0;
        }
    }
}

 */
