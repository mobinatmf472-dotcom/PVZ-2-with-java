package com.workshop.models.gameModels.entities.zombies.zombieAbilities;

import com.workshop.models.gameModels.CurrentGameData;
import com.workshop.models.gameModels.entities.plants.Plant;
import com.workshop.models.gameModels.entities.tiles.Tile;
import com.workshop.models.gameModels.entities.zombies.Zombie;
import java.util.ArrayList;
import java.util.List;

public class JalapenoZombieAbility implements ZombieAbility {
    private float timerSeconds = 0;
    private final float explodeTimeSeconds = 10.0f;
    private Zombie zombie;

    public JalapenoZombieAbility(Zombie zombie) {
        this.zombie = zombie;
    }

    @Override
    public void update(float delta) {
        if (zombie == null || zombie.getHp() <= 0) return;

        timerSeconds += delta;
        if (timerSeconds >= explodeTimeSeconds) {
            explode();
        }
    }

    // انفجار زامبی هالوپینو را اجرا می‌کند
    private void explode() {
        CurrentGameData gameData = CurrentGameData.getCurrentGameData();
        if (gameData == null) return;

        int row = zombie.getRow();
        Tile[][] gamePlay = gameData.getGamePlay();

        com.workshop.models.gameModels.CurrentGameData.postMessage(
                String.format("Jalapeno Zombie exploded on row " + row + "!"));

        for (int col = 0; col < gamePlay[row].length; col++) {
            Tile tile = gamePlay[row][col];
            if (tile != null) {
                List<Plant> plants = new ArrayList<>(tile.getPlants());
                for (Plant plant : plants) {
                    plant.decreaseHP(2000);
                }
            }
        }

        zombie.takeDamageDirectly(9999);
    }
}
