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
            if (plant.getRow() == zombieRow && plant.getPosition().getX() < zombieX) {
                int plantX = (int) plant.getPosition().getX();

                if (plantX == zombieX - 1) {
                    validPlants.add(plant);
                }
                else {
                    Tile rightTile = gameData.findTile(plantX + 1, zombieRow);
                    if (rightTile != null && !rightTile.isFull() && rightTile.getPlant() == null) {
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
            target.die();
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