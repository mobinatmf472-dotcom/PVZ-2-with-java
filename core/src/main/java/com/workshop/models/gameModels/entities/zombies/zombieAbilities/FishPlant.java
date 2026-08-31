package com.workshop.models.gameModels.entities.zombies.zombieAbilities;

import com.workshop.models.GeneralApp;
import com.workshop.models.gameModels.CurrentGameData;
import com.workshop.models.gameModels.entities.plants.Plant;
import com.workshop.models.gameModels.entities.tiles.Tile;
import com.workshop.models.gameModels.entities.zombies.Zombie;

import java.util.ArrayList;
import java.util.concurrent.ThreadLocalRandom;

public class FishPlant implements ZombieAbility {
    private Zombie self;
    private float secondsCounter = 0;

    private static final float FISH_DURATION_SECONDS = 1.5f;
    private boolean isFishing = false;
    private float durationCounter = 0;
    private Plant targetPlant = null;

    public FishPlant(Zombie self) {
        this.self = self;
    }

    // گیاه هدف برای قلاب‌گرفتن را انتخاب می‌کند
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
                    Tile rightTile = gameData.findTile(zombieRow, plantX + 1);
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

    // افکت ماهیگیری را روی گیاه هدف اعمال می‌کند
    private void applyFishingEffect(Plant target) {
        if (target == null) return;

        CurrentGameData gameData = GeneralApp.getCurrentGameData();
        if (gameData == null || !gameData.getPlants().contains(target)) return;

        int zombieX = self.getColumn();
        int plantX = target.getColumn();
        int row = target.getRow();

        if (plantX == zombieX - 1) {
            target.dying();
        }
        else {
            Tile currentTile = gameData.findTile(row, plantX);
            Tile rightTile = gameData.findTile(row, plantX + 1);

            if (currentTile != null && rightTile != null && rightTile.getPlants().isEmpty()) {
                currentTile.removePlant(target);
                target.setTile(rightTile);
                rightTile.addPlant(target);
            }
        }
        int col= target.getColumn();
        int rowTarget= target.getRow();
        com.workshop.models.gameModels.CurrentGameData.postMessage(
                String.format("zombie fished plant on ("+col+","+rowTarget+")"));
    }

    @Override
    // هر فریم روند ماهیگیری گیاه‌ها را جلو می‌برد
    public void update(float delta) {
        if (!isFishing) {
            secondsCounter += delta;
            if (secondsCounter >= 5.0f) {
                targetPlant = chooseTarget();
                if (targetPlant != null) {
                    isFishing = true;
                    durationCounter = 0;
                }
                secondsCounter = 0;
            }
            return;
        }

        if (isFishing) {
            durationCounter += delta;

            if (durationCounter >= FISH_DURATION_SECONDS) {
                applyFishingEffect(targetPlant);
                isFishing = false;
                targetPlant = null;
                durationCounter = 0;
            }
        }
    }
}
